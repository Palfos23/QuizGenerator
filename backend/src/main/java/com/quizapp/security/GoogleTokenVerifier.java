package com.quizapp.security;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;

@Service
public class GoogleTokenVerifier {

    private final GoogleIdTokenVerifier verifier;

    /**
     * iosClientId: the iPhone app signs in natively with its own "iOS" OAuth client, and Google writes that client
     * into the token's audience - so both are accepted. Empty when there is no app (yet).
     */
    public GoogleTokenVerifier(@Value("${app.google.client-id}") String googleClientId,
                               @Value("${app.google.ios-client-id:}") String iosClientId) {
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(audiences(googleClientId, iosClientId))
                .build();
    }

    static List<String> audiences(String webClientId, String iosClientId) {
        List<String> audiences = new ArrayList<>();
        audiences.add(webClientId.trim());
        if (iosClientId != null && !iosClientId.isBlank()) audiences.add(iosClientId.trim());
        return audiences;
    }

    public record VerifiedGoogleUser(String email, String name, String subject) {
    }

    /** Returns the verified user, or null if the token is missing/invalid/expired. */
    public VerifiedGoogleUser verify(String idTokenString) {
        try {
            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken == null) {
                return null;
            }
            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String name = (String) payload.get("name");
            String subject = payload.getSubject();
            return new VerifiedGoogleUser(email, name, subject);
        } catch (GeneralSecurityException | java.io.IOException | IllegalArgumentException e) {
            return null;
        }
    }
}
