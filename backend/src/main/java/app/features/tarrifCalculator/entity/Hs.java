package app.features.tarrifCalculator.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull; // Validation: ensures fields aren't null (not in Todo.java)
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "hs_codes") // JPA: custom table name specific to HS codes
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Hs {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "hs_code", nullable = false, unique = true, length = 10) // JPA: unique constraint and max length specific to HS codes
    @NotBlank(message = "HS code cannot be blank") // Custom validation message for HS codes. Will appear if user sends empty string to HTTP request
    private String hsCode;
    
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Description cannot be blank") // Custom validation message for descriptions. 
    private String description;
    
    @Column(name = "category", length = 100) // JPA: optional category field, max 100 chars
    private String category;
    
    @Column(name = "is_active", nullable = false) // JPA: boolean status field
    @NotNull 
    private Boolean isActive = true;
}
