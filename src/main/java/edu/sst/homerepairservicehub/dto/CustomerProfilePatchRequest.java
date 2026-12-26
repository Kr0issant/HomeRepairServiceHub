package edu.sst.homerepairservicehub.dto;

import edu.sst.homerepairservicehub.validation.TrimmedSize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Partial update DTO for CustomerProfile.
 * Tracks which JSON fields were explicitly supplied so explicit null can be rejected
 * while omitted fields remain unchanged. An empty object {} is a valid no-op.
 */
public class CustomerProfilePatchRequest {

    @TrimmedSize(min = 2, max = 100, message = "name must be between 2 and 100 characters after trimming")
    private String name;

    @Email(message = "email must be a valid email address")
    @Size(max = 254, message = "email must not exceed 254 characters")
    private String email;

    @TrimmedSize(min = 5, max = 1000, message = "description must be between 5 and 1000 characters after trimming")
    private String description;

    @Size(max = 10, message = "areaTags must contain at most 10 tags")
    private List<@NotBlank(message = "each area tag must not be blank") @TrimmedSize(min = 1, max = 40, message = "each area tag must be between 1 and 40 characters after trimming") String> areaTags;

    private final Set<String> presentFields = new HashSet<>();

    public CustomerProfilePatchRequest() {}

    public boolean hasField(String fieldName) {
        return presentFields.contains(fieldName);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.presentFields.add("name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.presentFields.add("email");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.presentFields.add("description");
    }

    public List<String> getAreaTags() {
        return areaTags;
    }

    public void setAreaTags(List<String> areaTags) {
        this.areaTags = areaTags;
        this.presentFields.add("areaTags");
    }
}
