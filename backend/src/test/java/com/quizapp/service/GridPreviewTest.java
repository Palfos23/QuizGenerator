package com.quizapp.service;

import com.quizapp.dto.GridPlayStateDto;
import com.quizapp.model.AppUser;
import com.quizapp.model.Athlete;
import com.quizapp.model.Grid;
import com.quizapp.model.GridEntry;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.AthleteRepository;
import com.quizapp.repository.GridAttemptRepository;
import com.quizapp.repository.GridRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

// The dashboard's peek at this week's grid must not start an attempt - only actually opening the grid does.
@SpringBootTest
class GridPreviewTest {

    @Autowired private GridPlayService gridPlayService;
    @Autowired private GridRepository gridRepository;
    @Autowired private GridAttemptRepository gridAttemptRepository;
    @Autowired private AthleteRepository athleteRepository;
    @Autowired private AppUserRepository appUserRepository;

    @Test
    void previewingAGridDoesNotStartItButShowsYourBoardOnceYouHave() {
        AppUser u = new AppUser();
        u.setEmail("preview-" + System.nanoTime() + "@example.com");
        u.setName("Preview " + System.nanoTime());
        u = appUserRepository.save(u);

        Athlete a = new Athlete();
        a.setName("Player " + System.nanoTime());
        a.setSport("Football");
        a = athleteRepository.save(a);
        Grid g = new Grid();
        g.setTitle("Preview " + System.nanoTime());
        g.setSport("Football");
        g.setWeekStartDate(LocalDate.now());
        g.setMaxStrikes(3);
        GridEntry e = new GridEntry();
        e.setAthlete(a);
        e.setOrderIndex(0);
        e.setGrid(g);
        Set<GridEntry> entries = new HashSet<>(Set.of(e));
        g.setEntries(entries);
        g = gridRepository.save(g);

        GridPlayStateDto preview = gridPlayService.getPreview(g.getId(), u.getEmail());
        assertThat(preview.getEntries()).hasSize(1);
        assertThat(gridAttemptRepository.findByGrid_IdAndUser_Email(g.getId(), u.getEmail()))
                .as("just looking doesn't start the grid").isEmpty();

        gridPlayService.getPlayState(g.getId(), u.getEmail()); // actually opening it does
        assertThat(gridPlayService.getPreview(g.getId(), u.getEmail()).getStrikesUsed()).isZero();
        assertThat(gridAttemptRepository.findByGrid_IdAndUser_Email(g.getId(), u.getEmail())).isPresent();
    }
}
