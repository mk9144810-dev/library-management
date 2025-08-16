package com.library.repository;


import com.library.entity.Book;
import com.library.enums.BookStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
  boolean existsByIsbn(String isbn);
  List<Book> findByAuthorContainingIgnoreCase(String author);
  List<Book> findByStatus(BookStatus status);
  List<Book> findByAuthorContainingIgnoreCaseAndStatus(String author, BookStatus status);
}
