package com.certimeter.easyadmin_microservice_asset.utility;

import com.certimeter.easyadmin_microservice_asset.dto.DTOAsset;
import com.certimeter.easyadmin_microservice_asset.enumeration.AssetStatus;
import com.certimeter.easyadmin_microservice_asset.model.Asset;

public class AssetUtility {

    public static void updateAssetFields(Asset asset, DTOAsset dtoAsset) {

        if (dtoAsset.getName() != null) {
            asset.setName(dtoAsset.getName());
        }

        if (dtoAsset.getType() != null) {
            asset.setType(dtoAsset.getType());
        }

        if (dtoAsset.getBrand() != null) {
            asset.setBrand(dtoAsset.getBrand());
        }

        if (dtoAsset.getStatus() != null) {
            asset.setStatus(dtoAsset.getStatus());
        }

        if (dtoAsset.getPurchaseDate() != null) {
            asset.setPurchaseDate(dtoAsset.getPurchaseDate());
        }

        asset.setFailureDate(dtoAsset.getFailureDate());

        asset.setUserAssignmentDate(dtoAsset.getUserAssignmentDate());

        asset.setFkIdUser(dtoAsset.getFkIdUser());

    }

    public static boolean isValidAssetStatus(AssetStatus status) {

        for (AssetStatus validStatus : AssetStatus.values()) {
            if (validStatus == status) {
                return true;
            }
        }
        return false;

    }

}
