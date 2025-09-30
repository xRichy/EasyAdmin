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
public class DTOAsset {

    private Long id;
    private String name;
    private String type;
    private String brand;
    private AssetStatus status;
    private LocalDate purchaseDate;
    private LocalDate failureDate;
    private LocalDate userAssignmentDate;
    private Long fkIdUser;

}
