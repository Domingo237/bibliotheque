package com.example.bibliotheque.controllers;

import com.example.bibliotheque.dto.BorrowResponseDto;
import com.example.bibliotheque.services.BorrowService;
import com.example.bibliotheque.services.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/borrows")
@RequiredArgsConstructor
public class BorrowController {
    private final BorrowService borrowService;
    private final MemberService memberService;

    @PostMapping("/me/book/{bookId}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER')")
    public BorrowResponseDto borrowForMe(@PathVariable Long bookId, Principal principal) {
        Long memberId = memberService.getMemberByEmail(principal.getName()).getId();
        return borrowService.borrowBook(memberId, bookId);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('MEMBER')")
    public List<BorrowResponseDto> myBorrows(Principal principal) {
        return borrowService.findMyBorrows(principal.getName());
    }

    @PutMapping("/me/{borrowId}/return")
    @PreAuthorize("hasRole('MEMBER')")
    public BorrowResponseDto returnMyBorrow(@PathVariable Long borrowId, Principal principal) {
        Long memberId = memberService.getMemberByEmail(principal.getName()).getId();
        return borrowService.returnBook(borrowId, memberId, false);
    }

    @PutMapping("/me/{borrowId}/extend")
    @PreAuthorize("hasRole('MEMBER')")
    public BorrowResponseDto extendMyBorrow(@PathVariable Long borrowId, Principal principal) {
        Long memberId = memberService.getMemberByEmail(principal.getName()).getId();
        return borrowService.extendBorrow(borrowId, memberId, false);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<BorrowResponseDto> findAll() {
        return borrowService.findAll();
    }

    @PostMapping("/member/{memberId}/book/{bookId}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public BorrowResponseDto borrowForMember(@PathVariable Long memberId, @PathVariable Long bookId) {
        return borrowService.borrowBook(memberId, bookId);
    }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<BorrowResponseDto> borrowsByMember(@PathVariable Long memberId) {
        return borrowService.findByMember(memberId);
    }

    @PutMapping("/{borrowId}/return")
    @PreAuthorize("hasRole('ADMIN')")
    public BorrowResponseDto returnBorrowAdmin(@PathVariable Long borrowId) {
        return borrowService.returnBook(borrowId, null, true);
    }

    @PutMapping("/{borrowId}/extend")
    @PreAuthorize("hasRole('ADMIN')")
    public BorrowResponseDto extendBorrowAdmin(@PathVariable Long borrowId) {
        return borrowService.extendBorrow(borrowId, null, true);
    }
}

