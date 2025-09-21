package app.features.tariffs.repositories;

import app.features.coordinate.Coordinate;
import app.features.tariffs.entities.Country;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {
    Optional<Country> findByIso3(String iso3);
    Optional<String> findNameByIso3(String iso3);
    
    // Check if a country exists by ISO3 code without loading the entity
    boolean existsByIso3(String iso3);
    
    // Returns countries sorted alphabetically by ISO3 code
    List<Country> findAllByOrderByIso3Asc();
    
    // Query that explicitly avoids loading the coordinate relationship
    @Query("SELECT new Country(c.id, c.iso3, c.name, null) FROM Country c WHERE c.iso3 = :iso3")
    Optional<Country> findByIso3WithoutCoordinates(String iso3);
    
    // Query that explicitly avoids loading any coordinates, for listing countries
    @Query("SELECT new Country(c.id, c.iso3, c.name, null) FROM Country c ORDER BY c.iso3 ASC")
    List<Country> findAllByOrderByIso3AscWithoutCoordinates();
}
