package com.example.bookrating.controller;

import com.example.bookrating.dto.BookDetailResponse;
import com.example.bookrating.dto.BookSearchResponse;
import com.example.bookrating.dto.ReviewRequest;
import com.example.bookrating.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/search")
    public ResponseEntity<BookSearchResponse> search(@RequestParam String title) {
        return ResponseEntity.ok(bookService.searchBooks(title));
    }

    @PostMapping("/reviews")
    public ResponseEntity<Void> addReview(@Valid @RequestBody ReviewRequest request) {
        bookService.addReview(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDetailResponse> getDetails(@PathVariable Integer id) {
        return ResponseEntity.ok(bookService.getBookDetails(id));
    }
}
