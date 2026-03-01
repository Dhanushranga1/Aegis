package com.aegis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Response DTO for the login endpoint containing the JWT access token.
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Data
@AllArgsConstructor
public class AuthResponse {

    /** JWT Bearer token to include in subsequent API requests. */
    private String token;

    /** Username of the authenticated user. */
    private String username;
}
