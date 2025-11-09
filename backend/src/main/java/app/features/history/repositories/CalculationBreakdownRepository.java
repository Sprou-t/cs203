package app.features.history.repositories;

import app.features.history.entities.CalculationBreakdown;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for CalculationBreakdown entity.
 * Provides CRUD operations for calculation breakdowns.
 */
@Repository
public interface CalculationBreakdownRepository extends JpaRepository<CalculationBreakdown, Long> {

    /**
     * Find breakdown by scenario ID.
     *
     * @param scenarioId The scenario ID
     * @return Optional containing the breakdown if found
     */
    Optional<CalculationBreakdown> findByScenarioId(Long scenarioId);

    /**
     * Check if breakdown exists for a scenario.
     *
     * @param scenarioId The scenario ID
     * @return true if breakdown exists
     */
    boolean existsByScenarioId(Long scenarioId);

    /**
     * Delete breakdown by scenario ID.
     *
     * @param scenarioId The scenario ID
     */
    void deleteByScenarioId(Long scenarioId);
}
