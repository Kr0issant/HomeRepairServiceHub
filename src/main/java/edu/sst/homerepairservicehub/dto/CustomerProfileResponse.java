package edu.sst.homerepairservicehub.dto;

import java.util.List;

/**
 * Response DTO representing a CustomerProfile at the API boundary.
 */
public class CustomerProfileResponse {

    private Long id;
    private String name;
    private String email;
    private String description;
    private List<String> areaTags;

    public CustomerProfileResponse() {}

    public CustomerProfileResponse(Long id, String name, String email, String description, List<String> areaTags) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.description = description;
        this.areaTags = areaTags;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
