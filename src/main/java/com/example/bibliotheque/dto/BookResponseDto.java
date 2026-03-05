package com.example.bibliotheque.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class BookResponseDto {
    private Long id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private LocalDate publicationDate;
    private String description;
    private Integer totalCopies;
    private Integer availableCopies;
    private LocalDateTime addedDate;
    private Long categoryId;
    private String categoryName;
}

