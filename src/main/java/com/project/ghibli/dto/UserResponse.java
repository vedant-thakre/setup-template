package com.project.ghibli.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {
    private int id;
    private String name;
    private String email;
    private String token;
}
