package app.features.todos;

import java.time.LocalDateTime;

import jakarta.persistence.Column; // JPA: configures database column properties
import jakarta.persistence.Entity; // JPA: marks this class as a database entity (table)
import jakarta.persistence.GeneratedValue; // JPA: specifies how primary key values are generated
import jakarta.persistence.GenerationType; // JPA: defines generation strategy types
import jakarta.persistence.Id; // JPA: marks this field as the primary key
import jakarta.persistence.PrePersist; // JPA: callback before entity is persisted to database
import jakarta.persistence.PreUpdate; // JPA: callback before entity is updated in database
import jakarta.persistence.Table; // JPA: specifies the database table name
import jakarta.validation.constraints.NotBlank; // Validation: ensures string fields aren't empty/null
import lombok.AllArgsConstructor; // Lombok: generates constructor with all fields as parameters
import lombok.Data; // Lombok: generates getters, setters, toString, equals, hashCode
import lombok.NoArgsConstructor; // Lombok: generates no-argument constructor

@Entity // JPA: marks this class as a database entity (table)
@Table(name = "todos") // JPA: specifies the database table name
@Data // Lombok: generates getters, setters, toString, equals, hashCode automatically
@NoArgsConstructor // Lombok: generates default constructor (required by JPA)
@AllArgsConstructor // Lombok: generates constructor with all fields
public class Todo {

    @Id // JPA: marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // JPA: auto-generates ID values using database identity column
    private Long id;

    @NotBlank // Application Validation at request speed: ensures field has content (not null/empty/whitespace)
    @Column(nullable = false) // JPA validation at database speed: database column cannot be null
    private String title;

    @Column(columnDefinition = "TEXT") // JPA: maps to TEXT column type in database
    private String description;

    @Column(nullable = false) // JPA: database column cannot be null
    private Boolean completed = false;

    @Column(name = "created_at", nullable = false) // JPA: maps to 'created_at' column, cannot be null
    private LocalDateTime createdAt;

    @Column(name = "updated_at") // JPA: maps to 'updated_at' column
    private LocalDateTime updatedAt;

    @NotBlank // Validation: ensures field has content (not null/empty/whitespace)
    @Column(name = "clerk_user_id", nullable = false) // JPA: maps to 'clerk_user_id' column, cannot be null
    private String clerkUserId;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
