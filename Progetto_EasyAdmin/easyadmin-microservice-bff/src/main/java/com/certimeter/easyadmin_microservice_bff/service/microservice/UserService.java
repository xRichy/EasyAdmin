package com.certimeter.easyadmin_microservice_bff.service.microservice;

import com.certimeter.easyadmin_microservice_bff.dto.auth.DTOLogin;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOAllUsers;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_bff.response.PagedResponse;
import com.certimeter.easyadmin_microservice_bff.response.auth.LoginResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final RestTemplate restTemplateUserMicroservice;
    private static final String USER_SERVICE_URL = "http://localhost:8081/users";
    private static final String LOGIN_USER_SERVICE_URL = "http://localhost:8081/login";

    public DTOUser getUserById(Long idUser) {

        ResponseEntity<DTOUser> response = restTemplateUserMicroservice.getForEntity(
                USER_SERVICE_URL + "/" + idUser, DTOUser.class);

        return response.getBody();

    }

    public PagedResponse<DTOUser> searchUsers(int page, int pageSize, UserRoleEnum role, String name, String surname,
                                     String username, String email, String phone) {
        String url = USER_SERVICE_URL + "/search?page=" + page + "&pageSize=" + pageSize;

        if (role != null) url += "&role=" + role;
        if (name != null) url += "&name=" + name;
        if (surname != null) url += "&surname=" + surname;
        if (username != null) url += "&username=" + username;
        if (email != null) url += "&email=" + email;
        if (phone != null) url += "&phone=" + phone;

        ResponseEntity<PagedResponse<DTOUser>> response = restTemplateUserMicroservice.exchange(
                url, HttpMethod.GET, null, new ParameterizedTypeReference<PagedResponse<DTOUser>>() {}
        );

        return response.getBody();
    }

    public Long countUsers() {

        ResponseEntity<Long> response = restTemplateUserMicroservice.getForEntity(
                USER_SERVICE_URL + "/count", Long.class);

        return response.getBody();

    }

    public List<DTOAllUsers> getAllUsers(){

        ResponseEntity<List<DTOAllUsers>> response = restTemplateUserMicroservice.exchange(
                USER_SERVICE_URL + "/all", HttpMethod.GET, null, new ParameterizedTypeReference<List<DTOAllUsers>>() {});

        return  response.getBody();

    }

    public DTOUser createUser(DTOUser dtoUser) {
        return sendRequest(HttpMethod.POST, USER_SERVICE_URL, dtoUser).getBody();
    }

    public DTOUser updateUser(Long idUser, DTOUser dtoUser) {
        String url = USER_SERVICE_URL + "/" + idUser;
        return sendRequest(HttpMethod.PATCH, url, dtoUser).getBody();
    }

    public void deleteUserById(Long idUser) {
        String url = USER_SERVICE_URL + "/" + idUser;
        restTemplateUserMicroservice.exchange(url, HttpMethod.DELETE, null, Void.class);
    }

    private ResponseEntity<DTOUser> sendRequest(HttpMethod method, String url, DTOUser dtoUser) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<DTOUser> entity = new HttpEntity<>(dtoUser, headers);
        return restTemplateUserMicroservice.exchange(url, method, entity, DTOUser.class);
    }

    public LoginResponse validateUserLogin(DTOLogin dtoLogin){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<DTOLogin> entity = new HttpEntity<>(dtoLogin, headers);
        return restTemplateUserMicroservice.exchange(LOGIN_USER_SERVICE_URL, HttpMethod.POST, entity, LoginResponse.class).getBody();
    }

}
