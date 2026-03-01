package com.aegis.service;

import com.aegis.model.Endpoint;
import com.aegis.model.ShadowApi;
import com.aegis.model.TrafficLog;
import com.aegis.repository.DeprecatedUsageRepository;
import com.aegis.repository.EndpointRepository;
import com.aegis.repository.ShadowApiRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ReconciliationService}.
 *
 * <p>Verifies the core detection logic: undocumented endpoints become shadow APIs,
 * deprecated endpoints generate usage records, and valid documented endpoints are ignored.</p>
 */
@ExtendWith(MockitoExtension.class)
class ReconciliationServiceTest {

    @InjectMocks
    private ReconciliationService reconciliationService;

    @Mock
    private EndpointRepository endpointRepository;

    @Mock
    private ShadowApiRepository shadowApiRepository;

    @Mock
    private DeprecatedUsageRepository deprecatedUsageRepository;

    @Mock
    private AlertService alertService;

    @Test
    void reconcile_undocumentedEndpoint_shouldCreateShadowApi() {
        TrafficLog log = buildTrafficLog("GET", "/api/internal/debug");
        when(endpointRepository.findActiveByMethodAndPath("GET", "/api/internal/debug"))
                .thenReturn(Collections.emptyList());
        when(shadowApiRepository.findByMethodAndPath("GET", "/api/internal/debug"))
                .thenReturn(Optional.empty());
        when(shadowApiRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        reconciliationService.reconcile(log);

        ArgumentCaptor<ShadowApi> captor = ArgumentCaptor.forClass(ShadowApi.class);
        verify(shadowApiRepository).save(captor.capture());
        ShadowApi saved = captor.getValue();

        assertThat(saved.getMethod()).isEqualTo("GET");
        assertThat(saved.getPath()).isEqualTo("/api/internal/debug");
        assertThat(saved.getSeverity()).isEqualTo("HIGH");
        assertThat(saved.isResolved()).isFalse();
        verify(alertService).broadcastShadowApi(any());
    }

    @Test
    void reconcile_existingShadowApi_shouldIncrementHitCount() {
        TrafficLog log = buildTrafficLog("POST", "/api/secret");
        ShadowApi existing = new ShadowApi();
        existing.setMethod("POST");
        existing.setPath("/api/secret");
        existing.setHitCount(3);
        existing.setFirstSeen(LocalDateTime.now().minusHours(1));
        existing.setLastSeen(LocalDateTime.now().minusMinutes(5));

        when(endpointRepository.findActiveByMethodAndPath("POST", "/api/secret"))
                .thenReturn(Collections.emptyList());
        when(shadowApiRepository.findByMethodAndPath("POST", "/api/secret"))
                .thenReturn(Optional.of(existing));
        when(shadowApiRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        reconciliationService.reconcile(log);

        verify(shadowApiRepository).save(existing);
        assertThat(existing.getHitCount()).isEqualTo(4);
        // No alert for subsequent hits — only for the first detection
        verify(alertService, never()).broadcastShadowApi(any());
    }

    @Test
    void reconcile_deprecatedEndpoint_shouldCreateDeprecatedUsageRecord() {
        TrafficLog log = buildTrafficLog("GET", "/api/v1/users");
        Endpoint deprecatedEndpoint = new Endpoint();
        deprecatedEndpoint.setMethod("GET");
        deprecatedEndpoint.setPath("/api/v1/users");
        deprecatedEndpoint.setDeprecated(true);

        when(endpointRepository.findActiveByMethodAndPath("GET", "/api/v1/users"))
                .thenReturn(List.of(deprecatedEndpoint));
        when(deprecatedUsageRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        reconciliationService.reconcile(log);

        verify(deprecatedUsageRepository).save(any());
        verify(alertService).broadcastDeprecatedUsage(deprecatedEndpoint);
        verify(shadowApiRepository, never()).save(any());
    }

    @Test
    void reconcile_validDocumentedEndpoint_shouldTakeNoAction() {
        TrafficLog log = buildTrafficLog("GET", "/api/v2/users");
        Endpoint validEndpoint = new Endpoint();
        validEndpoint.setMethod("GET");
        validEndpoint.setPath("/api/v2/users");
        validEndpoint.setDeprecated(false);

        when(endpointRepository.findActiveByMethodAndPath("GET", "/api/v2/users"))
                .thenReturn(List.of(validEndpoint));

        reconciliationService.reconcile(log);

        verify(shadowApiRepository, never()).save(any());
        verify(deprecatedUsageRepository, never()).save(any());
        verify(alertService, never()).broadcastShadowApi(any());
        verify(alertService, never()).broadcastDeprecatedUsage(any());
    }

    @Test
    void reconcile_nullNormalizedPath_shouldSkipReconciliation() {
        TrafficLog log = new TrafficLog();
        log.setId(99L);
        log.setMethod("GET");
        log.setPath("/anything");
        log.setNormalizedPath(null);
        log.setTimestamp(LocalDateTime.now());

        reconciliationService.reconcile(log);

        verify(endpointRepository, never()).findActiveByMethodAndPath(anyString(), anyString());
    }

    private TrafficLog buildTrafficLog(String method, String normalizedPath) {
        TrafficLog log = new TrafficLog();
        log.setId(1L);
        log.setMethod(method);
        log.setPath(normalizedPath);
        log.setNormalizedPath(normalizedPath);
        log.setStatusCode(200);
        log.setTimestamp(LocalDateTime.now());
        return log;
    }
}
