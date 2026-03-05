package com.example.bibliotheque.dto;

import com.example.bibliotheque.models.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfileDto {
    private Long id;
    private String email;
    private String fullName;
    private Role role;
}

