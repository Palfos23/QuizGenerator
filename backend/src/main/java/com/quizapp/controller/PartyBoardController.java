package com.quizapp.controller;

import com.quizapp.dto.PartyBoardDto.*;
import com.quizapp.service.PartyBoardService;
import com.quizapp.service.PartyBoardImageService;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** A signed-in user's own category boards (not guests: SecurityConfig's catch-all needs USER or ADMIN). */
@RestController
@RequestMapping("/api/party-boards")
public class PartyBoardController {

    private final PartyBoardService service;
    private final PartyBoardImageService images;

    public PartyBoardController(PartyBoardService service, PartyBoardImageService images) {
        this.service = service;
        this.images = images;
    }

    /** A picture for a question: stored, and its link handed back for the board. */
    @PostMapping("/images")
    public Map<String, String> uploadImage(@RequestParam("file") MultipartFile file, Authentication auth) throws IOException {
        return Map.of("url", images.upload(auth.getName(), file.getBytes()));
    }

    /** Temporary: whether this account may upload videos (only the ids in app.party-boards.video-user-ids). */
    @GetMapping("/videos/allowed")
    public Map<String, Object> videoAllowed(Authentication auth) {
        return Map.of("allowed", images.canUploadVideo(auth.getName()), "maxBytes", PartyBoardImageService.MAX_VIDEO_BYTES);
    }

    /** A signed link the browser uploads one video straight to the store with, and the link to put on the board. */
    @PostMapping("/videos/sign")
    public Map<String, String> signVideo(@RequestBody Map<String, Object> body, Authentication auth) {
        Object size = body.get("size");
        var signed = images.signVideoUpload(auth.getName(), String.valueOf(body.get("contentType")),
                size instanceof Number n ? n.longValue() : -1);
        return Map.of("uploadUrl", signed.uploadUrl(), "url", signed.publicUrl());
    }

    @GetMapping
    public List<Summary> mine(Authentication auth) {
        return service.mine(auth.getName());
    }

    @GetMapping("/{id}")
    public Board get(@PathVariable long id, Authentication auth) {
        return service.get(auth.getName(), id);
    }

    @PostMapping
    public Board create(@RequestBody Content content, Authentication auth) {
        return service.create(auth.getName(), content);
    }

    /** base: the board's updatedAt when the editor loaded it (refused with 409 if it has been saved since). */
    @PutMapping("/{id}")
    public Board update(@PathVariable long id, @RequestBody Content content,
                        @RequestParam(required = false) java.time.Instant base, Authentication auth) {
        return service.update(auth.getName(), id, content, base);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id, Authentication auth) {
        service.delete(auth.getName(), id);
    }
}
