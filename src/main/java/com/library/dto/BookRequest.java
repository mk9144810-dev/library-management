package com.library.dto;

import com.library.enums.BookStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public record BookRequest(
    @NotBlank(message = "title must not be blank") String title,
    @NotBlank(message = "author must not be blank") String author,
    @NotBlank(message = "isbn must not be blank")
    @Pattern(regexp = "^[0-9Xx-]{5,17}$", message = "isbn must look like ISBN-10/13") String isbn,
    LocalDate publishedDate,
    BookStatus status
) {}