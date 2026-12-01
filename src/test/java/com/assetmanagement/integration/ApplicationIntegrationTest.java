
package com.assetmanagement.integration;

import com.assetmanagement.model.Asset;
import com.assetmanagement.model.AssetStatus;
import com.assetmanagement.model.MaintenanceRecord;
import com.assetmanagement.model.MaintenanceStatus;
import com.assetmanagement.repository.AssetRepository;
import com.assetmanagement.repository.MaintenanceRecordRepository;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private MaintenanceRecordRepository maintenanceRepository;

    @BeforeEach
    void cleanDatabase() {

        maintenanceRepository.deleteAll();
        assetRepository.deleteAll();
    }

    private Long createAsset(String assetCode)
            throws Exception {

        String request = """
            {
                "assetCode": "%s",
                "name": "Digital Oscilloscope",
                "description": "Integration test equipment",
                "category": "TEST_INSTRUMENT",
                "manufacturer": "Tektronix",
                "location": "Electronics Laboratory",
                "purchaseCost": 1500.00
            }
            """.formatted(assetCode);

        MvcResult result = mockMvc.perform(
                post("/api/v1/assets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.assetCode")
                        .value(assetCode))
                .andReturn();

        return objectMapper.readTree(
                result.getResponse().getContentAsString())
                .get("id")
                .asLong();
    }

    private Long scheduleMaintenance(Long assetId)
            throws Exception {

        String request = """
            {
                "assetId": %d,
                "title": "Annual Calibration",
                "description": "Verify measurement accuracy",
                "maintenanceType": "CALIBRATION",
                "scheduledDate": "%s",
                "technician": "Demo Technician"
            }
            """.formatted(
                    assetId,
                    LocalDate.now().plusDays(7));

        MvcResult result = mockMvc.perform(
                post("/api/v1/maintenance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status")
                        .value("SCHEDULED"))
                .andReturn();

        return objectMapper.readTree(
                result.getResponse().getContentAsString())
                .get("id")
                .asLong();
    }

    @Test
    void shouldLoadApplicationContext() {

        assertNotNull(mockMvc);
        assertNotNull(assetRepository);
        assertNotNull(maintenanceRepository);
    }

    @Test
    void shouldCreateAndPersistAsset()
            throws Exception {

        Long assetId = createAsset("OSC-001");

        Asset asset = assetRepository
                .findById(assetId)
                .orElseThrow();

        assertEquals(
                "OSC-001",
                asset.getAssetCode());

        assertEquals(
                "Digital Oscilloscope",
                asset.getName());

        assertEquals(
                AssetStatus.AVAILABLE,
                asset.getStatus());

        assertNotNull(asset.getCreatedAt());

        assertEquals(
                0,
                new BigDecimal("1500.00")
                        .compareTo(asset.getPurchaseCost()));
    }

    @Test
    void shouldRetrievePersistedAsset()
            throws Exception {

        Long assetId = createAsset("OSC-001");

        mockMvc.perform(
                get("/api/v1/assets/" + assetId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetCode")
                        .value("OSC-001"))
                .andExpect(jsonPath("$.name")
                        .value("Digital Oscilloscope"));
    }

    @Test
    void shouldRejectDuplicateAsset()
            throws Exception {

        createAsset("OSC-001");

        String duplicate = """
            {
                "assetCode": "OSC-001",
                "name": "Duplicate Equipment",
                "category": "TEST_INSTRUMENT"
            }
            """;

        mockMvc.perform(post("/api/v1/assets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(duplicate))
                .andExpect(status().isConflict());

        assertEquals(1L, assetRepository.count());
    }

    @Test
    void shouldSearchPersistedAssets()
            throws Exception {

        createAsset("OSC-001");

        mockMvc.perform(
                get("/api/v1/assets/search")
                .param("keyword", "oscilloscope"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements")
                        .value(1))
                .andExpect(jsonPath("$.content[0].assetCode")
                        .value("OSC-001"));
    }

    @Test
    void shouldUpdateAndPersistAssetStatus()
            throws Exception {

        Long assetId = createAsset("OSC-001");

        mockMvc.perform(
                patch("/api/v1/assets/"
                        + assetId + "/status")
                .param("status", "IN_USE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("IN_USE"));

        Asset asset = assetRepository
                .findById(assetId)
                .orElseThrow();

        assertEquals(
                AssetStatus.IN_USE,
                asset.getStatus());
    }

    @Test
    void shouldCompleteMaintenanceLifecycle()
            throws Exception {

        Long assetId = createAsset("OSC-001");

        Long maintenanceId =
                scheduleMaintenance(assetId);

        mockMvc.perform(
                patch("/api/v1/maintenance/"
                        + maintenanceId + "/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("IN_PROGRESS"));

        String completion = """
            {
                "technician": "Demo Technician",
                "cost": 125.00
            }
            """;

        mockMvc.perform(
                patch("/api/v1/maintenance/"
                        + maintenanceId + "/complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(completion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("COMPLETED"))
                .andExpect(jsonPath("$.cost")
                        .value(125.00));

        MaintenanceRecord record =
                maintenanceRepository
                        .findById(maintenanceId)
                        .orElseThrow();

        assertEquals(
                MaintenanceStatus.COMPLETED,
                record.getStatus());

        assertNotNull(record.getCompletedDate());

        assertEquals(
                "Demo Technician",
                record.getTechnician());

        assertEquals(
                0,
                new BigDecimal("125.00")
                        .compareTo(record.getCost()));
    }

    @Test
    void shouldProtectAssetWithMaintenanceHistory()
            throws Exception {

        Long assetId = createAsset("OSC-001");

        scheduleMaintenance(assetId);

        mockMvc.perform(
                delete("/api/v1/assets/" + assetId))
                .andExpect(status().isBadRequest());

        assertTrue(
                assetRepository.existsById(assetId));

        assertEquals(
                1L,
                maintenanceRepository.count());
    }

    @Test
    void shouldDeleteAssetWithoutMaintenanceHistory()
            throws Exception {

        Long assetId = createAsset("OSC-001");

        mockMvc.perform(
                delete("/api/v1/assets/" + assetId))
                .andExpect(status().isNoContent());

        assertFalse(
                assetRepository.existsById(assetId));
    }

    @Test
    void shouldReturnDatabaseBackedStatistics()
            throws Exception {

        Long firstAssetId = createAsset("OSC-001");

        createAsset("OSC-002");

        mockMvc.perform(
                patch("/api/v1/assets/"
                        + firstAssetId + "/status")
                .param("status", "IN_USE"))
                .andExpect(status().isOk());

        mockMvc.perform(
                get("/api/v1/assets/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAssets")
                        .value(2))
                .andExpect(jsonPath("$.AVAILABLE")
                        .value(1))
                .andExpect(jsonPath("$.IN_USE")
                        .value(1));
    }
}
