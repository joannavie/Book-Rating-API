package com.example.bookrating.controller;

import com.example.bookrating.dto.BookDetailResponse;
import com.example.bookrating.dto.MonthlyRatingResponse;
import com.example.bookrating.dto.PagedBookSearchResponse;
import com.example.bookrating.dto.ReviewRequest;
import com.example.bookrating.dto.TopBookResponse;
import com.example.bookrating.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@Validated
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/search")
    public ResponseEntity<PagedBookSearchResponse> search(
            @RequestParam String title,
            @RequestParam(defaultValue = "1") @Min(1) int page) {
        return ResponseEntity.ok(bookService.searchBooks(title, page));
    }

    @GetMapping("/top")
    public ResponseEntity<List<TopBookResponse>> getTopBooks(
            @RequestParam(defaultValue = "10") @Min(1) int n) {
        return ResponseEntity.ok(bookService.getTopBooks(n));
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

    @GetMapping("/{id}/ratings/monthly")
    public ResponseEntity<List<MonthlyRatingResponse>> getMonthlyRatings(@PathVariable Integer id) {
        return ResponseEntity.ok(bookService.getMonthlyRatings(id));
    }
}
