package com.certimeter.easyadmin_microservice_ticket.service;

import com.certimeter.easyadmin_microservice_ticket.dto.notification.DTOCreateNotification;
import com.certimeter.easyadmin_microservice_ticket.dto.notification.NotificationResponseDTO;
import com.certimeter.easyadmin_microservice_ticket.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_ticket.exception.FailureException;
import com.certimeter.easyadmin_microservice_ticket.mapper.NotificationMapper;
import com.certimeter.easyadmin_microservice_ticket.model.Notification;
import com.certimeter.easyadmin_microservice_ticket.model.Ticket;
import com.certimeter.easyadmin_microservice_ticket.model.TicketHistory;
import com.certimeter.easyadmin_microservice_ticket.repository.NotificationRepository;
import com.certimeter.easyadmin_microservice_ticket.repository.TicketHistoryRepository;
import com.certimeter.easyadmin_microservice_ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final TicketRepository ticketRepository;
    private final TicketHistoryRepository ticketHistoryRepository;
    private final NotificationMapper notificationMapper;
    private Notification saved;

    public NotificationResponseDTO createNotification(DTOCreateNotification dto){
        Ticket ticket = ticketRepository.findById(dto.getTicketId())
                .orElseThrow(() -> new RuntimeException("Ticket non trovato"));

        TicketHistory ticketHistory = ticketHistoryRepository.findById(dto.getTicketHistoryId())
                .orElseThrow(() -> new RuntimeException("TicketHistory non trovato"));

        Notification notification = notificationMapper.toEntity(dto);
        Notification saved = notificationRepository.save(notification);

        return notificationMapper.toDto(saved, ticket, ticketHistory);
    }

    public List<NotificationResponseDTO> getUnreadByUserId(Long userId) {
        return notificationRepository.findByUserIdAndReadFalse(userId).stream()
                .map(notification -> {
                    Ticket ticket = notification.getTicket();
                    TicketHistory ticketHistory = notification.getTicketHistory();
                    return notificationMapper.toDto(notification, ticket, ticketHistory);
                })
                .toList();
    }

    public void markAsRead(Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notifica non trovata"));
        n.setRead(true);
        n.setTimestampRead(LocalDateTime.now());
        notificationRepository.save(n);
    }

    public void markAsReadAllNotificationOfTicket(Long idTicket) {
        List<Notification> notifications = notificationRepository.findByTicketIdAndReadFalse(idTicket);
        LocalDateTime now = LocalDateTime.now();
        notifications.forEach(n -> {
            n.setRead(true);
            n.setTimestampRead(now);
        });
        notificationRepository.saveAll(notifications);
    }


    public void markAllAsRead(Long userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalse(userId);
        LocalDateTime now = LocalDateTime.now();
        unread.forEach(n -> {
            n.setRead(true);
            n.setTimestampRead(now);
        });
        notificationRepository.saveAll(unread);
    }

    public void deleteNotification(Long notificationId){
        if(!notificationRepository.existsById(notificationId)){
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        notificationRepository.deleteById(notificationId);
    }

    public void deleteNotificationByTicketHistoryId(Long ticketHistoryId){

        Notification notification = notificationRepository.findByTicketHistoryId(ticketHistoryId);
        deleteNotification(notification.getId());
    }
}

