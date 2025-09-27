package app.features.todos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload for creating a new todo item")
public class CreateTodoRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be less than 255 characters")
    @Schema(description = "Title of the todo item", example = "Complete API documentation", required = true, maxLength = 255)
    private String title;

    @Size(max = 1000, message = "Description must be less than 1000 characters")
    @Schema(description = "Detailed description of the todo item", example = "Add comprehensive OpenAPI annotations to all controllers", maxLength = 1000)
    private String description;
}
