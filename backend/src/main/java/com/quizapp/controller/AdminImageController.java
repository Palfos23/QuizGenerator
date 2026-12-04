package com.quizapp.controller;

import com.quizapp.repository.QuestionRepository;
import com.quizapp.service.ImageStorageService;
import com.quizapp.service.PdfPhotoLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Map;

/** Admin-only (see SecurityConfig's /api/admin/** rule): upload a picture, or fetch a question's picture. */
@RestController
@RequestMapping("/api/admin/images")
public class AdminImageController {

    private static final Logger log = LoggerFactory.getLogger(AdminImageController.class);

    private final ImageStorageService imageStorageService;
    private final QuestionRepository questionRepository;
    private final PdfPhotoLoader photoLoader;

    public AdminImageController(ImageStorageService imageStorageService, QuestionRepository questionRepository,
                                PdfPhotoLoader photoLoader) {
        this.imageStorageService = imageStorageService;
        this.questionRepository = questionRepository;
        this.photoLoader = photoLoader;
    }

    @PostMapping
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return Map.of("url", imageStorageService.upload(file.getBytes()));
    }

    // Takes a question id, not a URL, so it only ever fetches links already saved on a question.
    @GetMapping(value = "/question/{id}", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] questionPhoto(@PathVariable Long id) {
        String url = questionRepository.findById(id)
                .map(q -> q.getPhotoUrl())
                .filter(u -> !u.isBlank())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        try {
            return photoLoader.loadAsPng(url);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY);
        } catch (IOException | IllegalArgumentException e) {
            log.warn("Could not fetch the picture of question {}: {}", id, e.toString());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY);
        }
    }
}
