package app.features.tariffs.repositories;

import app.features.tariffs.entities.AgreementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgreementTypeRepository extends JpaRepository<AgreementType, Long> {
    
    Optional<AgreementType> findByAgreementType(String agreementType);
    
    List<AgreementType> findByAgreementTypeContainingIgnoreCase(String agreementType);
    
    @Query("SELECT at FROM AgreementType at WHERE LOWER(at.agreementType) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<AgreementType> findByAgreementTypeSearch(@Param("search") String search);
    
    boolean existsByAgreementType(String agreementType);
}
