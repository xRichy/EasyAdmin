package com.certimeter.easyadmin_microservice_user.service;

import com.certimeter.easyadmin_microservice_user.dto.user.DTOBasicUser;
import com.certimeter.easyadmin_microservice_user.dto.user.DTOUpdateUser;
import com.certimeter.easyadmin_microservice_user.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_user.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_user.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_user.exception.FailureException;
import com.certimeter.easyadmin_microservice_user.mapper.UserMapper;
import com.certimeter.easyadmin_microservice_user.model.User;
import com.certimeter.easyadmin_microservice_user.repository.UserRepository;
import com.certimeter.easyadmin_microservice_user.specification.UserSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public DTOUser getUserById(Long idUser){

        Optional<User> user = userRepository.findById(idUser);
        if(user.isEmpty()){
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }

        return userMapper.userToDTOUser(user.get());

    }

    public Page<DTOUser> searchUsers(int page, int pageSize, UserRoleEnum userRoleEnum, String name, String surname, String username, String email, String phone){

        PageRequest pageRequest = PageRequest.of(page, pageSize);

        Page<User> users = userRepository.findAll(
                UserSpecification.searchUsers(userRoleEnum,name,surname,username,email,phone),pageRequest
        );

        return users.map(userMapper::userToDTOUser);
    }

    public Long countUsers(){
        return userRepository.count();
    }

    public List<DTOBasicUser> getAllUsers(){

        return userRepository.findAll().stream().map((userMapper::userToDTOBasicUser)).collect(Collectors.toList());

    }

    public DTOUser createUser(DTOUser dtoUser){


        User user = userMapper.dtoUserToUser(dtoUser);
        String hashedPassword = bCryptPasswordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);

        try {

            User savedUser = userRepository.save(user);
            return userMapper.userToDTOUser(savedUser);

        } catch (Exception e) {
            System.out.println(e);
            throw new FailureException(ResponseEnum.EMAIL_OR_USERNAME_ALREADY_EXISTS);
        }

    }

    public DTOUser updateUserById(Long idUser, DTOUpdateUser dtoUpdateUser){

        User user = userRepository.findById(idUser)
                .orElseThrow(() -> new FailureException(ResponseEnum.RESOURCE_NOT_FOUND));

        updateUserFields(user, dtoUpdateUser);
        User modifiedUser = userRepository.save(user);

        return userMapper.userToDTOUser(modifiedUser);

    }

    public void deleteUserByID(Long idUser){

        if(!userRepository.existsById(idUser)){
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        userRepository.deleteById(idUser);

    }

    private void updateUserFields(User user, DTOUpdateUser dtoUpdateUser) {
        if (dtoUpdateUser.getName() != null) user.setName(dtoUpdateUser.getName());
        if (dtoUpdateUser.getSurname() != null) user.setSurname(dtoUpdateUser.getSurname());
        if (dtoUpdateUser.getEmail() != null) user.setEmail(dtoUpdateUser.getEmail());
        if (dtoUpdateUser.getPhone() != null) user.setPhone(dtoUpdateUser.getPhone());
        if (dtoUpdateUser.getImageUrl() != null) user.setImageUrl(dtoUpdateUser.getImageUrl());
        if (dtoUpdateUser.getRole() != null) user.setRole(dtoUpdateUser.getRole());
    }
}
