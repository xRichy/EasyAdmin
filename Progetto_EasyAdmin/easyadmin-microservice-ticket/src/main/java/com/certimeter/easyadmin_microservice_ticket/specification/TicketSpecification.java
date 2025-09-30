package com.certimeter.easyadmin_microservice_ticket.specification;

import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_ticket.model.Ticket;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class TicketSpecification {

    public static Specification<Ticket> searchTickets(String name, String description, TicketStatus status, LocalDate openDate, LocalDate closeDate, Long userId, Long assetId) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();

            if (name != null && !name.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("name"), "%" + name + "%"));
            }

            if (description != null && !description.isEmpty()) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("description"), "%" + description + "%"));
            }

            if (status != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("status"), status));
            }

            if (openDate != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("openDate"), openDate));
            }

            if (closeDate != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("closeDate"), closeDate));
            }

            if (userId != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("fkIdUser"), userId));
            }

            if (assetId != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("fkIdAsset"), assetId));
            }

            return predicate;
        };
    }
}