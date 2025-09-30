package com.certimeter.easyadmin_microservice_bff.service.microservice;

import com.certimeter.easyadmin_microservice_bff.context.RequestContext;
import com.certimeter.easyadmin_microservice_bff.dto.notification.DTOCreateNotification;
import com.certimeter.easyadmin_microservice_bff.dto.notification.DTONotification;
import com.certimeter.easyadmin_microservice_bff.dto.ticket.DTOTicket;
import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOAddNoteTicketHistory;
import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOCreateTicketHistory;
import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOTicketHistory;
import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOTicketHistoryMessage;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOBasicUser;
import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_bff.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_bff.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_bff.exception.FailureException;
import com.certimeter.easyadmin_microservice_bff.mapper.UserMapper;
import com.certimeter.easyadmin_microservice_bff.model.PageInfo;
import com.certimeter.easyadmin_microservice_bff.response.PagedResponse;
import com.certimeter.easyadmin_microservice_bff.response.Ticket.CountStatesMonthResponse;
import com.certimeter.easyadmin_microservice_bff.response.ticket_history.TicketHistoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketHistoryService {

    private final RestTemplate restTemplateTicketMicroservice;

    private static final String TICKET_HISTORY_SERVICE_URL = "http://localhost:8083/ticket-history";
    private final RequestContext requestContext;
    private final NotificationService notificationService;
    private final UserService userService;
    private final TicketService ticketService;
    private final UserMapper userMapper;

    public DTOTicketHistory getTicketHistoryById(Long id) {
        ResponseEntity<DTOTicketHistory> response = restTemplateTicketMicroservice.getForEntity(
                TICKET_HISTORY_SERVICE_URL + "/" + id, DTOTicketHistory.class);
        return response.getBody();
    }

    public PagedResponse<DTOTicketHistory> searchTicketHistory(int page, int pageSize, Long idTicket, Long idUser,
                                                               TicketStatus previousStatus, TicketStatus newStatus,
                                                               TicketHistoryChange change, LocalDateTime modifiedAt,
                                                               String note) {
        String url = TICKET_HISTORY_SERVICE_URL + "/search?page=" + page + "&pageSize=" + pageSize;

        if (idTicket != null) url += "&fkIdTicket=" + idTicket;
        if (idUser != null) url += "&fkIdUser=" + idUser;
        if (previousStatus != null) url += "&previousStatus=" + previousStatus;
        if (newStatus != null) url += "&newStatus=" + newStatus;
        if (change != null) url += "&changeCode=" + change;
        if (modifiedAt != null) url += "&modifiedAt=" + modifiedAt;
        if (note != null) url += "&note=" + note;

        ResponseEntity<PagedResponse<DTOTicketHistory>> response = restTemplateTicketMicroservice.exchange(
                url, HttpMethod.GET, null, new ParameterizedTypeReference<PagedResponse<DTOTicketHistory>>() {}
        );

        return response.getBody();
    }

    public PagedResponse<TicketHistoryResponse> getTicketHistoryAndEmailsByTicketId(int page, int pageSize, Long idTicket){

        Map<Long, String> mapTicketHistoryEmails = new HashMap<>();

        PagedResponse<DTOTicketHistory> response = searchTicketHistory(page, pageSize, idTicket, null, null, null, null, null, null);

        List<TicketHistoryResponse> ticketHistoryResponseList = response.getContent().stream().map(ticketHistory -> {
            if(!mapTicketHistoryEmails.containsKey(ticketHistory.getId())){
                String email = safeGetUser(ticketHistory.getFkIdUser()).getEmail();
                mapTicketHistoryEmails.put(ticketHistory.getFkIdUser(), email);
                return new TicketHistoryResponse(ticketHistory, email);
            }else{
                return new TicketHistoryResponse(ticketHistory, mapTicketHistoryEmails.get(ticketHistory.getFkIdUser()));
            }

        }).toList();

        return new PagedResponse<>(ticketHistoryResponseList, response.getPage());
    }

    public CountStatesMonthResponse countStatesPerMonth(){

        String url = TICKET_HISTORY_SERVICE_URL + "/states";
        ResponseEntity<CountStatesMonthResponse> response = restTemplateTicketMicroservice.exchange(
                url, HttpMethod.GET, null, new ParameterizedTypeReference<CountStatesMonthResponse>() {}
        );
        return response.getBody();

    }

    public DTOTicketHistory createTicketHistory(DTOCreateTicketHistory dtoCreateTicketHistory) {
        dtoCreateTicketHistory.setFkIdTicket(requestContext.getId_user());
        return sendRequest(HttpMethod.POST, TICKET_HISTORY_SERVICE_URL, dtoCreateTicketHistory, DTOCreateTicketHistory.class, DTOTicketHistory.class).getBody();
    }

    public void deleteTicketHistoryById(Long id) {
        String url = TICKET_HISTORY_SERVICE_URL + "/" + id;
        restTemplateTicketMicroservice.exchange(url, HttpMethod.DELETE, null, Void.class);
    }

    public DTOTicketHistory addNote(Long idTicket, DTOAddNoteTicketHistory dtoAddNoteTicketHistory) {
        dtoAddNoteTicketHistory.setFkIdUser(requestContext.getId_user());
        if(requestContext.getRole().equals(UserRoleEnum.EMPLOYEE)){
            dtoAddNoteTicketHistory.setChangeCode(TicketHistoryChange.AGGIUNTA_NOTA_DIPENDENTE);
        }else{
            dtoAddNoteTicketHistory.setChangeCode(TicketHistoryChange.AGGIUNTA_NOTA_ADMIN);
        }
        String url = TICKET_HISTORY_SERVICE_URL + "/" + idTicket + "/add-note";
        DTOTicketHistory history = sendRequest(HttpMethod.POST, url, dtoAddNoteTicketHistory, DTOAddNoteTicketHistory.class, DTOTicketHistory.class).getBody();

        if(history == null){
            throw new FailureException(ResponseEnum.UNEXPECTED_ERROR);
        }

        DTOCreateNotification notification;

        if (requestContext.getRole().equals(UserRoleEnum.EMPLOYEE)) {
            notification = new DTOCreateNotification(idTicket, 0L,history.getId());

        } else {
            Long destinationId = ticketService.getTicketById(idTicket).getFkIdUser();
            notification = new DTOCreateNotification(idTicket, destinationId, history.getId());

        }
        notificationService.sendNotification(notification);

        return history;
    }

    public PagedResponse<DTOTicketHistoryMessage> getChatByTicketId(Long idTicket, TicketHistoryChange change) {
        PagedResponse<DTOTicketHistory> response = null;
        try{
            response = searchTicketHistory(0, 1000000, idTicket, null, null, null, change, null, null);
        } catch (Exception e) {
            System.out.println(e);
            return new PagedResponse<>(new ArrayList<>(), new PageInfo(0,0,0,0));
        }

        return convertToMessage(response);
    }

    private <T, R> ResponseEntity<R> sendRequest(HttpMethod method, String url, T requestBody, Class<T> requestClass, Class<R> responseClass) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<T> entity = new HttpEntity<>(requestBody, headers);
        return restTemplateTicketMicroservice.exchange(url, method, entity, responseClass);
    }

    private PagedResponse<DTOTicketHistoryMessage> convertToMessage(PagedResponse<DTOTicketHistory> ticketHistoryPagedResponse) {
        Map<Long, String> mapIdWithEmails = new HashMap<>();
        if(ticketHistoryPagedResponse.getContent() != null) {
            List<DTOTicketHistoryMessage> messages = ticketHistoryPagedResponse.getContent().stream()
                    .map(ticketHistory -> {
                        DTOTicketHistoryMessage message = new DTOTicketHistoryMessage();
                        message.setId(ticketHistory.getId());
                        message.setIdUser(ticketHistory.getFkIdUser());
                        message.setModifiedAt(ticketHistory.getModifiedAt());
                        message.setNote(ticketHistory.getNote());

                        if(mapIdWithEmails.containsKey(ticketHistory.getFkIdUser())){
                            message.setEmail(mapIdWithEmails.get(ticketHistory.getFkIdUser()));
                        }else{
                            String email = userService.getUserById(ticketHistory.getFkIdUser()).getEmail();
                            mapIdWithEmails.put(ticketHistory.getFkIdUser(), email);
                            message.setEmail(email);
                        }

                        return message;
                    })
                    .collect(Collectors.toList());

            PageInfo pageInfo = ticketHistoryPagedResponse.getPage();
            return new PagedResponse<>(messages, pageInfo);
        }else{
            return new PagedResponse<>(new ArrayList<>(), new PageInfo(0,0,0,0));
        }
    }

    private DTOBasicUser safeGetUser(Long userId) {
        try {
            return userMapper.dtoUserToDTOBasicUser(userService.getUserById(userId));
        } catch (Exception e) {
            return null;
        }
    }


}

