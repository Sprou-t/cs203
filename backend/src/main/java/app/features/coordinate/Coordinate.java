package app.features.coordinate;

import app.features.tariffs.entities.Country;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * Entity representing geographical coordinates of countries.
 * Stores country coordinates to avoid frequent API calls.
 */
@Entity
@Table(name = "coordinates", indexes = {
        @Index(name = "idx_coordinates_country_id", columnList = "country_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Coordinate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_id", referencedColumnName = "country_id", nullable = false, unique = true)
    private Country country;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    public Coordinate(Country country, double latitude, double longitude) {
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}