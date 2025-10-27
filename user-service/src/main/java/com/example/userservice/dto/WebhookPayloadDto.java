package com.example.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Webhook Payload DTO for event data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Webhook event payload")
public class WebhookPayloadDto {

    @Schema(description = "Event ID", example = "event-12345")
    private String eventId;

    @Schema(description = "Webhook ID", example = "webhook-67890")
    private String webhookId;

    @Schema(description = "Event type", example = "user.created")
    private String eventType;

    @Schema(description = "Event timestamp", example = "2024-01-15T10:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "Event data payload")
    private Map<String, Object> data;

    @Schema(description = "Event source", example = "user-service")
    private String source;

    @Schema(description = "Processing status", example = "SUCCESS")
    private String status;

    @Schema(description = "Retry attempt count", example = "0")
    private Integer retryCount;

    @Schema(description = "Processing error message if failed")
    private String errorMessage;
}