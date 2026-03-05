package com.example.bibliotheque.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateMemberRequestDto {
    private String firstName;
    private String lastName;
    @Email
    private String email;
    private String password;
    private String phoneNumber;
    private String address;
    private LocalDate birthdate;
    private String memberNumber;
}

