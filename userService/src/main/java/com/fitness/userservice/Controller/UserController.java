package com.fitness.userservice.Controller;

import com.fitness.userservice.DTO.RegisterRequest;
import com.fitness.userservice.DTO.RegisterResponse;
import com.fitness.userservice.Repository.UserRepository;
import com.fitness.userservice.Service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {

   private final UserService userService;

   @GetMapping("/{userId}")
   public ResponseEntity<RegisterResponse> getUserProfile(@PathVariable String userId){

       return ResponseEntity.ok(userService.getUserProfile(userId));

   }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request){
        return ResponseEntity.ok(userService.registerUser(request));
    }

    @GetMapping("/{userId}/validate")
    public ResponseEntity<Boolean> validateUser(@PathVariable String userId){

        return ResponseEntity.ok(userService.existByUserID(userId));

    }
}
