package com.certimeter.easyadmin_microservice_ticket.repository;

import com.certimeter.easyadmin_microservice_ticket.model.TicketHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketHistoryRepository extends JpaRepository<TicketHistory, Long>, JpaSpecificationExecutor<TicketHistory> {



}
