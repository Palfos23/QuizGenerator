package com.quizapp.service.push;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sends straight to Apple Push Notification service (APNs) over HTTP/2 - no Firebase or other middleman.
 *
 * Authenticates with a token-based APNs key (.p8) from the Apple Developer account: Keys -> "+" -> Apple Push
 * Notifications service. The key signs a short JWT (ES256) that is reused for 50 minutes; Apple accepts one for
 * up to an hour. Without the settings below everything else in the app works as before - just no notifications.
 *
 * quiz.push.apns.production: true for TestFlight / App Store builds; a build run straight from Xcode gets
 * sandbox tokens, which only api.sandbox.push.apple.com accepts.
 */
@Component
public class ApnsPushSender implements PushSender {

    private static final Logger log = LoggerFactory.getLogger(ApnsPushSender.class);
    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(50);

    private final String keyId;
    private final String teamId;
    private final String bundleId;
    private final String privateKeyPem;
    private final String host;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private PrivateKey signingKey;
    private String cachedJwt;
    private Instant cachedJwtAt;

    public ApnsPushSender(@Value("${quiz.push.apns.key-id:}") String keyId,
                          @Value("${quiz.push.apns.team-id:}") String teamId,
                          @Value("${quiz.push.apns.bundle-id:no.quizzes.app}") String bundleId,
                          @Value("${quiz.push.apns.private-key:}") String privateKeyPem,
                          @Value("${quiz.push.apns.production:true}") boolean production) {
        this.keyId = keyId.trim();
        this.teamId = teamId.trim();
        this.bundleId = bundleId.trim();
        this.privateKeyPem = privateKeyPem;
        this.host = production ? "https://api.push.apple.com" : "https://api.sandbox.push.apple.com";
    }

    @Override
    public boolean isConfigured() {
        return !keyId.isEmpty() && !teamId.isEmpty() && !bundleId.isEmpty() && !privateKeyPem.isBlank();
    }

    @Override
    public Result send(String token, PushMessage message) {
        if (!isConfigured()) return Result.FAILED;
        try {
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(host + "/3/device/" + token))
                    .timeout(Duration.ofSeconds(15))
                    .header("authorization", "bearer " + jwt())
                    .header("apns-topic", bundleId)
                    .header("apns-push-type", "alert")
                    .header("apns-priority", "10")
                    // worth delivering for a day if the phone is off; after that the news is stale
                    .header("apns-expiration", String.valueOf(Instant.now().plus(Duration.ofDays(1)).getEpochSecond()))
                    .POST(HttpRequest.BodyPublishers.ofString(payload(message)));
            if (message.collapseId() != null) request.header("apns-collapse-id", message.collapseId());

            HttpResponse<String> response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status == 200) return Result.SENT;
            String body = response.body() == null ? "" : response.body();
            // 410: the app was removed or notifications were switched off for good. BadDeviceToken: a token for
            // the other APNs environment (see the class comment) or simply not a token - it will never work here.
            if (status == 410 || body.contains("BadDeviceToken") || body.contains("DeviceTokenNotForTopic")) {
                return Result.UNREGISTERED;
            }
            log.warn("APNs push failed: HTTP {} {}", status, body);
            if (status == 403 && body.contains("ExpiredProviderToken")) invalidateJwt();
            return Result.FAILED;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.FAILED;
        } catch (Exception e) {
            log.warn("APNs push failed: {}", e.toString());
            return Result.FAILED;
        }
    }

    String payload(PushMessage message) throws Exception {
        Map<String, Object> alert = new LinkedHashMap<>();
        alert.put("title", message.title());
        alert.put("body", message.body());
        Map<String, Object> aps = new LinkedHashMap<>();
        aps.put("alert", alert);
        aps.put("sound", "default");
        if (message.threadId() != null) aps.put("thread-id", message.threadId());
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("aps", aps);
        if (message.path() != null) root.put("path", message.path());
        return objectMapper.writeValueAsString(root);
    }

    synchronized String jwt() throws Exception {
        if (cachedJwt != null && cachedJwtAt.plus(TOKEN_LIFETIME).isAfter(Instant.now())) return cachedJwt;
        if (signingKey == null) signingKey = parseKey(privateKeyPem);
        Instant now = Instant.now();
        cachedJwt = Jwts.builder()
                .header().keyId(keyId).and()
                .issuer(teamId)
                .issuedAt(Date.from(now))
                .signWith(signingKey, Jwts.SIG.ES256)
                .compact();
        cachedJwtAt = now;
        return cachedJwt;
    }

    private synchronized void invalidateJwt() {
        cachedJwt = null;
    }

    /** The .p8 file's contents. Pasted into an environment variable the line breaks often arrive as "\n" - both work. */
    public static PrivateKey parseKey(String pem) throws Exception {
        String base64 = pem.replace("\\n", "\n")
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] der = Base64.getDecoder().decode(base64);
        return KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(der));
    }
}
