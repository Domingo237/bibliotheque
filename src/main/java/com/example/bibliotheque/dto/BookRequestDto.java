package com.example.bibliotheque.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BookRequestDto {
    @NotBlank
    private String isbn;
    @NotBlank
    private String title;
    @NotBlank
    private String author;
    private String publisher;
    private LocalDate publicationDate;
    private String description;
    @Min(1)
    private Integer totalCopies = 1;
    private Long categoryId;
}

