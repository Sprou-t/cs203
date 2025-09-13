package app.features.tariffs.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "agreements", uniqueConstraints = {
        @UniqueConstraint(name = "uq_agreement_countries", columnNames = { "agreement", "import_country_id",
                "export_country_id" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Agreement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "agreement_id")
    private Long id;

    @Column(name = "agreement", nullable = false, length = 255)
    private String agreement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "import_country_id", nullable = false)
    private Country importCountry;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "export_country_id", nullable = false)
    private Country exportCountry;
}
