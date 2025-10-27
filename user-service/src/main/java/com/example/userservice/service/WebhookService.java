package com.example.userservice.service;

import com.example.common.exception.BusinessException;
import com.example.common.exception.ResourceNotFoundException;
import com.example.userservice.dto.WebhookPayloadDto;
import com.example.userservice.dto.WebhookRegistrationDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Webhook Service Implementation
 */
@Service
@Slf4j
public class WebhookService {

    private final Map<String, WebhookRegistrationDto> webhookStorage = new ConcurrentHashMap<>();
    private final Map<String, List<WebhookPayloadDto>> eventStorage = new ConcurrentHashMap<>();

    /**
     * Register a new webhook
     */
    public WebhookRegistrationDto registerWebhook(WebhookRegistrationDto registration) {
//        log.info("Registering webhook registration: {}", registration);
//        log.info("Registering webhook: {}", registration.getUrl());

        String webhookId = "webhook-" + UUID.randomUUID().toString();
        registration.setWebhookId(webhookId);
        registration.setActive(true);
        registration.setCreatedAt(LocalDateTime.now());
        registration.setUpdatedAt(LocalDateTime.now());
        registration.setEventCount(0L);

        // Generate secret if not provided
        if (registration.getSecret() == null || registration.getSecret().isEmpty()) {
            registration.setSecret(generateSecret());
        }

        // Generate verification token if not provided
        if (registration.getVerificationToken() == null || registration.getVerificationToken().isEmpty()) {
            registration.setVerificationToken(generateVerificationToken());
        }

        webhookStorage.put(webhookId, registration);
        eventStorage.put(webhookId, new ArrayList<>());

//        log.info("Webhook registered successfully: {}", webhookId);
        return registration;
    }

    /**
     * Process incoming webhook event
     */
    public String processWebhookEvent(String webhookId, Map<String, Object> payload) {
//        log.info("Processing webhook event for: {}", webhookId);

        WebhookRegistrationDto webhook = getWebhook(webhookId);

        if (!webhook.getActive()) {
            throw new BusinessException("Webhook is not active", "WEBHOOK_INACTIVE");
        }

        // Create event payload
        WebhookPayloadDto eventPayload = WebhookPayloadDto.builder()
                .eventId("event-" + UUID.randomUUID().toString())
                .webhookId(webhookId)
                .eventType((String) payload.getOrDefault("event_type", "unknown"))
                .timestamp(LocalDateTime.now())
                .data(payload)
                .source("external")
                .status("SUCCESS")
                .retryCount(0)
                .build();

        // Store event
        eventStorage.get(webhookId).add(eventPayload);

        // Update webhook statistics
        webhook.setEventCount(webhook.getEventCount() + 1);
        webhook.setLastEventAt(LocalDateTime.now());
        webhookStorage.put(webhookId, webhook);

//        log.info("Webhook event processed successfully");

        // Here you would typically:
        // 1. Validate the event
        // 2. Process business logic
        // 3. Store in database
        // 4. Trigger any necessary actions

        return "Event processed successfully: " + eventPayload.getEventId();
    }

    /**
     * Validate webhook signature
     */
    public boolean validateSignature(String webhookId, Map<String, Object> payload, String signature) {
//        log.info("Validating webhook signature for: {}", webhookId);

        try {
            WebhookRegistrationDto webhook = getWebhook(webhookId);
            String secret = webhook.getSecret();

            // Convert payload to string
            String payloadString = payload.toString();

            // Calculate expected signature using HMAC-SHA256
            Mac hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );
            hmac.init(secretKey);

            byte[] hash = hmac.doFinal(payloadString.getBytes(StandardCharsets.UTF_8));
            String expectedSignature = Base64.getEncoder().encodeToString(hash);

            boolean isValid = expectedSignature.equals(signature);
//            log.info("Signature validation result: {}", isValid);

            return isValid;

        } catch (Exception e) {
//            log.error("Error validating signature", e);
            return false;
        }
    }

    /**
     * Validate verification token
     */
    public boolean validateVerificationToken(String webhookId, String token) {
        log.info("Validating verification token for: {}", webhookId);

        WebhookRegistrationDto webhook = getWebhook(webhookId);
        return webhook.getVerificationToken().equals(token);
    }

    /**
     * List all webhooks
     */
    public List<WebhookRegistrationDto> listWebhooks() {
//        log.info("Listing all webhooks");
        return new ArrayList<>(webhookStorage.values());
    }

    /**
     * Get webhook by ID
     */
    public WebhookRegistrationDto getWebhook(String webhookId) {
//        log.info("Getting webhook: {}", webhookId);

        WebhookRegistrationDto webhook = webhookStorage.get(webhookId);
        if (webhook == null) {
            throw new ResourceNotFoundException("Webhook", "webhookId", webhookId);
        }

        return webhook;
    }

    /**
     * Delete webhook
     */
    public void deleteWebhook(String webhookId) {
//        log.info("Deleting webhook: {}", webhookId);

        WebhookRegistrationDto webhook = getWebhook(webhookId);
        webhookStorage.remove(webhookId);
        eventStorage.remove(webhookId);

//        log.info("Webhook deleted successfully");
    }

    /**
     * Test webhook by sending test event
     */
    public String testWebhook(String webhookId, Map<String, Object> testPayload) {
//        log.info("Testing webhook: {}", webhookId);

        WebhookRegistrationDto webhook = getWebhook(webhookId);

        if (testPayload == null) {
            testPayload = new HashMap<>();
            testPayload.put("event_type", "test");
            testPayload.put("message", "This is a test webhook event");
            testPayload.put("timestamp", LocalDateTime.now().toString());
        }

        // Process test event
        return processWebhookEvent(webhookId, testPayload);
    }

    /**
     * Get webhook event history
     */
    public List<WebhookPayloadDto> getWebhookEvents(String webhookId, int limit) {
//        log.info("Getting events for webhook: {} (limit: {})", webhookId, limit);

        WebhookRegistrationDto webhook = getWebhook(webhookId);

        List<WebhookPayloadDto> events = eventStorage.get(webhookId);
        if (events == null || events.isEmpty()) {
            return new ArrayList<>();
        }

        // Return most recent events up to limit
        int fromIndex = Math.max(0, events.size() - limit);
        return new ArrayList<>(events.subList(fromIndex, events.size()));
    }

    /**
     * Generate random secret
     */
    private String generateSecret() {
        return "secret_" + UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Generate random verification token
     */
    private String generateVerificationToken() {
        return "verify_" + UUID.randomUUID().toString().replace("-", "");
    }
}