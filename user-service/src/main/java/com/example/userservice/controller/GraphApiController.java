package com.example.userservice.controller;

import com.example.common.response.ApiResponse;
import com.example.userservice.dto.EmailMessageDto;
import com.example.userservice.dto.GraphUserDto;
import com.example.userservice.service.GraphApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Microsoft Graph API operations
 */
@RestController
@RequestMapping("/api/graph")
@RequiredArgsConstructor
@Tag(name = "Microsoft Graph API", description = "Integration with Microsoft Graph for Office 365 operations")
@SecurityRequirement(name = "Bearer Authentication")
public class GraphApiController {

    private final GraphApiService graphApiService;

    /**
     * Get current user profile from Microsoft Graph
     */
    @GetMapping("/me")
    @Operation(
            summary = "Get current user profile",
            description = "Retrieves the current authenticated user's profile from Microsoft Graph"
    )
    public ResponseEntity<ApiResponse<GraphUserDto>> getCurrentUser() {
        GraphUserDto user = graphApiService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(user, "User profile retrieved successfully"));
    }

    /**
     * Get user by ID from Microsoft Graph
     */
    @GetMapping("/users/{userId}")
    @Operation(
            summary = "Get user by ID",
            description = "Retrieves a specific user's profile from Microsoft Graph"
    )
    public ResponseEntity<ApiResponse<GraphUserDto>> getUserById(
            @Parameter(description = "Microsoft Graph User ID")
            @PathVariable String userId) {

        GraphUserDto user = graphApiService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"));
    }

    /**
     * List all users in organization
     */
    @GetMapping("/users")
    @Operation(
            summary = "List organization users",
            description = "Retrieves list of all users in the organization from Microsoft Graph"
    )
    public ResponseEntity<ApiResponse<List<GraphUserDto>>> listUsers(
            @Parameter(description = "Maximum number of users to return")
            @RequestParam(defaultValue = "100") int top) {

        List<GraphUserDto> users = graphApiService.listUsers(top);
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    /**
     * Send email via Microsoft Graph
     */
    @PostMapping("/sendmail")
    @Operation(
            summary = "Send email",
            description = "Send an email using Microsoft Graph API"
    )
    public ResponseEntity<ApiResponse<String>> sendEmail(
            @Valid @RequestBody EmailMessageDto emailMessage) {

        graphApiService.sendEmail(emailMessage);
        return ResponseEntity.ok(ApiResponse.success("Email sent successfully"));
    }

    /**
     * Get user's calendar events
     */
    @GetMapping("/calendar/events")
    @Operation(
            summary = "Get calendar events",
            description = "Retrieves calendar events for the current user"
    )
    public ResponseEntity<ApiResponse<List<Object>>> getCalendarEvents(
            @Parameter(description = "Maximum number of events to return")
            @RequestParam(defaultValue = "10") int top) {

        List<Object> events = graphApiService.getCalendarEvents(top);
        return ResponseEntity.ok(ApiResponse.success(events, "Calendar events retrieved successfully"));
    }

    /**
     * Get user's OneDrive files
     */
    @GetMapping("/drive/files")
    @Operation(
            summary = "Get OneDrive files",
            description = "Retrieves files from user's OneDrive"
    )
    public ResponseEntity<ApiResponse<List<Object>>> getDriveFiles() {
        List<Object> files = graphApiService.getDriveFiles();
        return ResponseEntity.ok(ApiResponse.success(files, "Drive files retrieved successfully"));
    }

    /**
     * Search users by display name
     */
    @GetMapping("/users/search")
    @Operation(
            summary = "Search users",
            description = "Search users by display name in Microsoft Graph"
    )
    public ResponseEntity<ApiResponse<List<GraphUserDto>>> searchUsers(
            @Parameter(description = "Search query (display name)")
            @RequestParam String query) {

        List<GraphUserDto> users = graphApiService.searchUsers(query);
        return ResponseEntity.ok(ApiResponse.success(users, "Search completed successfully"));
    }
}