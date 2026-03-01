package com.aegis.controller;

import com.aegis.dto.SpecUploadResponse;
import com.aegis.service.SpecParserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for uploading and managing OpenAPI specifications.
 *
 * <p>Endpoint: {@code POST /api/specs}</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/specs")
@Slf4j
public class SpecController {

    @Autowired
    private SpecParserService specParserService;

    /**
     * Accepts an OpenAPI 3.0 specification file upload and stores all discovered endpoints.
     *
     * <p>Requires JWT authentication. The file may be YAML or JSON and must conform to
     * the OpenAPI 3.0 specification format.</p>
     *
     * @param file    the OpenAPI YAML or JSON file
     * @param name    human-readable name for the specification
     * @param version version label for the specification (e.g. v1, 2.0)
     * @return 200 OK with upload summary including endpoint count
     */
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<SpecUploadResponse> uploadSpec(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name,
            @RequestParam("version") String version) {

        log.info("Spec upload request: name='{}', version='{}', file='{}'",
                name, version, file.getOriginalFilename());

        SpecUploadResponse response = specParserService.parseAndStore(name, version, file);
        return ResponseEntity.ok(response);
    }
}
