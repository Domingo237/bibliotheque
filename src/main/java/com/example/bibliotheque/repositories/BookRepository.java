package com.example.bibliotheque.repositories;

import com.example.bibliotheque.models.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("""
        select b from Book b
        left join b.category c
        where (:title is null or lower(b.title) like lower(concat('%', :title, '%')))
          and (:author is null or lower(b.author) like lower(concat('%', :author, '%')))
          and (:category is null or lower(c.name) like lower(concat('%', :category, '%')))
        """)
    List<Book> search(@Param("title") String title,
                      @Param("author") String author,
                      @Param("category") String category);
}

