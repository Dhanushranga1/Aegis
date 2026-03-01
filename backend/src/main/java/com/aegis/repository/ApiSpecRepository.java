package com.aegis.repository;

import com.aegis.model.ApiSpec;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link ApiSpec} entities.
 *
 * <p>Provides standard CRUD operations and queries for retrieving active
 * specifications used in the reconciliation engine.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Repository
public interface ApiSpecRepository extends JpaRepository<ApiSpec, Long> {

    /**
     * Returns all API specifications that are currently active.
     * Active specs are used by the reconciliation engine to validate traffic.
     *
     * @return list of active {@link ApiSpec} instances, empty if none exist
     */
    List<ApiSpec> findByIsActiveTrue();
}
