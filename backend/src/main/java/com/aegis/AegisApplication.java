package com.aegis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Entry point for the Aegis Shadow API Discovery Platform.
 *
 * <p>Aegis monitors API gateway traffic (via Kong HTTP log plugin) and compares
 * it against registered OpenAPI specifications to detect undocumented (shadow)
 * endpoints and deprecated API usage in real time.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@SpringBootApplication
@EnableAsync
public class AegisApplication {

    /**
     * Main method — bootstraps the Spring application context.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(AegisApplication.class, args);
    }
}
