package com.example.bookrating.service;

import com.example.bookrating.dto.BookDetailResponse;
import com.example.bookrating.dto.BookDto;
import com.example.bookrating.dto.BookRatingSummary;
import com.example.bookrating.dto.GutendexBook;
import com.example.bookrating.dto.GutendexResponse;
import com.example.bookrating.dto.MonthlyRatingResponse;
import com.example.bookrating.dto.PagedBookSearchResponse;
import com.example.bookrating.dto.ReviewRequest;
import com.example.bookrating.dto.TopBookResponse;
import com.example.bookrating.entity.Review;
import com.example.bookrating.repository.ReviewRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final GutendexClient gutendexClient;
    private final ReviewRepository reviewRepository;

    public BookService(GutendexClient gutendexClient, ReviewRepository reviewRepository) {
        this.gutendexClient = gutendexClient;
        this.reviewRepository = reviewRepository;
    }

    public PagedBookSearchResponse searchBooks(String title, int page) {
        GutendexResponse response = gutendexClient.search(title, page);
        List<BookDto> books = response.getResults() == null
                ? Collections.emptyList()
                : response.getResults().stream().map(this::toBookDto).collect(Collectors.toList());
        return new PagedBookSearchResponse(
                response.getCount() != null ? response.getCount() : 0,
                page,
                response.getNext() != null,
                response.getPrevious() != null,
                books
        );
    }

    public List<TopBookResponse> getTopBooks(int n) {
        List<BookRatingSummary> topRatings = reviewRepository.findTopByAverageRating(PageRequest.of(0, n));
        return topRatings.stream()
                .map(r -> {
                    GutendexBook book = gutendexClient.getBookById(r.getBookId());
                    List<String> authorNames = book.getAuthors() == null ? List.of() :
                            book.getAuthors().stream().map(a -> a.getName()).collect(Collectors.toList());
                    double rounded = BigDecimal.valueOf(r.getAvgRating()).setScale(1, RoundingMode.HALF_UP).doubleValue();
                    return new TopBookResponse(book.getId(), book.getTitle(), authorNames, rounded, r.getReviewCount());
                })
                .collect(Collectors.toList());
    }

    public List<MonthlyRatingResponse> getMonthlyRatings(Integer bookId) {
        gutendexClient.getBookById(bookId);
        List<Review> reviews = reviewRepository.findByBookId(bookId);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        return reviews.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getCreatedAt().format(formatter),
                        Collectors.averagingDouble(Review::getRating)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new MonthlyRatingResponse(
                        e.getKey(),
                        BigDecimal.valueOf(e.getValue()).setScale(1, RoundingMode.HALF_UP).doubleValue()
                ))
                .collect(Collectors.toList());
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
