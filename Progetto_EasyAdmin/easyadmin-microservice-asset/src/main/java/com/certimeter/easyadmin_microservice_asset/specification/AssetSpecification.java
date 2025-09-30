package com.certimeter.easyadmin_microservice_asset.specification;


import com.certimeter.easyadmin_microservice_asset.enumeration.AssetStatus;
import com.certimeter.easyadmin_microservice_asset.model.Asset;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;


public class AssetSpecification {

    public static Specification<Asset> searchAssets(String name, String type, String brand, AssetStatus status,
                                                    LocalDate purchaseDate, LocalDate failureDate,
                                                    LocalDate userAssignmentDate, Long fkIdUser) {

        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();

            if (name != null && !name.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("name"), "%" + name + "%"));
            }

            if (type != null && !type.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("type"), "%" + type + "%"));
            }

            if (brand != null && !brand.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("brand"), "%" + brand + "%"));
            }

            if (status != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("status"), status));
            }

            if (purchaseDate != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("purchaseDate"), purchaseDate));
            }

            if (failureDate != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("failureDate"), failureDate));
            }

            if (userAssignmentDate != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("userAssignmentDate"), userAssignmentDate));
            }

            if (fkIdUser != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("fkIdUser"), fkIdUser));
            }

            return predicate;
        };
    }
}