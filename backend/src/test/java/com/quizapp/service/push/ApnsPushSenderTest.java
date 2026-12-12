package com.quizapp.service.push;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.security.KeyPairGenerator;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class ApnsPushSenderTest {

    private static String newP8() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        String base64 = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(generator.generateKeyPair().getPrivate().getEncoded());
        return "-----BEGIN PRIVATE KEY-----\n" + base64 + "\n-----END PRIVATE KEY-----\n";
    }

    @Test
    void readsTheP8KeyWithRealOrEscapedLineBreaks() throws Exception {
        String pem = newP8();
        assertThat(ApnsPushSender.parseKey(pem).getAlgorithm()).isEqualTo("EC");
        assertThat(ApnsPushSender.parseKey(pem.replace("\n", "\\n")).getAlgorithm()).isEqualTo("EC");
    }

    @Test
    void isOffUntilEverySettingIsThere() throws Exception {
        assertThat(new ApnsPushSender("", "", "no.quizzes.app", "", true).isConfigured()).isFalse();
        assertThat(new ApnsPushSender("KEY1234567", "TEAM123456", "no.quizzes.app", "", true).isConfigured()).isFalse();
        assertThat(new ApnsPushSender("KEY1234567", "TEAM123456", "no.quizzes.app", newP8(), true).isConfigured()).isTrue();
    }

    @Test
    void signsTheProviderTokenWithTheKeyIdAndTeamApnsExpects() throws Exception {
        String jwt = new ApnsPushSender("KEY1234567", "TEAM123456", "no.quizzes.app", newP8(), true).jwt();
        String[] parts = jwt.split("\\.");
        assertThat(parts).hasSize(3);
        JsonNode header = new ObjectMapper().readTree(Base64.getUrlDecoder().decode(parts[0]));
        JsonNode claims = new ObjectMapper().readTree(Base64.getUrlDecoder().decode(parts[1]));
        assertThat(header.get("alg").asText()).isEqualTo("ES256");
        assertThat(header.get("kid").asText()).isEqualTo("KEY1234567");
        assertThat(claims.get("iss").asText()).isEqualTo("TEAM123456");
        assertThat(claims.has("iat")).isTrue();
    }

    @Test
    void payloadIsWhatApnsAndTheAppExpect() throws Exception {
        ApnsPushSender sender = new ApnsPushSender("", "", "no.quizzes.app", "", true);
        String json = sender.payload(new PushMessage("Tittel «æøå»", "Brødtekst", "/daily-quiz/today", "daily-quiz", "c1"));
        JsonNode root = new ObjectMapper().readTree(json);
        assertThat(root.at("/aps/alert/title").asText()).isEqualTo("Tittel «æøå»");
        assertThat(root.at("/aps/alert/body").asText()).isEqualTo("Brødtekst");
        assertThat(root.at("/aps/sound").asText()).isEqualTo("default");
        assertThat(root.at("/aps/thread-id").asText()).isEqualTo("daily-quiz");
        assertThat(root.at("/path").asText()).isEqualTo("/daily-quiz/today");
    }
}
