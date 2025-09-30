package com.certimeter.easyadmin_microservice_bff.mapper;

import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOAsset;
import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOBasicAsset;
import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOCreateAsset;
import com.certimeter.easyadmin_microservice_bff.dto.employee.DTOAssetEmployee;
import com.certimeter.easyadmin_microservice_bff.model.Asset;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AssetMapper {

    DTOAsset assetToDTOAsset(Asset asset);

    Asset dtoAssetToAsset(DTOAsset dtoAsset);

    DTOCreateAsset assetToDTOCreateAsset(Asset asset);

    Asset dtoCreateAssetToAsset(DTOCreateAsset dtoCreateAsset);

    @Mapping(source = "fkIdUser", target = "idUser")
    DTOAssetEmployee toDTOAssetEmployee(DTOAsset dtoAsset);

    @Mapping(source = "idUser", target = "fkIdUser")
    DTOAsset toDTOAsset(DTOAssetEmployee dtoAssetEmployee);

    DTOBasicAsset dtoAssetToDTOBasicAsset(DTOAsset dtoAsset);

    DTOAsset dtoBasicAssetToDTOAsset(DTOBasicAsset dtoBasicAsset);

}
