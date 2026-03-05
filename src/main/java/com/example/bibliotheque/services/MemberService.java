package com.example.bibliotheque.services;

import com.example.bibliotheque.dto.MemberResponseDto;
import com.example.bibliotheque.dto.RegisterMemberRequestDto;
import com.example.bibliotheque.dto.UpdateMemberRequestDto;
import com.example.bibliotheque.dto.UserProfileDto;
import com.example.bibliotheque.exceptions.BusinessException;
import com.example.bibliotheque.exceptions.ResourceNotFoundException;
import com.example.bibliotheque.models.Member;
import com.example.bibliotheque.models.Role;
import com.example.bibliotheque.models.User;
import com.example.bibliotheque.repositories.MemberRepository;
import com.example.bibliotheque.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberResponseDto register(RegisterMemberRequestDto dto) {
        validateUnique(dto.getEmail(), dto.getMemberNumber(), null);

        Member member = Member.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .phoneNumber(dto.getPhoneNumber())
                .address(dto.getAddress())
                .birthdate(dto.getBirthdate())
                .memberNumber(dto.getMemberNumber())
                .penalties(0.0)
                .role(Role.MEMBER)
                .build();

        return toDto(memberRepository.save(member));
    }

    public List<MemberResponseDto> findAll() {
        return memberRepository.findAll().stream().map(this::toDto).toList();
    }

    public MemberResponseDto findById(Long id) {
        return toDto(getEntity(id));
    }

    public MemberResponseDto update(Long id, UpdateMemberRequestDto dto) {
        Member member = getEntity(id);
        validateUnique(dto.getEmail(), dto.getMemberNumber(), member.getId());

        if (dto.getFirstName() != null) member.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) member.setLastName(dto.getLastName());
        if (dto.getEmail() != null) member.setEmail(dto.getEmail());
        if (dto.getPhoneNumber() != null) member.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getAddress() != null) member.setAddress(dto.getAddress());
        if (dto.getBirthdate() != null) member.setBirthdate(dto.getBirthdate());
        if (dto.getMemberNumber() != null) member.setMemberNumber(dto.getMemberNumber());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            member.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        return toDto(memberRepository.save(member));
    }

    public void delete(Long id) {
        memberRepository.delete(getEntity(id));
    }

    public Member getEntity(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + id));
    }

    public Member getMemberByEmail(String email) {
        return memberRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found for email: " + email));
    }

    public UserProfileDto getProfileByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email: " + email));
        return UserProfileDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .role(user.getRole())
                .build();
    }

    private void validateUnique(String email, String memberNumber, Long currentMemberId) {
        if (email != null && !email.isBlank()) {
            userRepository.findByEmail(email).ifPresent(existing -> {
                if (!existing.getId().equals(currentMemberId)) {
                    throw new BusinessException("Email already used");
                }
            });
        }
        if (memberNumber != null && !memberNumber.isBlank()) {
            memberRepository.findByMemberNumber(memberNumber).ifPresent(existing -> {
                if (!existing.getId().equals(currentMemberId)) {
                    throw new BusinessException("Member number already used");
                }
            });
        }
    }

    private MemberResponseDto toDto(Member member) {
        return MemberResponseDto.builder()
                .id(member.getId())
                .firstName(member.getFirstName())
                .lastName(member.getLastName())
                .email(member.getEmail())
                .phoneNumber(member.getPhoneNumber())
                .registrationDate(member.getRegistrationDate())
                .role(member.getRole())
                .memberNumber(member.getMemberNumber())
                .penalties(member.getPenalties())
                .address(member.getAddress())
                .birthdate(member.getBirthdate())
                .build();
    }
}

