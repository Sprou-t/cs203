package app.features.coordinate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import app.features.tariffs.entities.Country;

import java.util.Optional;

/**
 * Repository for Coordinate entities.
 * Provides methods to find country coordinates by country name.
 */
@Repository
public interface CoordinateRepository extends JpaRepository<Coordinate, Long> {
    Optional<Coordinate> findByCountry(Country country);

    // Find coordinate by country's ISO3 code
    @Query("SELECT c FROM Coordinate c WHERE c.country.iso3 = :iso3")
    Optional<Coordinate> findByCountry_Iso3(String iso3);
    
    // Find coordinate by country id
    @Query("SELECT c FROM Coordinate c WHERE c.country.id = :countryId")
    Optional<Coordinate> findByCountryId(Long countryId);
}
