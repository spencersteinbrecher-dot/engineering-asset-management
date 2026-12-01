
package com.assetmanagement.service;

import com.assetmanagement.exception.BusinessRuleException;
import com.assetmanagement.exception.DuplicateResourceException;
import com.assetmanagement.exception.ResourceNotFoundException;
import com.assetmanagement.model.Asset;
import com.assetmanagement.model.AssetCategory;
import com.assetmanagement.model.AssetStatus;
import com.assetmanagement.repository.AssetRepository;
import com.assetmanagement.repository.MaintenanceRecordRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private MaintenanceRecordRepository maintenanceRepository;

    @InjectMocks
    private AssetService assetService;

    private Asset sampleAsset;

    @BeforeEach
    void setUp() {

        sampleAsset = new Asset();

        sampleAsset.setAssetCode("OSC-001");
        sampleAsset.setName("Digital Oscilloscope");
        sampleAsset.setCategory(
                AssetCategory.TEST_INSTRUMENT);
        sampleAsset.setStatus(AssetStatus.AVAILABLE);
        sampleAsset.setManufacturer("Tektronix");
        sampleAsset.setPurchaseCost(
                new BigDecimal("1500.00"));
    }

    @Test
    void shouldCreateAssetSuccessfully() {

        when(assetRepository.existsByAssetCode("OSC-001"))
                .thenReturn(false);

        when(assetRepository.save(any(Asset.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        Asset result =
                assetService.createAsset(sampleAsset);

        assertNotNull(result);
        assertEquals("OSC-001", result.getAssetCode());
        assertEquals(
                AssetStatus.AVAILABLE,
                result.getStatus());

        verify(assetRepository).save(sampleAsset);
    }

    @Test
    void shouldNormalizeAssetCode() {

        sampleAsset.setAssetCode("  osc-001  ");

        when(assetRepository.existsByAssetCode("OSC-001"))
                .thenReturn(false);

        when(assetRepository.save(any(Asset.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        Asset result =
                assetService.createAsset(sampleAsset);

        assertEquals("OSC-001", result.getAssetCode());
    }

    @Test
    void shouldRejectDuplicateAssetCode() {

        when(assetRepository.existsByAssetCode("OSC-001"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> assetService.createAsset(sampleAsset));

        verify(assetRepository, never())
                .save(any(Asset.class));
    }

    @Test
    void shouldRejectBlankAssetCode() {

        sampleAsset.setAssetCode(" ");

        assertThrows(
                BusinessRuleException.class,
                () -> assetService.createAsset(sampleAsset));

        verifyNoInteractions(assetRepository);
    }

    @Test
    void shouldRetrieveAssetById() {

        when(assetRepository.findById(1L))
                .thenReturn(Optional.of(sampleAsset));

        Asset result = assetService.getAssetById(1L);

        assertEquals(
                "Digital Oscilloscope",
                result.getName());
    }

    @Test
    void shouldThrowExceptionForMissingAsset() {

        when(assetRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> assetService.getAssetById(999L));
    }

    @Test
    void shouldRetrieveAssetByCode() {

        when(assetRepository.findByAssetCode("OSC-001"))
                .thenReturn(Optional.of(sampleAsset));

        Asset result =
                assetService.getAssetByCode("osc-001");

        assertEquals("OSC-001", result.getAssetCode());
    }

    @Test
    void shouldSearchAssets() {

        Pageable pageable = PageRequest.of(0, 20);

        Page<Asset> page =
                new PageImpl<>(List.of(sampleAsset));

        when(assetRepository.searchAssets(
                "oscilloscope", pageable))
                .thenReturn(page);

        Page<Asset> result =
                assetService.searchAssets(
                        "oscilloscope", pageable);

        assertEquals(1, result.getTotalElements());

        assertEquals(
                "Digital Oscilloscope",
                result.getContent().get(0).getName());
    }

    @Test
    void shouldUpdateAssetStatus() {

        when(assetRepository.findById(1L))
                .thenReturn(Optional.of(sampleAsset));

        when(assetRepository.save(any(Asset.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        Asset result = assetService.updateStatus(
                1L, AssetStatus.IN_USE);

        assertEquals(
                AssetStatus.IN_USE,
                result.getStatus());
    }

    @Test
    void shouldRejectReactivationOfRetiredAsset() {

        sampleAsset.setStatus(AssetStatus.RETIRED);

        when(assetRepository.findById(1L))
                .thenReturn(Optional.of(sampleAsset));

        assertThrows(
                BusinessRuleException.class,
                () -> assetService.updateStatus(
                        1L, AssetStatus.AVAILABLE));

        verify(assetRepository, never())
                .save(any(Asset.class));
    }

    @Test
    void shouldDeleteAssetWithoutMaintenanceHistory() {

        when(assetRepository.findById(1L))
                .thenReturn(Optional.of(sampleAsset));

        when(maintenanceRepository.existsByAssetId(1L))
                .thenReturn(false);

        assetService.deleteAsset(1L);

        verify(assetRepository).delete(sampleAsset);
    }

    @Test
    void shouldPreventDeletionWithMaintenanceHistory() {

        when(assetRepository.findById(1L))
                .thenReturn(Optional.of(sampleAsset));

        when(maintenanceRepository.existsByAssetId(1L))
                .thenReturn(true);

        assertThrows(
                BusinessRuleException.class,
                () -> assetService.deleteAsset(1L));

        verify(assetRepository, never())
                .delete(any(Asset.class));
    }

    @Test
    void shouldReturnAssetStatistics() {

        when(assetRepository.count())
                .thenReturn(3L);

        when(assetRepository.countByStatus(
                AssetStatus.AVAILABLE))
                .thenReturn(2L);

        when(assetRepository.countByStatus(
                AssetStatus.IN_USE))
                .thenReturn(1L);

        Map<String, Long> result =
                assetService.getAssetStatistics();

        assertEquals(3L, result.get("totalAssets"));
        assertEquals(2L, result.get("AVAILABLE"));
        assertEquals(1L, result.get("IN_USE"));
        assertEquals(0L, result.get("RETIRED"));
    }
}
