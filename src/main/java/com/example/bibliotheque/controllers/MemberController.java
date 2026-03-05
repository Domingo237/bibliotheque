package com.example.bibliotheque.controllers;

import com.example.bibliotheque.dto.MemberResponseDto;
import com.example.bibliotheque.dto.UpdateMemberRequestDto;
import com.example.bibliotheque.services.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    @GetMapping
    public List<MemberResponseDto> findAll() {
        return memberService.findAll();
    }

    @GetMapping("/{id}")
    public MemberResponseDto findById(@PathVariable Long id) {
        return memberService.findById(id);
    }

    @PutMapping("/{id}")
    public MemberResponseDto update(@PathVariable Long id, @Valid @RequestBody UpdateMemberRequestDto dto) {
        return memberService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        memberService.delete(id);
    }
}

