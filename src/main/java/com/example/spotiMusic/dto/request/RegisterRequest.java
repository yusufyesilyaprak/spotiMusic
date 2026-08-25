package com.example.spotiMusic.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "First name cannot be blank.")
    @Size(min = 3, message = "First name must be at least 3 characters long.")
    private String firstName;

    @NotBlank(message = "Last name cannot be blank.")
    @Size(min = 2, message = "Last name must be at least 2 characters long.")
    private String lastName;

    @NotBlank(message = "Email cannot be blank.")
    @Email(message = "Email must be in a valid format.")
    private String email;

    @NotBlank(message = "Password cannot be blank.")
    @Size(min = 8, message = "Password must be at least 8 characters long.")
    private String password;
}