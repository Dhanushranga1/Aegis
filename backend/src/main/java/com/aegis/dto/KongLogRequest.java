package com.aegis.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO representing the payload sent by Kong Gateway's HTTP log plugin.
 *
 * <p>Kong sends a JSON object with nested {@code request} and {@code response} objects
 * along with connection metadata. Unknown fields are ignored to remain compatible with
 * different Kong versions that may include additional fields.</p>
 *
 * <p>Example Kong payload:</p>
 * <pre>{@code
 * {
 *   "request": { "method": "GET", "uri": "/api/users/123", "headers": {...} },
 *   "response": { "status": 200, "body": "{...}" },
 *   "client_ip": "172.19.0.1",
 *   "started_at": 1709251200000
 * }
 * }</pre>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class KongLogRequest {

    /** Nested object containing HTTP request details from Kong. */
    private RequestDetails request;

    /** Nested object containing HTTP response details from Kong. */
    private ResponseDetails response;

    /** Client IP address as seen by Kong. */
    @JsonProperty("client_ip")
    private String clientIp;

    /**
     * Unix timestamp (milliseconds) when Kong started processing the request.
     * Used to set the {@code timestamp} field on the stored {@link com.aegis.model.TrafficLog}.
     */
    @JsonProperty("started_at")
    private Long startedAt;

    /**
     * Nested DTO for HTTP request details within the Kong log payload.
     */
    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RequestDetails {

        /** HTTP method, e.g. GET, POST, PUT, DELETE. */
        private String method;

        /** Full request URI, e.g. /api/users/123?page=1. */
        private String uri;

        /** Raw request body (for POST/PUT/PATCH requests). May be null. */
        private String body;
    }

    /**
     * Nested DTO for HTTP response details within the Kong log payload.
     */
    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ResponseDetails {

        /** HTTP response status code, e.g. 200, 201, 404. */
        private Integer status;

        /** Raw response body returned by the upstream service. May be null. */
        private String body;
    }
}
