package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPageResponse;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.exception.RepairRequestNotFoundException;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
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

@Service
public class RepairRequestService {

    private final RepairRequestRepository repairRequestRepository;
    private final CustomerProfileRepository customerProfileRepository;

    public RepairRequestService(
            RepairRequestRepository repairRequestRepository,
            CustomerProfileRepository customerProfileRepository) {
        this.repairRequestRepository = repairRequestRepository;
        this.customerProfileRepository = customerProfileRepository;
    }

    @Transactional
    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        String title = validateRequiredText(request.getTitle(), "title", 2, 100);
        String description = validateRequiredText(request.getDescription(), "description", 5, 1000);
        List<String> tags = validateAndNormalizeTags(request.getCategoryTags(), "categoryTags");
        CustomerProfile owner = resolveOwner(request.getOwnerId());

        RepairRequest entity = new RepairRequest();
        entity.setTitle(title);
        entity.setDescription(description);
        entity.setCategoryTags(tags);
        entity.setOwner(owner);

        return toResponse(repairRequestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse findAll(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        Page<RepairRequestResponse> mapped = repairRequestRepository.findAll(pageable)
                .map(this::toResponse);
        return RepairRequestPageResponse.of(mapped);
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        validatePositiveId(id, "id");
        RepairRequest entity = repairRequestRepository.findById(id)
                .orElseThrow(() -> new RepairRequestNotFoundException(id));
        return toResponse(entity);
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        RepairRequest existing = repairRequestRepository.findById(id)
                .orElseThrow(() -> new RepairRequestNotFoundException(id));

        String title = validateRequiredText(request.getTitle(), "title", 2, 100);
        String description = validateRequiredText(request.getDescription(), "description", 5, 1000);
        List<String> tags = validateAndNormalizeTags(request.getCategoryTags(), "categoryTags");
        CustomerProfile owner = resolveOwner(request.getOwnerId());

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setCategoryTags(tags);
        existing.setOwner(owner);

        return toResponse(repairRequestRepository.save(existing));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }
        RepairRequest existing = repairRequestRepository.findById(id)
                .orElseThrow(() -> new RepairRequestNotFoundException(id));

        if (request.hasField("title")) {
            if (request.getTitle() == null) {
                throw new InvalidRequestException("title", "title must not be null");
            }
            existing.setTitle(validateRequiredText(request.getTitle(), "title", 2, 100));
        }
        if (request.hasField("description")) {
            if (request.getDescription() == null) {
                throw new InvalidRequestException("description", "description must not be null");
            }
            existing.setDescription(validateRequiredText(request.getDescription(), "description", 5, 1000));
        }
        if (request.hasField("categoryTags")) {
            if (request.getCategoryTags() == null) {
                throw new InvalidRequestException("categoryTags", "categoryTags must not be null (use [] to clear tags)");
            }
            existing.setCategoryTags(validateAndNormalizeTags(request.getCategoryTags(), "categoryTags"));
        }
        if (request.hasField("ownerId")) {
            if (request.getOwnerId() == null) {
                throw new InvalidRequestException("ownerId", "ownerId must not be null");
            }
            existing.setOwner(resolveOwner(request.getOwnerId()));
        }

        return toResponse(repairRequestRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse searchByTag(String tag, int page, int size) {
        String trimmed = validateRequiredText(tag, "tag", 1, 40);
        Pageable pageable = buildPageable(page, size);
        Page<RepairRequestResponse> mapped = repairRequestRepository.findDistinctByTag(trimmed, pageable)
                .map(this::toResponse);
        return RepairRequestPageResponse.of(mapped);
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse findByOwnerId(Long ownerId, int page, int size) {
        validatePositiveId(ownerId, "ownerId");
        Pageable pageable = buildPageable(page, size);
        if (!customerProfileRepository.existsById(ownerId)) {
            throw new CustomerProfileNotFoundException("Customer profile not found with id: " + ownerId);
        }
        Page<RepairRequestResponse> mapped = repairRequestRepository.findByOwner_Id(ownerId, pageable)
                .map(this::toResponse);
        return RepairRequestPageResponse.of(mapped);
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

    private CustomerProfile resolveOwner(Long ownerId) {
        validatePositiveId(ownerId, "ownerId");
        return customerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new CustomerProfileNotFoundException("Owner customer profile not found with id: " + ownerId));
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

    private RepairRequestResponse toResponse(RepairRequest entity) {
        return new RepairRequestResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCategoryTags() == null ? List.of() : List.copyOf(entity.getCategoryTags()),
                entity.getOwner() != null ? entity.getOwner().getId() : null
        );
    }
}
