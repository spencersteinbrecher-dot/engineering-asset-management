
package com.assetmanagement.dto;

import com.assetmanagement.model.MaintenanceRecord;
import com.assetmanagement.model.MaintenanceType;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record MaintenanceRequest(

        @NotNull
        @Positive
        Long assetId,

        @NotBlank
        @Size(max = 150)
        String title,

        @Size(max = 2000)
        String description,

        @NotNull
        MaintenanceType maintenanceType,

        @NotNull
        @FutureOrPresent
        LocalDate scheduledDate,

        @Size(max = 150)
        String technician

) {

    public MaintenanceRecord toEntity() {

        MaintenanceRecord record =
                new MaintenanceRecord();

        record.setTitle(title);
        record.setDescription(description);
        record.setMaintenanceType(maintenanceType);
        record.setScheduledDate(scheduledDate);
        record.setTechnician(technician);

        return record;
    }
}
