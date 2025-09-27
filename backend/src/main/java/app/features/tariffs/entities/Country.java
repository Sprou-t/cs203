package app.features.tariffs.entities;

import app.features.coordinate.Coordinate;
import jakarta.persistence.*;
import lombok.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "countries", indexes = {
        @Index(name = "idx_countries_iso3", columnList = "iso3", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "country_id")
    private Long id;

    @Column(name = "iso3", nullable = false, length = 3, unique = true)
    private String iso3;

    @Column(name = "country", nullable = false, length = 120)
    private String name;

    @OneToOne(mappedBy = "country", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = true)
    @JsonIgnore
    private Coordinate coordinate;
}
