package com.quizapp.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Sign in with Apple from the iPhone app. identityToken is the JWT Apple hands the app; authorizationCode is
 * exchanged by the backend for a refresh token (see AppleSignInClient). Apple only shares the name the very first
 * time someone signs in to the app, so givenName/familyName are usually empty.
 */
public class AppleLoginRequest {

    @NotBlank
    private String identityToken;
    private String authorizationCode;
    private String givenName;
    private String familyName;

    public String getIdentityToken() { return identityToken; }
    public void setIdentityToken(String identityToken) { this.identityToken = identityToken; }
    public String getAuthorizationCode() { return authorizationCode; }
    public void setAuthorizationCode(String authorizationCode) { this.authorizationCode = authorizationCode; }
    public String getGivenName() { return givenName; }
    public void setGivenName(String givenName) { this.givenName = givenName; }
    public String getFamilyName() { return familyName; }
    public void setFamilyName(String familyName) { this.familyName = familyName; }
}
