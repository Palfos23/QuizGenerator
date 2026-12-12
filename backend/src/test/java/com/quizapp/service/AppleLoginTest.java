package com.quizapp.service;

import com.quizapp.dto.AppleLoginRequest;
import com.quizapp.dto.AuthResponse;
import com.quizapp.model.AppUser;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.security.AppleTokenVerifier;
import com.quizapp.service.apple.AppleSignInClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(AppleLoginTest.FakeAppleConfig.class)
class AppleLoginTest {

    /** Stands in for Apple's signature check: a token "apple|<sub>|<email or empty>" is genuine, anything else isn't. */
    static class FakeVerifier extends AppleTokenVerifier {
        FakeVerifier() { super("no.quizzes.app"); }
        @Override public VerifiedAppleUser verify(String token) {
            String[] parts = token.split("\\|", -1);
            if (parts.length != 3 || !parts[0].equals("apple")) return null;
            return new VerifiedAppleUser(parts[1], parts[2].isEmpty() ? null : parts[2], false);
        }
    }

    /** Stands in for Apple's token endpoint: every code becomes "refresh-<code>"; revocations are recorded. */
    static class FakeClient extends AppleSignInClient {
        final List<String> revoked = new CopyOnWriteArrayList<>();
        FakeClient() { super("no.quizzes.app", "", "", ""); }
        @Override public String exchangeCode(String code) { return code == null ? null : "refresh-" + code; }
        @Override public void revoke(String refreshToken) { revoked.add(refreshToken); }
    }

    @TestConfiguration
    static class FakeAppleConfig {
        @Bean @Primary FakeVerifier fakeAppleVerifier() { return new FakeVerifier(); }
        @Bean @Primary FakeClient fakeAppleClient() { return new FakeClient(); }
    }

    @Autowired private AuthService authService;
    @Autowired private AccountService accountService;
    @Autowired private AppUserRepository userRepository;
    @Autowired private FakeClient appleClient;

    private static AppleLoginRequest request(String token, String code, String given, String family) {
        AppleLoginRequest request = new AppleLoginRequest();
        request.setIdentityToken(token);
        request.setAuthorizationCode(code);
        request.setGivenName(given);
        request.setFamilyName(family);
        return request;
    }

    private static String unique() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    void firstSignInMakesAnAccountWithTheNameAppleSharedAndLaterOnesFindItWithoutEmail() {
        String sub = "sub-" + unique();
        String email = "apple-" + unique() + "@example.com";
        AuthResponse first = authService.loginWithApple(request("apple|" + sub + "|" + email, "c1", "Kari", "Nordmann " + unique()));
        assertThat(first.getToken()).isNotBlank();

        AppUser user = userRepository.findByAppleSubject(sub).orElseThrow();
        assertThat(user.getEmail()).isEqualTo(email);
        assertThat(user.getName()).startsWith("Kari Nordmann");
        assertThat(user.getPasswordHash()).isNull();
        assertThat(user.getAppleRefreshToken()).isEqualTo("refresh-c1");

        // Apple leaves the email out on later sign-ins; the stable id is enough
        authService.loginWithApple(request("apple|" + sub + "|", "c2", null, null));
        assertThat(userRepository.findByAppleSubject(sub).orElseThrow().getId()).isEqualTo(user.getId());
        assertThat(userRepository.findByAppleSubject(sub).orElseThrow().getAppleRefreshToken()).isEqualTo("refresh-c2");
    }

    @Test
    void anExistingPlayerWithTheSameEmailKeepsTheirAccount() {
        String email = "web-" + unique() + "@example.com";
        AppUser existing = new AppUser();
        existing.setEmail(email);
        existing.setName("Web " + unique());
        existing.setGoogleSubject("google-" + unique());
        existing = userRepository.save(existing);

        String sub = "sub-" + unique();
        AuthResponse response = authService.loginWithApple(request("apple|" + sub + "|" + email.toUpperCase(), "c", null, null));
        assertThat(response.getDisplayName()).isEqualTo(existing.getName());
        AppUser linked = userRepository.findById(existing.getId()).orElseThrow();
        assertThat(linked.getAppleSubject()).isEqualTo(sub);
        assertThat(linked.getGoogleSubject()).isEqualTo(existing.getGoogleSubject());
    }

    @Test
    void aForgedTokenOrAFirstSignInWithoutEmailIsRefused() {
        assertThatThrownBy(() -> authService.loginWithApple(request("forged", "c", null, null)))
                .hasMessageContaining("Apple-innloggingen kunne ikke bekreftes");
        assertThatThrownBy(() -> authService.loginWithApple(request("apple|sub-" + unique() + "|", "c", null, null)))
                .hasMessageContaining("Apple delte ikke e-postadressen din");
    }

    @Test
    void noNameFromAppleStillGivesAUsableName() {
        String sub = "sub-" + unique();
        authService.loginWithApple(request("apple|" + sub + "|n-" + unique() + "@example.com", null, null, null));
        AppUser user = userRepository.findByAppleSubject(sub).orElseThrow();
        assertThat(user.getName()).startsWith("Spiller");
        assertThat(user.getAppleRefreshToken()).isNull();
    }

    @Test
    void deletingTheAccountRevokesAppleAccessAndAnAppleOnlyAccountHasNoPasswordToChange() {
        String sub = "sub-" + unique();
        String email = "del-" + unique() + "@example.com";
        authService.loginWithApple(request("apple|" + sub + "|" + email, "code-" + sub, null, null));

        assertThatThrownBy(() -> accountService.changePassword(email, "x", "nyttpassord123"))
                .hasMessageContaining("Apple-innlogging");
        assertThatThrownBy(() -> authService.registerWithPassword(email, "nyttpassord123", "Navn " + unique(), null, "test-" + unique()))
                .hasMessageContaining("Fortsett med Apple");

        accountService.deleteAccount(email, null);
        assertThat(userRepository.findByAppleSubject(sub)).isEmpty();
        assertThat(appleClient.revoked).contains("refresh-code-" + sub);
    }
}
