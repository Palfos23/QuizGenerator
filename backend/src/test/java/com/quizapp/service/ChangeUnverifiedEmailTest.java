package com.quizapp.service;

import com.quizapp.model.AppUser;
import com.quizapp.repository.AppUserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

// A mistyped address at sign-up can be corrected while the account is unconfirmed, with the password as proof.
@SpringBootTest
class ChangeUnverifiedEmailTest {

    @Autowired private AuthService authService;
    @Autowired private AppUserRepository appUserRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @MockBean private MailService mailService;

    private final List<AppUser> created = new ArrayList<>();

    @AfterEach
    void cleanUp() {
        appUserRepository.deleteAll(created);
        created.clear();
    }

    private AppUser user(boolean verified) {
        AppUser u = new AppUser();
        u.setEmail("typo-" + System.nanoTime() + "@gmial.com");
        u.setName("Typo " + System.nanoTime());
        u.setPasswordHash(passwordEncoder.encode("secret-password-1"));
        u.setEmailVerified(verified);
        u.setVerificationTokenHash(verified ? null : "old-hash-" + System.nanoTime());
        u = appUserRepository.save(u);
        created.add(u);
        return u;
    }

    private static String ip() {
        return "test-" + System.nanoTime();
    }

    @Test
    void movesUnverifiedAccountAndSendsNewLink() {
        AppUser u = user(false);
        String fixed = "Fixed-" + System.nanoTime() + "@Gmail.com";

        authService.changeUnverifiedEmail(u.getEmail(), "secret-password-1", fixed, null, ip());

        AppUser after = appUserRepository.findById(u.getId()).orElseThrow();
        assertThat(after.getEmail()).isEqualTo(fixed.toLowerCase());
        assertThat(after.isEmailVerified()).isFalse();
        assertThat(after.getVerificationTokenHash()).isNotEqualTo(u.getVerificationTokenHash());
        verify(mailService).sendVerificationEmail(eq(fixed.toLowerCase()), anyString());
    }

    @Test
    void wrongPasswordIsRefusedLikeALogin() {
        AppUser u = user(false);
        assertThatThrownBy(() -> authService.changeUnverifiedEmail(u.getEmail(), "wrong-password", "x" + System.nanoTime() + "@b.no", null, ip()))
                .hasMessageContaining("Ugyldig e-postadresse eller passord");
        assertThat(appUserRepository.findById(u.getId()).orElseThrow().getEmail()).isEqualTo(u.getEmail());
        verify(mailService, never()).sendVerificationEmail(anyString(), anyString());
    }

    @Test
    void confirmedAccountCannotBeMoved() {
        AppUser u = user(true);
        assertThatThrownBy(() -> authService.changeUnverifiedEmail(u.getEmail(), "secret-password-1", "x" + System.nanoTime() + "@b.no", null, ip()))
                .hasMessageContaining("allerede bekreftet");
    }

    @Test
    void cannotTakeAnAddressThatHasAnAccount() {
        AppUser u = user(false);
        AppUser other = user(true);
        assertThatThrownBy(() -> authService.changeUnverifiedEmail(u.getEmail(), "secret-password-1", other.getEmail(), null, ip()))
                .hasMessageContaining("Det finnes allerede en konto");
        assertThat(appUserRepository.findById(u.getId()).orElseThrow().getEmail()).isEqualTo(u.getEmail());
    }
}
