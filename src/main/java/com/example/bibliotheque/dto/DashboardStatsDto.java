package com.example.bibliotheque.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DashboardStatsDto {
    private long activeBorrows;
    private long lateBorrows;
    private List<BookBorrowCountDto> mostBorrowedBooks;
    private List<MemberPenaltyDto> topLateMembers;

    @Data
    @Builder
    public static class BookBorrowCountDto {
        private Long bookId;
        private String title;
        private Long borrowCount;
    }

    @Data
    @Builder
    public static class MemberPenaltyDto {
        private Long memberId;
        private String memberName;
        private Double totalPenalty;
    }
}

