package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.product.Order;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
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

    @Async("emailTaskExecutor")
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

    @Async("emailTaskExecutor")
    public void sendCompanyApprovedEmail(String to, String baseUrl) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Company Approved");

            String content = getCompanyApprovedContent(baseUrl);
            helper.setText(content, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            log.error("Failed to send company approved email to {}: {}", to, e.getMessage());
            throw new RuntimeException("Failed to send company approved email", e);
        }
    }

    @Async("emailTaskExecutor")
    public void sendCompanyDeniedEmail(String to, String reason, String baseUrl) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Company Application Denied");

            String content = getCompanyDeniedContent(reason, baseUrl);
            helper.setText(content, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            log.error("Failed to send company denied email to {}: {}", to, e.getMessage());
            throw new RuntimeException("Failed to send company denied email", e);
        }
    }

    private String getCompanyApprovedContent(String baseUrl) {
        baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String dashboardLink = baseUrl + "/";
        return String.format("""
            <!DOCTYPE html>
            <html lang="en">
              <head>
                <meta charset="UTF-8">
                <title>Company Approved</title>
              </head>
              <body style="margin:0;padding:0;background-color:#f4f4f4;font-family: Arial, Helvetica, sans-serif;">
                <table width="100%%" cellpadding="0" cellspacing="0" role="presentation"><tr><td align="center" style="padding:40px 20px;"><table width="100%%" cellpadding="0" cellspacing="0" style="max-width:600px;background-color:#ffffff;border-radius:10px;box-shadow:0 2px 8px rgba(0,0,0,0.1);border:1px solid rgba(0,0,0,0.08);">
                <tr><td style="padding:20px;text-align:center;border-bottom:1px solid rgba(0,0,0,0.08);"><h2 style="margin:0;color:#2c3e50;font-weight:600;letter-spacing:0.3px;">Company Approved</h2></td></tr>
                <tr><td style="padding:30px 24px;color:#222;"><p style="margin:0 0 16px;font-size:16px;line-height:1.5;">Your company has been approved and is now active on EuroSupplyChain.</p>
                <p style="margin:0 0 24px;font-size:16px;line-height:1.5;">You can access your company dashboard below.</p>
                <table align="center" cellpadding="0" cellspacing="0" role="presentation"><tr><td align="center" bgcolor="#4894c7" style="border-radius:5px;"><a href="%s" target="_blank" style="display:inline-block;padding:14px 26px;font-size:15px;font-weight:600;color:#ffffff;text-decoration:none;">Open Dashboard</a></td></tr></table>
                </td></tr>
                <tr><td style="padding:16px;text-align:center;background-color:#f9fbfd;color:#777;font-size:12px;border-top:1px solid rgba(0,0,0,0.08);">If you have questions, contact support.</td></tr>
                </table></td></tr></table></body></html>
            """, dashboardLink);
    }

    private String getCompanyDeniedContent(String reason, String baseUrl) {
        baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String helpLink = baseUrl;
        return String.format("""
            <!DOCTYPE html>
            <html lang="en">
              <head>
                <meta charset="UTF-8">
                <title>Company Application Denied</title>
              </head>
              <body style="margin:0;padding:0;background-color:#f4f4f4;font-family: Arial, Helvetica, sans-serif;">
                <table width="100%%" cellpadding="0" cellspacing="0" role="presentation"><tr><td align="center" style="padding:40px 20px;"><table width="100%%" cellpadding="0" cellspacing="0" style="max-width:600px;background-color:#ffffff;border-radius:10px;box-shadow:0 2px 8px rgba(0,0,0,0.1);border:1px solid rgba(0,0,0,0.08);">
                <tr><td style="padding:20px;text-align:center;border-bottom:1px solid rgba(0,0,0,0.08);"><h2 style="margin:0;color:#2c3e50;font-weight:600;letter-spacing:0.3px;">Company Application Denied</h2></td></tr>
                <tr><td style="padding:30px 24px;color:#222;"><p style="margin:0 0 16px;font-size:16px;line-height:1.5;">We regret to inform you that your company application has been denied.</p>
                <p style="margin:0 0 24px;font-size:16px;line-height:1.5;">Reason provided by our team:</p>
                <p style="margin:0 0 24px;font-size:14px;line-height:1.5;color:#c0392b;font-weight:600;">%s</p>
                <p style="margin:0 0 24px;font-size:16px;line-height:1.5;">If you believe this is a mistake or need further clarification, please contact our support team.</p>
                <table align="center" cellpadding="0" cellspacing="0" role="presentation"><tr><td align="center" bgcolor="#4894c7" style="border-radius:5px;"><a href="%s" target="_blank" style="display:inline-block;padding:14px 26px;font-size:15px;font-weight:600;color:#ffffff;text-decoration:none;">Create Another Request</a></td></tr></table>
                </td></tr>
                <tr><td style="padding:16px;text-align:center;background-color:#f9fbfd;color:#777;font-size:12px;border-top:1px solid rgba(0,0,0,0.08);">If you believe this is an error, reply to this email.</td></tr>
                </table></td></tr></table></body></html>
            """, reason == null ? "No specific reason provided." : reason, helpLink);
    }

    @Async("emailTaskExecutor")
    public void sendOrderCreatedEmailWithInvoice(String to, Order order, byte[] pdfInvoice, String baseUrl) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Order Confirmation #" + order.getId());

            String content = getOrderCreatedContent(order, baseUrl);
            helper.setText(content, true);

            // Attach PDF invoice
            helper.addAttachment(
                    "invoice_" + order.getId() + ".pdf",
                    new ByteArrayResource(pdfInvoice),
                    "application/pdf"
            );

            mailSender.send(message);
            log.info("Order confirmation email with invoice sent to {}", to);

        } catch (MessagingException e) {
            log.error("Failed to send order confirmation email to {}: {}", to, e.getMessage());
            throw new RuntimeException("Failed to send order confirmation email", e);
        }
    }

    private String getOrderCreatedContent(Order order, String baseUrl) {
        baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String orderLink = baseUrl + "/orders/" + order.getId();

        // Calculate total
        double total = order.getOrderItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();

        return String.format("""
            <!DOCTYPE html>
            <html lang="en">
              <head>
                <meta charset="UTF-8">
                <title>Order Confirmation</title>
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
                              Order Confirmation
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
                              Thank you for your order!
                            </p>
            
                            <p style="
                              margin:0 0 8px;
                              font-size:16px;
                              line-height:1.5;
                            ">
                              <strong>Order Number:</strong> #%d
                            </p>
            
                            <p style="
                              margin:0 0 24px;
                              font-size:16px;
                              line-height:1.5;
                            ">
                              <strong>Total Amount:</strong> €%.2f
                            </p>
            
                            <p style="
                              margin:0 0 24px;
                              font-size:16px;
                              line-height:1.5;
                            ">
                              Your order has been successfully confirmed. Please find your invoice attached to this email.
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
                                    View Order Details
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
                              You can track your order status at any time by clicking the button above.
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
                            If you have any questions about your order, please contact our support team.
                          </td>
                        </tr>
                      </table>
            
                    </td>
                  </tr>
                </table>
            
              </body>
            </html>
            """, order.getId(), total, orderLink);
    }
}
