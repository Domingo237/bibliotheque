package com.example.bibliotheque.services;

import com.example.bibliotheque.dto.DashboardStatsDto;
import com.example.bibliotheque.models.BorrowStatus;
import com.example.bibliotheque.repositories.BorrowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final BorrowRepository borrowRepository;

    public DashboardStatsDto getStats() {
        return DashboardStatsDto.builder()
                .activeBorrows(borrowRepository.findByStatus(BorrowStatus.ACTIVE).size())
                .lateBorrows(borrowRepository.findByStatus(BorrowStatus.LATE).size())
                .mostBorrowedBooks(borrowRepository.findMostBorrowedBooks(PageRequest.of(0, 5)).stream()
                        .map(v -> DashboardStatsDto.BookBorrowCountDto.builder()
                                .bookId(v.getBookId())
                                .title(v.getTitle())
                                .borrowCount(v.getBorrowCount())
                                .build())
                        .toList())
                .topLateMembers(borrowRepository.findTopLateMembers(PageRequest.of(0, 5)).stream()
                        .map(v -> DashboardStatsDto.MemberPenaltyDto.builder()
                                .memberId(v.getMemberId())
                                .memberName(v.getMemberName())
                                .totalPenalty(v.getTotalPenalty())
                                .build())
                        .toList())
                .build();
    }
}

