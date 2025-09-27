package app.features.todos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Response containing todo item details")
public class TodoResponse {

    @Schema(description = "Unique identifier of the todo item", example = "1")
    private Long id;

    @Schema(description = "Title of the todo item", example = "Complete API documentation")
    private String title;

    @Schema(description = "Detailed description of the todo item", example = "Add comprehensive OpenAPI annotations to all controllers")
    private String description;

    @Schema(description = "Completion status of the todo item", example = "false")
    private Boolean completed;

    @Schema(description = "Timestamp when the todo was created", example = "2024-09-25T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Timestamp when the todo was last updated", example = "2024-09-25T14:22:00")
    private LocalDateTime updatedAt;

    @Schema(description = "Username of the todo owner", example = "john_doe")
    private String username; // Owner of the todo

    // Constructors
    public TodoResponse() {
    }

    public TodoResponse(Long id, String title, String description, Boolean completed,
            LocalDateTime createdAt, LocalDateTime updatedAt, String username) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.username = username;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
