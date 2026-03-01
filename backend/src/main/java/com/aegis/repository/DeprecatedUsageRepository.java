package com.aegis.repository;

import com.aegis.model.DeprecatedUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link DeprecatedUsage} entities.
 *
 * <p>Provides aggregation queries for the deprecated-usage dashboard view,
 * showing which deprecated endpoints are being called and how frequently.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Repository
public interface DeprecatedUsageRepository extends JpaRepository<DeprecatedUsage, Long> {

    /**
     * Returns the total count of deprecated endpoint usage records.
     * Used by the dashboard summary endpoint.
     *
     * @return total deprecated usage event count
     */
    @Query("SELECT COUNT(d) FROM DeprecatedUsage d")
    long countAll();
}
