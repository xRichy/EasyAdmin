package com.certimeter.easyadmin_microservice_bff.response.asset;

import com.certimeter.easyadmin_microservice_bff.enumeration.AssetStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AssetStatusCountResponse {

    private AssetStatus status;
    private Long count;

}