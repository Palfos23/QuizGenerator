package com.quizapp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Fixes a mistyped address on an account that was never confirmed - the password proves it's the same person. */
public class ChangeUnverifiedEmailRequest {

    @NotBlank
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    @Email
    private String newEmail;

    private String leagueCode;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNewEmail() { return newEmail; }
    public void setNewEmail(String newEmail) { this.newEmail = newEmail; }
    public String getLeagueCode() { return leagueCode; }
    public void setLeagueCode(String leagueCode) { this.leagueCode = leagueCode; }
}
