package com.aegis.repository;

import com.aegis.model.ShadowApiSample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link ShadowApiSample} entities.
 *
 * <p>Provides queries for retrieving and counting samples captured from shadow API traffic.
 * Used by the {@code SampleCaptureService} to enforce the per-shadow-API sample cap and by
 * the {@code SpecGeneratorService} to retrieve samples for schema inference.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Repository
public interface ShadowApiSampleRepository extends JpaRepository<ShadowApiSample, Long> {

    /**
     * Returns all samples captured for a specific shadow API, ordered by capture time.
     *
     * @param shadowApiId the ID of the shadow API
     * @return list of samples, empty if none have been captured yet
     */
    List<ShadowApiSample> findByShadowApiIdOrderByCapturedAtAsc(Long shadowApiId);

    /**
     * Returns up to {@code limit} samples for a shadow API, ordered by capture time ascending.
     * Used by the schema inferrer to avoid loading more samples than needed.
     *
     * @param shadowApiId the ID of the shadow API
     * @param limit       maximum number of samples to return
     * @return list of samples capped at the given limit
     */
    @Query("SELECT s FROM ShadowApiSample s WHERE s.shadowApi.id = :shadowApiId ORDER BY s.capturedAt ASC LIMIT :limit")
    List<ShadowApiSample> findByShadowApiIdLimit(@Param("shadowApiId") Long shadowApiId, @Param("limit") int limit);

    /**
     * Counts how many samples have been captured for a given shadow API.
     * Used to enforce the maximum sample cap before capturing new ones.
     *
     * @param shadowApiId the ID of the shadow API
     * @return number of captured samples
     */
    long countByShadowApiId(Long shadowApiId);
}
