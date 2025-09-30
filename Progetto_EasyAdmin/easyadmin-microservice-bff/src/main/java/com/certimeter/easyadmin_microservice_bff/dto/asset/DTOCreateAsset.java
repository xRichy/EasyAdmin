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
public class DTOCreateAsset {

    @NotBlank(message = "Il nome dell'asset è obbligatorio.")
    private String name;

    @NotBlank(message = "La tipologia dell'asset è obbligatoria.")
    private String type;

    @NotBlank(message = "La marca dell'asset è obbligatoria.")
    private String brand;

    @NotNull(message = "Lo stato dell'asset è obbligatorio.")
    private AssetStatus status;

    @NotNull(message = "La data di acquisto è obbligatoria.")
    private LocalDate purchaseDate;

    private LocalDate failureDate;

    private LocalDate userAssignmentDate;

    private Long fkIdUser;
}
