package app.features.roles.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for approval review comments
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewRequest {
    private String comments;
}
