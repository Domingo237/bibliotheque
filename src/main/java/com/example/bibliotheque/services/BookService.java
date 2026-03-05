package com.example.bibliotheque.services;

import com.example.bibliotheque.dto.BookRequestDto;
import com.example.bibliotheque.dto.BookResponseDto;
import com.example.bibliotheque.exceptions.ResourceNotFoundException;
import com.example.bibliotheque.models.Book;
import com.example.bibliotheque.models.Category;
import com.example.bibliotheque.repositories.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;
    private final CategoryService categoryService;

    public BookResponseDto create(BookRequestDto dto) {
        Book book = new Book();
        fillBook(book, dto);
        book.setAvailableCopies(dto.getTotalCopies());
        return toDto(bookRepository.save(book));
    }

    public List<BookResponseDto> findAll() {
        return bookRepository.findAll().stream().map(this::toDto).toList();
    }

    public BookResponseDto findById(Long id) {
        return toDto(getEntity(id));
    }

    public List<BookResponseDto> search(String title, String author, String category) {
        return bookRepository.search(emptyToNull(title), emptyToNull(author), emptyToNull(category))
                .stream().map(this::toDto).toList();
    }

    public BookResponseDto update(Long id, BookRequestDto dto) {
        Book book = getEntity(id);
        int borrowed = Math.max(0, safe(book.getTotalCopies()) - safe(book.getAvailableCopies()));

        fillBook(book, dto);
        book.setAvailableCopies(Math.max(0, safe(dto.getTotalCopies()) - borrowed));
        return toDto(bookRepository.save(book));
    }

    public void delete(Long id) {
        bookRepository.delete(getEntity(id));
    }

    public Book getEntity(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
    }

    public Book saveEntity(Book book) {
        return bookRepository.save(book);
    }

    private void fillBook(Book book, BookRequestDto dto) {
        book.setIsbn(dto.getIsbn());
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setPublisher(dto.getPublisher());
        book.setPublicationDate(dto.getPublicationDate());
        book.setDescription(dto.getDescription());
        book.setTotalCopies(dto.getTotalCopies());

        Category category = dto.getCategoryId() == null ? null : categoryService.getEntity(dto.getCategoryId());
        book.setCategory(category);
    }

    private Integer safe(Integer value) {
        return value == null ? 0 : value;
    }

    private String emptyToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    private BookResponseDto toDto(Book book) {
        return BookResponseDto.builder()
                .id(book.getId())
                .isbn(book.getIsbn())
                .title(book.getTitle())
                .author(book.getAuthor())
                .publisher(book.getPublisher())
                .publicationDate(book.getPublicationDate())
                .description(book.getDescription())
                .totalCopies(book.getTotalCopies())
                .availableCopies(book.getAvailableCopies())
                .addedDate(book.getAddedDate())
                .categoryId(book.getCategory() != null ? book.getCategory().getId() : null)
                .categoryName(book.getCategory() != null ? book.getCategory().getName() : null)
                .build();
    }
}

