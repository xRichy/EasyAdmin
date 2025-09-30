package com.certimeter.easyadmin_microservice_asset.mapper;

import com.certimeter.easyadmin_microservice_asset.dto.DTOAsset;
import com.certimeter.easyadmin_microservice_asset.dto.DTOBasicAsset;
import com.certimeter.easyadmin_microservice_asset.dto.DTOCreateAsset;
import com.certimeter.easyadmin_microservice_asset.model.Asset;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AssetMapper {

    DTOAsset assetToDTOAsset(Asset asset);

    Asset dtoAssetToAsset(DTOAsset dtoAsset);

    DTOCreateAsset assetToDTOCreateAsset(Asset asset);

    Asset dtoCreateAssetToAsset(DTOCreateAsset dtoCreateAsset);

    DTOBasicAsset assetTODTOBasicAsset(Asset asset);

    Asset dtoBasicAssetToAsset(DTOBasicAsset dtoBasicAsset);

}
