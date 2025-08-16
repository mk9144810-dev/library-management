package com.library.service;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.enums.BookStatus;

import java.time.LocalDate;
import java.util.List;

public interface BookService {
  BookResponse create(BookRequest request);
  List<BookResponse> findAll(String author, BookStatus status);
  BookResponse findById(Long id);
  BookResponse update(Long id, BookRequest request);
  void delete(Long id);
  List<BookResponse> findPublishedAfter(LocalDate date);
}
