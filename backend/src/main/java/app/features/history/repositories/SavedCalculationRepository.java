package app.features.history.repositories;

import app.features.history.entities.SavedCalculation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for SavedCalculation entity.
 * Provides CRUD operations and custom queries for calculation history.
 */
@Repository
public interface SavedCalculationRepository extends JpaRepository<SavedCalculation, Long> {

    /**
     * Find all calculations for a specific user, ordered by creation date (newest
     * first).
     *
     * @param clerkUserId The Clerk user ID
     * @return List of saved calculations
     */
    List<SavedCalculation> findByClerkUserIdOrderByCreatedAtDesc(String clerkUserId);

    /**
     * Find all calculations for a specific user with pagination.
     *
     * @param clerkUserId The Clerk user ID
     * @param pageable    Pagination parameters
     * @return Page of saved calculations
     */
    Page<SavedCalculation> findByClerkUserId(String clerkUserId, Pageable pageable);

    /**
     * Find a specific calculation by ID and user ID (for ownership verification).
     *
     * @param id          The calculation ID
     * @param clerkUserId The Clerk user ID
     * @return Optional containing the calculation if found and owned by user
     */
    Optional<SavedCalculation> findByIdAndClerkUserId(Long id, String clerkUserId);

    /**
     * Count total calculations for a specific user.
     *
     * @param clerkUserId The Clerk user ID
     * @return Count of calculations
     */
    long countByClerkUserId(String clerkUserId);

    /**
     * Find all calculations for a specific user and HTS code.
     *
     * @param clerkUserId The Clerk user ID
     * @param htsCode     The HTS code
     * @return List of calculations
     */
    List<SavedCalculation> findByClerkUserIdAndHtsCode(String clerkUserId, String htsCode);

    /**
     * Check if a calculation exists by ID and belongs to the specified user.
     *
     * @param id          The calculation ID
     * @param clerkUserId The Clerk user ID
     * @return true if exists and owned by user
     */
    boolean existsByIdAndClerkUserId(Long id, String clerkUserId);

    /**
     * Get sum of all grand totals from best scenarios for a user.
     * Used for dashboard "Total Duties Calculated" metric.
     *
     * @param clerkUserId The Clerk user ID
     * @return Sum of grand totals, or 0 if no calculations
     */
    @Query("SELECT COALESCE(SUM(s.grandTotal), 0) " +
            "FROM SavedCalculation sc " +
            "JOIN sc.scenarios s " +
            "WHERE sc.clerkUserId = :clerkUserId " +
            "AND s.isBestScenario = true")
    BigDecimal sumTotalDutiesByClerkUserId(@Param("clerkUserId") String clerkUserId);

    /**
     * Count unique export countries used in calculations for a user.
     * Used for dashboard "Countries" metric.
     *
     * @param clerkUserId The Clerk user ID
     * @return Count of unique export countries
     */
    @Query("SELECT COUNT(DISTINCT s.exportCountry.id) " +
            "FROM SavedCalculation sc " +
            "JOIN sc.scenarios s " +
            "WHERE sc.clerkUserId = :clerkUserId")
    long countDistinctExportCountriesByClerkUserId(@Param("clerkUserId") String clerkUserId);

    /**
     * Get recent calculations with their best scenario for activity feed.
     *
     * @param clerkUserId The Clerk user ID
     * @param pageable    Pagination parameters (use for limit)
     * @return List of recent calculations
     */
    @Query("SELECT DISTINCT sc " +
            "FROM SavedCalculation sc " +
            "LEFT JOIN FETCH sc.scenarios s " +
            "LEFT JOIN FETCH sc.importCountry " +
            "WHERE sc.clerkUserId = :clerkUserId " +
            "AND s.isBestScenario = true " +
            "ORDER BY sc.createdAt DESC")
    List<SavedCalculation> findRecentByClerkUserId(@Param("clerkUserId") String clerkUserId, Pageable pageable);

    /**
     * Get most frequently used HTS codes for a user.
     *
     * @param clerkUserId The Clerk user ID
     * @param pageable    Pagination parameters (use for limit)
     * @return List of HTS codes with usage count
     */
    @Query("SELECT sc.htsCode as htsCode, COUNT(sc) as count " +
            "FROM SavedCalculation sc " +
            "WHERE sc.clerkUserId = :clerkUserId " +
            "GROUP BY sc.htsCode " +
            "ORDER BY COUNT(sc) DESC")
    List<Object[]> findMostUsedHtsCodesByClerkUserId(@Param("clerkUserId") String clerkUserId, Pageable pageable);

