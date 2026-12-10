package com.quizapp.service;

import com.quizapp.dto.PartyBoardDto.*;
import com.quizapp.model.AppUser;
import com.quizapp.model.PartyBoardImage;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.repository.PartyBoardImageRepository;
import com.quizapp.repository.PartyBoardRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class PartyBoardImageServiceTest {

    @MockBean private ImageStorageService storage;
    @Autowired private PartyBoardImageService service;
    @Autowired private PartyBoardService boardService;
    @Autowired private PartyBoardImageRepository images;
    @Autowired private PartyBoardRepository boards;
    @Autowired private AppUserRepository users;

    private final List<AppUser> made = new ArrayList<>();
    private final AtomicInteger n = new AtomicInteger();

    @BeforeEach
    void fakeStore() {
        when(storage.upload(any(), anyString())).thenAnswer(inv -> "https://store.example/" + inv.getArgument(1) + "/pic" + n.incrementAndGet() + ".jpg");
        when(storage.delete(anyString())).thenReturn(true);
    }

    @AfterEach
    void cleanUp() {
        made.forEach(u -> {
            images.deleteAll(images.findByOwnerUserId(u.getId()));
            boards.deleteAll(boards.findByOwnerUserIdOrderByUpdatedAtDesc(u.getId()));
        });
        users.deleteAll(made);
        made.clear();
    }

    private AppUser user() {
        AppUser u = new AppUser();
        u.setEmail("pic-" + System.nanoTime() + "@example.com");
        u.setName("Pic");
        AppUser saved = users.save(u);
        made.add(saved);
        return saved;
    }

    private void age(String url) {
        PartyBoardImage img = images.findAll().stream().filter(i -> i.getUrl().equals(url)).findFirst().orElseThrow();
        img.setCreatedAt(Instant.now().minus(2, ChronoUnit.DAYS));
        images.save(img);
    }

    private static Content boardWith(String image) {
        return new Content("Med bilde", "classic", false, 30, List.of(new Team("A", ""), new Team("B", "")),
                List.of(new Category("Bilder", List.of(new Tile(100, "Hvem er dette?", "Meg", image, false)))),
                new Final(false, "", "", "", ""));
    }

    @Test
    void anUploadGoesInTheUsersFolderAndIsRecorded() {
        AppUser u = user();

        String url = service.upload(u.getEmail(), new byte[] {1, 2, 3});

        assertThat(url).contains("party-boards/" + u.getId() + "/");
        verify(storage).upload(any(), eq("party-boards/" + u.getId()));
        assertThat(images.countByOwnerUserId(u.getId())).isEqualTo(1);
    }

    @Test
    void theSweepKeepsPicturesABoardUsesAndNewOnesButDeletesTheRest() {
        AppUser u = user();
        String used = service.upload(u.getEmail(), new byte[] {1});
        String unused = service.upload(u.getEmail(), new byte[] {2});
        String fresh = service.upload(u.getEmail(), new byte[] {3});
        boardService.create(u.getEmail(), boardWith(used));
        age(used);
        age(unused);

        service.sweep();

        verify(storage).delete(unused);
        verify(storage, never()).delete(used);
        verify(storage, never()).delete(fresh);
        assertThat(images.findByOwnerUserId(u.getId())).extracting(PartyBoardImage::getUrl).containsExactlyInAnyOrder(used, fresh);
    }

    @Test
    void aPictureTheStoreCouldNotDeleteIsTriedAgainLater() {
        AppUser u = user();
        String url = service.upload(u.getEmail(), new byte[] {1});
        age(url);
        when(storage.delete(url)).thenReturn(false);

        service.sweep();

        assertThat(images.findByOwnerUserId(u.getId())).hasSize(1);
    }

    @Test
    void uploadsAreCapped() {
        AppUser u = user();
        for (int i = 0; i < PartyBoardImageService.MAX_PER_DAY; i++) service.upload(u.getEmail(), new byte[] {1});

        assertThatThrownBy(() -> service.upload(u.getEmail(), new byte[] {1})).isInstanceOf(IllegalStateException.class);
    }
}
