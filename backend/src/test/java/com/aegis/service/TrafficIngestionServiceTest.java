package com.aegis.service;

import com.aegis.dto.KongLogRequest;
import com.aegis.model.TrafficLog;
import com.aegis.repository.TrafficLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link TrafficIngestionService}.
 *
 * <p>Focuses on path normalization logic, which is the critical transformation
 * enabling traffic matching against OpenAPI spec path patterns.</p>
 */
@ExtendWith(MockitoExtension.class)
class TrafficIngestionServiceTest {

    @InjectMocks
    private TrafficIngestionService service;

    @Mock
    private TrafficLogRepository trafficLogRepository;

    @Mock
    private ReconciliationService reconciliationService;

    @Mock
    private SampleCaptureService sampleCaptureService;

    @Test
    void normalizePath_numericId_shouldBeReplaced() {
        assertThat(service.normalizePath("/users/123")).isEqualTo("/users/{id}");
    }

    @Test
    void normalizePath_multipleNumericIds_allShouldBeReplaced() {
        assertThat(service.normalizePath("/users/123/orders/456")).isEqualTo("/users/{id}/orders/{id}");
    }

    @Test
    void normalizePath_uuid_shouldBeReplaced() {
        String path = "/orders/a1b2c3d4-e5f6-7890-abcd-ef1234567890";
        assertThat(service.normalizePath(path)).isEqualTo("/orders/{id}");
    }

    @Test
    void normalizePath_mixedUuidAndNumeric_allShouldBeReplaced() {
        String path = "/users/a1b2c3d4-e5f6-7890-abcd-ef1234567890/items/42";
        assertThat(service.normalizePath(path)).isEqualTo("/users/{id}/items/{id}");
    }

    @Test
    void normalizePath_noIds_shouldRemainUnchanged() {
        assertThat(service.normalizePath("/api/users")).isEqualTo("/api/users");
    }

    @Test
    void normalizePath_withQueryString_queryStringShouldBeStripped() {
        assertThat(service.normalizePath("/users/123?page=1&size=20")).isEqualTo("/users/{id}");
    }

    @Test
    void normalizePath_null_shouldReturnNull() {
        assertThat(service.normalizePath(null)).isNull();
    }

    @Test
    void normalizePath_trailingNumericId_shouldBeReplaced() {
        assertThat(service.normalizePath("/products/9999")).isEqualTo("/products/{id}");
    }

    @Test
    void ingest_validRequest_shouldPersistTrafficLog() {
        when(trafficLogRepository.save(any())).thenAnswer(inv -> {
            TrafficLog log = inv.getArgument(0);
            log.setId(1L);
            return log;
        });

        KongLogRequest request = new KongLogRequest();
        KongLogRequest.RequestDetails reqDetails = new KongLogRequest.RequestDetails();
        reqDetails.setMethod("GET");
        reqDetails.setUri("/api/users/123");
        request.setRequest(reqDetails);

        KongLogRequest.ResponseDetails resDetails = new KongLogRequest.ResponseDetails();
        resDetails.setStatus(200);
        request.setResponse(resDetails);
        request.setClientIp("127.0.0.1");
        request.setStartedAt(System.currentTimeMillis());

        TrafficLog result = service.ingest(request);

        assertThat(result.getMethod()).isEqualTo("GET");
        assertThat(result.getPath()).isEqualTo("/api/users/123");
        assertThat(result.getNormalizedPath()).isEqualTo("/api/users/{id}");
        assertThat(result.getStatusCode()).isEqualTo(200);
    }
}
