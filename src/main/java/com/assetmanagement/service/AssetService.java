
package com.assetmanagement.service;

import com.assetmanagement.exception.BusinessRuleException;
import com.assetmanagement.exception.DuplicateResourceException;
import com.assetmanagement.exception.ResourceNotFoundException;
import com.assetmanagement.model.Asset;
import com.assetmanagement.model.AssetCategory;
import com.assetmanagement.model.AssetStatus;
import com.assetmanagement.repository.AssetRepository;
import com.assetmanagement.repository.MaintenanceRecordRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AssetService {

    private final AssetRepository assetRepository;
    private final MaintenanceRecordRepository
            maintenanceRepository;

    public AssetService(
            AssetRepository assetRepository,
            MaintenanceRecordRepository maintenanceRepository) {

        this.assetRepository = assetRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    @Transactional
    public Asset createAsset(Asset asset) {

        String assetCode = normalizeCode(
                asset.getAssetCode());

        if (assetRepository.existsByAssetCode(assetCode)) {
            throw new DuplicateResourceException(
                    "Asset code already exists: " + assetCode);
        }

        asset.setAssetCode(assetCode);

        if (asset.getStatus() == null) {
            asset.setStatus(AssetStatus.AVAILABLE);
        }

        return assetRepository.save(asset);
    }

    public Asset getAssetById(Long id) {

        return assetRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Asset", "id", id));
    }

    public Asset getAssetByCode(String assetCode) {

        return assetRepository
                .findByAssetCode(normalizeCode(assetCode))
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Asset",
                                "assetCode",
                                assetCode));
    }

    public Page<Asset> getAllAssets(Pageable pageable) {
        return assetRepository.findAll(pageable);
    }

    public Page<Asset> searchAssets(
            String keyword,
            Pageable pageable) {

        if (keyword == null || keyword.isBlank()) {
            return assetRepository.findAll(pageable);
        }

        return assetRepository.searchAssets(
                keyword.trim(),
                pageable);
    }

    public Page<Asset> getAssetsByCategory(
            AssetCategory category,
            Pageable pageable) {

        return assetRepository.findByCategory(
                category, pageable);
    }

    public Page<Asset> getAssetsByStatus(
            AssetStatus status,
            Pageable pageable) {

        return assetRepository.findByStatus(
                status, pageable);
    }

    @Transactional
    public Asset updateAsset(Long id, Asset updatedAsset) {

        Asset existing = getAssetById(id);

        String newCode = normalizeCode(
                updatedAsset.getAssetCode());

        if (!existing.getAssetCode().equals(newCode)
                && assetRepository.existsByAssetCode(newCode)) {

            throw new DuplicateResourceException(
                    "Asset code already exists: " + newCode);
        }

        existing.setAssetCode(newCode);
        existing.setName(updatedAsset.getName());
        existing.setDescription(updatedAsset.getDescription());
        existing.setCategory(updatedAsset.getCategory());
        existing.setManufacturer(updatedAsset.getManufacturer());
        existing.setModelNumber(updatedAsset.getModelNumber());
        existing.setSerialNumber(updatedAsset.getSerialNumber());
        existing.setLocation(updatedAsset.getLocation());
        existing.setPurchaseDate(updatedAsset.getPurchaseDate());
        existing.setPurchaseCost(updatedAsset.getPurchaseCost());

        return assetRepository.save(existing);
    }

    @Transactional
    public Asset updateStatus(
            Long id,
            AssetStatus status) {

        if (status == null) {
            throw new BusinessRuleException(
                    "Asset status is required");
        }

        Asset asset = getAssetById(id);

        if (asset.getStatus() == AssetStatus.RETIRED
                && status != AssetStatus.RETIRED) {

            throw new BusinessRuleException(
                    "A retired asset cannot be reactivated");
        }

        asset.setStatus(status);

        return assetRepository.save(asset);
    }

    @Transactional
    public void deleteAsset(Long id) {

        Asset asset = getAssetById(id);

        if (maintenanceRepository.existsByAssetId(id)) {

            throw new BusinessRuleException(
                    "Asset has maintenance history. "
                    + "Retire the asset instead of deleting it.");
        }

        assetRepository.delete(asset);
    }

    public Map<String, Long> getAssetStatistics() {

        Map<String, Long> statistics =
                new LinkedHashMap<>();

        statistics.put(
                "totalAssets",
                assetRepository.count());

        for (AssetStatus status : AssetStatus.values()) {

            statistics.put(
                    status.name(),
                    assetRepository.countByStatus(status));
        }

        return statistics;
    }

    private String normalizeCode(String assetCode) {

        if (assetCode == null || assetCode.isBlank()) {
            throw new BusinessRuleException(
                    "Asset code is required");
        }

        return assetCode.trim()
                .toUpperCase(Locale.ROOT);
    }
}
