package com.certimeter.easyadmin_microservice_bff.response.asset;

import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOAsset;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOBasicUser;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AssetResponse {
    private DTOBasicUser user;
    private DTOAsset asset;
}
