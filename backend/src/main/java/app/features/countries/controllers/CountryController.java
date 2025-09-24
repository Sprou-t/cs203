package app.features.countries.controllers;

import app.features.countries.dto.CountryDTO;
import app.features.tariffs.entities.Country;
import app.features.tariffs.repositories.CountryRepository;
import app.utilities.constants.ApiConstants;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping(ApiConstants.BASE_PATH + "/countries")
@CrossOrigin(origins = "http://localhost:3000") // Allow frontend calls
public class CountryController {

    private final CountryRepository countryRepository;

    public CountryController(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @GetMapping
    public List<CountryDTO> getAllCountries() {
        // Use the new method that explicitly avoids loading coordinates
        return countryRepository.findAllByOrderByIso3AscWithoutCoordinates().stream()
                .map(CountryDTO::fromEntityWithoutCoordinates)
                .collect(Collectors.toList());
    }

    @GetMapping("/{iso3}")
    public CountryDTO getCountryByIso3(@PathVariable String iso3) {
        // Use the new method that explicitly avoids loading coordinates
        return countryRepository.findByIso3WithoutCoordinates(iso3)
                .map(CountryDTO::fromEntityWithoutCoordinates)
                .orElse(null);
    }

    @GetMapping("/{iso3}/with-coordinates")
    public CountryDTO getCountryByIso3WithCoordinates(@PathVariable String iso3) {
        return countryRepository.findByIso3(iso3)
                .map(CountryDTO::fromEntity)
                .orElse(null);
    }
    
}