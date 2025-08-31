package com.project.ghibli.controller;

import com.project.ghibli.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheck {

    @GetMapping("/health-check")
    public ResponseEntity<ApiResponse<String>> healthCheck(){
        return  ResponseEntity.status(HttpStatus.OK).body( new ApiResponse<>(true, "Server is running", "Tomcat is running on port 8000"));
    }
}
