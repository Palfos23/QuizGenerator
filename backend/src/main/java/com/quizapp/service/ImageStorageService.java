package com.quizapp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

/**
 * Lets an admin upload their own picture for a question / subject / club instead of hunting for a hosted
 * link. The file is checked, shrunk and re-encoded here (which also drops any camera metadata such as GPS
 * location), then stored in a public Supabase Storage bucket; what comes back is the ordinary public URL,
 * saved in the same photoUrl field a pasted link would go in - so everything that already shows photos
 * (games, PDF export) works unchanged.
 *
 * Needs three settings (see application-prod.properties); without them uploads are simply unavailable.
 */
@Service
public class ImageStorageService {

    private static final Logger log = LoggerFactory.getLogger(ImageStorageService.class);

    /** Larger than this on either side is scaled down - plenty for a question picture, far lighter to load. */
    static final int MAX_DIMENSION = 1600;
    static final long MAX_UPLOAD_BYTES = 8L * 1024 * 1024;

    private final String supabaseUrl;
    private final String serviceKey;
    private final String bucket;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public ImageStorageService(@Value("${app.storage.supabase-url:}") String supabaseUrl,
                               @Value("${app.storage.service-key:}") String serviceKey,
                               @Value("${app.storage.bucket:photos}") String bucket) {
        this.supabaseUrl = supabaseUrl == null ? "" : supabaseUrl.trim().replaceAll("/+$", "");
        this.serviceKey = serviceKey == null ? "" : serviceKey.trim();
        this.bucket = bucket;
    }

    public boolean isConfigured() {
        return !supabaseUrl.isEmpty() && !serviceKey.isEmpty();
    }

    /** Result of preparing an upload: the bytes to store and their content type / file extension. */
    record Prepared(byte[] bytes, String contentType, String extension) {}

