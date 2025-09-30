package com.certimeter.easyadmin_microservice_bff.dto.employee;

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
public class DTOAssetEmployee {

    private Long id;

    @NotBlank(message = "Name is mandatory")
    private String name;
    private String type;
    private String brand;

    @NotBlank(message = "Status is mandatory")
    private AssetStatus status;

    private LocalDate failureDate;
    private LocalDate userAssignmentDate;
    private Long idUser;

}

