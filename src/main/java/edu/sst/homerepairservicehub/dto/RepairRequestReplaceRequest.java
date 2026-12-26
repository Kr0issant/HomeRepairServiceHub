package edu.sst.homerepairservicehub.dto;

import edu.sst.homerepairservicehub.validation.TrimmedSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class RepairRequestReplaceRequest {

    @NotBlank(message = "title is required and must not be blank")
    @TrimmedSize(min = 2, max = 100, message = "title must be between 2 and 100 characters after trimming")
    private String title;

    @NotBlank(message = "description is required and must not be blank")
    @TrimmedSize(min = 5, max = 1000, message = "description must be between 5 and 1000 characters after trimming")
    private String description;

    @NotNull(message = "categoryTags is required")
    @Size(max = 10, message = "categoryTags must contain at most 10 tags")
    private List<@NotBlank(message = "each category tag must not be blank") @TrimmedSize(min = 1, max = 40, message = "each category tag must be between 1 and 40 characters after trimming") String> categoryTags;

    @NotNull(message = "ownerId is required")
    @Positive(message = "ownerId must be a positive integer")
    private Long ownerId;

    public RepairRequestReplaceRequest() {}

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

    public List<String> getCategoryTags() {
        return categoryTags;
    }

    public void setCategoryTags(List<String> categoryTags) {
        this.categoryTags = categoryTags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
