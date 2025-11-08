package app.features.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for calculation deletion.
 * Confirms successful deletion.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response for calculation deletion")
public class DeleteCalculationResponse {

    @Schema(description = "Success message", example = "Calculation deleted successfully")
    private String message;

    @Schema(description = "ID of deleted calculation", example = "1")
    private Long calculationId;

    @Schema(description = "Deletion timestamp", example = "2024-11-08T15:30:00")
    private String deletedAt;
}
