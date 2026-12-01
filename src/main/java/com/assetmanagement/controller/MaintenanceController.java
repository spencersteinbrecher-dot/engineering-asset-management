
package com.assetmanagement.controller;

import com.assetmanagement.dto.MaintenanceRequest;
import com.assetmanagement.dto.MaintenanceResponse;
import com.assetmanagement.dto.MaintenanceCompletionRequest;
import com.assetmanagement.exception.BusinessRuleException;
import com.assetmanagement.model.MaintenanceRecord;
import com.assetmanagement.model.MaintenanceStatus;
import com.assetmanagement.service.MaintenanceService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/maintenance")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(
            MaintenanceService maintenanceService) {

        this.maintenanceService = maintenanceService;
    }

    @PostMapping
    public ResponseEntity<MaintenanceResponse>
            scheduleMaintenance(
                    @Valid @RequestBody
                    MaintenanceRequest request) {

        MaintenanceRecord record =
                maintenanceService.scheduleMaintenance(
                        request.assetId(),
                        request.toEntity());

        URI location = URI.create(
                "/api/v1/maintenance/" + record.getId());

        return ResponseEntity
                .created(location)
                .body(MaintenanceResponse.from(record));
    }

    @GetMapping
    public Page<MaintenanceResponse> getAllMaintenance(
            @PageableDefault(size = 20, sort = "id")
            Pageable pageable) {

        return maintenanceService
                .getAllMaintenance(pageable)
                .map(MaintenanceResponse::from);
    }

    @GetMapping("/{id}")
    public MaintenanceResponse getMaintenanceById(
            @PathVariable Long id) {

        return MaintenanceResponse.from(
                maintenanceService.getMaintenanceById(id));
    }

    @GetMapping("/asset/{assetId}")
    public Page<MaintenanceResponse> getMaintenanceByAsset(
            @PathVariable Long assetId,

            @PageableDefault(size = 20, sort = "id")
            Pageable pageable) {

        return maintenanceService
                .getMaintenanceByAsset(assetId, pageable)
                .map(MaintenanceResponse::from);
    }

    @GetMapping("/status/{status}")
    public Page<MaintenanceResponse> getMaintenanceByStatus(
            @PathVariable MaintenanceStatus status,

            @PageableDefault(size = 20, sort = "id")
            Pageable pageable) {

        return maintenanceService
                .getMaintenanceByStatus(status, pageable)
                .map(MaintenanceResponse::from);
    }

    @GetMapping("/upcoming")
    public List<MaintenanceResponse> getUpcomingMaintenance(
            @RequestParam(defaultValue = "30") int days) {

        if (days < 0 || days > 365) {
            throw new BusinessRuleException(
                    "Days must be between 0 and 365");
        }

        return maintenanceService
                .getUpcomingMaintenance(days)
                .stream()
                .map(MaintenanceResponse::from)
                .toList();
    }

    @GetMapping("/overdue")
    public List<MaintenanceResponse> getOverdueMaintenance() {

        return maintenanceService
                .getOverdueMaintenance()
                .stream()
                .map(MaintenanceResponse::from)
                .toList();
    }

    @PatchMapping("/{id}/start")
    public MaintenanceResponse startMaintenance(
            @PathVariable Long id) {

        return MaintenanceResponse.from(
                maintenanceService.startMaintenance(id));
    }

    @PatchMapping("/{id}/complete")
    public MaintenanceResponse completeMaintenance(
            @PathVariable Long id,

            @Valid @RequestBody
            MaintenanceCompletionRequest request) {

        return MaintenanceResponse.from(
                maintenanceService.completeMaintenance(
                        id,
                        request.technician(),
                        request.cost()));
    }

    @PatchMapping("/{id}/cancel")
    public MaintenanceResponse cancelMaintenance(
            @PathVariable Long id) {

        return MaintenanceResponse.from(
                maintenanceService.cancelMaintenance(id));
    }

    @GetMapping("/statistics")
    public Map<String, Long> getStatistics() {

        return maintenanceService
                .getMaintenanceStatistics();
    }
}
