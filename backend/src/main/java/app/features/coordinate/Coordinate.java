package app.features.coordinate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import app.features.tariffs.entities.Country;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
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
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "country")
@EqualsAndHashCode(exclude = "country")
public class Coordinate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_id", referencedColumnName = "country_id", nullable = false, unique = true)
    @JsonIgnore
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