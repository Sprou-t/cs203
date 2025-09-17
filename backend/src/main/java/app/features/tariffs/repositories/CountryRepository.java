package app.features.tariffs.repositories;

import app.features.tariffs.entities.Country;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {
    Optional<Country> findByIso3(String iso3);
    List<Country> findAllByOrderByNameAsc();
}
