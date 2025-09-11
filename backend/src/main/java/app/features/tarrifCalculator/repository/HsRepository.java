package app.features.tarrifCalculator.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import app.features.tarrifCalculator.entity.HsCode;

// // These methods are automatically available:
// save(hsCode) - Insert or update
// findById(1L) 
// findAll() 
// deleteById(1L) 
// count() 
// existsById(1L) - Check if ID exists

@Repository // Spring: marks this as a data access component
// JPA needs to know <1. Entity working on, 2. Primary key type>
public interface HsRepository extends JpaRepository<HsCode, Long> {
    // Spring can generate SQL from method names using patterns
    // Method name pattern: findBy + Field + Condition

    Optional<HsCode> findByHsCode(String hsCode); // Find by HS code
    
    boolean existsByHsCode(String hsCode); // Check if HS code exists
    

    List<HsCode> findByHsCodeStartingWith(String prefix);

    // Create Custom queries for complex searches

    @Query("SELECT h FROM HsCode h WHERE h.description LIKE %:keyword%")
    List<HsCode> findByDescriptionContaining(@Param("keyword") String keyword);
}
