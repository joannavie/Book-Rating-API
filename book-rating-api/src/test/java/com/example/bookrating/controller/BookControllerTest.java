package com.example.bookrating.controller;

import com.example.bookrating.dto.AuthorDto;
import com.example.bookrating.dto.BookDetailResponse;
import com.example.bookrating.dto.BookDto;
import com.example.bookrating.dto.PagedBookSearchResponse;
import com.example.bookrating.exception.BookNotFoundException;
import com.example.bookrating.exception.GlobalExceptionHandler;
import com.example.bookrating.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@Import(GlobalExceptionHandler.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    @Test
    void search_returns200_withBooks() throws Exception {
        AuthorDto author = new AuthorDto();
        author.setName("Shelley, Mary Wollstonecraft");

        BookDto book = new BookDto();
        book.setId(84);
        book.setTitle("Frankenstein");
        book.setAuthors(List.of(author));
        book.setLanguages(List.of("en"));
        book.setDownload_count(94000);

        when(bookService.searchBooks("frankenstein", 1))
                .thenReturn(new PagedBookSearchResponse(1, 1, false, false, List.of(book)));

        mockMvc.perform(get("/api/books/search").param("title", "frankenstein"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books[0].id").value(84))
                .andExpect(jsonPath("$.books[0].title").value("Frankenstein"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.hasNext").value(false));
    }

    @Test
    void search_returns200_withEmptyList_whenNoBooksFound() throws Exception {
        when(bookService.searchBooks("xyz123", 1))
                .thenReturn(new PagedBookSearchResponse(0, 1, false, false, List.of()));

        mockMvc.perform(get("/api/books/search").param("title", "xyz123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books").isEmpty());
    }

    @Test
    void getDetails_returns200_withBookAndReviews() throws Exception {
        BookDetailResponse detail = new BookDetailResponse();
        detail.setId(84);
        detail.setTitle("Frankenstein");
        detail.setLanguages(List.of("en"));
        detail.setRating(4.5);
        detail.setReviews(List.of("Amazing!", "Classic."));

        when(bookService.getBookDetails(84)).thenReturn(detail);

        mockMvc.perform(get("/api/books/84"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(84))
                .andExpect(jsonPath("$.title").value("Frankenstein"))
                .andExpect(jsonPath("$.rating").value(4.5))
                .andExpect(jsonPath("$.reviews[0]").value("Amazing!"));
    }

    @Test
    void getDetails_returns404_whenBookNotFound() throws Exception {
        when(bookService.getBookDetails(9999)).thenThrow(new BookNotFoundException("Book not found with id 9999"));

        mockMvc.perform(get("/api/books/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Book not found with id 9999"));
    }

    @Test
    void addReview_returns201_whenValidPayload() throws Exception {
        doNothing().when(bookService).addReview(any());

        String body = objectMapper.writeValueAsString(Map.of(
                "bookId", 84,
                "rating", 5,
                "review", "Amazing book!"
        ));

        mockMvc.perform(post("/api/books/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    @Test
    void addReview_returns400_whenRatingIsAbove5() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "bookId", 84,
                "rating", 10,
                "review", "Too high rating"
        ));

        mockMvc.perform(post("/api/books/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addReview_returns400_whenReviewIsBlank() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "bookId", 84,
                "rating", 4,
                "review", ""
        ));

        mockMvc.perform(post("/api/books/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addReview_returns400_whenBodyIsMissing() throws Exception {
        mockMvc.perform(post("/api/books/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
