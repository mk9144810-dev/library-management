package com.library.service;

import com.library.dto.BookRequest;
import com.library.entity.Book;
import com.library.enums.BookStatus;
import com.library.exception.BookNotFoundException;
import com.library.exception.DuplicateIsbnException;
import com.library.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookServiceImplTest {

  private BookRepository repo;
  private BookService service;

  @BeforeEach
  void setup() {
    repo = mock(BookRepository.class);
    service = new BookServiceImpl(repo);
  }

  @Test
  void create_success() {
    BookRequest req = new BookRequest("T", "A", "1234567890", LocalDate.of(2020,1,1), BookStatus.AVAILABLE);
    when(repo.existsByIsbn("1234567890")).thenReturn(false);
    Book saved = new Book("T","A","1234567890", LocalDate.of(2020,1,1), BookStatus.AVAILABLE);
    when(repo.save(any(Book.class))).thenAnswer(inv -> {
        return inv.<Book>getArgument(0);
    });

    var res = service.create(req);

    assertThat(res.title()).isEqualTo("T");
    verify(repo, times(1)).save(any(Book.class));
  }

  @Test
  void create_duplicateIsbn_throws() {
    BookRequest req = new BookRequest("T","A","DUP-ISBN", null, BookStatus.AVAILABLE);
    when(repo.existsByIsbn("DUP-ISBN")).thenReturn(true);

    assertThatThrownBy(() -> service.create(req))
        .isInstanceOf(DuplicateIsbnException.class);
    verify(repo, never()).save(any());
  }

  @Test
  void findById_found() {
    Book b = new Book("T","A","I", LocalDate.of(2020,1,1), BookStatus.AVAILABLE);
    when(repo.findById(10L)).thenReturn(Optional.of(b));

    var res = service.findById(10L);
    assertThat(res.isbn()).isEqualTo("I");
  }

  @Test
  void findById_notFound() {
    when(repo.findById(999L)).thenReturn(Optional.empty());
    assertThatThrownBy(() -> service.findById(999L)).isInstanceOf(BookNotFoundException.class);
  }

  @Test
  void update_changesAndValidatesUniqueIsbn() {
    Book existing = new Book("Old","Auth","OLD", LocalDate.of(2019,1,1), BookStatus.AVAILABLE);
    when(repo.findById(1L)).thenReturn(Optional.of(existing));
    when(repo.existsByIsbn("NEW")).thenReturn(false);
    when(repo.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

    var res = service.update(1L, new BookRequest("New","Auth","NEW", LocalDate.of(2020,1,1), BookStatus.BORROWED));

    assertThat(res.title()).isEqualTo("New");
    assertThat(res.status()).isEqualTo(BookStatus.BORROWED);
  }

  @Test
  void update_duplicateIsbn_throws() {
    Book existing = new Book("Old","Auth","OLD", null, BookStatus.AVAILABLE);
    when(repo.findById(1L)).thenReturn(Optional.of(existing));
    when(repo.existsByIsbn("OLD")).thenReturn(false);
    when(repo.existsByIsbn("NEW")).thenReturn(true);

    assertThatThrownBy(() -> service.update(1L, new BookRequest("N","A","NEW", null, BookStatus.AVAILABLE)))
        .isInstanceOf(DuplicateIsbnException.class);
  }

  @Test
  void delete_success() {
    when(repo.existsById(7L)).thenReturn(true);
    service.delete(7L);
    verify(repo).deleteById(7L);
  }

  @Test
  void delete_notFound() {
    when(repo.existsById(7L)).thenReturn(false);
    assertThatThrownBy(() -> service.delete(7L)).isInstanceOf(BookNotFoundException.class);
  }

  @Test
  void publishedAfter_usesStreamsAndFilters() {
    Book b1 = new Book("A","X","1", LocalDate.of(2000,1,1), BookStatus.AVAILABLE);
    Book b2 = new Book("B","X","2", LocalDate.of(2022,1,1), BookStatus.AVAILABLE);
    Book b3 = new Book("C","X","3", LocalDate.of(2024,1,1), BookStatus.BORROWED);
    when(repo.findAll()).thenReturn(List.of(b1, b2, b3));

    var list = service.findPublishedAfter(LocalDate.of(2020,1,1));

    assertThat(list).hasSize(2);
    assertThat(list.get(0).title()).isEqualTo("B");
    assertThat(list.get(1).title()).isEqualTo("C");
  }
}
