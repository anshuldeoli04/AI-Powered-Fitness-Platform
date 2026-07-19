package com.fitness.userservice.Service;


import com.fitness.userservice.DTO.RegisterRequest;
import com.fitness.userservice.DTO.RegisterResponse;
import com.fitness.userservice.Entity.User;
import com.fitness.userservice.Repository.UserRepository;
import lombok.AllArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service

@AllArgsConstructor
@Slf4j
public class UserService {

    public final UserRepository userRepository;


    public RegisterResponse registerUser(RegisterRequest request) {

        if(userRepository.existsByEmail(request.getEmail())){

            User existingUSer = userRepository.findByEmail(request.getEmail());
            RegisterResponse registerResponse = new RegisterResponse();
            registerResponse.setId(existingUSer.getId());
            registerResponse.setEmail(existingUSer.getEmail());
            registerResponse.setPassword(existingUSer.getPassword());
            registerResponse.setFirstName(existingUSer.getFirstName());
            registerResponse.setLastName(existingUSer.getLastName());
            registerResponse.setCreatedAt(existingUSer.getCreatedAt());
            registerResponse.setUpdateAt(existingUSer.getUpdateAt());

            return registerResponse;
        }

        User user =new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setKeyCloakId(request.getKeyCloakId());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        User savedUser = userRepository.save(user);
        RegisterResponse registerResponse = new RegisterResponse();
        registerResponse.setId(savedUser.getId());
        registerResponse.setEmail(savedUser.getEmail());
        registerResponse.setPassword(savedUser.getPassword());
        registerResponse.setKeyCloakId(savedUser.getKeyCloakId());
        registerResponse.setFirstName(savedUser.getFirstName());
        registerResponse.setLastName(savedUser.getLastName());
        registerResponse.setCreatedAt(savedUser.getCreatedAt());
        registerResponse.setUpdateAt(savedUser.getUpdateAt());

        return registerResponse;
    }

    public RegisterResponse getUserProfile(String userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(()->new RuntimeException("User not found!!"));
        RegisterResponse registerResponse = new RegisterResponse();
        registerResponse.setId(user.getId());
        registerResponse.setEmail(user.getEmail());
        registerResponse.setPassword(user.getPassword());
        registerResponse.setFirstName(user.getFirstName());
        registerResponse.setLastName(user.getLastName());
        registerResponse.setCreatedAt(user.getCreatedAt());
        registerResponse.setUpdateAt(user.getUpdateAt());

        return registerResponse;

    }

    public Boolean existByUserID(String userId) {
        log.info("calling userService for {}, " +userId);
        return userRepository.existsByKeyCloakId(userId);
    }
}
