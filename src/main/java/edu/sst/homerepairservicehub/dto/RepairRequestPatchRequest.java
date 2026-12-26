package edu.sst.homerepairservicehub.dto;

import edu.sst.homerepairservicehub.validation.TrimmedSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Partial update DTO for RepairRequest.
 * Tracks which JSON fields were explicitly supplied so explicit null can be rejected
 * while omitted fields remain unchanged. An empty object {} is a valid no-op.
 */
public class RepairRequestPatchRequest {

    @TrimmedSize(min = 2, max = 100, message = "title must be between 2 and 100 characters after trimming")
    private String title;

    @TrimmedSize(min = 5, max = 1000, message = "description must be between 5 and 1000 characters after trimming")
    private String description;

    @Size(max = 10, message = "categoryTags must contain at most 10 tags")
    private List<@NotBlank(message = "each category tag must not be blank") @TrimmedSize(min = 1, max = 40, message = "each category tag must be between 1 and 40 characters after trimming") String> categoryTags;

    @Positive(message = "ownerId must be a positive integer")
    private Long ownerId;

    private final Set<String> presentFields = new HashSet<>();

    public RepairRequestPatchRequest() {}

    public boolean hasField(String fieldName) {
        return presentFields.contains(fieldName);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.presentFields.add("title");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.presentFields.add("description");
    }

    public List<String> getCategoryTags() {
        return categoryTags;
    }

    public void setCategoryTags(List<String> categoryTags) {
        this.categoryTags = categoryTags;
        this.presentFields.add("categoryTags");
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.presentFields.add("ownerId");
    }
}
