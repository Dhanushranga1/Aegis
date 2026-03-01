package com.aegis.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for the login endpoint.
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
public class AuthRequest {

    /** Username of the dashboard user. */
    private String username;

    /** Plaintext password (transmitted over HTTPS only). */
    private String password;
}
