package app.features.roles.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for role application submission
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleApplicationRequest {
    
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;
    
    @NotBlank(message = "Reason is required")
    @Size(min = 50, max = 2000, message = "Reason must be between 50 and 2000 characters")
    private String reason;
}
