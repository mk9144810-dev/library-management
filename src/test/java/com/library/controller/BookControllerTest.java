package com.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.enums.BookStatus;
import com.library.exception.BookNotFoundException;
import com.library.handler.GlobalExceptionHandler;
import com.library.service.BookService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = BookController.class)
@Import(GlobalExceptionHandler.class)
class BookControllerTest {

  @Autowired MockMvc mockMvc;
  @Autowired ObjectMapper objectMapper;

  @MockBean
  BookService service;

  @Test
  void create_returns201() throws Exception {
    BookRequest req = new BookRequest("T","A","1234567890", LocalDate.of(2020,1,1), BookStatus.AVAILABLE);
    BookResponse resp = new BookResponse(10L,"T","A","1234567890", LocalDate.of(2020,1,1), BookStatus.AVAILABLE);
    Mockito.when(service.create(any())).thenReturn(resp);

    mockMvc.perform(post("/api/v1/books")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "/api/v1/books/10"))
        .andExpect(jsonPath("$.id").value(10))
        .andExpect(jsonPath("$.title").value("T"));
  }

  @Test
  void create_validationError_returns400() throws Exception {
    BookRequest bad = new BookRequest("","", "", null, null);

    mockMvc.perform(post("/api/v1/books")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(bad)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.title").exists())
        .andExpect(jsonPath("$.errors.author").exists())
        .andExpect(jsonPath("$.errors.isbn").exists());
  }

    @Test
    void get_notFound_returns404() throws Exception {
        Mockito.when(service.findById(Mockito.anyLong()))
                .thenThrow(new BookNotFoundException(999L));

        mockMvc.perform(get("/api/v1/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Book not found: 999")));
    }

  @Test
  void list_filters_ok() throws Exception {
    var r = new BookResponse(1L,"T","A","I", LocalDate.of(2020,1,1), BookStatus.AVAILABLE);
    Mockito.when(service.findAll("A", BookStatus.AVAILABLE)).thenReturn(List.of(r));

    mockMvc.perform(get("/api/v1/books")
        .param("author", "A")
        .param("status", "AVAILABLE"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].author").value("A"));
  }

  @Test
  void publishedAfter_ok() throws Exception {
    var r = new BookResponse(2L,"B","Auth","I2", LocalDate.of(2022,1,1), BookStatus.AVAILABLE);
    Mockito.when(service.findPublishedAfter(LocalDate.of(2020,1,1))).thenReturn(List.of(r));

    mockMvc.perform(get("/api/v1/books/published-after")
        .param("date","2020-01-01"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(2));
  }

    @Test
    void delete_noContent() throws Exception {
        Mockito.doNothing().when(service).delete(5L);

        mockMvc.perform(delete("/api/v1/books/5"))
                .andDo(print())
                .andExpect(status().isNoContent());
    }
}
