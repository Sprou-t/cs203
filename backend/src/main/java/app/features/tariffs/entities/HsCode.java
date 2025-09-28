package app.features.tariffs.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull; // Validation: ensures fields aren't null (not in Todo.java)
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "hs_codes") // JPA: custom table name specific to HS codes
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HsCode {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "hs_code", nullable = false, unique = true, length = 10) // JPA: unique constraint and max length specific to HS codes
    @NotBlank(message = "HS code cannot be blank") // Custom validation message for HS codes. Will appear if user sends empty string to HTTP request
    private String hsCode;
    
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Description cannot be blank") // Custom validation message for descriptions.
    private String description;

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
