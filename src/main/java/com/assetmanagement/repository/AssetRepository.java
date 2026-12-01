
package com.assetmanagement.repository;

import com.assetmanagement.model.Asset;
import com.assetmanagement.model.AssetCategory;
import com.assetmanagement.model.AssetStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssetRepository
        extends JpaRepository<Asset, Long> {

    Optional<Asset> findByAssetCode(String assetCode);

    boolean existsByAssetCode(String assetCode);

    Page<Asset> findByCategory(
            AssetCategory category,
            Pageable pageable);

    Page<Asset> findByStatus(
            AssetStatus status,
            Pageable pageable);

    long countByStatus(AssetStatus status);

    long countByCategory(AssetCategory category);

    @Query("""
        SELECT a FROM Asset a
        WHERE LOWER(a.name)
            LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(a.assetCode)
            LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(a.manufacturer)
            LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(a.location)
            LIKE LOWER(CONCAT('%', :keyword, '%'))
        """)
    Page<Asset> searchAssets(
            @Param("keyword") String keyword,
            Pageable pageable);
}
