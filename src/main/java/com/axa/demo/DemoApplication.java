package com.axa.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * D3b Security Pipeline Demo (DELIBERATELY VULNERABLE).
 *
 * This application is intentionally insecure to demonstrate the CI/CD security pipeline.
 * See the 'fixed' branch for the corrected version.
 */
@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
