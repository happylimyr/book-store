package com.epam.rd.autocode.spring.project.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// AuthenticationRequest.java
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationRequest {
    @Email(message = "{bs.validation.email}")
    @NotBlank(message = "{bs.email}")
    private String email;

    @NotBlank
    private String password;
}