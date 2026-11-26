package com.example.Backend.service;

import com.example.Backend.domain.Order;
import com.example.Backend.domain.OrderItem;
import com.example.Backend.service.interfaces.IEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import java.io.ByteArrayOutputStream;
@Service
public class EmailService implements IEmailService {
    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}") private String sender;
    @Value("${app.base-url}") private String appBaseUrl;
    public void sendActivationEmail(String recipientEmail, String recipientName, String activationToken) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(sender);
            helper.setTo(sender);
            helper.setSubject("Smart Factory: Activate Your Account");

            String activationLink = appBaseUrl + "/api/auth/activate?token=" + activationToken;

            String htmlBody =
                    "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: auto; border: 1px solid #ddd; border-radius: 8px; overflow: hidden;'>" +
                            "  <div style='background-color: #001E50; color: white; padding: 20px; text-align: center;'>" +
                            "    <h1 style='margin: 0;'>Welcome to Smart Factory!</h1>" +
                            "  </div>" +
                            "  <div style='padding: 30px; line-height: 1.6; color: #333;'>" +
                            "    <p>Hello <strong>" + recipientName + "</strong>,</p>" +
                            "    <p>Thank you for registering with us. To get started, please click the button below to activate your account:</p>" +
                            "    <div style='text-align: center; margin: 30px 0;'>" +
                            "      <a href='" + activationLink + "' style='background-color: #001E50; color: white; padding: 15px 25px; text-decoration: none; border-radius: 5px; font-weight: bold;'>Activate Account</a>" +
                            "    </div>" +
                            "    <p style='font-size: 13px; color: #666;'>This link will expire in 24 hours. If you did not create an account, you can safely ignore this email.</p>" +
                            "    <hr style='border: 0; border-top: 1px solid #eee; margin: 20px 0;'>" +
                            "    <p>Best regards,<br><strong>The Smart Factory Team</strong></p>" +
                            "  </div>" +
                            "  <div style='background-color: #F3F3F3; padding: 15px; text-align: center; font-size: 12px; color: #888;'>" +
                            "    Volkswagen Group Logistics Partner | SmartChain Solutions" +
                            "  </div>" +
                            "</div>";

            helper.setText(htmlBody, true);
            javaMailSender.send(message);
            System.out.println("Activation email sent successfully to: " + recipientEmail);

        } catch (Exception e) {
            System.err.println("Error sending activation email: " + e.getMessage());
        }
    }
    @Override
    public void sendInvoicePdf(Order order) {
        try {
            // --- 1. GENERISANJE MODERNOG PDF-a ---
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();

            // Definisanje boja za PDF
            java.awt.Color vWTeget = new java.awt.Color(0, 30, 80);
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, vWTeget);
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, vWTeget);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font smallBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

            // Header PDF-a
            document.add(new Paragraph("SMART FACTORY", titleFont));
            document.add(new Paragraph("Invoice for Order #" + order.getId(), subTitleFont));
            document.add(new Paragraph("Date: " + order.getOrderDate().toString(), normalFont));
            document.add(new Paragraph(" ")); // Spacer

            // Customer & Delivery Info
            document.add(new Paragraph("BILL TO:", smallBold));
            document.add(new Paragraph(order.getCustomer().getFirstName() + " " + order.getCustomer().getLastName(), normalFont));
            document.add(new Paragraph("Company: " + order.getDeliveryCompany().getName(), normalFont));
            document.add(new Paragraph(" "));

            // Tabela sa stavkama (Stilizovano kao na tvojoj slici)
            com.lowagie.text.pdf.PdfPTable table = new com.lowagie.text.pdf.PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);

            // Header tabele
            String[] headers = {"Product", "Quantity", "Price p.u.", "Total"};
            for (String h : headers) {
                com.lowagie.text.pdf.PdfPCell cell = new com.lowagie.text.pdf.PdfPCell(new Phrase(h, smallBold));
                cell.setBackgroundColor(new java.awt.Color(243, 243, 243));
                cell.setPadding(8);
                table.addCell(cell);
            }

            for (OrderItem item : order.getItems()) {
                table.addCell(new Phrase(item.getProduct().getName(), normalFont));
                table.addCell(new Phrase(String.valueOf(item.getQuantity()), normalFont));
                table.addCell(new Phrase(String.format("%.2f EUR", item.getPriceAtOrder()), normalFont));
                table.addCell(new Phrase(String.format("%.2f EUR", item.getQuantity() * item.getPriceAtOrder()), normalFont));
            }
            document.add(table);

            document.add(new Paragraph(" "));
            Paragraph total = new Paragraph("TOTAL AMOUNT: " + order.getTotalAmount() + " EUR", titleFont);
            total.setAlignment(Element.ALIGN_RIGHT);
            document.add(total);
            document.close();

            // --- 2. KREIRANJE PROFESIONALNOG HTML MEJLA ---
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(sender);
            helper.setTo(sender);
            helper.setSubject("Smart Factory: Order Confirmation #" + order.getId());

            // HTML Template
            String htmlBody = "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: auto; border: 1px solid #ddd;'>" +
                    "  <div style='background-color: #001E50; color: white; padding: 20px; text-align: center;'>" +
                    "    <h1 style='margin: 0;'>Order Successfully Made!</h1>" +
                    "  </div>" +
                    "  <div style='padding: 20px;'>" +
                    "    <p>Respected <strong>" + order.getCustomer().getFirstName() + "</strong>,</p>" +
                    "    <p>Your order <strong>#"+ order.getId() +"</strong> has been successfully made. We're sending you an invoice in the attachment.</p>" +
                    "    <hr style='border: 0; border-top: 1px solid #eee;'>" +
                    "    <h3 style='color: #001E50;'>Order Summary</h3>" +
                    "    <p><strong>Status:</strong> Processed</p>" +
                    "    <p><strong>Total:</strong> <span style='font-size: 18px; color: #001E50;'>" + order.getTotalAmount() + " EUR</span></p>" +
                    "    <br>" +
                    "    <p>Thank you for choosing <strong>Smart Factory</strong>!</p>" +
                    "  </div>" +
                    "  <div style='background-color: #F3F3F3; padding: 10px; text-align: center; font-size: 12px; color: #666;'>" +
                    "    &copy; 2026 Smart Factory | Powered by SmartChain Team" +
                    "  </div>" +
                    "</div>";

            helper.setText(htmlBody, true); // true označava da je HTML

            // Prilog
            byte[] pdfBytes = outputStream.toByteArray();
            helper.addAttachment("Invoice_" + order.getId() + ".pdf", new ByteArrayResource(pdfBytes));

            javaMailSender.send(message);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

