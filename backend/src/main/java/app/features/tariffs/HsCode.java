package app.features.tariffs;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "hs_codes", indexes = {
        @Index(name = "idx_hs_code_value", columnList = "code_value", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HsCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hs_code_id")
    private Long id;

    @Column(name = "code_value", nullable = false, length = 20, unique = true)
    private String codeValue;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
}
