package com.quizapp.controller;

import com.quizapp.dto.PartyBoardDto.*;
import com.quizapp.service.PartyBoardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** A signed-in user's own category boards (not guests: SecurityConfig's catch-all needs USER or ADMIN). */
@RestController
@RequestMapping("/api/party-boards")
public class PartyBoardController {

    private final PartyBoardService service;

    public PartyBoardController(PartyBoardService service) {
        this.service = service;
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

    @PutMapping("/{id}")
    public Board update(@PathVariable long id, @RequestBody Content content, Authentication auth) {
        return service.update(auth.getName(), id, content);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id, Authentication auth) {
        service.delete(auth.getName(), id);
    }
}
