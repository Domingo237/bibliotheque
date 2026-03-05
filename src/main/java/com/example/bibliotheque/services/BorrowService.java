package com.example.bibliotheque.services;

import com.example.bibliotheque.dto.BorrowResponseDto;
import com.example.bibliotheque.exceptions.BusinessException;
import com.example.bibliotheque.exceptions.ResourceNotFoundException;
import com.example.bibliotheque.models.Book;
import com.example.bibliotheque.models.Borrow;
import com.example.bibliotheque.models.BorrowStatus;
import com.example.bibliotheque.models.Member;
import com.example.bibliotheque.repositories.BorrowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowService {
    private static final int BORROW_DAYS = 14;
    private static final int EXTENSION_DAYS = 7;
    private static final double DAILY_PENALTY = 1.0;

    private final BorrowRepository borrowRepository;
    private final MemberService memberService;
    private final BookService bookService;

    @Transactional
    public BorrowResponseDto borrowBook(Long memberId, Long bookId) {
        Member member = memberService.getEntity(memberId);
        Book book = bookService.getEntity(bookId);

        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
            throw new BusinessException("Book is not available");
        }

        Borrow borrow = new Borrow();
        borrow.setMember(member);
        borrow.setBook(book);
        borrow.setBorrowDate(LocalDateTime.now());
        borrow.setExpectedReturnDate(LocalDateTime.now().plusDays(BORROW_DAYS));
        borrow.setStatus(BorrowStatus.ACTIVE);
        borrow.setPenalty(0.0);

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookService.saveEntity(book);

        return toDto(borrowRepository.save(borrow));
    }

    @Transactional
    public BorrowResponseDto returnBook(Long borrowId, Long requesterMemberId, boolean admin) {
        Borrow borrow = getBorrowForAction(borrowId, requesterMemberId, admin);
        if (borrow.getStatus() == BorrowStatus.RETURNED) {
            throw new BusinessException("Borrow already returned");
        }

        LocalDateTime now = LocalDateTime.now();
        borrow.setActualReturnDate(now);

        if (now.isAfter(borrow.getExpectedReturnDate())) {
            long overdueDays = ChronoUnit.DAYS.between(borrow.getExpectedReturnDate(), now);
            double penalty = Math.max(0, overdueDays) * DAILY_PENALTY;
            borrow.setPenalty(penalty);
            borrow.setStatus(BorrowStatus.LATE);
            Member member = borrow.getMember();
            member.setPenalties((member.getPenalties() == null ? 0.0 : member.getPenalties()) + penalty);
        } else {
            borrow.setStatus(BorrowStatus.RETURNED);
            borrow.setPenalty(0.0);
        }

        Book book = borrow.getBook();
        book.setAvailableCopies((book.getAvailableCopies() == null ? 0 : book.getAvailableCopies()) + 1);
        bookService.saveEntity(book);

        return toDto(borrowRepository.save(borrow));
    }

    @Transactional
    public BorrowResponseDto extendBorrow(Long borrowId, Long requesterMemberId, boolean admin) {
        Borrow borrow = getBorrowForAction(borrowId, requesterMemberId, admin);
        if (borrow.getStatus() == BorrowStatus.RETURNED || borrow.getStatus() == BorrowStatus.LATE) {
            throw new BusinessException("Cannot extend this borrow");
        }
        borrow.setExpectedReturnDate(borrow.getExpectedReturnDate().plusDays(EXTENSION_DAYS));
        borrow.setStatus(BorrowStatus.EXTENDED);
        return toDto(borrowRepository.save(borrow));
    }

    public List<BorrowResponseDto> findAll() {
        return borrowRepository.findAll().stream().map(this::toDto).toList();
    }

    public List<BorrowResponseDto> findByMember(Long memberId) {
        return borrowRepository.findByMemberId(memberId).stream().map(this::toDto).toList();
    }

    public List<BorrowResponseDto> findMyBorrows(String email) {
        Member member = memberService.getMemberByEmail(email);
        return findByMember(member.getId());
    }

    public BorrowResponseDto findOne(Long borrowId, Long requesterMemberId, boolean admin) {
        return toDto(getBorrowForAction(borrowId, requesterMemberId, admin));
    }

    private Borrow getBorrowForAction(Long borrowId, Long requesterMemberId, boolean admin) {
        if (admin) {
            return borrowRepository.findById(borrowId)
                    .orElseThrow(() -> new ResourceNotFoundException("Borrow not found: " + borrowId));
        }
        if (requesterMemberId == null) {
            throw new BusinessException("Member context is required");
        }
        return borrowRepository.findByIdAndMemberId(borrowId, requesterMemberId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow not found for this member: " + borrowId));
    }

    private BorrowResponseDto toDto(Borrow borrow) {
        return BorrowResponseDto.builder()
                .id(borrow.getId())
                .memberId(borrow.getMember().getId())
                .memberName(borrow.getMember().getFirstName() + " " + borrow.getMember().getLastName())
                .bookId(borrow.getBook().getId())
                .bookTitle(borrow.getBook().getTitle())
                .borrowDate(borrow.getBorrowDate())
                .expectedReturnDate(borrow.getExpectedReturnDate())
                .actualReturnDate(borrow.getActualReturnDate())
                .status(borrow.getStatus())
                .penalty(borrow.getPenalty())
                .build();
    }
}

