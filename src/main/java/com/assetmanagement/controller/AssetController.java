
package com.assetmanagement.controller;

import com.assetmanagement.dto.AssetRequest;
import com.assetmanagement.dto.AssetResponse;
import com.assetmanagement.model.Asset;
import com.assetmanagement.model.AssetCategory;
import com.assetmanagement.model.AssetStatus;
import com.assetmanagement.service.AssetService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @PostMapping
    public ResponseEntity<AssetResponse> createAsset(
            @Valid @RequestBody AssetRequest request) {

        Asset asset = assetService.createAsset(
                request.toEntity());

        URI location = URI.create(
                "/api/v1/assets/" + asset.getId());

        return ResponseEntity
                .created(location)
                .body(AssetResponse.from(asset));
    }

    @GetMapping
    public Page<AssetResponse> getAllAssets(
            @PageableDefault(size = 20, sort = "id")
            Pageable pageable) {

        return assetService
                .getAllAssets(pageable)
                .map(AssetResponse::from);
    }

    @GetMapping("/{id}")
    public AssetResponse getAssetById(
            @PathVariable Long id) {

        return AssetResponse.from(
                assetService.getAssetById(id));
    }

    @GetMapping("/code/{assetCode}")
    public AssetResponse getAssetByCode(
            @PathVariable String assetCode) {

        return AssetResponse.from(
                assetService.getAssetByCode(assetCode));
    }

    @GetMapping("/search")
    public Page<AssetResponse> searchAssets(
            @RequestParam(defaultValue = "")
            String keyword,

            @PageableDefault(size = 20, sort = "id")
            Pageable pageable) {

        return assetService
                .searchAssets(keyword, pageable)
                .map(AssetResponse::from);
    }

    @GetMapping("/category/{category}")
    public Page<AssetResponse> getAssetsByCategory(
            @PathVariable AssetCategory category,

            @PageableDefault(size = 20, sort = "id")
            Pageable pageable) {

        return assetService
                .getAssetsByCategory(category, pageable)
                .map(AssetResponse::from);
    }

    @GetMapping("/status/{status}")
    public Page<AssetResponse> getAssetsByStatus(
            @PathVariable AssetStatus status,

            @PageableDefault(size = 20, sort = "id")
            Pageable pageable) {

        return assetService
                .getAssetsByStatus(status, pageable)
                .map(AssetResponse::from);
    }

    @PutMapping("/{id}")
    public AssetResponse updateAsset(
            @PathVariable Long id,

            @Valid @RequestBody AssetRequest request) {

        return AssetResponse.from(
                assetService.updateAsset(
                        id,
                        request.toEntity()));
    }

    @PatchMapping("/{id}/status")
    public AssetResponse updateStatus(
            @PathVariable Long id,
            @RequestParam AssetStatus status) {

        return AssetResponse.from(
                assetService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(
            @PathVariable Long id) {

        assetService.deleteAsset(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    public Map<String, Long> getStatistics() {

        return assetService.getAssetStatistics();
    }
}
