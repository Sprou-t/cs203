package app.features.tariffs.repositories;

import app.features.tariffs.entities.HsCode;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


// // These methods are automatically available:
// save(hsCode) - Insert or update
// findById(1L) 
// findAll() 
// deleteById(1L) 
// count() 
// existsById(1L) - Check if ID exists

@Repository // Spring: marks this as a data access component
// JPA needs to know <1. Entity working on, 2. Primary key type>
public interface HsCodeRepository extends JpaRepository<HsCode, Long> {
    // Spring can generate SQL from method names using patterns
    // Method name pattern: findBy + Field + Condition

    Optional<HsCode> findByHsCode(String hsCode); // Find by HS code
    
    boolean existsByHsCode(String hsCode); // Check if HS code exists
    

    List<HsCode> findByHsCodeStartingWith(String prefix);

    // Create Custom queries for complex searches

    @Query("SELECT h FROM HsCode h WHERE h.description LIKE CONCAT('%', :keyword, '%')")
    List<HsCode> findByDescriptionContaining(@Param("keyword") String keyword);

    // For HTS suggestion system
    @Query("SELECT h FROM HsCode h WHERE LOWER(h.description) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY h.hsCode")
    List<HsCode> findByDescriptionContainingIgnoreCase(@Param("keyword") String keyword);
}
