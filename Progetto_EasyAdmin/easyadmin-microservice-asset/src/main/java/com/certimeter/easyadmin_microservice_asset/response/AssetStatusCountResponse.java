package com.certimeter.easyadmin_microservice_asset.response;

import com.certimeter.easyadmin_microservice_asset.enumeration.AssetStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AssetStatusCountResponse {

    private AssetStatus status;
    private Long count;

}
