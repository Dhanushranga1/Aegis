package com.aegis.repository;

import com.aegis.model.Endpoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Endpoint} entities.
 *
 * <p>Provides custom queries for looking up endpoints by method and path,
 * which is the core operation performed during traffic reconciliation.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Repository
public interface EndpointRepository extends JpaRepository<Endpoint, Long> {

    /**
     * Finds all endpoints matching the given method and path across all active specifications.
     *
     * <p>This is the primary query used during reconciliation to determine whether
     * an incoming traffic log corresponds to a documented endpoint.</p>
     *
     * @param method the HTTP method (e.g. GET, POST), case-sensitive
     * @param path   the normalized path (e.g. /users/{id})
     * @return list of matching active endpoints, empty if the endpoint is undocumented
     */
    @Query("SELECT e FROM Endpoint e WHERE e.method = :method AND e.path = :path AND e.spec.isActive = true")
    List<Endpoint> findActiveByMethodAndPath(@Param("method") String method, @Param("path") String path);

    /**
     * Finds a single endpoint by method, path, and spec ID, used to avoid duplicate insertions.
     *
     * @param method the HTTP method
     * @param path   the path pattern
     * @param specId the ID of the owning specification
     * @return an {@link Optional} containing the endpoint if it exists
     */
    @Query("SELECT e FROM Endpoint e WHERE e.method = :method AND e.path = :path AND e.spec.id = :specId")
    Optional<Endpoint> findByMethodAndPathAndSpecId(
            @Param("method") String method,
            @Param("path") String path,
            @Param("specId") Long specId);

    /**
     * Returns all endpoints belonging to a given specification.
     *
     * @param specId the ID of the specification
     * @return list of endpoints in that specification
     */
    List<Endpoint> findBySpecId(Long specId);
}
