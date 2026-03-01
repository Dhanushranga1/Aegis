package com.aegis.repository;

import com.aegis.model.PendingSpec;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link PendingSpec} entities.
 *
 * <p>Provides queries for retrieving generated spec fragments that are awaiting
 * user review and approval before being merged into the active OpenAPI specification.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Repository
public interface PendingSpecRepository extends JpaRepository<PendingSpec, Long> {

    /**
     * Returns all pending specs that have not yet been approved by the user.
     *
     * @return list of unapproved pending spec records
     */
    List<PendingSpec> findByApprovedFalse();

    /**
     * Returns all pending specs associated with a given shadow API.
     * A shadow API may have multiple pending specs if the user generated more than one.
     *
     * @param shadowApiId the ID of the shadow API
     * @return list of pending specs for that shadow API
     */
    List<PendingSpec> findByShadowApiId(Long shadowApiId);
}
