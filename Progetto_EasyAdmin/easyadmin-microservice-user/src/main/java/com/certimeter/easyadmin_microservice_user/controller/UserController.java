package com.certimeter.easyadmin_microservice_user.controller;

import com.certimeter.easyadmin_microservice_user.dto.user.DTOBasicUser;
import com.certimeter.easyadmin_microservice_user.dto.user.DTOUpdateUser;
import com.certimeter.easyadmin_microservice_user.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_user.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_user.response.Response;
import com.certimeter.easyadmin_microservice_user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/users/{idUser}")
    public ResponseEntity<DTOUser> getUserById(@PathVariable Long idUser) {
        DTOUser dtoUser = userService.getUserById(idUser);

        return ResponseEntity.ok(dtoUser);

    }

    @GetMapping("/users/search")
    public ResponseEntity<Page<DTOUser>> searchUsers(@RequestParam int page, @RequestParam int pageSize,
                                                     @RequestParam(required = false) UserRoleEnum role,
                                                     @RequestParam(required = false) String name,
                                                     @RequestParam(required = false) String surname,
                                                     @RequestParam(required = false) String username,
                                                     @RequestParam(required = false) String email,
                                                     @RequestParam(required = false) String phone
    ) {

        Page<DTOUser> users = userService.searchUsers(page, pageSize, role, name, surname, username, email, phone);
        return ResponseEntity.ok(users);

    }

    @GetMapping("/users/count")
    public ResponseEntity<Long> countUsers(){

        return ResponseEntity.ok(userService.countUsers());

    }

    @GetMapping("/users/all")
    public ResponseEntity<List<DTOBasicUser>> getAllUsers(){

        return ResponseEntity.ok(userService.getAllUsers());

    }

    @PostMapping("/users")
    public ResponseEntity<DTOUser> postUser(@Valid @RequestBody DTOUser user) {

        DTOUser newUser = userService.createUser(user);
        return ResponseEntity.ok(newUser);

    }

//    @PostMapping("/users/login")
//    public ResponseEntity<DTOUser> postLogin()

    @PatchMapping("/users/{idUser}")
    public ResponseEntity<DTOUser> patchUserById(@PathVariable Long idUser, @Valid @RequestBody DTOUpdateUser dtoUpdateUser) {

        DTOUser updatedUser = userService.updateUserById(idUser, dtoUpdateUser);
        return ResponseEntity.ok(updatedUser);

    }

    @DeleteMapping("/users/{idUser}")
    public ResponseEntity<Void> deleteUserById(@PathVariable Long idUser) {

        userService.deleteUserByID(idUser);
        return ResponseEntity.ok(null);

    }

}
