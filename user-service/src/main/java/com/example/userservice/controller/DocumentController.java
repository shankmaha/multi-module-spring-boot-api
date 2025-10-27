package com.example.userservice.controller;

import com.example.common.response.ApiResponse;
import com.example.userservice.dto.DocumentMetadataDto;
import com.example.userservice.dto.InvoiceDto;
import com.example.userservice.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST Controller for Document operations
 * Handles document upload and generation
 */
@RestController
@RequestMapping("/api/document")
@RequiredArgsConstructor
@Tag(name = "Document Management", description = "APIs for document upload and generation")
@SecurityRequirement(name = "Bearer Authentication")
public class DocumentController {

    private final DocumentService documentService;

    /**
     * Upload document (e.g., bill)
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Upload document",
            description = "Upload a document file (PDF, Excel, Images) for processing. Max size: 10MB"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Document uploaded successfully",
                    content = @Content(schema = @Schema(implementation = DocumentMetadataDto.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid file or file too large"
            )
    })
    public ResponseEntity<ApiResponse<DocumentMetadataDto>> uploadDocument(
            @Parameter(description = "Document file to upload")
            @RequestParam("file") MultipartFile file,

            @Parameter(description = "Document type (BILL, INVOICE, RECEIPT)")
            @RequestParam(required = false, defaultValue = "BILL") String documentType,

            @Parameter(description = "Additional notes")
            @RequestParam(required = false) String notes) {

        DocumentMetadataDto metadata = documentService.uploadDocument(file, documentType, notes);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(metadata, "Document uploaded successfully"));
    }

    /**
     * Generate invoice document
     */
    @PostMapping("/generate/invoice")
    @Operation(
            summary = "Generate invoice",
            description = "Generate an invoice PDF document based on provided data"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Invoice generated successfully",
                    content = @Content(mediaType = "application/pdf")
            )
    })
    public ResponseEntity<Resource> generateInvoice(
            @Valid @RequestBody InvoiceDto invoiceDto) {

        Resource invoicePdf = documentService.generateInvoice(invoiceDto);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"invoice_" + invoiceDto.getInvoiceNumber() + ".pdf\"")
                .body(invoicePdf);
    }

    /**
     * Generate and email invoice
     */
    @PostMapping("/generate/invoice/email")
    @Operation(
            summary = "Generate and email invoice",
            description = "Generate invoice PDF and send it via email to the client"
    )
    public ResponseEntity<ApiResponse<String>> generateAndEmailInvoice(
            @Valid @RequestBody InvoiceDto invoiceDto,
            @RequestParam String recipientEmail) {

        String result = documentService.generateAndEmailInvoice(invoiceDto, recipientEmail);
        return ResponseEntity.ok(ApiResponse.success(result, "Invoice generated and emailed successfully"));
    }

    /**
     * Get uploaded document metadata
     */
    @GetMapping("/metadata/{documentId}")
    @Operation(
            summary = "Get document metadata",
            description = "Retrieve metadata of an uploaded document"
    )
    public ResponseEntity<ApiResponse<DocumentMetadataDto>> getDocumentMetadata(
            @PathVariable String documentId) {

        DocumentMetadataDto metadata = documentService.getDocumentMetadata(documentId);
        return ResponseEntity.ok(ApiResponse.success(metadata, "Document metadata retrieved"));
    }

    /**
     * Download uploaded document
     */
    @GetMapping("/download/{documentId}")
    @Operation(
            summary = "Download document",
            description = "Download a previously uploaded document"
    )
    public ResponseEntity<Resource> downloadDocument(@PathVariable String documentId) {
        Resource file = documentService.downloadDocument(documentId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }
}