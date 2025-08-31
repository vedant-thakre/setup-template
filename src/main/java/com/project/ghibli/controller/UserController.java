package com.project.ghibli.controller;

import com.project.ghibli.dto.ApiResponse;
import com.project.ghibli.dto.UserResponse;
import com.project.ghibli.model.User;
import com.project.ghibli.services.JwtService;
import com.project.ghibli.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class UserController {

    @Autowired
    private UserService service;
    @Autowired
    private JwtService jwtService;

    @GetMapping("/")
    public String greet(){
        return "Hello Spring Ghibli 🌌 !!!";
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@RequestBody User user) {
        try {
            System.out.println("Registring user");
            User newUser = service.register(user);
            UserResponse response = new UserResponse(
                    newUser.getId(),
                    newUser.getEmail(),
                    newUser.getName(),
                    null
            );
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Registration successful", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT) // 409 Conflict
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Failed to create user", null));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserResponse>> login(@RequestBody User user) {
        try {
            System.out.println("login controller" + user);
            User newUser = service.login(user);
            String token = jwtService.generate(user.getEmail());
            UserResponse response = new UserResponse(
                    newUser.getId(),
                    newUser.getEmail(),
                    newUser.getName(),
                    token
            );
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Login successful", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT) // 409 Conflict
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Failed to login", null));
        }
    }

    @GetMapping("/home")
    public ResponseEntity<ApiResponse<String>> home() {
        try {

            String response = "This is the home page.";
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Successfully accessed home", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT) // 409 Conflict
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Failed to home", null));
        }
    }

}
