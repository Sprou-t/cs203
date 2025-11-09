package app.features.history.repositories;

import app.features.history.entities.CalculationInputParams;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for CalculationInputParams entity.
 * Provides CRUD operations for calculation input parameters.
 */
@Repository
public interface CalculationInputParamsRepository extends JpaRepository<CalculationInputParams, Long> {

    /**
     * Find input parameters by saved calculation ID.
     *
     * @param savedCalculationId The saved calculation ID
     * @return Optional containing the input params if found
     */
    Optional<CalculationInputParams> findBySavedCalculationId(Long savedCalculationId);

    /**
     * Check if input parameters exist for a calculation.
     *
     * @param savedCalculationId The saved calculation ID
     * @return true if input params exist
     */
    boolean existsBySavedCalculationId(Long savedCalculationId);

    /**
     * Delete input parameters by saved calculation ID.
     *
     * @param savedCalculationId The saved calculation ID
     */
    void deleteBySavedCalculationId(Long savedCalculationId);
}
