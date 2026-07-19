package com.example.bookrating.service;

import com.example.bookrating.dto.BookDetailResponse;
import com.example.bookrating.dto.BookDto;
import com.example.bookrating.dto.BookSearchResponse;
import com.example.bookrating.dto.GutendexBook;
import com.example.bookrating.dto.GutendexResponse;
import com.example.bookrating.dto.ReviewRequest;
import com.example.bookrating.entity.Review;
import com.example.bookrating.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final GutendexClient gutendexClient;
    private final ReviewRepository reviewRepository;

    public BookService(GutendexClient gutendexClient, ReviewRepository reviewRepository) {
        this.gutendexClient = gutendexClient;
        this.reviewRepository = reviewRepository;
    }

    public BookSearchResponse searchBooks(String title) {
        GutendexResponse response = gutendexClient.search(title);
        List<BookDto> books = response.getResults() == null
                ? Collections.emptyList()
                : response.getResults().stream().map(this::toBookDto).collect(Collectors.toList());
        return new BookSearchResponse(books);
    }

    public void addReview(ReviewRequest request) {
        gutendexClient.getBookById(request.getBookId());
        Review review = new Review();
        review.setBookId(request.getBookId());
        review.setRating(request.getRating());
        review.setReview(request.getReview());
        review.setCreatedAt(LocalDateTime.now());
        reviewRepository.save(review);
    }

    public BookDetailResponse getBookDetails(Integer id) {
        GutendexBook book = gutendexClient.getBookById(id);
        List<Review> reviews = reviewRepository.findByBookId(id);

        double average = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        double rounded = BigDecimal.valueOf(average).setScale(1, RoundingMode.HALF_UP).doubleValue();

        BookDetailResponse detail = new BookDetailResponse();
        detail.setId(book.getId());
        detail.setTitle(book.getTitle());
        detail.setAuthors(book.getAuthors());
        detail.setLanguages(book.getLanguages());
        detail.setDownload_count(book.getDownload_count());
        detail.setRating(rounded);
        detail.setReviews(reviews.stream().map(Review::getReview).collect(Collectors.toList()));
        return detail;
    }

    private BookDto toBookDto(GutendexBook book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthors(book.getAuthors());
        dto.setLanguages(book.getLanguages());
        dto.setDownload_count(book.getDownload_count());
        return dto;
    }
}
