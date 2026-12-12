package com.quizapp.controller;

import com.quizapp.dto.AdminLoginRequest;
import com.quizapp.dto.AuthResponse;
import com.quizapp.dto.ForgotPasswordRequest;
import com.quizapp.dto.GoogleLoginRequest;
import com.quizapp.dto.GuestLoginRequest;
import com.quizapp.dto.RegisterRequest;
import com.quizapp.dto.ChangeUnverifiedEmailRequest;
import com.quizapp.dto.ResendVerificationRequest;
import com.quizapp.dto.ResetPasswordRequest;
import com.quizapp.dto.UserLoginRequest;
import com.quizapp.dto.VerifyEmailRequest;
import com.quizapp.security.JwtService;
import com.quizapp.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    /** Regular users: sign in with Google. The frontend gets an ID token from Google and sends it here. */
    @PostMapping("/google")
    public AuthResponse googleLogin(@Valid @RequestBody GoogleLoginRequest request) {
        return authService.loginWithGoogle(request.getIdToken());
    }

    /** Regular users in the iPhone app: Sign in with Apple. The app gets an identity token from Apple and sends it here. */
    @PostMapping("/apple")
    public AuthResponse appleLogin(@Valid @RequestBody com.quizapp.dto.AppleLoginRequest request) {
        return authService.loginWithApple(request);
    }

    /**
     * Regular users: create an account with an email + password, for anyone who'd
     * rather not use Google. Doesn't log the caller in - see AuthService#registerWithPassword.
     * A 204 rather than an AuthResponse, since there's no session to hand back yet.
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void register(@Valid @RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
        authService.registerWithPassword(request.getEmail(), request.getPassword(), request.getName(), request.getLeagueCode(), clientKey(httpRequest));
    }

    /** Regular users: sign in with a previously-registered email + password. Rate-limited per IP. */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody UserLoginRequest request, HttpServletRequest httpRequest) {
        return authService.loginWithPassword(request.getEmail(), request.getPassword(), clientKey(httpRequest));
    }

    /**
     * Always responds the same way whether or not the email is registered - see
     * AuthService#requestPasswordReset. A 204 either way so the frontend can show
     * one generic "check your email" message without distinguishing the two cases.
     */
    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void forgotPassword(@Valid @RequestBody ForgotPasswordRequest request, HttpServletRequest httpRequest) {
        authService.requestPasswordReset(request.getEmail(), clientKey(httpRequest));
    }

    // Returns a sign-in token: a successful reset logs the player straight in.
    @PostMapping("/reset-password")
    public AuthResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request.getToken(), request.getNewPassword());
    }

    /** Confirms a registered email is actually reachable by whoever clicked the link, then logs them in. */
    @PostMapping("/verify-email")
    public AuthResponse verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return authService.verifyEmail(request.getToken());
    }

    /** Same generic-response shape as forgot-password - see AuthService#resendVerification. */
    @PostMapping("/resend-verification")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resendVerification(@Valid @RequestBody ResendVerificationRequest request, HttpServletRequest httpRequest) {
        authService.resendVerification(request.getEmail(), clientKey(httpRequest));
    }

    /** Moves a never-confirmed account to a corrected address and sends a new link there - see AuthService#changeUnverifiedEmail. */
    @PostMapping("/change-unverified-email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeUnverifiedEmail(@Valid @RequestBody ChangeUnverifiedEmailRequest request, HttpServletRequest httpRequest) {
        authService.changeUnverifiedEmail(request.getEmail(), request.getPassword(), request.getNewEmail(),
                request.getLeagueCode(), clientKey(httpRequest));
    }

    /**
     * No account, no password - just a display name, good only for joining an
     * existing room (see PlayAccessService and RoomController for what a GUEST-role
     * token can and can't do). Sits under /api/auth/**, so it's permitAll like the
     * logins above - nothing sensitive is exposed by letting anyone mint one.
     */
    @PostMapping("/guest")
    public AuthResponse guestLogin(@Valid @RequestBody GuestLoginRequest request, HttpServletRequest httpRequest) {
        return authService.loginAsGuest(request.getDisplayName(), clientKey(httpRequest));
    }

    /** Admins: username/password login - a completely separate credential store from AppUser. Rate-limited per IP. */
    @PostMapping("/admin/login")
    public AuthResponse adminLogin(@Valid @RequestBody AdminLoginRequest request, HttpServletRequest httpRequest) {
        return authService.loginAsAdmin(request.getUsername(), request.getPassword(), clientKey(httpRequest));
    }

    /**
     * Silently swaps a still-valid token for a fresh one with a full new expiry -
     * called periodically by App.vue's checkSessionTimers while a tab is open and
     * the user hasn't been idle long enough to trip the separate inactivity
     * logout. Sits under /api/auth/**, so it's permitAll() in SecurityConfig same
     * as the two logins above; the token itself (validated here, not by the usual
     * ROLE-gated route rule) is what proves who's asking. An expired/malformed
     * token makes parseClaims() throw JwtException, which GlobalExceptionHandler
     * maps to 401 - the frontend then falls back to its normal "session expired"
     * flow rather than looping on a token that's already unrecoverable.
     */
    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        // required = false, checked manually below - a bare @RequestHeader (required
        // defaults to true) makes Spring reject a request with no such header before
        // this method body ever runs, as a raw 500 (MissingRequestHeaderException
        // isn't one GlobalExceptionHandler maps to anything friendlier), not the 400
        // this check is meant to produce.
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Mangler bearer-token.");
        }
        String oldToken = authorizationHeader.substring(7);
        JwtService.RefreshResult result = jwtService.refresh(oldToken);
        return new AuthResponse(result.token(), result.displayName(), result.role());
    }

    /** The caller's IP for rate limiting - see ClientIp for which header is trusted and why. */
    private String clientKey(HttpServletRequest request) {
        return com.quizapp.security.ClientIp.of(request);
    }
}
