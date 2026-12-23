package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String name = requireNonBlank(request.getName(), "name");
        String email = requireValidEmail(request.getEmail());
        String description = requireNonBlank(request.getDescription(), "description");
        List<String> tags = normalizeTags(request.getAreaTags());

        ensureUniqueEmail(null, email);

        CustomerProfile profile = new CustomerProfile();
        profile.setName(name);
        profile.setEmail(email);
        profile.setDescription(description);
        profile.setAreaTags(tags);

        return toResponse(customerProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> findAll() {
        return customerProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) {
        CustomerProfile profile = customerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "CustomerProfile not found: " + id));
        return toResponse(profile);
    }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        CustomerProfile existing = customerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "CustomerProfile not found: " + id));

        String name = requireNonBlank(request.getName(), "name");
        String email = requireValidEmail(request.getEmail());
        String description = requireNonBlank(request.getDescription(), "description");
        List<String> tags = normalizeTags(request.getAreaTags());

        ensureUniqueEmail(id, email);

        existing.setName(name);
        existing.setEmail(email);
        existing.setDescription(description);
        existing.setAreaTags(tags);

        return toResponse(customerProfileRepository.save(existing));
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        CustomerProfile existing = customerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "CustomerProfile not found: " + id));

        if (request.getName() != null) {
            existing.setName(requireNonBlank(request.getName(), "name"));
        }
        if (request.getEmail() != null) {
            String email = requireValidEmail(request.getEmail());
            ensureUniqueEmail(id, email);
            existing.setEmail(email);
        }
        if (request.getDescription() != null) {
            existing.setDescription(requireNonBlank(request.getDescription(), "description"));
        }
        if (request.getAreaTags() != null) {
            existing.setAreaTags(normalizeTags(request.getAreaTags()));
        }

        return toResponse(customerProfileRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> searchByTag(String tag) {
        String trimmed = requireNonBlank(tag, "tag");
        return customerProfileRepository.findDistinctByTag(trimmed).stream()
                .map(this::toResponse)
                .toList();
    }

    private void ensureUniqueEmail(Long currentId, String email) {
        customerProfileRepository.findByEmailIgnoreCase(email)
                .filter(found -> !found.getId().equals(currentId))
                .ifPresent(found -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Contact email already in use: " + email);
                });
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    private String requireValidEmail(String email) {
        String trimmed = requireNonBlank(email, "email");
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email format: " + trimmed);
        }
        return trimmed;
    }

    private List<String> normalizeTags(List<String> rawTags) {
        if (rawTags == null || rawTags.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> seen = new LinkedHashSet<>();
        List<String> normalized = new ArrayList<>();
        for (String raw : rawTags) {
            if (raw == null || raw.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "areaTags must not contain blank values");
            }
            String trimmed = raw.trim();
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