    /** Validates, shrinks and re-encodes; throws IllegalArgumentException (shown to the admin) for anything unusable. */
    static Prepared prepare(byte[] original) {
        if (original == null || original.length == 0) throw new IllegalArgumentException("Den filen er tom.");
        if (original.length > MAX_UPLOAD_BYTES) throw new IllegalArgumentException("Bildet er for stort - grensen er 8 MB.");
        BufferedImage image;
        try {
            image = ImageIO.read(new ByteArrayInputStream(original)); // decides by content, not by file name
        } catch (IOException e) {
            image = null;
        }
        if (image == null) throw new IllegalArgumentException("Det ser ikke ut som et bilde - bruk JPG, PNG, WebP eller GIF.");

        int w = image.getWidth();
        int h = image.getHeight();
        double scale = Math.min(1.0, (double) MAX_DIMENSION / Math.max(w, h));
        boolean hasAlpha = image.getColorModel().hasAlpha();
        int nw = Math.max(1, (int) Math.round(w * scale));
        int nh = Math.max(1, (int) Math.round(h * scale));
        BufferedImage out = new BufferedImage(nw, nh, hasAlpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            if (!hasAlpha) {
                g.setColor(java.awt.Color.WHITE);
                g.fillRect(0, 0, nw, nh);
            }
            g.drawImage(image, 0, 0, nw, nh, null);
        } finally {
            g.dispose();
        }
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            String format = hasAlpha ? "png" : "jpg"; // transparent logos stay transparent; photos become JPEG
            if (!ImageIO.write(out, format, bos)) throw new IOException("no writer for " + format);
            return new Prepared(bos.toByteArray(), hasAlpha ? "image/png" : "image/jpeg", format);
        } catch (IOException e) {
            throw new IllegalArgumentException("Kunne ikke behandle bildet - prøv en annen fil.");
        }
    }

    /** Stores the picture and returns its public URL. */
    public String upload(byte[] original) {
        return upload(original, null);
    }

    /** Stores the picture in a folder of the bucket (e.g. "party-boards/12") and returns its public URL. */
    public String upload(byte[] original, String folder) {
        if (!isConfigured()) {
            throw new IllegalStateException("Bildeopplasting er ikke satt opp ennå - legg til lagringsinnstillingene (se README) eller lim inn en lenke i stedet.");
        }
        Prepared p = prepare(original);
        String path = (folder == null || folder.isBlank() ? "" : folder.replaceAll("^/+|/+$", "") + "/") + UUID.randomUUID() + "." + p.extension();
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(supabaseUrl + "/storage/v1/object/" + bucket + "/" + path))
                .timeout(Duration.ofSeconds(30))
                .header("apikey", serviceKey)
                .header("Content-Type", p.contentType())
                .header("Cache-Control", "max-age=31536000")
                .POST(HttpRequest.BodyPublishers.ofByteArray(p.bytes()));
        // Supabase's newer "secret" keys (sb_secret_...) are not JWTs and go in the apikey header only;
        // the older service_role key is a JWT and is also sent as the bearer token.
        if (!serviceKey.startsWith("sb_")) {
            builder.header("Authorization", "Bearer " + serviceKey);
        }
        HttpRequest request = builder.build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                log.warn("Supabase storage upload failed: HTTP {} {}", response.statusCode(), response.body());
                throw new IllegalStateException("Bildelageret avviste opplastingen (HTTP " + response.statusCode() + "). Sjekk lagringsinnstillingene og at bøtten finnes.");
            }
        } catch (IOException e) {
            log.warn("Supabase storage upload failed", e);
            throw new IllegalStateException("Kunne ikke nå bildelageret - prøv igjen om litt.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Opplastingen ble avbrutt.");
        }
        return supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + path;
    }

    /** Where the browser sends a file itself (uploadUrl, a one-time PUT) and the public link it will have afterwards. */
    public record SignedUpload(String uploadUrl, String publicUrl) {}

    /**
     * A signed upload link for a file the browser sends straight to the store - used for videos, which are far too
     * big to pass through our own server and can't be checked or shrunk here anyway. The link works for two hours.
     */
    public SignedUpload signUpload(String folder, String extension) {
        return signUpload(bucket, folder, extension);
    }

    /**
     * Videos go in a bucket of their own: the picture bucket is usually limited to images (and small files), which made
     * the store answer 400 to every video. The bucket is created - or its limits corrected - the first time it's needed.
     */
    static final String VIDEO_BUCKET = "board-videos";
    static final long VIDEO_BUCKET_LIMIT = 50L * 1024 * 1024;
    private volatile boolean videoBucketReady;

    public SignedUpload signVideoUpload(String folder, String extension) {
        if (!isConfigured()) {
            throw new IllegalStateException("Opplasting er ikke satt opp ennå - legg til lagringsinnstillingene (se README).");
        }
        ensureVideoBucket();
        return signUpload(VIDEO_BUCKET, folder, extension);
    }

    private synchronized void ensureVideoBucket() {
        if (videoBucketReady) return;
        String settings = "{\"public\":true,\"file_size_limit\":" + VIDEO_BUCKET_LIMIT
                + ",\"allowed_mime_types\":[\"video/mp4\",\"video/webm\",\"video/quicktime\"]}";
        try {
            // update it if it's there (keeps the limits right), otherwise create it
            HttpResponse<String> updated = http.send(storageRequest("/storage/v1/bucket/" + VIDEO_BUCKET)
                    .PUT(HttpRequest.BodyPublishers.ofString(settings)).build(), HttpResponse.BodyHandlers.ofString());
            if (updated.statusCode() / 100 == 2) { videoBucketReady = true; return; }
            String create = "{\"id\":\"" + VIDEO_BUCKET + "\",\"name\":\"" + VIDEO_BUCKET + "\"," + settings.substring(1);
            HttpResponse<String> created = http.send(storageRequest("/storage/v1/bucket")
                    .POST(HttpRequest.BodyPublishers.ofString(create)).build(), HttpResponse.BodyHandlers.ofString());
            if (created.statusCode() / 100 == 2 || created.body().toLowerCase().contains("already exists")) {
                log.info("Video bucket {} ready (HTTP {})", VIDEO_BUCKET, created.statusCode());
                videoBucketReady = true;
                return;
            }
            log.warn("Could not create video bucket: HTTP {} {} (update: HTTP {} {})", created.statusCode(), created.body(),
                    updated.statusCode(), updated.body());
            throw new IllegalStateException("Kunne ikke gjøre klar lageret for video (HTTP " + created.statusCode() + ").");
        } catch (IOException e) {
            log.warn("Video bucket setup failed", e);
            throw new IllegalStateException("Kunne ikke nå lageret - prøv igjen om litt.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Opplastingen ble avbrutt.");
        }
    }

    private HttpRequest.Builder storageRequest(String path) {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(supabaseUrl + path))
                .timeout(Duration.ofSeconds(20))
                .header("apikey", serviceKey)
                .header("Content-Type", "application/json");
        if (!serviceKey.startsWith("sb_")) b.header("Authorization", "Bearer " + serviceKey);
        return b;
    }

    private SignedUpload signUpload(String bucket, String folder, String extension) {
        if (!isConfigured()) {
            throw new IllegalStateException("Opplasting er ikke satt opp ennå - legg til lagringsinnstillingene (se README).");
        }
        String path = (folder == null || folder.isBlank() ? "" : folder.replaceAll("^/+|/+$", "") + "/") + UUID.randomUUID() + "." + extension;
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(supabaseUrl + "/storage/v1/object/upload/sign/" + bucket + "/" + path))
                .timeout(Duration.ofSeconds(20))
                .header("apikey", serviceKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{}"));
        if (!serviceKey.startsWith("sb_")) builder.header("Authorization", "Bearer " + serviceKey);
        try {
            HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                log.warn("Supabase signed upload failed: HTTP {} {}", response.statusCode(), response.body());
                throw new IllegalStateException("Lageret avviste opplastingen (HTTP " + response.statusCode() + ").");
            }
            // {"url":"/object/upload/sign/<bucket>/<path>?token=..."} - relative to /storage/v1
            String rel = new com.fasterxml.jackson.databind.ObjectMapper().readTree(response.body()).path("url").asText("");
            if (rel.isEmpty()) throw new IllegalStateException("Lageret ga ingen opplastingslenke.");
            return new SignedUpload(supabaseUrl + "/storage/v1" + (rel.startsWith("/") ? rel : "/" + rel),
                    supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + path);
        } catch (IOException e) {
            log.warn("Supabase signed upload failed", e);
            throw new IllegalStateException("Kunne ikke nå lageret - prøv igjen om litt.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Opplastingen ble avbrutt.");
        }
    }

    /**
     * Removes a picture this service stored, given its public URL. Anything that isn't one of ours is left alone.
     * Returns false if the store couldn't be reached (the caller may try again later).
     */
    public boolean delete(String publicUrl) {
        String videoPrefix = supabaseUrl + "/storage/v1/object/public/" + VIDEO_BUCKET + "/";
        String bucket = publicUrl != null && publicUrl.startsWith(videoPrefix) ? VIDEO_BUCKET : this.bucket;
        String prefix = supabaseUrl + "/storage/v1/object/public/" + bucket + "/";
        if (!isConfigured() || publicUrl == null || !publicUrl.startsWith(prefix)) return true;
        String path = publicUrl.substring(prefix.length());
        if (path.isBlank() || path.contains("..")) return true;
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(supabaseUrl + "/storage/v1/object/" + bucket + "/" + path))
                .timeout(Duration.ofSeconds(20))
                .header("apikey", serviceKey)
                .DELETE();
        if (!serviceKey.startsWith("sb_")) builder.header("Authorization", "Bearer " + serviceKey);
        try {
            HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            // 404: already gone, which is what we wanted
            if (response.statusCode() / 100 == 2 || response.statusCode() == 404 || response.statusCode() == 400) return true;
            log.warn("Supabase storage delete failed: HTTP {} {}", response.statusCode(), response.body());
            return false;
        } catch (IOException e) {
            log.warn("Supabase storage delete failed", e);
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
