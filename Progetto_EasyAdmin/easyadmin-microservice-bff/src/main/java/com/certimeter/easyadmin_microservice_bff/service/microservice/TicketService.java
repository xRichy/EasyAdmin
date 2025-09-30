package com.certimeter.easyadmin_microservice_bff.service.microservice;

import com.certimeter.easyadmin_microservice_bff.context.RequestContext;
import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOAsset;
import com.certimeter.easyadmin_microservice_bff.dto.notification.DTOCreateNotification;
import com.certimeter.easyadmin_microservice_bff.dto.notification.DTONotificationChangeState;
import com.certimeter.easyadmin_microservice_bff.dto.notification.NotificationResponseDTO;
import com.certimeter.easyadmin_microservice_bff.dto.ticket.DTOChangeStatus;
import com.certimeter.easyadmin_microservice_bff.dto.ticket.DTOCreateTicket;
import com.certimeter.easyadmin_microservice_bff.dto.ticket.DTOTicket;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOBasicUser;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_bff.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_bff.exception.FailureException;
import com.certimeter.easyadmin_microservice_bff.mapper.AssetMapper;
import com.certimeter.easyadmin_microservice_bff.mapper.UserMapper;
import com.certimeter.easyadmin_microservice_bff.model.PageInfo;
import com.certimeter.easyadmin_microservice_bff.response.PagedResponse;
import com.certimeter.easyadmin_microservice_bff.response.Ticket.TicketResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final RestTemplate restTemplateTicketMicroservice;
    private static final String TICKET_SERVICE_URL = "http://localhost:8083/tickets";

    private final RequestContext requestContext;

    private final UserService userService;
    private final AssetService assetService;

    private final UserMapper userMapper;

    private final NotificationService notificationService;
    private final SimpMessagingTemplate messagingTemplate;

    private static final Map<TicketStatus, Set<TicketStatus>> STATE_TRANSITIONS = Map.of(
            TicketStatus.APERTO, Set.of(TicketStatus.IN_LAVORAZIONE, TicketStatus.RIFIUTATO),
            TicketStatus.IN_LAVORAZIONE, Set.of(TicketStatus.RISOLTO),
            TicketStatus.RIFIUTATO, Set.of(TicketStatus.RIFIUTATO),
            TicketStatus.RISOLTO, Set.of(TicketStatus.RISOLTO)
    );

    public DTOTicket getTicketById(Long idTicket) {
        try {
            ResponseEntity<DTOTicket> response = restTemplateTicketMicroservice.getForEntity(
                    TICKET_SERVICE_URL + "/" + idTicket, DTOTicket.class);
            return response.getBody();
        } catch (Exception e) {
            return null; // Se l'entità non viene trovata o c'è un errore, ritorna null
        }
    }

    public PagedResponse<DTOTicket> searchTickets(int page, int pageSize, String name, String description,
                                                  TicketStatus status, LocalDate openDate, LocalDate closeDate,
                                                  Long idUser, Long idAsset) {
        String url = TICKET_SERVICE_URL + "/search?page=" + page + "&pageSize=" + pageSize;

        if (name != null) url += "&name=" + name;
        if (description != null) url += "&description=" + description;
        if (status != null) url += "&status=" + status;
        if (openDate != null) url += "&openDate=" + openDate;
        if (closeDate != null) url += "&closeDate=" + closeDate;
        if (idUser != null) url += "&idUser=" + idUser;
        if (idAsset != null) url += "&idAsset=" + idAsset;

        try {
            ResponseEntity<PagedResponse<DTOTicket>> response = restTemplateTicketMicroservice.exchange(
                    url, HttpMethod.GET, null, new ParameterizedTypeReference<PagedResponse<DTOTicket>>() {}
            );
            return response.getBody();
        } catch (Exception e) {
            return new PagedResponse<>(List.of(), new PageInfo());
        }
    }

    public Long countActiveTickets(){

        ResponseEntity<Long> response = restTemplateTicketMicroservice.getForEntity(
                TICKET_SERVICE_URL + "/active/count", Long.class);
        return response.getBody();

    }

    public DTOTicket createTicket(DTOCreateTicket dtoCreateTicket) {

        //userService.getUserById(dtoCreateTicket.getFkIdUser());
        assetService.getAssetById(dtoCreateTicket.getFkIdAsset());
        Long modifiedByUserId = requestContext.getId_user();
        String url = TICKET_SERVICE_URL + "?modifiedByUserId=" + modifiedByUserId;
        return sendRequest(HttpMethod.POST, url, dtoCreateTicket, DTOCreateTicket.class, DTOTicket.class).getBody();
    }

    public DTOTicket updateTicketById(Long idTicket, DTOTicket dtoTicket) {

        if(dtoTicket.getFkIdUser() != null) {
            userService.getUserById(dtoTicket.getFkIdUser());
        }
        assetService.getAssetById(dtoTicket.getFkIdAsset());
        Long modifiedByUserId = requestContext.getId_user();
        String url = TICKET_SERVICE_URL + "/" + idTicket + "?modifiedByUserId=" + modifiedByUserId;
        return sendRequest(HttpMethod.PATCH, url, dtoTicket, DTOTicket.class, DTOTicket.class).getBody();
    }

    public DTOTicket changeStateTicket(Long idTicket, DTOChangeStatus newStatus){

        Long modifiedByUserId = requestContext.getId_user();
        newStatus.setModifiedByUserId(modifiedByUserId);
        String url = TICKET_SERVICE_URL + "/status/" + idTicket;

        DTOTicket ticket = sendRequest(HttpMethod.PATCH, url, newStatus, DTOChangeStatus.class, DTOTicket.class).getBody();

        if(ticket == null){
            throw new FailureException(ResponseEnum.UNEXPECTED_ERROR);
        }
        Long destinationId = ticket.getFkIdUser();

        DTOUser user = userService.getUserById(destinationId);
        if(user.getRole().equals(UserRoleEnum.ADMIN) || user.getRole().equals(UserRoleEnum.SUPERADMIN)){
            destinationId = 0L;
        }

        NotificationResponseDTO notificationChangeState =  new NotificationResponseDTO(
                0L, ticket.getId(), destinationId, 0L, LocalDateTime.now(), false, ticket.getName(),
                ticket.getDescription(), newStatus.getStatus().name(), null
        );

        System.out.println(notificationChangeState);

        messagingTemplate.convertAndSend("/topic/notifications/" + destinationId,notificationChangeState);

        return ticket;

    }

    public void deleteTicketById(Long idTicket) {
        String url = TICKET_SERVICE_URL + "/" + idTicket;
        restTemplateTicketMicroservice.exchange(url, HttpMethod.DELETE, null, Void.class);
    }

    public TicketResponse getFullTicketById(Long idTicket) {
        DTOTicket dtoTicket = getTicketById(idTicket);
        DTOBasicUser user = safeGetUser(dtoTicket.getFkIdUser());
        DTOAsset asset = safeGetAsset(dtoTicket.getFkIdAsset());

        return new TicketResponse(dtoTicket, user, asset);
    }

    public PagedResponse<TicketResponse> searchFullTickets(int page, int pageSize, String name, String description,
                                                           TicketStatus status, LocalDate openDate, LocalDate closeDate,
                                                           Long idUser, Long idAsset) {
        PagedResponse<DTOTicket> pagedTickets = searchTickets(page, pageSize, name, description, status, openDate, closeDate, idUser, idAsset);

        List<TicketResponse> content = pagedTickets.getContent().stream()
                .map(ticket -> {
                    DTOBasicUser user = safeGetUser(ticket.getFkIdUser());
                    DTOAsset asset = safeGetAsset(ticket.getFkIdAsset());
                    return new TicketResponse(ticket, user, asset);
                })
                .toList();

        return new PagedResponse<>(content, pagedTickets.getPage());
    }

    // Metodo per recuperare l'utente con gestione dell'errore
    private DTOBasicUser safeGetUser(Long userId) {
        try {
            return userMapper.dtoUserToDTOBasicUser(userService.getUserById(userId));
        } catch (Exception e) {
            return null;
        }
    }

    // Metodo per recuperare l'asset con gestione dell'errore
    private DTOAsset safeGetAsset(Long assetId) {
        try {
            return assetService.getAssetById(assetId);
        } catch (Exception e) {
            return null;
        }
    }

    private <T, R> ResponseEntity<R> sendRequest(HttpMethod method, String url, T requestBody, Class<T> requestClass, Class<R> responseClass) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<T> entity = new HttpEntity<>(requestBody, headers);
        return restTemplateTicketMicroservice.exchange(url, method, entity, responseClass);
    }
}
