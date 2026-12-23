package edu.sst.homerepairservicehub.dto;

import java.util.List;

/**
 * Response DTO representing a RepairRequest at the API boundary.
 * The owning customer is represented by ownerId to avoid recursive entity graphs.
 */
public class RepairRequestResponse {

    private Long id;
    private String title;
    private String description;
    private List<String> categoryTags;
    private Long ownerId;

    public RepairRequestResponse() {}

    public RepairRequestResponse(Long id, String title, String description, List<String> categoryTags, Long ownerId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.categoryTags = categoryTags;
        this.ownerId = ownerId;
    }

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
