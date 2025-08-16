package com.library.entity;

import com.library.enums.BookStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "books", uniqueConstraints = {
        @UniqueConstraint(name = "uk_books_isbn", columnNames = "isbn")
})
public class Book {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @Column(nullable = false)
  private String author;

  @Column(nullable = false, unique = true)
  private String isbn;

  private LocalDate publishedDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private BookStatus status = BookStatus.AVAILABLE;

  public Book(String title, String author, String isbn, LocalDate publishedDate, BookStatus status) {
    this.title = title;
    this.author = author;
    this.isbn = isbn;
    this.publishedDate = publishedDate;
    this.status = status == null ? BookStatus.AVAILABLE : status;
  }

  public Long getId() { return id; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getAuthor() { return author; }
  public void setAuthor(String author) { this.author = author; }
  public String getIsbn() { return isbn; }
  public void setIsbn(String isbn) { this.isbn = isbn; }
  public LocalDate getPublishedDate() { return publishedDate; }
  public void setPublishedDate(LocalDate publishedDate) { this.publishedDate = publishedDate; }
  public BookStatus getStatus() { return status; }
  public void setStatus(BookStatus status) { this.status = status; }

  @Override public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Book b)) return false;
    return Objects.equals(id, b.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}