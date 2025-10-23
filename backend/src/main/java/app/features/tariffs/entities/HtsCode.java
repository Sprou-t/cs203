package app.features.tariffs.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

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

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "effective_from", nullable = false)
    private LocalDateTime effectiveFrom;

    @Column(name = "effective_to")
    private LocalDateTime effectiveTo;
}
