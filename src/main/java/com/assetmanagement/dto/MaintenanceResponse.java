
package com.assetmanagement.dto;

import com.assetmanagement.model.MaintenanceRecord;
import com.assetmanagement.model.MaintenanceStatus;
import com.assetmanagement.model.MaintenanceType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record MaintenanceResponse(

        Long id,
        Long assetId,
        String title,
        String description,
        MaintenanceType maintenanceType,
        MaintenanceStatus status,
        LocalDate scheduledDate,
        LocalDate completedDate,
        String technician,
        BigDecimal cost,
        LocalDateTime createdAt

) {

    public static MaintenanceResponse from(
            MaintenanceRecord record) {

        return new MaintenanceResponse(
                record.getId(),
                record.getAsset().getId(),
                record.getTitle(),
                record.getDescription(),
                record.getMaintenanceType(),
                record.getStatus(),
                record.getScheduledDate(),
                record.getCompletedDate(),
                record.getTechnician(),
                record.getCost(),
                record.getCreatedAt()
        );
    }
}
