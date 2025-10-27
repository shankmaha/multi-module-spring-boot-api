package com.example.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Document Metadata DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Metadata for uploaded documents")
public class DocumentMetadataDto {

    @Schema(description = "Unique document ID", example = "doc-12345-abcde")
    private String documentId;

    @Schema(description = "Original filename", example = "invoice_2024.pdf")
    private String fileName;

    @Schema(description = "File size in bytes", example = "245678")
    private Long fileSize;

    @Schema(description = "MIME type", example = "application/pdf")
    private String mimeType;

    @Schema(description = "Document type", example = "BILL", allowableValues = {"BILL", "INVOICE", "RECEIPT", "OTHER"})
    private String documentType;

    @Schema(description = "Storage path", example = "/uploads/2024/01/doc-12345-abcde.pdf")
    private String storagePath;

    @Schema(description = "Upload timestamp", example = "2024-01-15T10:30:00")
    private LocalDateTime uploadedAt;

    @Schema(description = "Uploaded by user", example = "john.doe@example.com")
    private String uploadedBy;

    @Schema(description = "Processing status", example = "COMPLETED", allowableValues = {"PENDING", "PROCESSING", "COMPLETED", "FAILED"})
    private String status;

    @Schema(description = "Additional notes", example = "January utilities bill")
    private String notes;

    @Schema(description = "Checksum/Hash", example = "a3d5f8...")
    private String checksum;
}