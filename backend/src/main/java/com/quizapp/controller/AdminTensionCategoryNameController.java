package com.quizapp.controller;

import com.quizapp.dto.TensionCategoryNameDto;
import com.quizapp.service.TensionCategoryNameService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/tension/category-names")
public class AdminTensionCategoryNameController {

    private final TensionCategoryNameService service;

    public AdminTensionCategoryNameController(TensionCategoryNameService service) {
        this.service = service;
    }

    @GetMapping
    public List<TensionCategoryNameDto> findAll() {
        return service.findAll();
    }

    @PutMapping
    public List<TensionCategoryNameDto> save(@RequestBody List<TensionCategoryNameDto> names) {
        return service.save(names);
    }
}
