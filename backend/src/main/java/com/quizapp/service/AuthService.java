package com.quizapp.service;

import com.quizapp.config.RequestLang;

import com.quizapp.dto.AuthResponse;
import com.quizapp.model.AdminUser;
import com.quizapp.model.AppUser;
import com.quizapp.repository.AdminUserRepository;
import com.quizapp.repository.AppUserRepository;
import com.quizapp.security.GoogleTokenVerifier;
import com.quizapp.security.JwtService;
import com.quizapp.security.LoginRateLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
public class AuthService {

    private static final Duration RESET_TOKEN_TTL = Duration.ofMinutes(30);
    private static final Duration VERIFICATION_TOKEN_TTL = Duration.ofMinutes(30);

    private final AppUserRepository appUserRepository;
    private final AdminUserRepository adminUserRepository;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final com.quizapp.security.AppleTokenVerifier appleTokenVerifier;
    private final com.quizapp.service.apple.AppleSignInClient appleSignInClient;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final LoginRateLimiter loginRateLimiter;
    private final MailService mailService;
    private final DisplayNameService displayNameService;
    private final com.quizapp.security.TokenVersions tokenVersions;
    private final String frontendBaseUrl;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(AppUserRepository appUserRepository,
                        AdminUserRepository adminUserRepository,
                        GoogleTokenVerifier googleTokenVerifier,
                        com.quizapp.security.AppleTokenVerifier appleTokenVerifier,
                        com.quizapp.service.apple.AppleSignInClient appleSignInClient,
                        JwtService jwtService,
                        PasswordEncoder passwordEncoder,
                        LoginRateLimiter loginRateLimiter,
                        MailService mailService,
                        DisplayNameService displayNameService,
                        com.quizapp.security.TokenVersions tokenVersions,
                        @Value("${app.frontend-base-url}") String frontendBaseUrl) {
        this.appUserRepository = appUserRepository;
        this.adminUserRepository = adminUserRepository;
        this.googleTokenVerifier = googleTokenVerifier;
        this.appleTokenVerifier = appleTokenVerifier;
        this.appleSignInClient = appleSignInClient;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.loginRateLimiter = loginRateLimiter;
        this.mailService = mailService;
        this.displayNameService = displayNameService;
        this.tokenVersions = tokenVersions;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @Transactional
    public AuthResponse loginWithGoogle(String idToken) {
        GoogleTokenVerifier.VerifiedGoogleUser verified = googleTokenVerifier.verify(idToken);
        if (verified == null) {
            throw new IllegalArgumentException("Google-innloggingen kunne ikke bekreftes. Prøv igjen.");
        }

        AppUser user = appUserRepository.findByEmail(verified.email())
                .orElseGet(() -> {
                    AppUser fresh = new AppUser();
                    fresh.setEmail(verified.email());
                    // Taken from the Google profile without the player typing it - so a clash gets a free
                    // variant ("Ola Nordmann 2") rather than blocking sign-in; it can be changed on the account page.
                    fresh.setName(displayNameService.freeVariant(verified.name()));
                    fresh.setGoogleSubject(verified.subject());
                    return appUserRepository.save(fresh);
                });

        String token = jwtService.generateToken(user.getEmail(), "USER", user.getId(), user.getName());
        return new AuthResponse(token, user.getName(), "USER");
    }

    /**
     * Sign in with Apple (the iPhone app). The account is found by Apple's stable id; the first time, by the email
     * address Apple vouches for - so someone who already plays with that address on the web keeps their account -
     * and otherwise a new account is made. "Hide My Email" gives a relay address, which simply means a new account.
     */
    @Transactional
    public AuthResponse loginWithApple(com.quizapp.dto.AppleLoginRequest request) {
        com.quizapp.security.AppleTokenVerifier.VerifiedAppleUser verified = appleTokenVerifier.verify(request.getIdentityToken());
        if (verified == null) {
            throw new IllegalArgumentException("Apple-innloggingen kunne ikke bekreftes. Prøv igjen.");
        }

        AppUser user = appUserRepository.findByAppleSubject(verified.subject()).orElse(null);
        if (user == null) {
            if (verified.email() == null) {
                throw new IllegalArgumentException("Apple delte ikke e-postadressen din, så vi kunne ikke opprette kontoen. Prøv igjen.");
            }
            String email = normalizeEmail(verified.email());
            String fullName = (String.valueOf(request.getGivenName() == null ? "" : request.getGivenName()) + " "
                    + (request.getFamilyName() == null ? "" : request.getFamilyName())).trim();
            user = appUserRepository.findByEmail(email).orElseGet(() -> {
                AppUser fresh = new AppUser();
                fresh.setEmail(email);
                // Same as Google: a clash gets a free variant; it can be changed on the account page.
                fresh.setName(displayNameService.freeVariant(fullName));
                return fresh;
            });
            user.setAppleSubject(verified.subject());
        }

        String refreshToken = appleSignInClient.exchangeCode(request.getAuthorizationCode());
        if (refreshToken != null) user.setAppleRefreshToken(refreshToken);
        user = appUserRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), "USER", user.getId(), user.getName());
        return new AuthResponse(token, user.getName(), "USER");
    }

    /** clientKey identifies the caller for rate-limiting purposes - the request's IP address. */
    public AuthResponse loginAsAdmin(String username, String rawPassword, String clientKey) {
        // Per IP, and per account name too - an IP can be faked, the account being guessed at can't.
        String accountKey = "admin-account:" + String.valueOf(username).trim().toLowerCase();
        loginRateLimiter.checkAllowed(clientKey);
        loginRateLimiter.checkAllowed(accountKey, LoginRateLimiter.ACCOUNT_MAX_ATTEMPTS);

        AdminUser admin = adminUserRepository.findByUsername(username).orElse(null);

        if (admin == null || !passwordEncoder.matches(rawPassword, admin.getPasswordHash())) {
            loginRateLimiter.recordFailure(clientKey);
            loginRateLimiter.recordFailure(accountKey);
            throw new IllegalArgumentException("Ugyldig administratorlogin.");
        }

        loginRateLimiter.recordSuccess(clientKey);
        loginRateLimiter.recordSuccess(accountKey);
        String token = jwtService.generateToken(admin.getUsername(), "ADMIN", admin.getId(), admin.getUsername());
        return new AuthResponse(token, admin.getUsername(), "ADMIN");
    }

    /**
     * Regular users who don't have (or don't want to use) a Google account. Lives
     * alongside loginWithGoogle rather than replacing it - either method works for
     * an AppUser row that ends up with both a googleSubject and a passwordHash set.
     * Doesn't log the caller in - the account starts unverified (see AppUser#emailVerified)
     * and loginWithPassword refuses it until the verification email's link is clicked,
     * so nothing here can be used to claim someone else's inbox as your own account.
     */
    @Transactional
    public void registerWithPassword(String rawEmail, String rawPassword, String name, String leagueCode, String clientKey) {
        String rateLimitKey = "register:" + clientKey;
        loginRateLimiter.checkAllowed(rateLimitKey);
        loginRateLimiter.recordFailure(rateLimitKey); // see requestPasswordReset's comment on this reused call - caps how many accounts/verification emails one IP can trigger, not "wrong password" attempts

        String email = normalizeEmail(rawEmail);
        AppUser existing = appUserRepository.findByEmail(email).orElse(null);
        if (existing != null) {
            if (existing.getPasswordHash() == null) {
                if (existing.getGoogleSubject() == null && existing.getAppleSubject() != null) {
                    throw new IllegalArgumentException(
                            "Den e-postadressen har allerede en konto som er logget inn med Apple - bruk \"Fortsett med Apple\" i iPhone-appen i stedet.");
                }
                throw new IllegalArgumentException(
                        "Den e-postadressen har allerede en konto som er logget inn med Google - bruk \"Fortsett med Google\" i stedet.");
            }
            throw new IllegalArgumentException("Det finnes allerede en konto med den e-postadressen - prøv å logge inn i stedet.");
        }

        AccountService.requirePasswordFits(rawPassword);
        String displayName = AccountService.cleanDisplayName(name);
        displayNameService.requireFree(displayName, null);

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setName(displayName);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setEmailVerified(false);
        String rawToken = applyFreshVerificationToken(user);
        appUserRepository.save(user);

        mailService.sendVerificationEmail(user.getEmail(), verificationLink(rawToken, leagueCode));
    }

    private String verificationLink(String rawToken, String leagueCode) {
        String link = frontendBaseUrl + "/verify-email?token=" + rawToken;
        // Signed up from a league invite: the link brings them back to it once the email is confirmed. Only a
        // well-formed code is passed on (it ends up in a URL).
        if (leagueCode != null && leagueCode.trim().toUpperCase().matches("[A-Z0-9]{4,12}")) {
            link += "&league=" + leagueCode.trim().toUpperCase();
        }
        return link;
    }

    /**
     * A mistyped address at sign-up leaves an account whose confirmation link went somewhere nobody reads. While
     * the account is still unconfirmed, whoever knows its password may move it to another address - a fresh link
     * goes there, the old one stops working. A confirmed account can't be moved this way (that address is proven).
     * Wrong email/password get the same message as a failed login, so this can't probe which emails exist.
     */
    @Transactional
    public void changeUnverifiedEmail(String rawEmail, String rawPassword, String rawNewEmail, String leagueCode, String clientKey) {
        String key = "change-email:" + clientKey;
        loginRateLimiter.checkAllowed(key);
        String email = normalizeEmail(rawEmail);
        String accountKey = "user-account:" + email;
        loginRateLimiter.checkAllowed(accountKey, LoginRateLimiter.ACCOUNT_MAX_ATTEMPTS);
        loginRateLimiter.recordFailure(key); // caps how many confirmation emails one IP can trigger, like register

        AppUser user = appUserRepository.findByEmail(email).orElse(null);
        if (user == null || user.getPasswordHash() == null || !passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            if (user != null) loginRateLimiter.recordFailure(accountKey);
            throw new IllegalArgumentException("Ugyldig e-postadresse eller passord.");
        }
        if (user.isEmailVerified()) {
            throw new IllegalArgumentException(RequestLang.t(
                    "Denne kontoen er allerede bekreftet - logg inn som vanlig.",
                    "This account is already confirmed - just sign in."));
        }

        String newEmail = normalizeEmail(rawNewEmail);
        if (!newEmail.equals(email) && appUserRepository.findByEmail(newEmail).isPresent()) {
            throw new IllegalArgumentException("Det finnes allerede en konto med den e-postadressen - prøv å logge inn i stedet.");
        }

        user.setEmail(newEmail);
        String rawToken = applyFreshVerificationToken(user);
        appUserRepository.save(user);
        mailService.sendVerificationEmail(user.getEmail(), verificationLink(rawToken, leagueCode));
    }

    /** clientKey identifies the caller for rate-limiting purposes - the request's IP address. */
    public AuthResponse loginWithPassword(String rawEmail, String rawPassword, String clientKey) {
        String key = "user-login:" + clientKey;
        loginRateLimiter.checkAllowed(key);
        String email = normalizeEmail(rawEmail);
        // Wrong passwords also count per account, which a faked IP can't get around.
        String accountKey = "user-account:" + email;
        loginRateLimiter.checkAllowed(accountKey, LoginRateLimiter.ACCOUNT_MAX_ATTEMPTS);

        AppUser user = appUserRepository.findByEmail(email).orElse(null);

        if (user == null || user.getPasswordHash() == null) {
            loginRateLimiter.recordFailure(key);
            // Same generic message whether the account doesn't exist or is Google-only -
            // a distinct message for "this is a Google account" would let this endpoint be
            // used to probe which emails have accounts at all.
            throw new IllegalArgumentException("Ugyldig e-postadresse eller passord.");
        }
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            loginRateLimiter.recordFailure(key);
            loginRateLimiter.recordFailure(accountKey);
            throw new IllegalArgumentException("Ugyldig e-postadresse eller passord.");
        }
        if (!user.isEmailVerified()) {
            loginRateLimiter.recordFailure(key);
            throw new IllegalArgumentException(
                    "Bekreft e-postadressen din først - sjekk innboksen din for lenken, eller be om en ny.");
        }

        loginRateLimiter.recordSuccess(key);
        loginRateLimiter.recordSuccess(accountKey);
        String token = jwtService.generateToken(user.getEmail(), "USER", user.getId(), user.getName());
        return new AuthResponse(token, user.getName(), "USER");
    }

    /**
     * Always looks like it succeeded from the caller's point of view, regardless of
     * whether the email belongs to an account, a Google-only account, or nothing at
     * all - otherwise this endpoint could be used to check which emails are
     * registered. The actual email only goes out for a real password-having account.
     * Rate-limited per IP like the logins above - this sends real email, so it's a
     * spam vector otherwise.
     */
    @Transactional
    public void requestPasswordReset(String rawEmail, String clientKey) {
        String rateLimitKey = "forgot-password:" + clientKey;
        loginRateLimiter.checkAllowed(rateLimitKey);
        // There's no real "success" vs "failure" here (the response looks the same
        // either way) - recordFailure is just this limiter's only counter-increment
        // method, reused to mean "one more request", capping how many times this
        // endpoint can be hit per IP rather than how many times it's been wrong.
        loginRateLimiter.recordFailure(rateLimitKey);
        String email = normalizeEmail(rawEmail);
        // And per address, so nobody can fill a stranger's inbox with reset emails from many IPs.
        String inboxKey = "forgot-password-inbox:" + email;
        loginRateLimiter.checkAllowed(inboxKey);
        loginRateLimiter.recordFailure(inboxKey);
        AppUser user = appUserRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return;
        }
        if (user.getPasswordHash() == null) {
            // A Google account has no password to reset - say so by email, so they aren't left waiting for a link
            // that never comes. The response on screen stays the same as always.
            if (user.getGoogleSubject() == null && user.getAppleSubject() != null) {
                mailService.sendAppleAccountHintEmail(user.getEmail());
            } else {
                mailService.sendGoogleAccountHintEmail(user.getEmail(), frontendBaseUrl);
            }
            return;
        }

        String rawToken = generateRawToken();
        user.setResetTokenHash(sha256Hex(rawToken));
        user.setResetTokenExpiresAt(Instant.now().plus(RESET_TOKEN_TTL));
        appUserRepository.save(user);

        String resetLink = frontendBaseUrl + "/reset-password?token=" + rawToken;
        mailService.sendPasswordResetEmail(user.getEmail(), resetLink);
    }

    /**
     * Same "always looks like it succeeded" shape as requestPasswordReset - see its
     * comment. A no-op (not an error) if the account is already verified, or is a
     * Google-only account with no verification concept to begin with.
     */
    @Transactional
    public void resendVerification(String rawEmail, String clientKey) {
        String rateLimitKey = "resend-verification:" + clientKey;
        loginRateLimiter.checkAllowed(rateLimitKey);
        loginRateLimiter.recordFailure(rateLimitKey); // see requestPasswordReset's comment on this reused call
        String email = normalizeEmail(rawEmail);
        AppUser user = appUserRepository.findByEmail(email).orElse(null);
        if (user == null || user.getPasswordHash() == null || user.isEmailVerified()) {
            return;
        }

        String rawToken = applyFreshVerificationToken(user);
        appUserRepository.save(user);
        mailService.sendVerificationEmail(user.getEmail(), frontendBaseUrl + "/verify-email?token=" + rawToken);
    }

    /** Marks the account verified and logs it straight in - one less step after clicking the link. */
    @Transactional
    public AuthResponse verifyEmail(String rawToken) {
        AppUser user = appUserRepository.findByVerificationTokenHash(sha256Hex(rawToken)).orElse(null);
        if (user == null || user.getVerificationTokenExpiresAt() == null
                || Instant.now().isAfter(user.getVerificationTokenExpiresAt())) {
            throw new IllegalArgumentException("Denne bekreftelseslenken er ugyldig eller har utløpt - be om en ny.");
        }

        user.setEmailVerified(true);
        user.setVerificationTokenHash(null);
        user.setVerificationTokenExpiresAt(null);
        appUserRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), "USER", user.getId(), user.getName());
        return new AuthResponse(token, user.getName(), "USER");
    }

    /**
     * Sets the new password and logs the player straight in. The link came to their inbox, which proves the address
     * is theirs - so an account that was never confirmed counts as confirmed now (otherwise it could reset its
     * password and still not get in).
     */
    @Transactional
    public AuthResponse resetPassword(String rawToken, String newPassword) {
        AppUser user = appUserRepository.findByResetTokenHash(sha256Hex(rawToken)).orElse(null);
        if (user == null || user.getResetTokenExpiresAt() == null
                || Instant.now().isAfter(user.getResetTokenExpiresAt())) {
            throw new IllegalArgumentException("Denne nullstillingslenken er ugyldig eller har utløpt - be om en ny.");
        }
        AccountService.requirePasswordFits(newPassword);

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setResetTokenHash(null);
        user.setResetTokenExpiresAt(null);
        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
            user.setVerificationTokenHash(null);
            user.setVerificationTokenExpiresAt(null);
        }
        // Whoever had the old password - or a sign-in made with it - is out now.
        tokenVersions.bump(user);
        appUserRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), "USER", user.getId(), user.getName());
        return new AuthResponse(token, user.getName(), "USER");
    }

    /**
     * No AppUser row is created at all - a guest is just a JWT good for joining an
     * existing room (see PlayAccessService and RoomController's guest-specific
     * rules), with a synthetic, never-reused subject so two guests who happen to
     * type the same display name still get distinct room-participant identities.
     * Nothing to clean up afterwards since nothing was ever persisted.
     */
    public AuthResponse loginAsGuest(String displayName, String clientKey) {
        String rateLimitKey = "guest-login:" + clientKey;
        loginRateLimiter.checkAllowed(rateLimitKey);
        loginRateLimiter.recordFailure(rateLimitKey); // same "cap total requests" reuse as requestPasswordReset - every guest token minted counts, not just "wrong" ones

        String trimmedName = displayName.trim();
        String subject = "guest:" + UUID.randomUUID();
        String token = jwtService.generateToken(subject, "GUEST", null, trimmedName);
        return new AuthResponse(token, trimmedName, "GUEST");
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    /** Generates a fresh raw token, stores its hash + expiry on the user, and returns the raw token to email out. */
    private String applyFreshVerificationToken(AppUser user) {
        String rawToken = generateRawToken();
        user.setVerificationTokenHash(sha256Hex(rawToken));
        user.setVerificationTokenExpiresAt(Instant.now().plus(VERIFICATION_TOKEN_TTL));
        return rawToken;
    }

    /** A high-entropy, URL-safe single-use token - see requestPasswordReset/applyFreshVerificationToken. */
    private String generateRawToken() {
        byte[] rawTokenBytes = new byte[32];
        secureRandom.nextBytes(rawTokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(rawTokenBytes);
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is a mandatory JCA algorithm on every standard JVM - this can't happen.
            throw new IllegalStateException(e);
        }
    }
}
