package com.example.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Email Message DTO for Microsoft Graph API
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Email message for sending via Microsoft Graph")
public class EmailMessageDto {

    @NotEmpty(message = "At least one recipient is required")
    @Schema(description = "List of recipient email addresses",
            example = "[\"recipient@example.com\"]",
            required = true)
    private List<@Email String> recipients;

    @Schema(description = "CC recipients")
    private List<@Email String> ccRecipients;

    @Schema(description = "BCC recipients")
    private List<@Email String> bccRecipients;

    @NotBlank(message = "Subject is required")
    @Schema(description = "Email subject", example = "Important Update", required = true)
    private String subject;

    @NotBlank(message = "Email body is required")
    @Schema(description = "Email body content",
            example = "This is the email message content",
            required = true)
    private String body;

    @Schema(description = "Is body HTML content", example = "false")
    private Boolean isHtml;

    @Schema(description = "Importance level",
            example = "normal",
            allowableValues = {"low", "normal", "high"})
    private String importance;

    @Schema(description = "Attachments")
    private List<AttachmentDto> attachments;

    /**
     * Email attachment DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Email attachment")
    public static class AttachmentDto {

        @Schema(description = "Attachment name", example = "document.pdf")
        private String name;

        @Schema(description = "Content type", example = "application/pdf")
        private String contentType;

        @Schema(description = "Base64 encoded content")
        private String contentBytes;
    }
}