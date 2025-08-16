package com.library.mapper;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.entity.Book;

public final class BookMapper {
  private BookMapper() {}

  public static Book toEntity(BookRequest req) {
    return new Book(req.title(), req.author(), req.isbn(), req.publishedDate(), req.status());
  }

  public static void updateEntity(Book entity, BookRequest req) {
    entity.setTitle(req.title());
    entity.setAuthor(req.author());
    entity.setIsbn(req.isbn());
    entity.setPublishedDate(req.publishedDate());
    if (req.status() != null) entity.setStatus(req.status());
  }

  public static BookResponse toResponse(Book b) {
    return new BookResponse(b.getId(), b.getTitle(), b.getAuthor(),
        b.getIsbn(), b.getPublishedDate(), b.getStatus());
  }
}
