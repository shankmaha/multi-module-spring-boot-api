package com.example.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Microsoft Graph User DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Microsoft Graph user information")
public class GraphUserDto {

    @Schema(description = "Microsoft Graph User ID", example = "12345678-1234-1234-1234-123456789012")
    private String id;

    @Schema(description = "Display name", example = "John Doe")
    private String displayName;

    @Schema(description = "Given name (first name)", example = "John")
    private String givenName;

    @Schema(description = "Surname (last name)", example = "Doe")
    private String surname;

    @Schema(description = "User principal name", example = "john.doe@company.com")
    private String userPrincipalName;

    @Schema(description = "Email address", example = "john.doe@company.com")
    private String mail;

    @Schema(description = "Mobile phone", example = "+1234567890")
    private String mobilePhone;

    @Schema(description = "Office location", example = "Building 1, Floor 3")
    private String officeLocation;

    @Schema(description = "Preferred language", example = "en-US")
    private String preferredLanguage;

    @Schema(description = "Job title", example = "Software Engineer")
    private String jobTitle;

    @Schema(description = "Department", example = "Engineering")
    private String department;

    @Schema(description = "Company name", example = "ABC Corporation")
    private String companyName;
}