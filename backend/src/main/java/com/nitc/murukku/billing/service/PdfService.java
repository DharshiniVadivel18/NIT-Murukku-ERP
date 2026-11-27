package com.nitc.murukku.billing.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.nitc.murukku.billing.dto.InvoiceItemResponse;
import com.nitc.murukku.billing.dto.InvoiceResponse;
import com.nitc.murukku.common.util.IndianLocaleFormatter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

@Service
public class PdfService {
    @Value("${app.company.name:Sri Lakshmi Murukku Industries}")
    private String companyName;

    @Value("${app.company.gstin:33AABCS1234N1Z5}")
    private String companyGstin;

    @Value("${app.company.address:No. 12, Nehru Street, Trichy - 620001}")
    private String companyAddress;

    public byte[] generateInvoicePdf(InvoiceResponse inv) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            // Header
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(79, 70, 229));
            Paragraph title = new Paragraph(companyName.toUpperCase(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);

            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Paragraph sub = new Paragraph(companyAddress + " | GSTIN: " + companyGstin, subFont);
            sub.setAlignment(Element.ALIGN_CENTER);
            doc.add(sub);

            doc.add(new Paragraph(" "));

            // Invoice Info Table
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);

            String buyerInfo = "INVOICE TO:\n" + inv.customerName() + "\nGSTIN: " +
                (inv.customerGstin() != null ? inv.customerGstin() : "Unregistered") +
                "\nState: " + inv.placeOfSupply();

            String invInfo = "INVOICE NO: " + inv.invoiceNumber() + "\nDATE: " +
                IndianLocaleFormatter.formatDate(inv.invoiceDate()) + "\nPLACE OF SUPPLY: " +
                inv.placeOfSupply() + " (" + (inv.isInterState() ? "INTER-STATE (IGST)" : "INTRA-STATE (CGST+SGST)") + ")";

            infoTable.addCell(createCell(buyerInfo, false));
            infoTable.addCell(createCell(invInfo, false));
            doc.add(infoTable);

            doc.add(new Paragraph(" "));

            // Items Table
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3.5f, 1.2f, 1.2f, 1.2f, 1.2f, 1.5f});

            addHeader(table, "Item Description");
            addHeader(table, "HSN");
            addHeader(table, "Qty");
            addHeader(table, "Rate (₹)");
            addHeader(table, "GST %");
            addHeader(table, "Total (₹)");

            for (InvoiceItemResponse it : inv.items()) {
                table.addCell(createCell(it.productName(), false));
                table.addCell(createCell(it.hsnCode(), false));
                table.addCell(createCell(it.quantity() + " " + it.unitSymbol(), false));
                table.addCell(createCell(it.unitPrice().toPlainString(), false));
                table.addCell(createCell(it.gstRate().toPlainString() + "%", false));
                table.addCell(createCell(it.lineTotal().toPlainString(), false));
            }
            doc.add(table);

            doc.add(new Paragraph(" "));

            // Totals Box
            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(50);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);

            totalTable.addCell(createCell("Taxable Amount:", false));
            totalTable.addCell(createCell("₹ " + inv.taxableAmount().toPlainString(), false));

            if (inv.isInterState()) {
                totalTable.addCell(createCell("IGST:", false));
                totalTable.addCell(createCell("₹ " + inv.igstAmount().toPlainString(), false));
            } else {
                totalTable.addCell(createCell("CGST:", false));
                totalTable.addCell(createCell("₹ " + inv.cgstAmount().toPlainString(), false));
                totalTable.addCell(createCell("SGST:", false));
                totalTable.addCell(createCell("₹ " + inv.sgstAmount().toPlainString(), false));
            }

            PdfPCell grandTotalLabel = createCell("GRAND TOTAL:", true);
            PdfPCell grandTotalVal = createCell("₹ " + inv.totalAmount().toPlainString(), true);
            totalTable.addCell(grandTotalLabel);
            totalTable.addCell(grandTotalVal);
            doc.add(totalTable);

            doc.add(new Paragraph(" "));
            Paragraph words = new Paragraph("Amount in words: " + inv.amountInWords(), FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10));
            doc.add(words);

            Paragraph terms = new Paragraph("\nTerms & Conditions:\n1. Goods once sold will not be taken back.\n2. Subject to Tiruchirappalli jurisdiction.", FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY));
            doc.add(terms);

            doc.close();
            return baos.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate PDF: " + ex.getMessage(), ex);
        }
    }

    private void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
        cell.setBackgroundColor(new Color(79, 70, 229));
        cell.setPadding(5);
        table.addCell(cell);
    }

    private PdfPCell createCell(String text, boolean bold) {
        Font font = bold ? FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10) : FontFactory.getFont(FontFactory.HELVETICA, 10);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        return cell;
    }
}
