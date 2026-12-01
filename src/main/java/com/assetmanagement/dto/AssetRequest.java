
package com.assetmanagement.dto;

import com.assetmanagement.model.Asset;
import com.assetmanagement.model.AssetCategory;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AssetRequest(

        @NotBlank
        @Size(max = 50)
        String assetCode,

        @NotBlank
        @Size(max = 150)
        String name,

        @Size(max = 1000)
        String description,

        @NotNull
        AssetCategory category,

        @Size(max = 100)
        String manufacturer,

        @Size(max = 100)
        String modelNumber,

        @Size(max = 100)
        String serialNumber,

        @Size(max = 150)
        String location,

        @PastOrPresent
        LocalDate purchaseDate,

        @DecimalMin("0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal purchaseCost

) {

    public Asset toEntity() {

        Asset asset = new Asset();

        asset.setAssetCode(assetCode);
        asset.setName(name);
        asset.setDescription(description);
        asset.setCategory(category);
        asset.setManufacturer(manufacturer);
        asset.setModelNumber(modelNumber);
        asset.setSerialNumber(serialNumber);
        asset.setLocation(location);
        asset.setPurchaseDate(purchaseDate);
        asset.setPurchaseCost(purchaseCost);

        return asset;
    }
}
