package com.example.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Invoice Data Transfer Object for invoice generation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Invoice data for PDF generation")
public class InvoiceDto {

    @NotBlank(message = "Invoice number is required")
    @Schema(description = "Unique invoice number", example = "INV-2024-001", required = true)
    private String invoiceNumber;

    @NotNull(message = "Invoice date is required")
    @Schema(description = "Invoice date", example = "2024-01-15", required = true)
    private LocalDate invoiceDate;

    @NotNull(message = "Due date is required")
    @Schema(description = "Payment due date", example = "2024-02-15", required = true)
    private LocalDate dueDate;

    // Seller Information
    @NotBlank(message = "Seller name is required")
    @Schema(description = "Seller company name", example = "ABC Corporation", required = true)
    private String sellerName;

    @Schema(description = "Seller address", example = "123 Business St, City, Country")
    private String sellerAddress;

    @Email(message = "Seller email must be valid")
    @Schema(description = "Seller email", example = "billing@abccorp.com")
    private String sellerEmail;

    @Schema(description = "Seller phone", example = "+1234567890")
    private String sellerPhone;

    @Schema(description = "Seller tax ID", example = "TAX123456")
    private String sellerTaxId;

    // Customer Information
    @NotBlank(message = "Customer name is required")
    @Schema(description = "Customer name", example = "John Doe", required = true)
    private String customerName;

    @Schema(description = "Customer address", example = "456 Client Ave, City, Country")
    private String customerAddress;

    @Email(message = "Customer email must be valid")
    @Schema(description = "Customer email", example = "john.doe@example.com")
    private String customerEmail;

    @Schema(description = "Customer phone", example = "+9876543210")
    private String customerPhone;

    // Invoice Items
    @NotEmpty(message = "Invoice must have at least one item")
    @Valid
    @Schema(description = "List of invoice items", required = true)
    private List<InvoiceItemDto> items;

    // Amounts
    @Schema(description = "Subtotal amount", example = "1000.00")
    private BigDecimal subtotal;

    @DecimalMin(value = "0.0", message = "Tax rate must be positive")
    @DecimalMax(value = "100.0", message = "Tax rate cannot exceed 100%")
    @Schema(description = "Tax percentage", example = "10.0")
    private BigDecimal taxRate;

    @Schema(description = "Tax amount", example = "100.00")
    private BigDecimal taxAmount;

    @Schema(description = "Discount amount", example = "50.00")
    private BigDecimal discountAmount;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.0", message = "Total must be positive")
    @Schema(description = "Total amount", example = "1050.00", required = true)
    private BigDecimal totalAmount;

    // Additional Information
    @Schema(description = "Payment terms", example = "Net 30 days")
    private String paymentTerms;

    @Schema(description = "Notes or comments", example = "Thank you for your business!")
    private String notes;

    @Schema(description = "Currency code", example = "USD")
    private String currency;

    /**
     * Inner class for invoice items
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Individual invoice line item")
    public static class InvoiceItemDto {

        @NotBlank(message = "Item description is required")
        @Schema(description = "Item description", example = "Consulting Services", required = true)
        private String description;

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.01", message = "Quantity must be positive")
        @Schema(description = "Quantity", example = "10", required = true)
        private BigDecimal quantity;

        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.0", message = "Unit price must be non-negative")
        @Schema(description = "Unit price", example = "100.00", required = true)
        private BigDecimal unitPrice;

        @Schema(description = "Unit of measure", example = "hours")
        private String unit;

        @Schema(description = "Line total", example = "1000.00")
        private BigDecimal lineTotal;
    }
}