package com.example.bibliotheque.repositories;

import com.example.bibliotheque.models.Borrow;
import com.example.bibliotheque.models.BorrowStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BorrowRepository extends JpaRepository<Borrow, Long> {
    List<Borrow> findByMemberId(Long memberId);
    Optional<Borrow> findByIdAndMemberId(Long id, Long memberId);
    List<Borrow> findByStatus(BorrowStatus status);

    @Query("select b from Borrow b where b.member.id = :memberId and b.status in ('ACTIVE','EXTENDED')")
    List<Borrow> findCurrentBorrowsByMember(Long memberId);

    interface BookBorrowCountView {
        Long getBookId();
        String getTitle();
        Long getBorrowCount();
    }

    interface MemberPenaltyView {
        Long getMemberId();
        String getMemberName();
        Double getTotalPenalty();
    }

    @Query("""
        select br.book.id as bookId, br.book.title as title, count(br.id) as borrowCount
        from Borrow br
        group by br.book.id, br.book.title
        order by count(br.id) desc
        """)
    List<BookBorrowCountView> findMostBorrowedBooks(Pageable pageable);

    @Query("""
        select br.member.id as memberId,
               concat(br.member.firstName, ' ', br.member.lastName) as memberName,
               sum(br.penalty) as totalPenalty
        from Borrow br
        where br.penalty > 0
        group by br.member.id, br.member.firstName, br.member.lastName
        order by sum(br.penalty) desc
        """)
    List<MemberPenaltyView> findTopLateMembers(Pageable pageable);
}

