package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePageResponse;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.DuplicateCustomerProfileEmailException;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class CustomerProfileService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final CustomerProfileRepository customerProfileRepository;

    public CustomerProfileService(CustomerProfileRepository customerProfileRepository) {
        this.customerProfileRepository = customerProfileRepository;
    }

    @Transactional
    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        String name = validateRequiredText(request.getName(), "name", 2, 100);
        String email = validateEmail(request.getEmail());
        String description = validateRequiredText(request.getDescription(), "description", 5, 1000);
        List<String> tags = validateAndNormalizeTags(request.getAreaTags(), "areaTags");

        ensureUniqueEmail(null, email);

        CustomerProfile profile = new CustomerProfile();
        profile.setName(name);
        profile.setEmail(email);
        profile.setDescription(description);
        profile.setAreaTags(tags);

        return toResponse(saveWithEmailConstraint(profile, email));
    }

    @Transactional(readOnly = true)
    public CustomerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        Page<CustomerProfileResponse> mapped = customerProfileRepository.findAll(pageable)
                .map(this::toResponse);
        return CustomerProfilePageResponse.of(mapped);
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) {
        validatePositiveId(id, "id");
        CustomerProfile profile = customerProfileRepository.findById(id)
                .orElseThrow(() -> new CustomerProfileNotFoundException(id));
        return toResponse(profile);
    }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        CustomerProfile existing = customerProfileRepository.findById(id)
                .orElseThrow(() -> new CustomerProfileNotFoundException(id));

        String name = validateRequiredText(request.getName(), "name", 2, 100);
        String email = validateEmail(request.getEmail());
        String description = validateRequiredText(request.getDescription(), "description", 5, 1000);
        List<String> tags = validateAndNormalizeTags(request.getAreaTags(), "areaTags");

        ensureUniqueEmail(id, email);

        existing.setName(name);
        existing.setEmail(email);
        existing.setDescription(description);
        existing.setAreaTags(tags);

        return toResponse(saveWithEmailConstraint(existing, email));
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        CustomerProfile existing = customerProfileRepository.findById(id)
                .orElseThrow(() -> new CustomerProfileNotFoundException(id));

        String updatedEmail = existing.getEmail();

        if (request.hasField("name")) {
            if (request.getName() == null) {
                throw new InvalidRequestException("name", "name must not be null");
            }
            existing.setName(validateRequiredText(request.getName(), "name", 2, 100));
        }
        if (request.hasField("email")) {
            if (request.getEmail() == null) {
                throw new InvalidRequestException("email", "email must not be null");
            }
            updatedEmail = validateEmail(request.getEmail());
            ensureUniqueEmail(id, updatedEmail);
            existing.setEmail(updatedEmail);
        }
        if (request.hasField("description")) {
            if (request.getDescription() == null) {
                throw new InvalidRequestException("description", "description must not be null");
            }
            existing.setDescription(validateRequiredText(request.getDescription(), "description", 5, 1000));
        }
        if (request.hasField("areaTags")) {
            if (request.getAreaTags() == null) {
                throw new InvalidRequestException("areaTags", "areaTags must not be null (use [] to clear tags)");
            }
            existing.setAreaTags(validateAndNormalizeTags(request.getAreaTags(), "areaTags"));
        }

        return toResponse(saveWithEmailConstraint(existing, updatedEmail));
    }

    @Transactional(readOnly = true)
    public CustomerProfilePageResponse searchByTag(String tag, int page, int size) {
        String trimmed = validateRequiredText(tag, "tag", 1, 40);
        Pageable pageable = buildPageable(page, size);
        Page<CustomerProfileResponse> mapped = customerProfileRepository.findDistinctByTag(trimmed, pageable)
                .map(this::toResponse);
        return CustomerProfilePageResponse.of(mapped);
    }

    private Pageable buildPageable(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestException("page", "page must be greater than or equal to 0");
        }
        if (size < 1 || size > 100) {
            throw new InvalidRequestException("size", "size must be between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private CustomerProfile saveWithEmailConstraint(CustomerProfile profile, String email) {
        try {
            return customerProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateCustomerProfileEmailException(email);
        }
    }

    private void ensureUniqueEmail(Long currentId, String email) {
        customerProfileRepository.findByEmailIgnoreCase(email)
                .filter(found -> !found.getId().equals(currentId))
                .ifPresent(found -> {
                    throw new DuplicateCustomerProfileEmailException(email);
                });
    }

    private void validatePositiveId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException(fieldName, fieldName + " must be a positive integer");
        }
    }

    private String validateRequiredText(String value, String fieldName, int minLen, int maxLen) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(fieldName, fieldName + " must not be blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() < minLen || trimmed.length() > maxLen) {
            throw new InvalidRequestException(
                    fieldName,
                    fieldName + " must be between " + minLen + " and " + maxLen + " characters after trimming"
            );
        }
        return trimmed;
    }

    private String validateEmail(String email) {
        String trimmed = validateRequiredText(email, "email", 1, 254);
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidRequestException("email", "email must be a valid email address");
        }
        return trimmed;
    }

    private List<String> validateAndNormalizeTags(List<String> rawTags, String fieldName) {
        if (rawTags == null) {
            throw new InvalidRequestException(fieldName, fieldName + " is required");
        }
        if (rawTags.size() > 10) {
            throw new InvalidRequestException(fieldName, fieldName + " must contain at most 10 tags");
        }
        Set<String> seen = new LinkedHashSet<>();
        List<String> normalized = new ArrayList<>();
        for (String raw : rawTags) {
            String trimmed = validateRequiredText(raw, fieldName, 1, 40);
            if (seen.add(trimmed.toLowerCase())) {
                normalized.add(trimmed);
            }
        }
        return normalized;
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getDescription(),
                profile.getAreaTags() == null ? List.of() : List.copyOf(profile.getAreaTags())
        );
    }
}
