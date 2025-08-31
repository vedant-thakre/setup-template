package com.project.ghibli.controller;

import com.project.ghibli.dto.ApiResponse;
import com.project.ghibli.dto.UserResponse;
import com.project.ghibli.model.User;
import com.project.ghibli.services.GoogleOAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController
@RequestMapping("/auth/google")
public class GoogleOAuthController {

    @Autowired
    private GoogleOAuthService service;

    @GetMapping("/callback")
    public ResponseEntity<ApiResponse<?>> authentication(@RequestParam String code) {
        try {
            String jwtToken = service.auth(code);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Authentication successful",
                            Collections.singletonMap("token", jwtToken)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Failed to authenticate user", null));
        }
    }


}
