package com.example.BillingSystem.Service;


import com.example.BillingSystem.model.Bill;
import com.example.BillingSystem.model.BillItem;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.LineSeparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PdfService {

    @Autowired
    private BillingService billingService;

    public byte[] generateBillPdf(Long billId)throws Exception{
        Bill bill = billingService.getBillById(billId);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        com.itextpdf.text.Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);
        document.open();
        // ── Fonts ──
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);
        Font smallFont = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL);

        // ── Company Header ──
        Paragraph company = new Paragraph("MY BILLING SYSTEM", titleFont);
        company.setAlignment(Element.ALIGN_CENTER);
        document.add(company);

        Paragraph tagline = new Paragraph("Your trusted billing partner", smallFont);
        tagline.setAlignment(Element.ALIGN_CENTER);
        document.add(tagline);

        document.add(new Paragraph(" "));
        document.add(new LineSeparator());
        document.add(new Paragraph(" "));
        // ── Bill Info ──
        document.add(new Paragraph("Bill Number : " + bill.getBillNumber(), headerFont));
        document.add(new Paragraph("Date        : " + bill.getCreatedAt().toLocalDate(), normalFont));
        document.add(new Paragraph("Payment Mode: " + bill.getPaymentMode(), normalFont));
        document.add(new Paragraph("Status      : " + bill.getPaymentStatus(), normalFont));

        document.add(new Paragraph(" "));

        // ── Customer Info ──
        document.add(new Paragraph("Customer Details", headerFont));
        document.add(new LineSeparator());
        document.add(new Paragraph("Name    : " + bill.getCustomer().getFullName(), normalFont));
        document.add(new Paragraph("Phone   : " + bill.getCustomer().getPhone(), normalFont));
        document.add(new Paragraph("Address : " + bill.getCustomer().getAddress(), normalFont));
        document.add(new Paragraph("Loyalty Points Balance: " +
                bill.getCustomer().getLoyaltyPoints(), normalFont));

        document.add(new Paragraph(" "));

        // ── Items Table ──
        document.add(new Paragraph("Items Purchased", headerFont));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3f, 1.5f, 2f, 1.5f, 2f});

        // Table Headers
        addTableHeader(table, "Product", headerFont);
        addTableHeader(table, "Qty", headerFont);
        addTableHeader(table, "Unit Price", headerFont);
        addTableHeader(table, "Total", headerFont);
        addTableHeader(table, "Status", headerFont);

        // Table Rows
        for (BillItem item : bill.getItems()) {
            table.addCell(new Phrase(item.getProductName(), normalFont));
            table.addCell(new Phrase(String.valueOf(item.getQuantity()), normalFont));
            table.addCell(new Phrase("Rs." + item.getUnitPrice(), normalFont));
            table.addCell(new Phrase("Rs." + item.getTotalPrice(), normalFont));
            table.addCell(new Phrase("✓", normalFont));
        }

        document.add(table);
        document.add(new Paragraph(" "));
        document.add(new LineSeparator());
        document.add(new Paragraph(" "));

        // ── Bill Summary ──
        document.add(new Paragraph("Bill Summary", headerFont));
        document.add(new Paragraph("Sub Total      : Rs." + bill.getSubTotal(), normalFont));
        document.add(new Paragraph("Loyalty Used   : Rs." + bill.getLoyaltyUsed(), normalFont));
        document.add(new Paragraph("Grand Total    : Rs." + bill.getGrandTotal(), headerFont));
        document.add(new Paragraph("Amount Paid    : Rs." + bill.getAmountPaid(), normalFont));
        document.add(new Paragraph("Pending Amount : Rs." + bill.getPendingAmount(), normalFont));

        document.add(new Paragraph(" "));
        document.add(new LineSeparator());
        document.add(new Paragraph(" "));

        // ── Loyalty Points Earned ──
        document.add(new Paragraph("Loyalty Points Earned This Bill: " +
                bill.getPointsEarned(), normalFont));
        document.add(new Paragraph("Total Loyalty Points Balance  : " +
                bill.getCustomer().getLoyaltyPoints(), normalFont));

        document.add(new Paragraph(" "));

        // ── Footer ──
        Paragraph footer = new Paragraph("Thank you for your purchase!", headerFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
        return out.toByteArray();
    }

    private void addTableHeader(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }
    }
