
package com.assetmanagement.service;

import com.assetmanagement.exception.BusinessRuleException;
import com.assetmanagement.exception.ResourceNotFoundException;
import com.assetmanagement.model.Asset;
import com.assetmanagement.model.AssetStatus;
import com.assetmanagement.model.MaintenanceRecord;
import com.assetmanagement.model.MaintenanceStatus;
import com.assetmanagement.repository.MaintenanceRecordRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class MaintenanceService {

    private final MaintenanceRecordRepository
            maintenanceRepository;

    private final AssetService assetService;

    public MaintenanceService(
            MaintenanceRecordRepository maintenanceRepository,
            AssetService assetService) {

        this.maintenanceRepository = maintenanceRepository;
        this.assetService = assetService;
    }

    @Transactional
    public MaintenanceRecord scheduleMaintenance(
            Long assetId,
            MaintenanceRecord record) {

        Asset asset = assetService.getAssetById(assetId);

        if (asset.getStatus() == AssetStatus.RETIRED) {
            throw new BusinessRuleException(
                    "Cannot schedule maintenance "
                    + "for a retired asset");
        }

        if (record.getScheduledDate() == null) {
            throw new BusinessRuleException(
                    "Scheduled date is required");
        }

        record.setAsset(asset);
        record.setStatus(MaintenanceStatus.SCHEDULED);
        record.setCompletedDate(null);

        return maintenanceRepository.save(record);
    }

    public MaintenanceRecord getMaintenanceById(Long id) {

        return maintenanceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Maintenance record",
                                "id",
                                id));
    }

    public Page<MaintenanceRecord> getAllMaintenance(
            Pageable pageable) {

        return maintenanceRepository.findAll(pageable);
    }

    public Page<MaintenanceRecord> getMaintenanceByAsset(
            Long assetId,
            Pageable pageable) {

        assetService.getAssetById(assetId);

        return maintenanceRepository.findByAssetId(
                assetId, pageable);
    }

    public Page<MaintenanceRecord> getMaintenanceByStatus(
            MaintenanceStatus status,
            Pageable pageable) {

        return maintenanceRepository.findByStatus(
                status, pageable);
    }

    public List<MaintenanceRecord> getUpcomingMaintenance(
            int days) {

        if (days < 0) {
            throw new BusinessRuleException(
                    "Number of days cannot be negative");
        }

        LocalDate today = LocalDate.now();

        return maintenanceRepository
                .findByScheduledDateBetween(
                        today,
                        today.plusDays(days))
                .stream()
                .filter(record ->
                        record.getStatus()
                                == MaintenanceStatus.SCHEDULED
                        || record.getStatus()
                                == MaintenanceStatus.IN_PROGRESS)
                .toList();
    }

    public List<MaintenanceRecord> getOverdueMaintenance() {

        return maintenanceRepository
                .findByScheduledDateBeforeAndStatusIn(
                        LocalDate.now(),
                        List.of(
                                MaintenanceStatus.SCHEDULED,
                                MaintenanceStatus.IN_PROGRESS));
    }

    @Transactional
    public MaintenanceRecord startMaintenance(Long id) {

        MaintenanceRecord record =
                getMaintenanceById(id);

        if (record.getStatus()
                != MaintenanceStatus.SCHEDULED) {

            throw new BusinessRuleException(
                    "Only scheduled maintenance can be started");
        }

        if (record.getAsset().getStatus()
                == AssetStatus.RETIRED) {

            throw new BusinessRuleException(
                    "Cannot start maintenance on a retired asset");
        }

        record.setStatus(
                MaintenanceStatus.IN_PROGRESS);

        return maintenanceRepository.save(record);
    }

    @Transactional
    public MaintenanceRecord completeMaintenance(
            Long id,
            String technician,
            BigDecimal cost) {

        MaintenanceRecord record =
                getMaintenanceById(id);

        if (record.getStatus()
                != MaintenanceStatus.IN_PROGRESS) {

            throw new BusinessRuleException(
                    "Only in-progress maintenance "
                    + "can be completed");
        }

        if (cost != null && cost.signum() < 0) {
            throw new BusinessRuleException(
                    "Maintenance cost cannot be negative");
        }

        record.setStatus(MaintenanceStatus.COMPLETED);
        record.setCompletedDate(LocalDate.now());
        record.setTechnician(technician);
        record.setCost(cost);

        return maintenanceRepository.save(record);
    }

    @Transactional
    public MaintenanceRecord cancelMaintenance(Long id) {

        MaintenanceRecord record =
                getMaintenanceById(id);

        if (record.getStatus()
                == MaintenanceStatus.COMPLETED
                || record.getStatus()
                == MaintenanceStatus.CANCELLED) {

            throw new BusinessRuleException(
                    "Completed or cancelled maintenance "
                    + "cannot be cancelled");
        }

        record.setStatus(MaintenanceStatus.CANCELLED);

        return maintenanceRepository.save(record);
    }

    public Map<String, Long> getMaintenanceStatistics() {

        Map<String, Long> statistics =
                new LinkedHashMap<>();

        statistics.put(
                "totalRecords",
                maintenanceRepository.count());

        for (MaintenanceStatus status
                : MaintenanceStatus.values()) {

            statistics.put(
                    status.name(),
                    maintenanceRepository.countByStatus(status));
        }

        statistics.put(
                "overdue",
                (long) getOverdueMaintenance().size());

        return statistics;
    }
}
