package edu.sst.homerepairservicehub.dto;

import java.util.List;

/**
 * Request DTO for full replacement (PUT) of an existing RepairRequest.
 * Generated ID is server-controlled and preserved.
 */
public class RepairRequestReplaceRequest {

    private String title;
    private String description;
    private List<String> categoryTags;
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
