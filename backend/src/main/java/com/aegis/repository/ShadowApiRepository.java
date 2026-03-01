package com.aegis.repository;

import com.aegis.model.ShadowApi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link ShadowApi} entities.
 *
 * <p>Provides queries for retrieving unresolved shadow API alerts and for
 * looking up existing shadow API records by method+path during the upsert
 * operation in the reconciliation engine.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Repository
public interface ShadowApiRepository extends JpaRepository<ShadowApi, Long> {

    /**
     * Returns all shadow APIs that have not yet been resolved.
     * Used by the dashboard to display active alerts.
     *
     * @return list of unresolved shadow API records
     */
    List<ShadowApi> findByResolvedFalse();

    /**
     * Finds a shadow API by its normalized method and path.
     * Used during reconciliation to upsert (create or update) shadow API records.
     *
     * @param method the HTTP method (e.g. GET, POST)
     * @param path   the normalized path (e.g. /api/internal/debug)
     * @return an {@link Optional} containing the shadow API if it already exists
     */
    Optional<ShadowApi> findByMethodAndPath(String method, String path);

    /**
     * Returns the count of unresolved shadow APIs.
     * Used by the dashboard summary endpoint.
     *
     * @return number of unresolved shadow API alerts
     */
    long countByResolvedFalse();
}