    /**
     * Delete all calculations for a specific user (for testing/admin purposes).
     *
     * @param clerkUserId The Clerk user ID
     */
    void deleteByClerkUserId(String clerkUserId);

    /**
     * Count calculations created after a specific date for a user.
     * Used for percentage change calculations.
     *
     * @param clerkUserId The Clerk user ID
     * @param createdAt   The cutoff date
     * @return Count of calculations
     */
    long countByClerkUserIdAndCreatedAtAfter(String clerkUserId, java.time.LocalDateTime createdAt);

    /**
     * Count calculations created within a date range for a user.
     * Used for percentage change calculations (previous period).
     *
     * @param clerkUserId The Clerk user ID
     * @param startDate   Start of period
     * @param endDate     End of period
     * @return Count of calculations
     */
    long countByClerkUserIdAndCreatedAtBetween(String clerkUserId, 
                                                java.time.LocalDateTime startDate, 
                                                java.time.LocalDateTime endDate);

    /**
     * Sum total duties for calculations created after a specific date.
     * Used for percentage change calculations.
     *
     * @param clerkUserId The Clerk user ID
     * @param createdAt   The cutoff date
     * @return Sum of grand totals
     */
    @Query("SELECT COALESCE(SUM(s.grandTotal), 0) " +
            "FROM SavedCalculation sc " +
            "JOIN sc.scenarios s " +
            "WHERE sc.clerkUserId = :clerkUserId " +
            "AND sc.createdAt > :createdAt " +
            "AND s.isBestScenario = true")
    java.math.BigDecimal sumTotalDutiesByClerkUserIdAndCreatedAtAfter(
            @Param("clerkUserId") String clerkUserId, 
            @Param("createdAt") java.time.LocalDateTime createdAt);

    /**
     * Sum total duties for calculations created within a date range.
     * Used for percentage change calculations (previous period).
     *
     * @param clerkUserId The Clerk user ID
     * @param startDate   Start of period
     * @param endDate     End of period
     * @return Sum of grand totals
     */
    @Query("SELECT COALESCE(SUM(s.grandTotal), 0) " +
            "FROM SavedCalculation sc " +
            "JOIN sc.scenarios s " +
            "WHERE sc.clerkUserId = :clerkUserId " +
            "AND sc.createdAt BETWEEN :startDate AND :endDate " +
            "AND s.isBestScenario = true")
    java.math.BigDecimal sumTotalDutiesByClerkUserIdAndCreatedAtBetween(
            @Param("clerkUserId") String clerkUserId, 
            @Param("startDate") java.time.LocalDateTime startDate, 
            @Param("endDate") java.time.LocalDateTime endDate);

    /**
     * Count unique countries for calculations created after a specific date.
     *
     * @param clerkUserId The Clerk user ID
     * @param createdAt   The cutoff date
     * @return Count of unique export countries
     */
    @Query("SELECT COUNT(DISTINCT s.exportCountry.id) " +
            "FROM SavedCalculation sc " +
            "JOIN sc.scenarios s " +
            "WHERE sc.clerkUserId = :clerkUserId " +
            "AND sc.createdAt > :createdAt")
    long countDistinctExportCountriesByClerkUserIdAndCreatedAtAfter(
            @Param("clerkUserId") String clerkUserId, 
            @Param("createdAt") java.time.LocalDateTime createdAt);

    /**
     * Count unique countries for calculations created within a date range.
     *
     * @param clerkUserId The Clerk user ID
     * @param startDate   Start of period
     * @param endDate     End of period
     * @return Count of unique export countries
     */
    @Query("SELECT COUNT(DISTINCT s.exportCountry.id) " +
            "FROM SavedCalculation sc " +
            "JOIN sc.scenarios s " +
            "WHERE sc.clerkUserId = :clerkUserId " +
            "AND sc.createdAt BETWEEN :startDate AND :endDate")
    long countDistinctExportCountriesByClerkUserIdAndCreatedAtBetween(
            @Param("clerkUserId") String clerkUserId, 
            @Param("startDate") java.time.LocalDateTime startDate, 
            @Param("endDate") java.time.LocalDateTime endDate);
}
