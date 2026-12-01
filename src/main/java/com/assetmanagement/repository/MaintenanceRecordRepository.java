
package com.assetmanagement.repository;

import com.assetmanagement.model.MaintenanceRecord;
import com.assetmanagement.model.MaintenanceStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface MaintenanceRecordRepository
        extends JpaRepository<MaintenanceRecord, Long> {

    Page<MaintenanceRecord> findByAssetId(
            Long assetId,
            Pageable pageable);

    Page<MaintenanceRecord> findByStatus(
            MaintenanceStatus status,
            Pageable pageable);

    List<MaintenanceRecord>
        findByScheduledDateBetween(
            LocalDate startDate,
            LocalDate endDate);

    List<MaintenanceRecord>
        findByScheduledDateBeforeAndStatusIn(
            LocalDate date,
            Collection<MaintenanceStatus> statuses);

    boolean existsByAssetId(Long assetId);

    long countByStatus(MaintenanceStatus status);
}
