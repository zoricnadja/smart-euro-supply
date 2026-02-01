package com.example.smarteurosupply.util;

import com.example.smarteurosupply.model.product.Order;
import com.example.smarteurosupply.model.product.OrderItem;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class PdfUtils {

    private static final DeviceRgb PRIMARY_COLOR = new DeviceRgb(72, 148, 199); // #4894c7
    private static final DeviceRgb DARK_COLOR = new DeviceRgb(44, 62, 80); // #2c3e50

    public byte[] generateInvoice(Order order) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Add header
            addHeader(document, order);

            // Add spacing
            document.add(new Paragraph("\n"));

            // Add customer info
            addCustomerInfo(document, order);

            // Add spacing
            document.add(new Paragraph("\n"));

            // Add order items table
            addOrderItemsTable(document, order);

            // Add spacing
            document.add(new Paragraph("\n"));

            // Add total
            addTotal(document, order);

            // Add footer
            addFooter(document);

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            log.error("Error generating PDF invoice for order {}", order.getId(), e);
            throw new IOException("Failed to generate invoice", e);
        }
    }

    private void addHeader(Document document, Order order) {
        Paragraph title = new Paragraph("INVOICE")
                .setFontSize(28)
                .setBold()
                .setFontColor(DARK_COLOR)
                .setTextAlignment(TextAlignment.CENTER);
        document.add(title);

        Paragraph companyName = new Paragraph("EuroSupplyChain")
                .setFontSize(12)
                .setFontColor(PRIMARY_COLOR)
                .setTextAlignment(TextAlignment.CENTER);
        document.add(companyName);

        document.add(new Paragraph("\n"));

        Table infoTable = new Table(2);
        infoTable.setWidth(UnitValue.createPercentValue(100));

        infoTable.addCell(createInfoCell("Order Number:", "#" + order.getId(), true));
        infoTable.addCell(createInfoCell("Date:",
                order.getDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")), false));

        infoTable.addCell(createInfoCell("", "", false));

        document.add(infoTable);
    }

    private Cell createInfoCell(String label, String value, boolean isLeft) {
        Paragraph content;
        if (!label.isEmpty()) {
            content = new Paragraph()
                    .add(label)
                    .add(" ")
                    .add(new Paragraph(value).setBold().setFontColor(DARK_COLOR));
        } else {
            content = new Paragraph("");
        }

        return new Cell()
                .add(content)
                .setBorder(null)
                .setPadding(5)
                .setTextAlignment(isLeft ? TextAlignment.LEFT : TextAlignment.RIGHT);
    }

    private void addCustomerInfo(Document document, Order order) {
        Paragraph billToHeader = new Paragraph("Bill To:")
                .setFontSize(14)
                .setBold()
                .setFontColor(DARK_COLOR);
        document.add(billToHeader);

        String customerUsername = order.getUser() != null
                ? (order.getUser().getUsername())
                : "N/A";
        String customerEmail = order.getUser() != null ? order.getUser().getEmail() : "N/A";
        String companyName = order.getCompany() != null ? order.getCompany().getName() : "";

        Paragraph customerInfo = new Paragraph()
                .add(customerUsername + "\n")
                .add(customerEmail + "\n")
                .add(companyName)
                .setFontSize(11)
                .setFontColor(ColorConstants.DARK_GRAY);
        document.add(customerInfo);
    }

    private void addOrderItemsTable(Document document, Order order) {
        Table table = new Table(new float[]{4, 1, 2, 2});
        table.setWidth(UnitValue.createPercentValue(100));

        // Header row
        table.addHeaderCell(createHeaderCell("Product"));
        table.addHeaderCell(createHeaderCell("Qty"));
        table.addHeaderCell(createHeaderCell("Unit Price"));
        table.addHeaderCell(createHeaderCell("Total"));

        // Data rows
        for (OrderItem item : order.getOrderItems()) {
            table.addCell(createDataCell(item.getProduct().getType()));
            table.addCell(createDataCell(String.valueOf(item.getQuantity())));
            table.addCell(createDataCell(String.format("€%.2f", item.getPrice())));
            table.addCell(createDataCell(String.format("€%.2f", item.getPrice() * item.getQuantity())));
        }

        document.add(table);
    }

    private Cell createHeaderCell(String text) {
        return new Cell()
                .add(new Paragraph(text).setBold().setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(PRIMARY_COLOR)
                .setPadding(10)
                .setTextAlignment(TextAlignment.CENTER);
    }

    private Cell createDataCell(String text) {
        return new Cell()
                .add(new Paragraph(text).setFontSize(10))
                .setPadding(8)
                .setTextAlignment(TextAlignment.CENTER);
    }

    private void addTotal(Document document, Order order) {
        double subtotal = order.getOrderItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();

        Table totalTable = new Table(new float[]{3, 1});
        totalTable.setWidth(UnitValue.createPercentValue(100));

        totalTable.addCell(new Cell()
                .add(new Paragraph("Subtotal:").setBold().setTextAlignment(TextAlignment.RIGHT))
                .setBorder(null)
                .setPadding(5));
        totalTable.addCell(new Cell()
                .add(new Paragraph(String.format("€%.2f", subtotal)).setTextAlignment(TextAlignment.RIGHT))
                .setBorder(null)
                .setPadding(5));

        totalTable.addCell(new Cell()
                .add(new Paragraph("TOTAL:").setFontSize(14).setBold()
                        .setFontColor(DARK_COLOR).setTextAlignment(TextAlignment.RIGHT))
                .setBorder(null)
                .setPadding(5));
        totalTable.addCell(new Cell()
                .add(new Paragraph(String.format("€%.2f", subtotal)).setFontSize(14).setBold()
                        .setFontColor(PRIMARY_COLOR).setTextAlignment(TextAlignment.RIGHT))
                .setBorder(null)
                .setPadding(5));

        document.add(totalTable);
    }

    private void addFooter(Document document) {
        document.add(new Paragraph("\n\n"));

        Paragraph footer = new Paragraph("Thank you for your business!")
                .setFontSize(11)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY)
                .setItalic();
        document.add(footer);

        Paragraph contactInfo = new Paragraph("For questions, contact support@eurosupplychain.com")
                .setFontSize(9)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.LIGHT_GRAY);
        document.add(contactInfo);
    }
}