package com.example.userservice.controller;

import com.example.common.response.ApiResponse;
import com.example.common.security.JwtTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication Controller for JWT token generation
 * Provides token-based authentication for Swagger API documentation access
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "JWT token generation for API access")
public class AuthController {

    private final JwtTokenUtil jwtTokenUtil;

    /**
     * Login and get JWT token
     */
    @PostMapping("/login")
    @Operation(
            summary = "Login and get JWT token",
            description = "Generate JWT token for API authentication. Use this token in Swagger 'Authorize' button."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Token generated successfully",
                    content = @Content(schema = @Schema(implementation = TokenResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Invalid credentials"
            )
    })
    public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {

        // Simple authentication (In production, use proper authentication service)
        // For demo: username=admin, password=admin123
        if ("admin".equals(request.getUsername()) && "admin123".equals(request.getPassword())) {
            String token = jwtTokenUtil.generateToken(request.getUsername());

            TokenResponse response = new TokenResponse(
                    token,
                    "Bearer",
                    jwtTokenUtil.extractExpiration(token).getTime(),
                    request.getUsername()
            );

            return ResponseEntity.ok(
                    ApiResponse.success(response, "Login successful")
            );
        }

        return ResponseEntity.status(401).body(
                ApiResponse.error("Invalid credentials", "INVALID_CREDENTIALS")
        );
    }

    /**
     * Validate token
     */
    @PostMapping("/validate")
    @Operation(
            summary = "Validate JWT token",
            description = "Check if the provided token is valid"
    )
    public ResponseEntity<ApiResponse<Boolean>> validateToken(@RequestBody TokenValidationRequest request) {
        try {
            String username = jwtTokenUtil.extractUsername(request.getToken());
            Boolean isValid = jwtTokenUtil.validateToken(request.getToken(), username);

            return ResponseEntity.ok(
                    ApiResponse.success(isValid, "Token validation completed")
            );
        } catch (Exception e) {
            return ResponseEntity.ok(
                    ApiResponse.success(false, "Invalid token")
            );
        }
    }

    /**
     * Login Request DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Login credentials")
    public static class LoginRequest {

        @NotBlank(message = "Username is required")
        @Schema(description = "Username", example = "admin", required = true)
        private String username;

        @NotBlank(message = "Password is required")
        @Schema(description = "Password", example = "admin123", required = true)
        private String password;
    }

    /**
     * Token Response DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "JWT token response")
    public static class TokenResponse {

        @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        private String accessToken;

        @Schema(description = "Token type", example = "Bearer")
        private String tokenType;

        @Schema(description = "Token expiration timestamp", example = "1704067200000")
        private Long expiresAt;

        @Schema(description = "Username", example = "admin")
        private String username;
    }

    /**
     * Token Validation Request DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Token validation request")
    public static class TokenValidationRequest {

        @NotBlank(message = "Token is required")
        @Schema(description = "JWT token to validate", required = true)
        private String token;
    }
}