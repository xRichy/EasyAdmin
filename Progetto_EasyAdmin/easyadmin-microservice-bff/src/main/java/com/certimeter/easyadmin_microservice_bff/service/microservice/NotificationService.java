package com.certimeter.easyadmin_microservice_bff.service.microservice;

import com.certimeter.easyadmin_microservice_bff.context.RequestContext;
import com.certimeter.easyadmin_microservice_bff.dto.notification.DTOCreateNotification;
import com.certimeter.easyadmin_microservice_bff.dto.notification.DTONotification;
import com.certimeter.easyadmin_microservice_bff.dto.notification.NotificationResponseDTO;
import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_bff.exception.FailureException;
import com.certimeter.easyadmin_microservice_bff.filter.LogEndpointFilter;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final RestTemplate restTemplateTicketMicroservice;
    private static final String NOTIFICATION_URL = "http://localhost:8083/notifications";

    private static final Logger LOGGER = LoggerFactory.getLogger(LogEndpointFilter.class);
    private final SimpMessagingTemplate messagingTemplate;
    private final RequestContext requestContext;

    public NotificationResponseDTO createNotification(DTOCreateNotification dto) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<DTOCreateNotification> request = new HttpEntity<>(dto, headers);

        return restTemplateTicketMicroservice
                .exchange(NOTIFICATION_URL, HttpMethod.POST, request, NotificationResponseDTO.class)
                .getBody();
    }

    public List<NotificationResponseDTO> getUnreadNotifications(Long userId) {
        //checkPermission(userId);

        String url = NOTIFICATION_URL + "/unread/" + userId;
        return restTemplateTicketMicroservice.exchange(
                url, HttpMethod.GET, null,
                new ParameterizedTypeReference<List<NotificationResponseDTO>>() {}
        ).getBody();
    }

    public void markNotificationAsRead(Long id) {
        restTemplateTicketMicroservice.exchange(
                NOTIFICATION_URL + "/" + id + "/read", HttpMethod.PATCH, null, Void.class);
    }

    public void markAllAsRead(Long userId) {
        //checkPermission(userId);
        restTemplateTicketMicroservice.exchange(
                NOTIFICATION_URL + "/read-all/" + userId, HttpMethod.PATCH, null, Void.class);
    }

    public void markAsReadAllNotificationOfTicket(Long idTicket){
        restTemplateTicketMicroservice.exchange(
                NOTIFICATION_URL + "/read-for-ticket/" + idTicket, HttpMethod.PATCH, null, Void.class
        );
    }

    public void sendNotification(DTOCreateNotification dtoCreateNotification){
        NotificationResponseDTO response = createNotification(dtoCreateNotification);
        try {
            messagingTemplate.convertAndSend("/topic/notifications/" + dtoCreateNotification.getUserId(),
                    response);
        }catch (Exception e){
            LOGGER.error("Errore durante l'invio della notifica tramite WebSocket: {}", e.getMessage());
        }
    }

    private void checkPermission(Long userId){
        Long userIdContext = requestContext.getId_user();
        if(userId != 0L && !userId.equals(userIdContext)){
            throw new FailureException(ResponseEnum.FORBIDDEN);
        }
        if(userId == 0L){
            if (!requestContext.getRole().equals("ADMIN") && !requestContext.getRole().equals("SUPERADMIN")) {
                throw new FailureException(ResponseEnum.FORBIDDEN);
            }
        }
    }

}
