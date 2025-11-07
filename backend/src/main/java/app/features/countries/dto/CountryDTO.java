package app.features.countries.dto;

import app.features.coordinate.Coordinate;
import app.features.coordinate.CoordinateDTO;
import app.features.tariffs.entities.Country;
import lombok.Data;

@Data
public class CountryDTO {
    private Long id;
    private String name;
    private String iso3;
    private CoordinateDTO coordinate;

    public static CountryDTO fromEntity(Country country) {
        CountryDTO dto = new CountryDTO();
        dto.setId(country.getId());
        dto.setName(country.getCountry());
        dto.setIso3(country.getIso3());
        Coordinate coord = country.getCoordinate();
        if (coord != null) {
            dto.setCoordinate(CoordinateDTO.fromEntity(coord));
        }
        return dto;
    }

    // Add an overloaded static method that doesn't include coordinates
    public static CountryDTO fromEntityWithoutCoordinates(Country country) {
        CountryDTO dto = new CountryDTO();
        dto.setId(country.getId());
        dto.setName(country.getCountry());
        dto.setIso3(country.getIso3());
        // Deliberately not setting coordinates
        return dto;
    }
}
