package app.features.tariffs;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HsCodeRepository extends JpaRepository<HsCode, Long> {
    Optional<HsCode> findByCodeValue(String codeValue);
}
