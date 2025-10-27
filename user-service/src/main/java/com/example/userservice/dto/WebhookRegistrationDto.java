package com.example.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Webhook Registration DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Webhook registration configuration")
public class WebhookRegistrationDto {

    @Schema(description = "Unique webhook ID", example = "webhook-12345")
    private String webhookId;

    @NotBlank(message = "Webhook URL is required")
    @Pattern(regexp = "^https?://.*", message = "Must be a valid HTTP/HTTPS URL")
    @Schema(description = "Target URL for webhook events",
            example = "https://example.com/api/webhook/receiver",
            required = true)
    private String url;

    @NotEmpty(message = "At least one event type is required")
    @Schema(description = "List of event types to subscribe to",
            example = "[\"user.created\", \"user.updated\", \"order.completed\"]",
            required = true)
    private List<String> events;

    @Schema(description = "Webhook name/description", example = "User Service Webhook")
    private String name;

    @Schema(description = "Webhook description", example = "Receives user-related events")
    private String description;

    @Schema(description = "Secret key for signature verification", example = "secret_key_12345")
    private String secret;

    @Schema(description = "Verification token for URL verification", example = "verify_token_12345")
    private String verificationToken;

    @Schema(description = "Is webhook active", example = "true")
    private Boolean active;

    @Schema(description = "Custom headers to send with webhook requests")
    private Map<String, String> customHeaders;

    @Schema(description = "Retry configuration")
    private RetryConfig retryConfig;

    @Schema(description = "Registration timestamp", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp", example = "2024-01-15T10:30:00")
    private LocalDateTime updatedAt;

    @Schema(description = "Total events received", example = "150")
    private Long eventCount;

    @Schema(description = "Last event received timestamp")
    private LocalDateTime lastEventAt;

    /**
     * Retry configuration for webhook delivery
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Webhook retry configuration")
    public static class RetryConfig {

        @Schema(description = "Maximum retry attempts", example = "3")
        private Integer maxRetries;

        @Schema(description = "Retry interval in seconds", example = "60")
        private Integer retryIntervalSeconds;

        @Schema(description = "Enable exponential backoff", example = "true")
        private Boolean exponentialBackoff;
    }
//
//    public void setWebhookId(String webhookId) {
//        this.webhookId = webhookId;
//    }
//    public void setActive(Boolean type) {
//        this.active = type;
//    }
//    public void setCreatedAt(LocalDateTime dateTime) {
//        this.createdAt = dateTime;
//    }
//    public void setUpdatedAt(LocalDateTime dateTime) {
//        this.updatedAt = dateTime;
//    }
//    public void setEventCount(Long eventCount) {
//        this.eventCount = eventCount;
//    }
}