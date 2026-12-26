package edu.sst.homerepairservicehub.controller;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPageResponse;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.service.RepairRequestService;
import edu.sst.homerepairservicehub.validation.TrimmedSize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
@Validated
public class RepairRequestController {

    private final RepairRequestService repairRequestService;

    public RepairRequestController(RepairRequestService repairRequestService) {
        this.repairRequestService = repairRequestService;
    }

    @PostMapping
    public ResponseEntity<RepairRequestResponse> create(
            @Valid @RequestBody RepairRequestCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repairRequestService.create(request));
    }

    @GetMapping
    public ResponseEntity<RepairRequestPageResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") int size) {
        return ResponseEntity.ok(repairRequestService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RepairRequestResponse> findById(
            @PathVariable @Positive(message = "id must be a positive integer") Long id) {
        return ResponseEntity.ok(repairRequestService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RepairRequestResponse> replace(
            @PathVariable @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody RepairRequestReplaceRequest request) {
        return ResponseEntity.ok(repairRequestService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<RepairRequestResponse> patch(
            @PathVariable @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody RepairRequestPatchRequest request) {
        return ResponseEntity.ok(repairRequestService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<RepairRequestPageResponse> searchByTag(
            @RequestParam @NotBlank(message = "tag must not be blank") @TrimmedSize(min = 1, max = 40, message = "tag must be between 1 and 40 characters after trimming") String tag,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") int size) {
        return ResponseEntity.ok(repairRequestService.searchByTag(tag, page, size));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<RepairRequestPageResponse> findByOwnerId(
            @PathVariable @Positive(message = "ownerId must be a positive integer") Long ownerId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") int size) {
        return ResponseEntity.ok(repairRequestService.findByOwnerId(ownerId, page, size));
    }
}
