package com.certimeter.easyadmin_microservice_bff.model;

import com.certimeter.easyadmin_microservice_bff.enumeration.AssetStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class Asset {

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
