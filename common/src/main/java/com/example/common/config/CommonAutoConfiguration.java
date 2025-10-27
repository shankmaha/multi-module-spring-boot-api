package com.example.common.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@AutoConfiguration
@ComponentScan(basePackages = "com.example.common")
public class CommonAutoConfiguration {
    // Enables auto-configuration for common module
}