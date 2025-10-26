package app.features.tariffs.entities;

import app.features.coordinate.Coordinate;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "countries", indexes = {
        @Index(name = "idx_countries_iso3", columnList = "iso3", unique = true)
})
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "country_id")
    private Long id;

    @Column(name = "iso3", nullable = false, length = 3, unique = true)
    private String iso3;

    @Column(name = "country", nullable = false, length = 120)
    private String country;

    @OneToOne(mappedBy = "country", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = true)
    @JsonIgnore
    private Coordinate coordinate;

    // Default constructor
    public Country() {}

    // Constructor with all fields
    public Country(Long id, String iso3, String country, Coordinate coordinate) {
        this.id = id;
        this.iso3 = iso3;
        this.country = country;
        this.coordinate = coordinate;
    }

    // Getters
    public Long getId() { return id; }
    public String getIso3() { return iso3; }
    public String getCountry() { return country; }
    public Coordinate getCoordinate() { return coordinate; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setIso3(String iso3) { this.iso3 = iso3; }
    public void setCountry(String country) { this.country = country; }
    public void setCoordinate(Coordinate coordinate) { this.coordinate = coordinate; }

    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Country country = new Country();

        public Builder id(Long id) { country.setId(id); return this; }
        public Builder iso3(String iso3) { country.setIso3(iso3); return this; }
        public Builder country(String country) { this.country.setCountry(country); return this; }
        public Builder coordinate(Coordinate coordinate) { country.setCoordinate(coordinate); return this; }

        public Country build() {
            return country;
        }
    }
}
