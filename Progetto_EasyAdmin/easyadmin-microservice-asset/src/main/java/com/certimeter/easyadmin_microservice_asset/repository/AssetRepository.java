package com.certimeter.easyadmin_microservice_asset.repository;

import com.certimeter.easyadmin_microservice_asset.model.Asset;
import com.certimeter.easyadmin_microservice_asset.response.AssetStatusCountResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long>, JpaSpecificationExecutor<Asset> {

    @Query("SELECT new com.certimeter.easyadmin_microservice_asset.response.AssetStatusCountResponse(a.status, COUNT(a)) FROM Asset a GROUP BY a.status")
    List<AssetStatusCountResponse> countAssetsByStatus();
}
