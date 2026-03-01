package com.aegis.service;

import com.aegis.dto.KongLogRequest;
import com.aegis.model.ShadowApi;
import com.aegis.model.ShadowApiSample;
import com.aegis.model.TrafficLog;
import com.aegis.repository.ShadowApiRepository;
import com.aegis.repository.ShadowApiSampleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service that automatically captures request/response samples from shadow API traffic.
 *
 * <p>Samples are used by the {@link SpecGeneratorService} to infer JSON schemas when
 * generating OpenAPI documentation for shadow APIs. Capture is limited to a configurable
 * maximum number of samples per shadow API (default: 5) to avoid unbounded storage growth.</p>
 *
 * <p>Capture runs asynchronously and only targets traffic that matches a known shadow API.
 * No samples are captured for documented or resolved shadow APIs.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Service
@Slf4j
public class SampleCaptureService {

    @Value("${aegis.samples.max-per-shadow-api:5}")
    private int maxSamplesPerShadowApi;

    @Autowired
    private ShadowApiRepository shadowApiRepository;

    @Autowired
    private ShadowApiSampleRepository sampleRepository;

    /**
     * Captures a request/response sample for the shadow API associated with the given traffic log.
     *
     * <p>A sample is captured only if:
     * <ul>
     *   <li>The traffic log's method+path matches a known shadow API</li>
     *   <li>The shadow API is not yet resolved</li>
     *   <li>Fewer than {@code aegis.samples.max-per-shadow-api} samples already exist</li>
     * </ul>
     * </p>
     *
     * @param trafficLog the persisted traffic log entry
     * @param request    the original Kong request payload containing request/response bodies
     */
    @Async
    @Transactional
    public void captureSampleIfNeeded(TrafficLog trafficLog, KongLogRequest request) {
        Optional<ShadowApi> shadowApiOpt = shadowApiRepository
                .findByMethodAndPath(trafficLog.getMethod(), trafficLog.getNormalizedPath());

        if (shadowApiOpt.isEmpty() || shadowApiOpt.get().isResolved()) {
            return;
        }

        ShadowApi shadowApi = shadowApiOpt.get();
        long existingSamples = sampleRepository.countByShadowApiId(shadowApi.getId());

        if (existingSamples >= maxSamplesPerShadowApi) {
            log.debug("Sample cap reached for shadow API id={} ({}/{})",
                    shadowApi.getId(), existingSamples, maxSamplesPerShadowApi);
            return;
        }

        ShadowApiSample sample = new ShadowApiSample();
        sample.setShadowApi(shadowApi);

        if (request.getRequest() != null) {
            sample.setRequestBody(request.getRequest().getBody());
        }
        if (request.getResponse() != null) {
            sample.setResponseBody(request.getResponse().getBody());
            sample.setResponseStatus(request.getResponse().getStatus());
        }

        sampleRepository.save(sample);
        log.debug("Captured sample {}/{} for shadow API id={}", existingSamples + 1,
                maxSamplesPerShadowApi, shadowApi.getId());
    }
}
