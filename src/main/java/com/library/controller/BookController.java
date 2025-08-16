package com.library.controller;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.enums.BookStatus;
import com.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

  private final BookService service;

  public BookController(BookService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
    BookResponse saved = service.create(request);
    return ResponseEntity.created(URI.create("/api/v1/books/" + saved.id())).body(saved);
  }

  @GetMapping
  public ResponseEntity<List<BookResponse>> list(
      @RequestParam("author") String author,
      @RequestParam("status") BookStatus status) {
    return ResponseEntity.ok(service.findAll(author, status));
  }

  @GetMapping("/{id}")
  public ResponseEntity<BookResponse> get(@PathVariable("id") Long id) {
    return ResponseEntity.ok(service.findById(id));
  }

  @PutMapping("/{id}")
  public ResponseEntity<BookResponse> update(@PathVariable("id") Long id, @Valid @RequestBody BookRequest request) {
    return ResponseEntity.ok(service.update(id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/published-after")
  public ResponseEntity<List<BookResponse>> publishedAfter(
      @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    return ResponseEntity.ok(service.findPublishedAfter(date));
  }
}
