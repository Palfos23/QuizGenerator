package com.quizapp.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.LocatorAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.Key;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Checks a Sign in with Apple identity token: signed by one of Apple's published keys, issued by Apple, meant for
 * this app (audience = the bundle id) and not expired. Apple's keys are fetched from its JWKS endpoint and cached;
 * a token signed with a key we haven't seen triggers one refetch (Apple rotates them now and then).
 */
@Service
public class AppleTokenVerifier {

    private static final Logger log = LoggerFactory.getLogger(AppleTokenVerifier.class);
    static final String ISSUER = "https://appleid.apple.com";
    private static final String KEYS_URL = "https://appleid.apple.com/auth/keys";
    private static final Duration KEYS_MAX_AGE = Duration.ofHours(12);
    private static final Duration REFETCH_AT_MOST_EVERY = Duration.ofMinutes(1);

    private final String clientId;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    private volatile Map<String, PublicKey> keys = Map.of();
    private volatile Instant fetchedAt = Instant.EPOCH;

    public AppleTokenVerifier(@Value("${quiz.apple.client-id:no.quizzes.app}") String clientId) {
        this.clientId = clientId.trim();
    }

    /** email is null if Apple left it out; privateRelay when the player chose "Hide My Email". */
    public record VerifiedAppleUser(String subject, String email, boolean privateRelay) {
    }

    /** Returns the verified user, or null if the token is missing/invalid/expired/for another app. */
    public VerifiedAppleUser verify(String identityToken) {
        if (identityToken == null || identityToken.isBlank()) return null;
        try {
            Claims claims = Jwts.parser()
                    .keyLocator(new LocatorAdapter<Key>() {
                        @Override
                        protected Key locate(JwsHeader header) {
                            return keyFor(header.getKeyId());
                        }
                    })
                    .requireIssuer(ISSUER)
                    .requireAudience(clientId)
                    .clockSkewSeconds(60)
                    .build()
                    .parseSignedClaims(identityToken)
                    .getPayload();
            String subject = claims.getSubject();
            if (subject == null || subject.isBlank()) return null;
            String email = claims.get("email", String.class);
            // Apple sends these two as either a boolean or the string "true"
            if (email != null && !isTrue(claims.get("email_verified"))) email = null;
            return new VerifiedAppleUser(subject, email, isTrue(claims.get("is_private_email")));
        } catch (Exception e) {
            log.info("Apple identity token rejected: {}", e.toString());
            return null;
        }
    }

    private static boolean isTrue(Object value) {
        return Boolean.TRUE.equals(value) || "true".equals(value);
    }

    private PublicKey keyFor(String keyId) {
        PublicKey key = keys.get(keyId);
        Instant now = Instant.now();
        boolean stale = fetchedAt.plus(KEYS_MAX_AGE).isBefore(now);
        if ((key == null || stale) && fetchedAt.plus(REFETCH_AT_MOST_EVERY).isBefore(now)) {
            refreshKeys();
            key = keys.get(keyId);
        }
        if (key == null) throw new IllegalArgumentException("Unknown Apple signing key " + keyId);
        return key;
    }

    private synchronized void refreshKeys() {
        try {
            keys = parseJwks(fetchJwks());
            fetchedAt = Instant.now();
        } catch (Exception e) {
            log.warn("Could not fetch Apple's sign-in keys: {}", e.toString());
            fetchedAt = Instant.now(); // don't hammer Apple; the next try comes after REFETCH_AT_MOST_EVERY
        }
    }

    /** Overridden in tests. */
    protected String fetchJwks() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(KEYS_URL)).timeout(Duration.ofSeconds(10)).GET().build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IllegalStateException("HTTP " + response.statusCode());
        return response.body();
    }

    Map<String, PublicKey> parseJwks(String json) throws Exception {
        Map<String, PublicKey> parsed = new HashMap<>();
        KeyFactory rsa = KeyFactory.getInstance("RSA");
        for (JsonNode jwk : objectMapper.readTree(json).path("keys")) {
            if (!"RSA".equals(jwk.path("kty").asText())) continue;
            BigInteger n = new BigInteger(1, Base64.getUrlDecoder().decode(jwk.path("n").asText()));
            BigInteger e = new BigInteger(1, Base64.getUrlDecoder().decode(jwk.path("e").asText()));
            parsed.put(jwk.path("kid").asText(), rsa.generatePublic(new RSAPublicKeySpec(n, e)));
        }
        return parsed;
    }
}
