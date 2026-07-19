package com.fitness.userservice.DTO;


import lombok.Data;


import java.time.LocalDateTime;

@Data

public class RegisterResponse {

    private String Id;

    private String keyCloakId;

    private String email;

    private String password;

    private String firstName;

    private String lastName;

    private LocalDateTime createdAt;

    private LocalDateTime updateAt;


}
