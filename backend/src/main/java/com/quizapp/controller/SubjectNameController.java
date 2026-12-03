package com.quizapp.controller;

import com.quizapp.service.SubjectNameService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;

/** The Norwegian names of subjects, fetched once per page load by the app when it is shown in Norwegian. */
@RestController
@RequestMapping("/api/subject-names")
public class SubjectNameController {

    private final SubjectNameService subjectNameService;

    public SubjectNameController(SubjectNameService subjectNameService) {
        this.subjectNameService = subjectNameService;
    }

    @GetMapping
    public ResponseEntity<List<SubjectNameService.NamePair>> names() {
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES).cachePublic())
                .body(subjectNameService.pairs());
    }
}
