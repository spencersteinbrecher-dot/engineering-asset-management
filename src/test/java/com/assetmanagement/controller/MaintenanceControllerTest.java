
package com.assetmanagement.controller;

import com.assetmanagement.exception.BusinessRuleException;
import com.assetmanagement.exception.ResourceNotFoundException;
import com.assetmanagement.model.*;
import com.assetmanagement.service.MaintenanceService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MaintenanceController.class)
class MaintenanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MaintenanceService maintenanceService;

    private MaintenanceRecord sampleRecord;

    @BeforeEach
    void setUp() {

        Asset sampleAsset = new Asset();

        ReflectionTestUtils.setField(
                sampleAsset, "id", 1L);

        sampleAsset.setAssetCode("OSC-001");
        sampleAsset.setName("Digital Oscilloscope");

        sampleRecord = new MaintenanceRecord();

        ReflectionTestUtils.setField(
                sampleRecord, "id", 1L);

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
    void shouldScheduleMaintenance() throws Exception {

        when(maintenanceService.scheduleMaintenance(
                eq(1L), any(MaintenanceRecord.class)))
                .thenReturn(sampleRecord);

        String request = """
            {
                "assetId": 1,
                "title": "Annual Calibration",
                "maintenanceType": "CALIBRATION",
                "scheduledDate": "%s"
            }
            """.formatted(LocalDate.now().plusDays(7));

        mockMvc.perform(post("/api/v1/maintenance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "/api/v1/maintenance/1"))
                .andExpect(jsonPath("$.assetId").value(1))
                .andExpect(jsonPath("$.status")
                        .value("SCHEDULED"));
    }

    @Test
    void shouldRejectInvalidMaintenanceRequest()
            throws Exception {

        String request = """
            {
                "assetId": -1,
                "title": ""
            }
            """;

        mockMvc.perform(post("/api/v1/maintenance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.assetId")
                        .exists())
                .andExpect(jsonPath("$.errors.title")
                        .exists())
                .andExpect(jsonPath("$.errors.scheduledDate")
                        .exists());

        verifyNoInteractions(maintenanceService);
    }

    @Test
    void shouldRetrieveMaintenanceRecord()
            throws Exception {

        when(maintenanceService.getMaintenanceById(1L))
                .thenReturn(sampleRecord);

        mockMvc.perform(get("/api/v1/maintenance/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Annual Calibration"));
    }

    @Test
    void shouldReturnNotFoundForMissingRecord()
            throws Exception {

        when(maintenanceService.getMaintenanceById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Maintenance record not found"));

        mockMvc.perform(get("/api/v1/maintenance/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldStartMaintenance() throws Exception {

        sampleRecord.setStatus(
                MaintenanceStatus.IN_PROGRESS);

        when(maintenanceService.startMaintenance(1L))
                .thenReturn(sampleRecord);

        mockMvc.perform(
                patch("/api/v1/maintenance/1/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("IN_PROGRESS"));
    }

    @Test
    void shouldCompleteMaintenance() throws Exception {

        sampleRecord.setStatus(
                MaintenanceStatus.COMPLETED);

        sampleRecord.setTechnician("Demo Technician");

        sampleRecord.setCost(
                new BigDecimal("125.00"));

        sampleRecord.setCompletedDate(LocalDate.now());

        when(maintenanceService.completeMaintenance(
                eq(1L),
                eq("Demo Technician"),
                any(BigDecimal.class)))
                .thenReturn(sampleRecord);

        String request = """
            {
                "technician": "Demo Technician",
                "cost": 125.00
            }
            """;

        mockMvc.perform(
                patch("/api/v1/maintenance/1/complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("COMPLETED"))
                .andExpect(jsonPath("$.cost").value(125.00))
                .andExpect(jsonPath("$.technician")
                        .value("Demo Technician"));
    }

    @Test
    void shouldRejectNegativeMaintenanceCost()
            throws Exception {

        String request = """
            {
                "technician": "Demo Technician",
                "cost": -100.00
            }
            """;

        mockMvc.perform(
                patch("/api/v1/maintenance/1/complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.cost")
                        .exists());

        verifyNoInteractions(maintenanceService);
    }

    @Test
    void shouldRejectInvalidStateTransition()
            throws Exception {

        when(maintenanceService.startMaintenance(1L))
                .thenThrow(new BusinessRuleException(
                        "Only scheduled maintenance can be started"));

        mockMvc.perform(
                patch("/api/v1/maintenance/1/start"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRetrieveUpcomingMaintenance()
            throws Exception {

        when(maintenanceService.getUpcomingMaintenance(30))
                .thenReturn(List.of(sampleRecord));

        mockMvc.perform(
                get("/api/v1/maintenance/upcoming")
                .param("days", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status")
                        .value("SCHEDULED"));
    }

    @Test
    void shouldRejectInvalidDateRange() throws Exception {

        mockMvc.perform(
                get("/api/v1/maintenance/upcoming")
                .param("days", "-10"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(maintenanceService);
    }

    @Test
    void shouldCancelMaintenance() throws Exception {

        sampleRecord.setStatus(
                MaintenanceStatus.CANCELLED);

        when(maintenanceService.cancelMaintenance(1L))
                .thenReturn(sampleRecord);

        mockMvc.perform(
                patch("/api/v1/maintenance/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("CANCELLED"));
    }

    @Test
    void shouldReturnMaintenanceStatistics()
            throws Exception {

        when(maintenanceService.getMaintenanceStatistics())
                .thenReturn(Map.of(
                        "totalRecords", 1L,
                        "COMPLETED", 1L,
                        "overdue", 0L));

        mockMvc.perform(
                get("/api/v1/maintenance/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRecords")
                        .value(1))
                .andExpect(jsonPath("$.COMPLETED")
                        .value(1))
                .andExpect(jsonPath("$.overdue")
                        .value(0));
    }
}
