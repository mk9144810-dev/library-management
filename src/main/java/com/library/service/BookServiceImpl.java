package com.library.service;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.entity.Book;
import com.library.enums.BookStatus;
import com.library.exception.BookNotFoundException;
import com.library.exception.DuplicateIsbnException;
import com.library.mapper.BookMapper;
import com.library.repository.BookRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import static com.library.mapper.BookMapper.toResponse;

@Service
public class BookServiceImpl implements BookService {

  private final BookRepository repo;

    public BookServiceImpl(BookRepository repo) {
        this.repo = repo;
    }

    @Override
  public BookResponse create(BookRequest request) {
    if (repo.existsByIsbn(request.isbn())) {
      throw new DuplicateIsbnException("ISBN already exists: " + request.isbn());
    }
    try {
      Book saved = repo.save(BookMapper.toEntity(request));
      return toResponse(saved);
    } catch (DataIntegrityViolationException ex) {
      throw new DuplicateIsbnException("ISBN already exists: " + request.isbn());
    }
  }

  @Override
  public List<BookResponse> findAll(String author, BookStatus status) {
    List<Book> books;
    if (author != null && !author.isBlank() && status != null) {
      books = repo.findByAuthorContainingIgnoreCaseAndStatus(author, status);
    } else if (author != null && !author.isBlank()) {
      books = repo.findByAuthorContainingIgnoreCase(author);
    } else if (status != null) {
      books = repo.findByStatus(status);
    } else {
      books = repo.findAll();
    }
    return books.stream().map(BookMapper::toResponse).toList();
  }

  @Override
  public BookResponse findById(Long id) {
    Book b = repo.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    return toResponse(b);
  }

  @Override
  public BookResponse update(Long id, BookRequest request) {
    Book existing = repo.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    if (!existing.getIsbn().equals(request.isbn()) && repo.existsByIsbn(request.isbn())) {
      throw new DuplicateIsbnException("ISBN already exists: " + request.isbn());
    }
    BookMapper.updateEntity(existing, request);
    return toResponse(repo.save(existing));
  }

  @Override
  public void delete(Long id) {
    if (!repo.existsById(id)) throw new BookNotFoundException(id);
    repo.deleteById(id);
  }

  @Override
  public List<BookResponse> findPublishedAfter(LocalDate date) {
    return repo.findAll().stream()
        .filter(b -> b.getPublishedDate() != null && b.getPublishedDate().isAfter(date))
        .sorted(Comparator.comparing(Book::getPublishedDate))
        .map(BookMapper::toResponse)
        .toList();
  }
}
