package com.quizapp.service;

import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MailServiceSenderTest {

    private MimeMessage sendWith(String fromAddress, String smtpUser, String name, String replyTo) {
        JavaMailSender sender = mock(JavaMailSender.class);
        when(sender.createMimeMessage()).thenAnswer(i -> new MimeMessage(Session.getInstance(new Properties())));
        new MailService(sender, fromAddress, smtpUser, name, replyTo)
                .sendVerificationEmail("player@example.com", "https://quizzes.no/verify?token=x");
        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(captor.capture());
        return captor.getValue();
    }

    @Test
    void usesConfiguredDomainSenderAndReplyTo() throws Exception {
        MimeMessage m = sendWith("noreply@quizzes.no", "resend", "Quizzes", "hei@quizzes.no");
        InternetAddress from = (InternetAddress) m.getFrom()[0];
        assertEquals("noreply@quizzes.no", from.getAddress());
        assertEquals("Quizzes", from.getPersonal());
        assertEquals("hei@quizzes.no", ((InternetAddress) m.getReplyTo()[0]).getAddress());
    }

    @Test
    void fallsBackToSmtpUsernameWithoutReplyTo() throws Exception {
        MimeMessage m = sendWith("", "someone@gmail.com", "Quizzes", "");
        assertEquals("someone@gmail.com", ((InternetAddress) m.getFrom()[0]).getAddress());
        assertNull(m.getHeader("Reply-To"));
    }

    @Test
    void skipsSendingWhenNoSenderConfigured() {
        JavaMailSender sender = mock(JavaMailSender.class);
        new MailService(sender, "", "", "Quizzes", "").sendPasswordResetEmail("a@b.no", "link");
        verify(sender, never()).send(any(MimeMessage.class));
    }
}
