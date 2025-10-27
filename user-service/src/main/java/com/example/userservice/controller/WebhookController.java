package com.example.userservice.controller;

import com.example.common.response.ApiResponse;
import com.example.userservice.dto.WebhookPayloadDto;
import com.example.userservice.dto.WebhookRegistrationDto;
import com.example.userservice.service.WebhookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for Webhook operations
 * Handles webhook registration and event reception
 */
@RestController
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Webhook Management", description = "APIs for webhook registration and event handling")
public class WebhookController {

    private final WebhookService webhookService;

    /**
     * Register a new webhook
     */
    @PostMapping("/register")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Register webhook",
            description = "Register a new webhook endpoint to receive events"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Webhook registered successfully",
                    content = @Content(schema = @Schema(implementation = WebhookRegistrationDto.class))
            )
    })
    public ResponseEntity<ApiResponse<WebhookRegistrationDto>> registerWebhook(
            @Valid @RequestBody WebhookRegistrationDto registration) {

        WebhookRegistrationDto registered = webhookService.registerWebhook(registration);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(registered, "Webhook registered successfully"));
    }

    /**
     * Receive webhook event (POST)
     * This endpoint receives events from external systems
     */
    @PostMapping("/events/{webhookId}")
    @Operation(
            summary = "Receive webhook event",
            description = "Endpoint to receive webhook events from external systems"
    )
    public ResponseEntity<ApiResponse<String>> receiveWebhookEvent(
            @Parameter(description = "Webhook ID")
            @PathVariable String webhookId,

            @RequestBody Map<String, Object> payload,

            @RequestHeader(value = "X-Webhook-Signature", required = false) String signature,

            HttpServletRequest request) {

        log.info("Received webhook event for webhook ID: {}", webhookId);
        log.debug("Payload: {}", payload);

        // Validate signature if provided
        if (signature != null) {
            boolean isValid = webhookService.validateSignature(webhookId, payload, signature);
            if (!isValid) {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid webhook signature", "INVALID_SIGNATURE"));
            }
        }

        // Process the webhook
        String result = webhookService.processWebhookEvent(webhookId, payload);

        return ResponseEntity.ok(ApiResponse.success(result, "Webhook event processed successfully"));
    }

    /**
     * Webhook verification endpoint (GET)
     * Used by some webhook providers for URL verification
     */
    @GetMapping("/events/{webhookId}")
    @Operation(
            summary = "Verify webhook endpoint",
            description = "Verification endpoint for webhook providers (challenge-response)"
    )
    public ResponseEntity<String> verifyWebhook(
            @PathVariable String webhookId,
            @RequestParam(value = "hub.challenge", required = false) String challenge,
            @RequestParam(value = "hub.verify_token", required = false) String verifyToken) {

        log.info("Webhook verification request for webhook ID: {}", webhookId);

        // Validate verification token
        if (verifyToken != null) {
            boolean isValid = webhookService.validateVerificationToken(webhookId, verifyToken);
            if (!isValid) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid verification token");
            }
        }

        // Return challenge for verification
        return ResponseEntity.ok(challenge != null ? challenge : "OK");
    }

    /**
     * List all registered webhooks
     */
    @GetMapping("/list")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "List webhooks",
            description = "Get list of all registered webhooks"
    )
    public ResponseEntity<ApiResponse<List<WebhookRegistrationDto>>> listWebhooks() {
        List<WebhookRegistrationDto> webhooks = webhookService.listWebhooks();
        return ResponseEntity.ok(ApiResponse.success(webhooks, "Webhooks retrieved successfully"));
    }

    /**
     * Get webhook by ID
     */
    @GetMapping("/{webhookId}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Get webhook details",
            description = "Retrieve details of a specific webhook"
    )
    public ResponseEntity<ApiResponse<WebhookRegistrationDto>> getWebhook(
            @PathVariable String webhookId) {

        WebhookRegistrationDto webhook = webhookService.getWebhook(webhookId);
        return ResponseEntity.ok(ApiResponse.success(webhook, "Webhook retrieved successfully"));
    }

    /**
     * Delete webhook
     */
    @DeleteMapping("/{webhookId}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Delete webhook",
            description = "Unregister and delete a webhook"
    )
    public ResponseEntity<ApiResponse<Void>> deleteWebhook(@PathVariable String webhookId) {
        webhookService.deleteWebhook(webhookId);
        return ResponseEntity.ok(ApiResponse.success("Webhook deleted successfully"));
    }

    /**
     * Test webhook by sending a test event
     */
    @PostMapping("/test/{webhookId}")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Test webhook",
            description = "Send a test event to verify webhook configuration"
    )
    public ResponseEntity<ApiResponse<String>> testWebhook(
            @PathVariable String webhookId,
            @RequestBody(required = false) Map<String, Object> testPayload) {

        String result = webhookService.testWebhook(webhookId, testPayload);
        return ResponseEntity.ok(ApiResponse.success(result, "Test webhook sent successfully"));
    }

    /**
     * Get webhook event history
     */
    @GetMapping("/{webhookId}/events")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Get webhook events",
            description = "Retrieve event history for a specific webhook"
    )
    public ResponseEntity<ApiResponse<List<WebhookPayloadDto>>> getWebhookEvents(
            @PathVariable String webhookId,
            @RequestParam(defaultValue = "50") int limit) {

        List<WebhookPayloadDto> events = webhookService.getWebhookEvents(webhookId, limit);
        return ResponseEntity.ok(ApiResponse.success(events, "Webhook events retrieved successfully"));
    }
}