
package com.assetmanagement.controller;

import com.assetmanagement.exception.BusinessRuleException;
import com.assetmanagement.exception.DuplicateResourceException;
import com.assetmanagement.exception.ResourceNotFoundException;
import com.assetmanagement.model.Asset;
import com.assetmanagement.model.AssetCategory;
import com.assetmanagement.model.AssetStatus;
import com.assetmanagement.service.AssetService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AssetController.class)
class AssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AssetService assetService;

    private Asset sampleAsset;

    private static final String VALID_ASSET_JSON = """
        {
            "assetCode": "OSC-001",
            "name": "Digital Oscilloscope",
            "category": "TEST_INSTRUMENT",
            "manufacturer": "Tektronix",
            "purchaseCost": 1500.00
        }
        """;

    @BeforeEach
    void setUp() {

        sampleAsset = new Asset();

        ReflectionTestUtils.setField(
                sampleAsset, "id", 1L);

        sampleAsset.setAssetCode("OSC-001");
        sampleAsset.setName("Digital Oscilloscope");
        sampleAsset.setCategory(
                AssetCategory.TEST_INSTRUMENT);
        sampleAsset.setStatus(AssetStatus.AVAILABLE);
    }

    @Test
    void shouldCreateAsset() throws Exception {

        when(assetService.createAsset(any(Asset.class)))
                .thenReturn(sampleAsset);

        mockMvc.perform(post("/api/v1/assets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_ASSET_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location", "/api/v1/assets/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.assetCode")
                        .value("OSC-001"))
                .andExpect(jsonPath("$.status")
                        .value("AVAILABLE"));
    }

    @Test
    void shouldRejectInvalidAsset() throws Exception {

        String invalidJson = """
            {
                "assetCode": "",
                "name": "",
                "purchaseCost": -100
            }
            """;

        mockMvc.perform(post("/api/v1/assets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.assetCode")
                        .exists())
                .andExpect(jsonPath("$.errors.name")
                        .exists())
                .andExpect(jsonPath("$.errors.category")
                        .exists())
                .andExpect(jsonPath("$.errors.purchaseCost")
                        .exists());

        verifyNoInteractions(assetService);
    }

    @Test
    void shouldRejectDuplicateAsset() throws Exception {

        when(assetService.createAsset(any(Asset.class)))
                .thenThrow(new DuplicateResourceException(
                        "Asset code already exists"));

        mockMvc.perform(post("/api/v1/assets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_ASSET_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldRetrieveAssetById() throws Exception {

        when(assetService.getAssetById(1L))
                .thenReturn(sampleAsset);

        mockMvc.perform(get("/api/v1/assets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Digital Oscilloscope"));
    }

    @Test
    void shouldReturnNotFoundForMissingAsset()
            throws Exception {

        when(assetService.getAssetById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Asset not found"));

        mockMvc.perform(get("/api/v1/assets/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldRetrieveAssets() throws Exception {

        when(assetService.getAllAssets(any(Pageable.class)))
                .thenReturn(new PageImpl<>(
                        List.of(sampleAsset)));

        mockMvc.perform(get("/api/v1/assets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].assetCode")
                        .value("OSC-001"))
                .andExpect(jsonPath("$.totalElements")
                        .value(1));
    }

    @Test
    void shouldSearchAssets() throws Exception {

        when(assetService.searchAssets(
                eq("oscilloscope"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(
                        List.of(sampleAsset)));

        mockMvc.perform(get("/api/v1/assets/search")
                .param("keyword", "oscilloscope"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name")
                        .value("Digital Oscilloscope"));
    }

    @Test
    void shouldUpdateAssetStatus() throws Exception {

        sampleAsset.setStatus(AssetStatus.IN_USE);

        when(assetService.updateStatus(
                1L, AssetStatus.IN_USE))
                .thenReturn(sampleAsset);

        mockMvc.perform(patch("/api/v1/assets/1/status")
                .param("status", "IN_USE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("IN_USE"));
    }

    @Test
    void shouldRejectInvalidStatus() throws Exception {

        mockMvc.perform(patch("/api/v1/assets/1/status")
                .param("status", "INVALID"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(assetService);
    }

    @Test
    void shouldDeleteAsset() throws Exception {

        mockMvc.perform(delete("/api/v1/assets/1"))
                .andExpect(status().isNoContent());

        verify(assetService).deleteAsset(1L);
    }

    @Test
    void shouldProtectAssetWithMaintenanceHistory()
            throws Exception {

        doThrow(new BusinessRuleException(
                "Asset has maintenance history"))
                .when(assetService).deleteAsset(1L);

        mockMvc.perform(delete("/api/v1/assets/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Asset has maintenance history"));
    }

    @Test
    void shouldReturnAssetStatistics() throws Exception {

        when(assetService.getAssetStatistics())
                .thenReturn(Map.of(
                        "totalAssets", 3L,
                        "AVAILABLE", 2L,
                        "IN_USE", 1L));

        mockMvc.perform(get("/api/v1/assets/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAssets").value(3))
                .andExpect(jsonPath("$.AVAILABLE").value(2))
                .andExpect(jsonPath("$.IN_USE").value(1));
    }
}
