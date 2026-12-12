package com.quizapp.service;

import com.quizapp.config.RequestLang;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String fromDisplayName;
    private final String replyTo;

    public MailService(JavaMailSender mailSender,
                        // The From address, e.g. noreply@quizzes.no (MAIL_FROM_ADDRESS). Falls back
                        // to the SMTP username so the old Gmail setup keeps working unchanged - Gmail
                        // only accepts the authenticated account (or a verified alias) as From. With a
                        // transactional provider (Resend/Brevo/...) this must be an address on a domain
                        // verified there, and the SMTP username is usually NOT an email address at all.
                        @Value("${app.mail.from-address:}") String fromAddress,
                        @Value("${spring.mail.username:}") String smtpUsername,
                        @Value("${app.mail.from-name:Quizzes}") String fromDisplayName,
                        // Optional (MAIL_REPLY_TO) - where a reply goes when From is a noreply address.
                        @Value("${app.mail.reply-to:}") String replyTo) {
        this.mailSender = mailSender;
        this.fromAddress = isBlank(fromAddress) ? smtpUsername : fromAddress.trim();
        this.fromDisplayName = fromDisplayName;
        this.replyTo = isBlank(replyTo) ? null : replyTo.trim();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /**
     * Deliberately swallows send failures rather than throwing - AuthService#requestPasswordReset
     * always returns the same generic "if that email exists..." response to the caller regardless
     * of whether sending actually succeeded, so a broken SMTP config or a Gmail hiccup shouldn't
     * turn into a 500 that also tips off a caller probing for which emails have accounts. A failure
     * here is still visible - just server-side, in the logs - not in the HTTP response.
     */
    public void sendPasswordResetEmail(String toEmail, String resetLink) {
        send(toEmail, RequestLang.t("Nullstill passordet ditt på Quizzes", "Reset your Quizzes password"),
                RequestLang.t("Noen (forhåpentligvis deg) ba om å nullstille passordet på Quizzes-kontoen din.\n\n", "Someone (hopefully you) asked to reset the password on your Quizzes account.\n\n") +
                RequestLang.t("Nullstill det her - denne lenken virker i 30 minutter:\n", "Reset it here - this link works for 30 minutes:\n") + resetLink + "\n\n" +
                RequestLang.t("Hvis du ikke ba om dette, kan du trygt ignorere denne e-posten - passordet ditt endres ikke.", "If you didn't request this, you can safely ignore this email - your password won't change."));
    }

    /** "Forgot password" for an account that signs in with Google: there's no password - point them to the Google button. */
    public void sendGoogleAccountHintEmail(String toEmail, String siteUrl) {
        send(toEmail, RequestLang.t("Logg inn på Quizzes med Google", "Sign in to Quizzes with Google"),
                RequestLang.t("Noen (forhåpentligvis deg) ba om å nullstille passordet på Quizzes-kontoen din.\n\n", "Someone (hopefully you) asked to reset the password on your Quizzes account.\n\n") +
                RequestLang.t("Kontoen din bruker Google-innlogging og har ikke noe eget passord. Logg inn med «Fortsett med Google» her:\n", "Your account uses Google sign-in and has no password of its own. Sign in with \"Continue with Google\" here:\n") + siteUrl + "\n\n" +
                RequestLang.t("Hvis du ikke ba om dette, kan du trygt ignorere denne e-posten.", "If you didn't request this, you can safely ignore this email."));
    }

    /** "Forgot password" for an account that signs in with Apple in the iPhone app: there's no password either. */
    public void sendAppleAccountHintEmail(String toEmail) {
        send(toEmail, RequestLang.t("Logg inn på Quizzes med Apple", "Sign in to Quizzes with Apple"),
                RequestLang.t("Noen (forhåpentligvis deg) ba om å nullstille passordet på Quizzes-kontoen din.\n\n", "Someone (hopefully you) asked to reset the password on your Quizzes account.\n\n") +
                RequestLang.t("Kontoen din bruker Apple-innlogging og har ikke noe eget passord. Logg inn med «Fortsett med Apple» i Quizzes-appen på iPhone.\n\n", "Your account uses Apple sign-in and has no password of its own. Sign in with \"Continue with Apple\" in the Quizzes app on iPhone.\n\n") +
                RequestLang.t("Hvis du ikke ba om dette, kan du trygt ignorere denne e-posten.", "If you didn't request this, you can safely ignore this email."));
    }

    /** Same swallow-and-log approach as sendPasswordResetEmail - see its comment. */
    public void sendVerificationEmail(String toEmail, String verifyLink) {
        send(toEmail, RequestLang.t("Bekreft e-postadressen din på Quizzes", "Verify your Quizzes email"),
                RequestLang.t("Velkommen til Quizzes! Bekreft at dette er e-postadressen din for å fullføre oppsettet av kontoen din.\n\n", "Welcome to Quizzes! Confirm this is your email address to finish setting up your account.\n\n") +
                RequestLang.t("Bekreft den her - denne lenken virker i 30 minutter:\n", "Verify it here - this link works for 30 minutes:\n") + verifyLink + "\n\n" +
                RequestLang.t("Hvis du ikke opprettet denne kontoen, kan du trygt ignorere denne e-posten.", "If you didn't create this account, you can safely ignore this email."));
    }

    private void send(String toEmail, String subject, String body) {
        if (isBlank(fromAddress)) {
            log.error("Not sending '{}' email to {}: no sender configured (set MAIL_FROM_ADDRESS or MAIL_USERNAME)", subject, toEmail);
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message);
            helper.setFrom(new InternetAddress(fromAddress, fromDisplayName, "UTF-8"));
            if (replyTo != null) {
                helper.setReplyTo(replyTo);
            }
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(body);
            mailSender.send(message);
        } catch (MailException | jakarta.mail.MessagingException | UnsupportedEncodingException e) {
            log.error("Failed to send '{}' email to {}: {}", subject, toEmail, e.getMessage());
        }
    }
}
