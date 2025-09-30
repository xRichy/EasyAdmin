package com.certimeter.easyadmin_microservice_bff.dto.asset;

import com.certimeter.easyadmin_microservice_bff.enumeration.AssetStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    @NotBlank(message = "Name is mandatory")
    private String name;
    private String type;
    private String brand;

    @NotNull(message = "Status is mandatory")
    private AssetStatus status;

    @NotNull(message = "Purchase date is mandatory")
    private LocalDate purchaseDate;
    private LocalDate failureDate;
    private LocalDate userAssignmentDate;
    private Long fkIdUser;

}
