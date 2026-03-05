package com.example.bibliotheque.controllers;

import com.example.bibliotheque.dto.MemberResponseDto;
import com.example.bibliotheque.dto.RegisterMemberRequestDto;
import com.example.bibliotheque.dto.UserProfileDto;
import com.example.bibliotheque.services.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final MemberService memberService;

    @PostMapping("/register-member")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponseDto registerMember(@Valid @RequestBody RegisterMemberRequestDto dto) {
        return memberService.register(dto);
    }

    @GetMapping("/me")
    public UserProfileDto me(Principal principal) {
        return memberService.getProfileByEmail(principal.getName());
    }
}

