package com.aegis.repository;

import com.aegis.model.TrafficLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link TrafficLog} entities.
 *
 * <p>Provides standard persistence operations for Kong traffic log records.
 * Traffic logs are the primary input for the reconciliation engine.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Repository
public interface TrafficLogRepository extends JpaRepository<TrafficLog, Long> {

    /**
     * Returns the total number of traffic logs recorded in the system.
     * Used by the dashboard summary endpoint.
     *
     * @return total traffic log count
     */
    @Query("SELECT COUNT(t) FROM TrafficLog t")
    long countAll();
}
