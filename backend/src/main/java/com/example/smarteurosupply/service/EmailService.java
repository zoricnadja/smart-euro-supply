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
            <!DOCTYPE html>
            <html lang="en">
              <head>
                <meta charset="UTF-8">
                <title>Activate your EuroSupplyChain account</title>
              </head>
              <body style="
                margin:0;
                padding:0;
                background-color:#f4f4f4;
                font-family: Arial, Helvetica, sans-serif;
              ">
            
                <table width="100%%" cellpadding="0" cellspacing="0" role="presentation">
                  <tr>
                    <td align="center" style="padding:40px 20px;">
            
                      <table width="100%%" cellpadding="0" cellspacing="0" style="
                        max-width:600px;
                        background-color:#ffffff;
                        border-radius:10px;
                        box-shadow:0 2px 8px rgba(0,0,0,0.1);
                        border:1px solid rgba(0,0,0,0.08);
                      ">
                        <tr>
                          <td style="
                            padding:20px;
                            text-align:center;
                            border-bottom:1px solid rgba(0,0,0,0.08);
                          ">
                            <h2 style="
                              margin:0;
                              color:#2c3e50;
                              font-weight:600;
                              letter-spacing:0.3px;
                            ">
                              Welcome to EuroSupplyChain
                            </h2>
                          </td>
                        </tr>
            
                        <tr>
                          <td style="padding:30px 24px; color:#222;">
                            <p style="
                              margin:0 0 16px;
                              font-size:16px;
                              line-height:1.5;
                            ">
                              Thank you for creating your account.
                            </p>
            
                            <p style="
                              margin:0 0 24px;
                              font-size:16px;
                              line-height:1.5;
                            ">
                              Please confirm your email address by clicking the button below.
                            </p>
            
                            <table align="center" cellpadding="0" cellspacing="0" role="presentation">
                              <tr>
                                <td align="center" bgcolor="#4894c7" style="
                                  border-radius:5px;
                                ">
                                  <a href="%s" target="_blank" style="
                                    display:inline-block;
                                    padding:14px 26px;
                                    font-size:15px;
                                    font-weight:600;
                                    color:#ffffff;
                                    text-decoration:none;
                                  ">
                                    Activate Account
                                  </a>
                                </td>
                              </tr>
                            </table>
            
                            <p style="
                              margin:24px 0 0;
                              font-size:13px;
                              color:#555;
                              text-align:center;
                            ">
                              If the button doesn’t work, copy and paste this link into your browser:
                            </p>
            
                            <p style="
                              margin:8px 0 0;
                              font-size:12px;
                              color:#4894c7;
                              word-break:break-all;
                              text-align:center;
                            ">
                              %s
                            </p>
                          </td>
                        </tr>
            
                        <tr>
                          <td style="
                            padding:16px;
                            text-align:center;
                            background-color:#f9fbfd;
                            color:#777;
                            font-size:12px;
                            border-top:1px solid rgba(0,0,0,0.08);
                          ">
                            If you didn’t create this account, you can safely ignore this email.
                          </td>
                        </tr>
                      </table>
            
                    </td>
                  </tr>
                </table>
            
              </body>
            </html>
            """, activationLink, activationLink);
    }

}
