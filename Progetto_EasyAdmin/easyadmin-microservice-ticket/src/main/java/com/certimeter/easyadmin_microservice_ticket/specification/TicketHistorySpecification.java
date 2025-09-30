package com.certimeter.easyadmin_microservice_ticket.specification;

import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_ticket.model.TicketHistory;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class TicketHistorySpecification {

    public static Specification<TicketHistory> searchTicketHistory(Long ticketId, Long userId, TicketStatus previousStatus, TicketStatus newStatus, TicketHistoryChange changeCode, LocalDateTime modifiedAt, String note) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();

            if (ticketId != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("fkIdTicket"), ticketId));
            }

            if (previousStatus != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("previousStatus"), previousStatus));
            }

            if (newStatus != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("newStatus"), newStatus));
            }

            if (userId != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("fkIdUser"), userId));
            }

            if (modifiedAt != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.greaterThanOrEqualTo(root.get("modifiedAt"), modifiedAt));
            }

            if (changeCode != null) {
                System.out.println("------------------------------- Searching for changeCode: " + changeCode);
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("changeCode"), changeCode));
            }

            if (note != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.like(root.get("note"), "%" + note + "%"));
            }

            return predicate;
        };
    }
}