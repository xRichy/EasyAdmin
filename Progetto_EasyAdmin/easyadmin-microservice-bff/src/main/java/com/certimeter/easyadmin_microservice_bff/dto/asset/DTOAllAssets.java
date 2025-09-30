package com.certimeter.easyadmin_microservice_bff.dto.asset;

import com.certimeter.easyadmin_microservice_bff.enumeration.AssetStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOAllAssets {

    private Long id;
    private String name;
    private AssetStatus status;
    private LocalDate purchaseDate;

}
