package com.certimeter.easyadmin_microservice_asset.dto;

import com.certimeter.easyadmin_microservice_asset.enumeration.AssetStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOBasicAsset {

    private Long id;
    private String name;
    private AssetStatus status;
    private LocalDate purchaseDate;

}
