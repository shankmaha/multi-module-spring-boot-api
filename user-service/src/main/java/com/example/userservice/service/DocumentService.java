package com.example.userservice.service;

import com.example.common.exception.BusinessException;
import com.example.userservice.dto.DocumentMetadataDto;
import com.example.userservice.dto.InvoiceDto;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.mail.internet.MimeMessage;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Document Service for file upload and document generation
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DocumentService {

    private final JavaMailSender mailSender;
    private final Map<String, DocumentMetadataDto> documentStorage = new ConcurrentHashMap<>();
    private final String uploadDir = "uploads/";

    /**
     * Upload document
     */
    public DocumentMetadataDto uploadDocument(MultipartFile file, String documentType, String notes) {
        log.info("Uploading document: {}", file.getOriginalFilename());

        try {
            // Validate file
            if (file.isEmpty()) {
                throw new BusinessException("Cannot upload empty file", "EMPTY_FILE");
            }

            // Generate unique ID
            String documentId = "doc-" + UUID.randomUUID().toString();

            // Create upload directory if not exists
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Clean filename
            String fileName = StringUtils.cleanPath(file.getOriginalFilename());
            Path filePath = uploadPath.resolve(documentId + "-" + fileName);

            // Copy file
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Create metadata
            DocumentMetadataDto metadata = DocumentMetadataDto.builder()
                    .documentId(documentId)
                    .fileName(fileName)
                    .fileSize(file.getSize())
                    .mimeType(file.getContentType())
                    .documentType(documentType)
                    .storagePath(filePath.toString())
                    .uploadedAt(LocalDateTime.now())
                    .uploadedBy("current-user") // Replace with actual user from security context
                    .status("COMPLETED")
                    .notes(notes)
                    .build();

            documentStorage.put(documentId, metadata);

            log.info("Document uploaded successfully: {}", documentId);
            return metadata;

        } catch (IOException e) {
            log.error("Failed to upload document", e);
            throw new BusinessException("Failed to upload document: " + e.getMessage(), "UPLOAD_FAILED");
        }
    }

    /**
     * Generate invoice PDF
     */
    public Resource generateInvoice(InvoiceDto invoiceDto) {
        log.info("Generating invoice: {}", invoiceDto.getInvoiceNumber());

        try {
            String fileName = "invoice_" + invoiceDto.getInvoiceNumber() + ".pdf";
            Path filePath = Paths.get(uploadDir, fileName);

            // Create directory if not exists
            Files.createDirectories(filePath.getParent());

            // Create PDF document
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(filePath.toFile()));
            document.open();

            // Add title
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
            Paragraph title = new Paragraph("INVOICE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Add invoice details
            document.add(new Paragraph("Invoice Number: " + invoiceDto.getInvoiceNumber()));
            document.add(new Paragraph("Invoice Date: " + invoiceDto.getInvoiceDate()));
            document.add(new Paragraph("Due Date: " + invoiceDto.getDueDate()));
            document.add(new Paragraph(" "));

            // Seller information
            document.add(new Paragraph("From:", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
            document.add(new Paragraph(invoiceDto.getSellerName()));
            if (invoiceDto.getSellerAddress() != null) {
                document.add(new Paragraph(invoiceDto.getSellerAddress()));
            }
            document.add(new Paragraph(" "));

            // Customer information
            document.add(new Paragraph("To:", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
            document.add(new Paragraph(invoiceDto.getCustomerName()));
            if (invoiceDto.getCustomerAddress() != null) {
                document.add(new Paragraph(invoiceDto.getCustomerAddress()));
            }
            document.add(new Paragraph(" "));

            // Items table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setSpacingAfter(10);

            // Header
            addTableHeader(table, "Description");
            addTableHeader(table, "Quantity");
            addTableHeader(table, "Unit Price");
            addTableHeader(table, "Total");

            // Items
            for (InvoiceDto.InvoiceItemDto item : invoiceDto.getItems()) {
                table.addCell(item.getDescription());
                table.addCell(item.getQuantity().toString());
                table.addCell("$" + item.getUnitPrice().toString());
                table.addCell("$" + item.getLineTotal().toString());
            }

            document.add(table);

            // Totals
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Subtotal: $" + invoiceDto.getSubtotal()));
            if (invoiceDto.getTaxAmount() != null) {
                document.add(new Paragraph("Tax: $" + invoiceDto.getTaxAmount()));
            }
            if (invoiceDto.getDiscountAmount() != null) {
                document.add(new Paragraph("Discount: $" + invoiceDto.getDiscountAmount()));
            }

            Font totalFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
            Paragraph total = new Paragraph("Total: $" + invoiceDto.getTotalAmount(), totalFont);
            document.add(total);

            // Notes
            if (invoiceDto.getNotes() != null) {
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Notes: " + invoiceDto.getNotes()));
            }

            document.close();

            log.info("Invoice generated successfully: {}", fileName);
            return new UrlResource(filePath.toUri());

        } catch (Exception e) {
            log.error("Failed to generate invoice", e);
            throw new BusinessException("Failed to generate invoice: " + e.getMessage(), "INVOICE_GENERATION_FAILED");
        }
    }

    private void addTableHeader(PdfPTable table, String headerText) {
        PdfPCell header = new PdfPCell();
        header.setBackgroundColor(BaseColor.LIGHT_GRAY);
        header.setBorderWidth(2);
        header.setPhrase(new Phrase(headerText, new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
        table.addCell(header);
    }

    /**
     * Generate and email invoice
     */
    public String generateAndEmailInvoice(InvoiceDto invoiceDto, String recipientEmail) {
        log.info("Generating and emailing invoice to: {}", recipientEmail);

        try {
            // Generate invoice
            Resource invoicePdf = generateInvoice(invoiceDto);

            // Send email
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(recipientEmail);
            helper.setSubject("Invoice " + invoiceDto.getInvoiceNumber());
            helper.setText("Please find attached invoice " + invoiceDto.getInvoiceNumber());

            helper.addAttachment("invoice_" + invoiceDto.getInvoiceNumber() + ".pdf",
                    invoicePdf.getFile());

            mailSender.send(message);

            log.info("Invoice emailed successfully");
            return "Invoice generated and sent to " + recipientEmail;

        } catch (Exception e) {
            log.error("Failed to email invoice", e);
            throw new BusinessException("Failed to email invoice: " + e.getMessage(), "EMAIL_FAILED");
        }
    }

    /**
     * Get document metadata
     */
    public DocumentMetadataDto getDocumentMetadata(String documentId) {
        DocumentMetadataDto metadata = documentStorage.get(documentId);
        if (metadata == null) {
            throw new BusinessException("Document not found", "DOCUMENT_NOT_FOUND");
        }
        return metadata;
    }

    /**
     * Download document
     */
    public Resource downloadDocument(String documentId) {
        try {
            DocumentMetadataDto metadata = getDocumentMetadata(documentId);
            Path filePath = Paths.get(metadata.getStoragePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new BusinessException("File not found or not readable", "FILE_NOT_FOUND");
            }
        } catch (IOException e) {
            throw new BusinessException("Failed to download document: " + e.getMessage(), "DOWNLOAD_FAILED");
        }
    }
}