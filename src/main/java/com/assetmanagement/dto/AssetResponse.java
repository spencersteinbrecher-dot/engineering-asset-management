
package com.assetmanagement.dto;

import com.assetmanagement.model.Asset;
import com.assetmanagement.model.AssetCategory;
import com.assetmanagement.model.AssetStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AssetResponse(

        Long id,
        String assetCode,
        String name,
        String description,
        AssetCategory category,
        AssetStatus status,
        String manufacturer,
        String modelNumber,
        String serialNumber,
        String location,
        LocalDate purchaseDate,
        BigDecimal purchaseCost,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {

    public static AssetResponse from(Asset asset) {

        return new AssetResponse(
                asset.getId(),
                asset.getAssetCode(),
                asset.getName(),
                asset.getDescription(),
                asset.getCategory(),
                asset.getStatus(),
                asset.getManufacturer(),
                asset.getModelNumber(),
                asset.getSerialNumber(),
                asset.getLocation(),
                asset.getPurchaseDate(),
                asset.getPurchaseCost(),
                asset.getCreatedAt(),
                asset.getUpdatedAt()
        );
    }
}
