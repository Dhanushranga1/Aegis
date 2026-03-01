package com.aegis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Response DTO returned after successfully ingesting a Kong traffic log.
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Data
@AllArgsConstructor
public class TrafficIngestionResponse {

    /** Fixed status string confirming the log was received. */
    private String status;

    /** The database ID assigned to the persisted traffic log. */
    private Long id;
}
