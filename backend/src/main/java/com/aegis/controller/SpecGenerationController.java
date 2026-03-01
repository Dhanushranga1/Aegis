package com.aegis.controller;

import com.aegis.dto.PendingSpecResponse;
import com.aegis.model.PendingSpec;
import com.aegis.service.SpecGeneratorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for the auto-documentation feature.
 *
 * <p>Provides endpoints for generating OpenAPI spec fragments from captured shadow API
 * traffic samples and for approving generated specs to merge them into the active specification.</p>
 *
 * <p>Endpoints:
 * <ul>
 *   <li>{@code POST /api/shadow-apis/{id}/generate-spec} — generate a spec fragment</li>
 *   <li>{@code POST /api/shadow-apis/pending/{id}/approve} — approve and resolve</li>
 * </ul>
 * </p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/shadow-apis")
@Slf4j
public class SpecGenerationController {

    @Autowired
    private SpecGeneratorService specGeneratorService;

    /**
     * Generates an OpenAPI 3.0 spec fragment for the given shadow API based on
     * captured traffic samples.
     *
     * <p>Requires at least one captured sample for the shadow API. If fewer than
     * 5 samples are available, the schema inference may produce a less accurate result.</p>
     *
     * @param id the ID of the shadow API to document
     * @return 200 OK with the generated {@link PendingSpecResponse}
     */
    @PostMapping("/{id}/generate-spec")
    public ResponseEntity<PendingSpecResponse> generateSpec(@PathVariable Long id) {
        log.info("Spec generation requested for shadow API id={}", id);
        PendingSpec pendingSpec = specGeneratorService.generateSpec(id);
        return ResponseEntity.ok(PendingSpecResponse.from(pendingSpec));
    }

    /**
     * Approves a pending spec, marking it as reviewed and the shadow API as resolved.
     *
     * @param id the ID of the pending spec to approve
     * @return 200 OK with the updated {@link PendingSpecResponse}
     */
    @PostMapping("/pending/{id}/approve")
    public ResponseEntity<PendingSpecResponse> approveSpec(@PathVariable Long id) {
        log.info("Spec approval requested for pending spec id={}", id);
        PendingSpec approved = specGeneratorService.approveSpec(id);
        return ResponseEntity.ok(PendingSpecResponse.from(approved));
    }
}
