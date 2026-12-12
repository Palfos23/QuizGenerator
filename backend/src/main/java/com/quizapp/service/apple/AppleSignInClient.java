package com.quizapp.service.apple;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizapp.service.push.ApnsPushSender;
import io.jsonwebtoken.Jwts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Talks to Apple's Sign in with Apple REST API on the app's behalf - only for what Apple requires: when a player
 * deletes their account, the app's access to their Apple ID must be revoked. To be able to do that, the one-time
 * authorization code from each Apple sign-in is exchanged for a refresh token, which is stored on the account.
 *
 * Authenticates with a "client secret": a short ES256 JWT signed by a key from the Apple Developer account with
 * "Sign in with Apple" ticked. That can be the same key as for push notifications (one key may carry both), so the
 * settings default to the APNs ones. Not configured: sign-in still works; there's just nothing to revoke with.
 */
@Component
public class AppleSignInClient {

    private static final Logger log = LoggerFactory.getLogger(AppleSignInClient.class);
    private static final String APPLE = "https://appleid.apple.com";

    private final String clientId;
    private final String teamId;
    private final String keyId;
    private final String privateKeyPem;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private PrivateKey signingKey;

    public AppleSignInClient(@Value("${quiz.apple.client-id:no.quizzes.app}") String clientId,
                             @Value("${quiz.apple.signin.team-id:}") String teamId,
                             @Value("${quiz.apple.signin.key-id:}") String keyId,
                             @Value("${quiz.apple.signin.private-key:}") String privateKeyPem) {
        this.clientId = clientId.trim();
        this.teamId = teamId.trim();
        this.keyId = keyId.trim();
        this.privateKeyPem = privateKeyPem;
    }

    public boolean isConfigured() {
        return !clientId.isEmpty() && !teamId.isEmpty() && !keyId.isEmpty() && !privateKeyPem.isBlank();
    }

    /** The refresh token for a fresh authorization code, or null if that isn't possible (never throws). */
    public String exchangeCode(String authorizationCode) {
        if (!isConfigured() || authorizationCode == null || authorizationCode.isBlank()) return null;
        try {
            HttpResponse<String> response = post("/auth/token", Map.of(
                    "client_id", clientId,
                    "client_secret", clientSecret(),
                    "code", authorizationCode,
                    "grant_type", "authorization_code"));
            if (response.statusCode() != 200) {
                log.warn("Apple code exchange failed: HTTP {} {}", response.statusCode(), response.body());
                return null;
            }
            String refreshToken = objectMapper.readTree(response.body()).path("refresh_token").asText("");
            return refreshToken.isBlank() ? null : refreshToken;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            log.warn("Apple code exchange failed: {}", e.toString());
            return null;
        }
    }

    /** Withdraws the app's access to the Apple ID behind this refresh token. Best effort - never throws. */
    public void revoke(String refreshToken) {
        if (!isConfigured() || refreshToken == null || refreshToken.isBlank()) return;
        try {
            HttpResponse<String> response = post("/auth/revoke", Map.of(
                    "client_id", clientId,
                    "client_secret", clientSecret(),
                    "token", refreshToken,
                    "token_type_hint", "refresh_token"));
            if (response.statusCode() != 200) {
                log.warn("Apple token revoke failed: HTTP {} {}", response.statusCode(), response.body());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.warn("Apple token revoke failed: {}", e.toString());
        }
    }

    synchronized String clientSecret() throws Exception {
        if (signingKey == null) signingKey = ApnsPushSender.parseKey(privateKeyPem);
        Instant now = Instant.now();
        return Jwts.builder()
                .header().keyId(keyId).and()
                .issuer(teamId)
                .subject(clientId)
                .audience().add(APPLE).and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(Duration.ofMinutes(5))))
                .signWith(signingKey, Jwts.SIG.ES256)
                .compact();
    }

    private HttpResponse<String> post(String path, Map<String, String> form) throws Exception {
        String body = new LinkedHashMap<>(form).entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest request = HttpRequest.newBuilder(URI.create(APPLE + path))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
