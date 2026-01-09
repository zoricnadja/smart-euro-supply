package com.example.smarteurosupply.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;
    @Value("${app.base-url}")
    private String appBaseUrl;

    @Autowired
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendActivationEmail(String to, String token, String baseUrl) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Account Activation");

            String emailContent = getEmailContent(token, baseUrl);

            helper.setText(emailContent, true);
            mailSender.send(message);

            log.info("Activation email sent to: {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send activation email to {}: {}", to, e.getMessage());
            throw new RuntimeException("Failed to send activation email", e);
        }
    }

    private String getEmailContent(String token, String baseUrl) {
        baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;

        String activationLink = baseUrl + "/api/v1/auth/activate/" + token;

        return String.format("""
        <html>
            <body>
                <h2>Welcome to EuroSUpplyChain!</h2>
                <p>Please click the link below to activate your account:</p>
                <a href="%s">Activate Account</a>
            </body>
        </html>
        """, activationLink);
    }
}
