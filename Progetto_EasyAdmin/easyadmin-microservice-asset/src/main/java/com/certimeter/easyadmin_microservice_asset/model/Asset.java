package com.certimeter.easyadmin_microservice_asset.model;

import com.certimeter.easyadmin_microservice_asset.enumeration.AssetStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 100)
    private String name;

    @Column(name = "tipologia", nullable = false, length = 50)
    private String type;

    @Column(name = "marca", nullable = false, length = 50)
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(name = "stato", nullable = false, length = 20)
    private AssetStatus status;

    @Column(name = "data_acquisto", nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "data_guasto")
    private LocalDate failureDate;

    @Column(name = "data_assegnazione_utente")
    private LocalDate userAssignmentDate;

    @Column(name = "id_user")
    private Long fkIdUser;
}
