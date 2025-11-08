package app.features.history.repositories;

import app.features.history.entities.CalculationScenario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for CalculationScenario entity.
 * Provides CRUD operations and custom queries for calculation scenarios.
 */
@Repository
public interface CalculationScenarioRepository extends JpaRepository<CalculationScenario, Long> {

    /**
     * Find all scenarios for a specific saved calculation.
     *
     * @param savedCalculationId The saved calculation ID
     * @return List of scenarios
     */
    List<CalculationScenario> findBySavedCalculationId(Long savedCalculationId);

    /**
     * Find the best scenario for a specific saved calculation.
     *
     * @param savedCalculationId The saved calculation ID
     * @return Optional containing the best scenario if found
     */
    Optional<CalculationScenario> findBySavedCalculationIdAndIsBestScenario(
            Long savedCalculationId,
            Boolean isBestScenario);

    /**
     * Get shipping method usage statistics for a user's calculations.
     * Returns shipping method and count, ordered by usage count.
     *
     * @param clerkUserId The Clerk user ID
     * @return List of [shippingMethod, count] pairs
     */
    @Query("SELECT s.shippingMethod, COUNT(s) as count " +
            "FROM CalculationScenario s " +
            "JOIN s.savedCalculation sc " +
            "WHERE sc.clerkUserId = :clerkUserId " +
            "AND s.isBestScenario = true " +
            "GROUP BY s.shippingMethod " +
            "ORDER BY COUNT(s) DESC")
    List<Object[]> findShippingMethodStatsByClerkUserId(@Param("clerkUserId") String clerkUserId);

    /**
     * Get top export countries by usage for a user.
     * Returns country details and usage count.
     *
     * @param clerkUserId The Clerk user ID
     * @return List of [country, iso3, count] tuples
     */
    @Query("SELECT c.country, c.iso3, COUNT(s) as count " +
            "FROM CalculationScenario s " +
            "JOIN s.exportCountry c " +
            "JOIN s.savedCalculation sc " +
            "WHERE sc.clerkUserId = :clerkUserId " +
            "GROUP BY c.id, c.country, c.iso3 " +
            "ORDER BY COUNT(s) DESC")
    List<Object[]> findTopExportCountriesByClerkUserId(@Param("clerkUserId") String clerkUserId);

    /**
     * Get average grand total by shipping method for a user.
     *
     * @param clerkUserId The Clerk user ID
     * @return List of [shippingMethod, avgCost] pairs
     */
    @Query("SELECT s.shippingMethod, AVG(s.grandTotal) " +
            "FROM CalculationScenario s " +
            "JOIN s.savedCalculation sc " +
            "WHERE sc.clerkUserId = :clerkUserId " +
            "GROUP BY s.shippingMethod " +
            "ORDER BY AVG(s.grandTotal)")
    List<Object[]> findAvgCostByShippingMethod(@Param("clerkUserId") String clerkUserId);

    /**
     * Count scenarios for a specific calculation.
     *
     * @param savedCalculationId The saved calculation ID
     * @return Count of scenarios
     */
    long countBySavedCalculationId(Long savedCalculationId);
}
