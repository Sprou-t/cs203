package app.features.tariffs.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "hts_codes", uniqueConstraints = {
        @UniqueConstraint(name = "uq_hts_country", columnNames = { "hts_code", "country_code" })
}, indexes = {
        @Index(name = "idx_hts_country", columnList = "country_code")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HtsCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hts_code_id")
    private Long id;

    @Column(name = "hts_code", nullable = false, length = 20)
    private String htsCode;

    @Column(name = "brief_description", columnDefinition = "TEXT")
    private String briefDescription;

    @Column(name = "country_code", nullable = false, length = 3)
    private String countryCode; // String to match "USA", "CHN", etc.

    @Column(name = "quantity_1_code", length = 10)
    private String quantity1Code;

    @Column(name = "quantity_2_code", length = 10)
    private String quantity2Code;
}
