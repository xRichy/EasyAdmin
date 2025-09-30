package com.certimeter.easyadmin_microservice_bff.controller;

import com.certimeter.easyadmin_microservice_bff.context.RequestContext;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOAllUsers;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_bff.response.PagedResponse;
import com.certimeter.easyadmin_microservice_bff.response.UserResponse;
import com.certimeter.easyadmin_microservice_bff.service.microservice.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    private final RequestContext requestContext;

    @GetMapping("/{idUser}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long idUser) {

        DTOUser dtoUser = userService.getUserById(idUser);
        return ResponseEntity.ok(new UserResponse(dtoUser));

    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse> searchUsers(
            @RequestParam int page,
            @RequestParam int pageSize,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String surname,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone) {

        UserRoleEnum userRoleEnum = role != null ? UserRoleEnum.valueOf(role.toUpperCase()) : null;

        PagedResponse users = userService.searchUsers(page, pageSize, userRoleEnum, name, surname, username, email, phone);
        return ResponseEntity.ok(users);

    }

    @GetMapping("/count")
    public ResponseEntity<Long> countUsers(){

        return ResponseEntity.ok(userService.countUsers());

    }

    @GetMapping("/all")
    public ResponseEntity<List<DTOAllUsers>> getAllUsers(){

        return ResponseEntity.ok(userService.getAllUsers());

    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody DTOUser dtoUser) {

        DTOUser createdUser = userService.createUser(dtoUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponse(createdUser));

    }

    @PatchMapping("/{idUser}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long idUser,@Valid @RequestBody DTOUser dtoUser) {

        DTOUser updatedUser = userService.updateUser(idUser, dtoUser);
        return ResponseEntity.ok(new UserResponse(updatedUser));

    }

    @DeleteMapping("/{idUser}")
    public ResponseEntity<Void> deleteUserById(@PathVariable Long idUser) {
        userService.deleteUserById(idUser);
        return ResponseEntity.noContent().build();
    }

}
