package edu.sst.homerepairservicehub.dto;

import java.util.List;

/**
 * Request DTO for partial update (PATCH) of an existing CustomerProfile.
 * Omitted or explicit null fields are left unchanged on the existing entity.
 */
public class CustomerProfilePatchRequest {

    private String name;
    private String email;
    private String description;
    private List<String> areaTags;

    public CustomerProfilePatchRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getAreaTags() {
        return areaTags;
    }

    public void setAreaTags(List<String> areaTags) {
        this.areaTags = areaTags;
    }
}