public void sendCompanyRejectionEmail(String recipientEmail, String recipientName, String companyName, String reason) {
    try {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(sender);
        helper.setTo(recipientEmail);
        helper.setSubject("Smart Factory: Company Registration Update");

        String htmlBody =
                "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: auto; border: 1px solid #ddd; border-radius: 8px; overflow: hidden;'>" +
                        "  <div style='background-color: #001E50; color: white; padding: 20px; text-align: center;'>" +
                        "    <h1 style='margin: 0;'>Registration Update</h1>" +
                        "  </div>" +
                        "  <div style='padding: 30px; line-height: 1.6; color: #333;'>" +
                        "    <p>Dear <strong>" + recipientName + "</strong>,</p>" +
                        "    <p>We have reviewed your registration request for the company: <br><strong>" + companyName + "</strong></p>" +
                        "    <div style='background-color: #FFF4F4; border-left: 4px solid #D9534F; padding: 15px; margin: 20px 0;'>" +
                        "      <h4 style='margin-top: 0; color: #D9534F;'>Reason for Rejection:</h4>" +
                        "      <p style='margin: 0; font-style: italic;'>" + reason + "</p>" +
                        "    </div>" +
                        "    <p>If you believe this was a mistake or you have corrected the necessary information, please log in to your dashboard to submit a new request.</p>" +
                        "    <hr style='border: 0; border-top: 1px solid #eee; margin: 20px 0;'>" +
                        "    <p>Best regards,<br><strong>The Smart Factory Team</strong></p>" +
                        "  </div>" +
                        "  <div style='background-color: #F3F3F3; padding: 15px; text-align: center; font-size: 12px; color: #888;'>" +
                        "    Automated Notification System | Please do not reply to this email" +
                        "  </div>" +
                        "</div>";

        helper.setText(htmlBody, true);
        javaMailSender.send(message);
        System.out.println("Rejection email sent successfully to: " + recipientEmail);

    } catch (Exception e) {
        System.err.println("Error sending rejection email: " + e.getMessage());
    }
}
}
