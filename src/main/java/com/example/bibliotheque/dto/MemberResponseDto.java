package com.example.bibliotheque.dto;

import com.example.bibliotheque.models.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class MemberResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDateTime registrationDate;
    private Role role;
    private String memberNumber;
    private Double penalties;
    private String address;
    private LocalDate birthdate;
}

