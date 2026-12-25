package com.quizapp.service;

import com.quizapp.config.RequestLang;
import com.quizapp.exception.ResourceNotFoundException;
import com.quizapp.model.AppUser;
import com.quizapp.model.PartyBoard;
import com.quizapp.model.PartyBoardImage;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.PartyBoardImageRepository;
import com.quizapp.repository.PartyBoardRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Pictures users upload for their category boards. They go through ImageStorageService like the admin's (checked,
 * shrunk to 1600px, re-encoded without camera metadata) into a folder per user. Capped so one user can't fill the
 * store: MAX_STORED at a time (three full boards' worth) and MAX_PER_DAY new ones a day. A picture no board of its
 * owner uses any more - replaced, removed, board deleted, or uploaded and never saved - is deleted by the daily sweep
 * once it is a day old (the grace day covers a board being edited but not yet saved).
 */
@Service
public class PartyBoardImageService {

    private static final Logger log = LoggerFactory.getLogger(PartyBoardImageService.class);

    public static final int MAX_STORED = 80;
    public static final int MAX_PER_DAY = 60;
    static final Duration GRACE = Duration.ofHours(24);

    private final ImageStorageService storage;
    private final PartyBoardImageRepository images;
    private final PartyBoardRepository boards;
    private final AppUserRepository users;

    /** Video uploads straight to the store. 50 MB is Supabase's per-file cap on the free plan. */
    public static final long MAX_VIDEO_BYTES = 50L * 1024 * 1024;
    private static final Map<String, String> VIDEO_TYPES = Map.of(
            "video/mp4", "mp4", "video/webm", "webm", "video/quicktime", "mov");

    /**
     * Temporary: the only users who may upload videos (app.party-boards.video-user-ids, comma-separated ids).
     * Empty = nobody.
     */
    private final java.util.Set<Long> videoUserIds;

    public PartyBoardImageService(ImageStorageService storage, PartyBoardImageRepository images,
                                  PartyBoardRepository boards, AppUserRepository users) {
        this(storage, images, boards, users, "");
    }

    @org.springframework.beans.factory.annotation.Autowired
    public PartyBoardImageService(ImageStorageService storage, PartyBoardImageRepository images,
                                  PartyBoardRepository boards, AppUserRepository users,
                                  @org.springframework.beans.factory.annotation.Value("${app.party-boards.video-user-ids:1}") String videoUserIds) {
        this.storage = storage;
        this.images = images;
        this.boards = boards;
        this.users = users;
        this.videoUserIds = java.util.Arrays.stream((videoUserIds == null ? "" : videoUserIds).split(","))
                .map(String::strip).filter(x -> x.matches("\\d+")).map(Long::valueOf)
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean canUploadVideo(String email) {
        return !videoUserIds.isEmpty() && users.findByEmail(email).map(u -> videoUserIds.contains(u.getId())).orElse(false);
    }

    /**
     * A signed link the browser uploads one video to (PUT, the file as the body), plus the public link to put on
     * the board. Recorded like a picture, so it counts against the caps and the sweep removes it once unused.
     */
    public ImageStorageService.SignedUpload signVideoUpload(String email, String contentType, long size) {
        AppUser u = users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(RequestLang.t("Fant ikke kontoen.", "Account not found.")));
        if (!videoUserIds.contains(u.getId())) {
            throw new com.quizapp.exception.GameAccessDeniedException("videoopplasting");
        }
        String ext = VIDEO_TYPES.get(contentType == null ? "" : contentType.toLowerCase(java.util.Locale.ROOT));
        if (ext == null) throw new IllegalArgumentException(RequestLang.t("Bruk en MP4-, WebM- eller MOV-video.", "Use an MP4, WebM or MOV video."));
        if (size <= 0 || size > MAX_VIDEO_BYTES) {
            throw new IllegalArgumentException(RequestLang.t("Videoen er for stor - grensen er 50 MB.", "The video is too big - the limit is 50 MB."));
        }
        checkCaps(u);
        ImageStorageService.SignedUpload signed = storage.signVideoUpload("party-boards/" + u.getId() + "/video", ext);
        PartyBoardImage img = new PartyBoardImage();
        img.setOwnerUserId(u.getId());
        img.setUrl(signed.publicUrl());
        images.save(img);
        return signed;
    }

    public String upload(String email, byte[] bytes) {
        AppUser u = users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(RequestLang.t("Fant ikke kontoen.", "Account not found.")));
        checkCaps(u);
        String url = storage.upload(bytes, "party-boards/" + u.getId());
        PartyBoardImage img = new PartyBoardImage();
        img.setOwnerUserId(u.getId());
        img.setUrl(url);
        images.save(img);
        return url;
    }

    private void checkCaps(AppUser u) {
        if (images.countByOwnerUserIdAndCreatedAtAfter(u.getId(), Instant.now().minus(Duration.ofDays(1))) >= MAX_PER_DAY) {
            throw new IllegalStateException(RequestLang.t(
                    "Du har lastet opp mange bilder i dag. Prøv igjen i morgen, eller lim inn en bildelenke.",
                    "You've uploaded a lot of pictures today. Try again tomorrow, or paste a picture link."));
        }
        if (images.countByOwnerUserId(u.getId()) >= MAX_STORED) {
            throw new IllegalStateException(RequestLang.t(
                    "Du har nådd grensen på " + MAX_STORED + " bilder. Fjern bilder fra brettene dine og lagre, så frigjøres plassen innen et døgn.",
                    "You've reached the limit of " + MAX_STORED + " pictures. Remove pictures from your boards and save - the space is freed within a day."));
        }
    }

    /** Deletes every picture no board of its owner uses, once it is past the grace day. Returns how many went. */
    @Scheduled(fixedRate = 6 * 60 * 60 * 1000, initialDelay = 10 * 60 * 1000)
    public int sweep() {
        List<PartyBoardImage> old = images.findByCreatedAtBefore(Instant.now().minus(GRACE));
        if (old.isEmpty()) return 0;
        Map<Long, List<PartyBoard>> byOwner = old.stream().map(PartyBoardImage::getOwnerUserId).distinct()
                .collect(Collectors.toMap(id -> id, boards::findByOwnerUserIdOrderByUpdatedAtDesc));
        int removed = 0;
        for (PartyBoardImage img : old) {
            boolean used = byOwner.get(img.getOwnerUserId()).stream().anyMatch(b -> b.getContent().contains(img.getUrl()));
            if (used) continue;
            if (removeFile(img)) removed++;
        }
        if (removed > 0) log.info("Party board images: removed {} unused picture(s)", removed);
        return removed;
    }

    /** Every picture of a user, files and rows - for deleting the account. */
    public void deleteAllOf(Long userId) {
        images.findByOwnerUserId(userId).forEach(this::removeFile);
    }

    private boolean removeFile(PartyBoardImage img) {
        try {
            if (!storage.delete(img.getUrl())) return false; // the store didn't answer: keep the row, try next sweep
            images.delete(img);
            return true;
        } catch (RuntimeException e) {
            log.warn("Party board images: couldn't remove {}", img.getUrl(), e);
            return false;
        }
    }
}
