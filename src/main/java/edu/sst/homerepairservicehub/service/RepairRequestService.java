package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String title = requireNonBlank(request.getTitle(), "title");
        String description = requireNonBlank(request.getDescription(), "description");
        List<String> tags = normalizeTags(request.getCategoryTags());
        CustomerProfile owner = resolveOwner(request.getOwnerId());

        RepairRequest entity = new RepairRequest();
        entity.setTitle(title);
        entity.setDescription(description);
        entity.setCategoryTags(tags);
        entity.setOwner(owner);

        return toResponse(repairRequestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findAll() {
        return repairRequestRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        RepairRequest entity = repairRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "RepairRequest not found: " + id));
        return toResponse(entity);
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        RepairRequest existing = repairRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "RepairRequest not found: " + id));

        String title = requireNonBlank(request.getTitle(), "title");
        String description = requireNonBlank(request.getDescription(), "description");
        List<String> tags = normalizeTags(request.getCategoryTags());
        CustomerProfile owner = resolveOwner(request.getOwnerId());

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setCategoryTags(tags);
        existing.setOwner(owner);

        return toResponse(repairRequestRepository.save(existing));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        RepairRequest existing = repairRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "RepairRequest not found: " + id));

        if (request.getTitle() != null) {
            existing.setTitle(requireNonBlank(request.getTitle(), "title"));
        }
        if (request.getDescription() != null) {
            existing.setDescription(requireNonBlank(request.getDescription(), "description"));
        }
        if (request.getCategoryTags() != null) {
            existing.setCategoryTags(normalizeTags(request.getCategoryTags()));
        }
        if (request.getOwnerId() != null) {
            existing.setOwner(resolveOwner(request.getOwnerId()));
        }

        return toResponse(repairRequestRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> searchByTag(String tag) {
        String trimmed = requireNonBlank(tag, "tag");
        return repairRequestRepository.findDistinctByTag(trimmed).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        if (!customerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CustomerProfile not found: " + ownerId);
        }
        return repairRequestRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private CustomerProfile resolveOwner(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        return customerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Owner CustomerProfile not found: " + ownerId));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        return value.trim();
    }

    private List<String> normalizeTags(List<String> rawTags) {
        if (rawTags == null || rawTags.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> seen = new LinkedHashSet<>();
        List<String> normalized = new ArrayList<>();
        for (String raw : rawTags) {
            if (raw == null || raw.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "categoryTags must not contain blank values");
            }
            String trimmed = raw.trim();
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
