package app.features.tarrifCalculator.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import app.features.tarrifCalculator.entity.HsCode;

@Repository // Spring: marks this as a data access component
public interface HsRepository extends JpaRepository<HsCode, Long> {
    
    // Automatic query generation from method name
    Optional<HsCode> findByHsCode(String hsCode); // Find by HS code
    
    boolean existsByHsCode(String hsCode); // Check if HS code exists
    
    // Custom queries for complex searches
    @Query("SELECT h FROM HsCode h WHERE h.description LIKE %:keyword%")
    List<HsCode> findByDescriptionContaining(@Param("keyword") String keyword);
}
