
package com.assetmanagement.service;

import com.assetmanagement.exception.BusinessRuleException;
import com.assetmanagement.exception.ResourceNotFoundException;
import com.assetmanagement.model.*;
import com.assetmanagement.repository.MaintenanceRecordRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceTest {

    @Mock
    private MaintenanceRecordRepository
            maintenanceRepository;

    @Mock
    private AssetService assetService;

    @InjectMocks
    private MaintenanceService maintenanceService;

    private Asset sampleAsset;

    private MaintenanceRecord sampleRecord;

    @BeforeEach
    void setUp() {

        sampleAsset = new Asset();

        sampleAsset.setAssetCode("OSC-001");
        sampleAsset.setName("Digital Oscilloscope");
        sampleAsset.setStatus(AssetStatus.AVAILABLE);

        sampleRecord = new MaintenanceRecord();

        sampleRecord.setAsset(sampleAsset);
        sampleRecord.setTitle("Annual Calibration");
        sampleRecord.setMaintenanceType(
                MaintenanceType.CALIBRATION);
        sampleRecord.setStatus(
                MaintenanceStatus.SCHEDULED);
        sampleRecord.setScheduledDate(
                LocalDate.now().plusDays(7));
    }

    @Test
    void shouldScheduleMaintenance() {

        when(assetService.getAssetById(1L))
                .thenReturn(sampleAsset);

        when(maintenanceRepository.save(
                any(MaintenanceRecord.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        MaintenanceRecord result =
                maintenanceService.scheduleMaintenance(
                        1L, sampleRecord);

        assertEquals(
                MaintenanceStatus.SCHEDULED,
                result.getStatus());

        assertEquals(
                sampleAsset,
                result.getAsset());

        assertNull(result.getCompletedDate());
    }

    @Test
    void shouldRejectMaintenanceForRetiredAsset() {

        sampleAsset.setStatus(AssetStatus.RETIRED);

        when(assetService.getAssetById(1L))
                .thenReturn(sampleAsset);

        assertThrows(
                BusinessRuleException.class,
                () -> maintenanceService
                        .scheduleMaintenance(
                                1L, sampleRecord));

        verify(maintenanceRepository, never())
                .save(any(MaintenanceRecord.class));
    }

    @Test
    void shouldRejectMissingScheduledDate() {

        sampleRecord.setScheduledDate(null);

        when(assetService.getAssetById(1L))
                .thenReturn(sampleAsset);

        assertThrows(
                BusinessRuleException.class,
                () -> maintenanceService
                        .scheduleMaintenance(
                                1L, sampleRecord));
    }

    @Test
    void shouldRetrieveMaintenanceRecord() {

        when(maintenanceRepository.findById(1L))
                .thenReturn(Optional.of(sampleRecord));

        MaintenanceRecord result =
                maintenanceService.getMaintenanceById(1L);

        assertEquals(
                "Annual Calibration",
                result.getTitle());
    }

    @Test
    void shouldRejectMissingMaintenanceRecord() {

        when(maintenanceRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> maintenanceService
                        .getMaintenanceById(999L));
    }

    @Test
    void shouldStartScheduledMaintenance() {

        when(maintenanceRepository.findById(1L))
                .thenReturn(Optional.of(sampleRecord));

        when(maintenanceRepository.save(
                any(MaintenanceRecord.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        MaintenanceRecord result =
                maintenanceService.startMaintenance(1L);

        assertEquals(
                MaintenanceStatus.IN_PROGRESS,
                result.getStatus());
    }

    @Test
    void shouldRejectStartingCompletedMaintenance() {

        sampleRecord.setStatus(
                MaintenanceStatus.COMPLETED);

        when(maintenanceRepository.findById(1L))
                .thenReturn(Optional.of(sampleRecord));

        assertThrows(
                BusinessRuleException.class,
                () -> maintenanceService
                        .startMaintenance(1L));

        verify(maintenanceRepository, never())
                .save(any(MaintenanceRecord.class));
    }

    @Test
    void shouldCompleteMaintenance() {

        sampleRecord.setStatus(
                MaintenanceStatus.IN_PROGRESS);

        when(maintenanceRepository.findById(1L))
                .thenReturn(Optional.of(sampleRecord));

        when(maintenanceRepository.save(
                any(MaintenanceRecord.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        MaintenanceRecord result =
                maintenanceService.completeMaintenance(
                        1L,
                        "Demo Technician",
                        new BigDecimal("125.00"));

        assertEquals(
                MaintenanceStatus.COMPLETED,
                result.getStatus());

        assertEquals(
                "Demo Technician",
                result.getTechnician());

        assertEquals(
                new BigDecimal("125.00"),
                result.getCost());

        assertEquals(
                LocalDate.now(),
                result.getCompletedDate());
    }

    @Test
    void shouldRejectCompletionBeforeStart() {

        when(maintenanceRepository.findById(1L))
                .thenReturn(Optional.of(sampleRecord));

        assertThrows(
                BusinessRuleException.class,
                () -> maintenanceService
                        .completeMaintenance(
                                1L,
                                "Technician",
                                BigDecimal.ZERO));
    }

    @Test
    void shouldRejectNegativeMaintenanceCost() {

        sampleRecord.setStatus(
                MaintenanceStatus.IN_PROGRESS);

        when(maintenanceRepository.findById(1L))
                .thenReturn(Optional.of(sampleRecord));

        assertThrows(
                BusinessRuleException.class,
                () -> maintenanceService
                        .completeMaintenance(
                                1L,
                                "Technician",
                                new BigDecimal("-100.00")));
    }

    @Test
    void shouldCancelScheduledMaintenance() {

        when(maintenanceRepository.findById(1L))
                .thenReturn(Optional.of(sampleRecord));

        when(maintenanceRepository.save(
                any(MaintenanceRecord.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        MaintenanceRecord result =
                maintenanceService.cancelMaintenance(1L);

        assertEquals(
                MaintenanceStatus.CANCELLED,
                result.getStatus());
    }

    @Test
    void shouldRejectCancellationOfCompletedMaintenance() {

        sampleRecord.setStatus(
                MaintenanceStatus.COMPLETED);

        when(maintenanceRepository.findById(1L))
                .thenReturn(Optional.of(sampleRecord));

        assertThrows(
                BusinessRuleException.class,
                () -> maintenanceService
                        .cancelMaintenance(1L));
    }

    @Test
    void shouldRetrieveUpcomingMaintenance() {

        LocalDate today = LocalDate.now();

        when(maintenanceRepository
                .findByScheduledDateBetween(
                        today, today.plusDays(30)))
                .thenReturn(List.of(sampleRecord));

        List<MaintenanceRecord> result =
                maintenanceService
                        .getUpcomingMaintenance(30);

        assertEquals(1, result.size());

        assertEquals(
                "Annual Calibration",
                result.get(0).getTitle());
    }

    @Test
    void shouldRejectNegativeUpcomingRange() {

        assertThrows(
                BusinessRuleException.class,
                () -> maintenanceService
                        .getUpcomingMaintenance(-1));

        verifyNoInteractions(maintenanceRepository);
    }
}
