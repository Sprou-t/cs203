package app.features.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating calculation metadata.
 * Allows users to rename calculations and update notes.
 * Note: The calculation ID comes from the URL path parameter, not the request
 * body.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to update calculation name and notes")
public class UpdateCalculationRequest {

    @Schema(description = "New calculation name", example = "Updated Import Plan 2024")
    @Size(max = 255, message = "Calculation name cannot exceed 255 characters")
    private String calculationName;

    @Schema(description = "Updated notes", example = "Changed to prioritize cost over speed")
    private String notes;
}
