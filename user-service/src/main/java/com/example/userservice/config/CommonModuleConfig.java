package com.example.userservice.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration to explicitly enable common module components
 */
@Configuration
@ComponentScan(basePackages = {
        "com.example.common.security",
        "com.example.common.config",
        "com.example.common.exception"
})
public class CommonModuleConfig {
    // This ensures common module beans are scanned and available
}