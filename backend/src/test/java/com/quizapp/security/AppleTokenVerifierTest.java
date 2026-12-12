package com.quizapp.security;

import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class AppleTokenVerifierTest {

    static KeyPair appleKey;
    static KeyPair otherKey;

    @BeforeAll
    static void keys() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        appleKey = generator.generateKeyPair();
        otherKey = generator.generateKeyPair();
    }

    /** Serves a JWKS with Apple's (test) key under kid "k1", and counts how often it was asked. */
    static class TestVerifier extends AppleTokenVerifier {
        final AtomicInteger fetches = new AtomicInteger();
        TestVerifier() { super("no.quizzes.app"); }
        @Override protected String fetchJwks() {
            fetches.incrementAndGet();
            RSAPublicKey pub = (RSAPublicKey) appleKey.getPublic();
            Base64.Encoder b64 = Base64.getUrlEncoder().withoutPadding();
            return "{\"keys\":[{\"kty\":\"RSA\",\"kid\":\"k1\",\"use\":\"sig\",\"alg\":\"RS256\",\"n\":\""
                    + b64.encodeToString(unsigned(pub.getModulus().toByteArray())) + "\",\"e\":\""
                    + b64.encodeToString(unsigned(pub.getPublicExponent().toByteArray())) + "\"}]}";
        }
        private static byte[] unsigned(byte[] bytes) {
            return bytes.length > 1 && bytes[0] == 0 ? java.util.Arrays.copyOfRange(bytes, 1, bytes.length) : bytes;
        }
    }

    private static String token(KeyPair key, String kid, String issuer, String audience, Instant expires, Map<String, Object> claims) {
        return Jwts.builder()
                .header().keyId(kid).and()
                .issuer(issuer)
                .audience().add(audience).and()
                .subject("001234.abcdef.1200")
                .issuedAt(Date.from(Instant.now().minusSeconds(10)))
                .expiration(Date.from(expires))
                .claims(claims)
                .signWith(key.getPrivate(), Jwts.SIG.RS256)
                .compact();
    }

    private static String valid(Map<String, Object> claims) {
        return token(appleKey, "k1", "https://appleid.apple.com", "no.quizzes.app", Instant.now().plusSeconds(600), claims);
    }

    @Test
    void acceptsAGenuineTokenAndReadsTheEmail() {
        var user = new TestVerifier().verify(valid(Map.of("email", "ola@example.com", "email_verified", "true")));
        assertThat(user).isNotNull();
        assertThat(user.subject()).isEqualTo("001234.abcdef.1200");
        assertThat(user.email()).isEqualTo("ola@example.com");
        assertThat(user.privateRelay()).isFalse();
    }

    @Test
    void recognisesHideMyEmailAndBooleanClaims() {
        var user = new TestVerifier().verify(valid(Map.of("email", "x1@privaterelay.appleid.com", "email_verified", true, "is_private_email", true)));
        assertThat(user.email()).isEqualTo("x1@privaterelay.appleid.com");
        assertThat(user.privateRelay()).isTrue();
    }

    @Test
    void anUnverifiedOrMissingEmailIsLeftOut() {
        assertThat(new TestVerifier().verify(valid(Map.of("email", "ola@example.com", "email_verified", "false"))).email()).isNull();
        assertThat(new TestVerifier().verify(valid(Map.of())).email()).isNull();
    }

    @Test
    void rejectsTokensForAnotherAppFromAnotherIssuerExpiredOrForged() {
        TestVerifier verifier = new TestVerifier();
        Instant later = Instant.now().plusSeconds(600);
        assertThat(verifier.verify(token(appleKey, "k1", "https://appleid.apple.com", "com.other.app", later, Map.of()))).isNull();
        assertThat(verifier.verify(token(appleKey, "k1", "https://evil.example", "no.quizzes.app", later, Map.of()))).isNull();
        assertThat(verifier.verify(token(appleKey, "k1", "https://appleid.apple.com", "no.quizzes.app", Instant.now().minusSeconds(600), Map.of()))).isNull();
        assertThat(verifier.verify(token(otherKey, "k1", "https://appleid.apple.com", "no.quizzes.app", later, Map.of()))).isNull();
        assertThat(verifier.verify("not-a-token")).isNull();
        assertThat(verifier.verify(null)).isNull();
    }

    @Test
    void anUnknownKeyIdRefetchesAtMostOnceAMinute() {
        TestVerifier verifier = new TestVerifier();
        Instant later = Instant.now().plusSeconds(600);
        assertThat(verifier.verify(valid(Map.of()))).isNotNull();
        assertThat(verifier.verify(token(appleKey, "k2", "https://appleid.apple.com", "no.quizzes.app", later, Map.of()))).isNull();
        assertThat(verifier.verify(token(appleKey, "k3", "https://appleid.apple.com", "no.quizzes.app", later, Map.of()))).isNull();
        assertThat(verifier.fetches.get()).isEqualTo(1);
    }

    @Test
    void googleAcceptsTheIosClientOnlyWhenSet() {
        assertThat(GoogleTokenVerifier.audiences("web.apps", "")).containsExactly("web.apps");
        assertThat(GoogleTokenVerifier.audiences("web.apps", " ios.apps ")).containsExactly("web.apps", "ios.apps");
    }
}
