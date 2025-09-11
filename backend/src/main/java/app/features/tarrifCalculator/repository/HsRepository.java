package app.features.tarrifCalculator.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import app.features.tarrifCalculator.entity.Hs;

@Repository // Spring: marks this as a data access component
public interface HsRepository extends JpaRepository<Hs, Long> {
    
    // Automatic query generation from method name
    Optional<Hs> findByHsCode(String hsCode); // Find by HS code
    
    List<Hs> findByIsActiveTrue(); // Find all active HS codes
    
    List<Hs> findByIsActiveFalse(); // Find all inactive HS codes
    
    List<Hs> findByCategoryOrderByHsCodeAsc(String category); // Find by category, sorted by HS code
    
    boolean existsByHsCode(String hsCode); // Check if HS code exists
    
    // Custom queries for complex searches
    @Query("SELECT h FROM Hs h WHERE h.description LIKE %:keyword% AND h.isActive = true")
    List<Hs> findActiveByDescriptionContaining(@Param("keyword") String keyword);
    
    @Query("SELECT COUNT(h) FROM Hs h WHERE h.category = :category AND h.isActive = true")
    Long countActiveByCateory(@Param("category") String category);
}
