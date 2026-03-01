package com.aegis.controller;

import com.aegis.dto.KongLogRequest;
import com.aegis.dto.TrafficIngestionResponse;
import com.aegis.model.TrafficLog;
import com.aegis.service.TrafficIngestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for receiving Kong Gateway HTTP log plugin payloads.
 *
 * <p>This endpoint is the entry point for all traffic data flowing into Aegis.
 * It is intentionally unauthenticated because it receives traffic from Kong within
 * the internal Docker network — not from end users.</p>
 *
 * <p>Endpoint: {@code POST /api/traffic}</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/traffic")
@Slf4j
public class TrafficController {

    @Autowired
    private TrafficIngestionService trafficIngestionService;

    /**
     * Receives and ingests a single Kong HTTP log entry.
     *
     * <p>Returns quickly to avoid delaying Kong's log pipeline. Heavy processing
     * (reconciliation, sample capture) happens asynchronously.</p>
     *
     * @param request the Kong HTTP log plugin payload
     * @return 200 OK with the ID of the stored traffic log
     */
    @PostMapping
    public ResponseEntity<TrafficIngestionResponse> ingestTraffic(@RequestBody KongLogRequest request) {
        log.debug("Received Kong traffic log: {} {}",
                request.getRequest() != null ? request.getRequest().getMethod() : "?",
                request.getRequest() != null ? request.getRequest().getUri() : "?");

        TrafficLog saved = trafficIngestionService.ingest(request);
        return ResponseEntity.ok(new TrafficIngestionResponse("received", saved.getId()));
    }
}
