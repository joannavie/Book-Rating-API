package com.example.bookrating.service;

import com.example.bookrating.dto.AuthorDto;
import com.example.bookrating.dto.BookDetailResponse;
import com.example.bookrating.dto.GutendexBook;
import com.example.bookrating.dto.GutendexResponse;
import com.example.bookrating.dto.ReviewRequest;
import com.example.bookrating.entity.Review;
import com.example.bookrating.exception.BookNotFoundException;
import com.example.bookrating.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private GutendexClient gutendexClient;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private BookService bookService;

    private GutendexBook sampleBook;

    @BeforeEach
    void setUp() {
        AuthorDto author = new AuthorDto();
        author.setName("Shelley, Mary Wollstonecraft");

        sampleBook = new GutendexBook();
        sampleBook.setId(84);
        sampleBook.setTitle("Frankenstein");
        sampleBook.setAuthors(List.of(author));
        sampleBook.setLanguages(List.of("en"));
        sampleBook.setDownload_count(94000);
    }

    @Test
    void searchBooks_returnsBooks_whenGutendexReturnsResults() {
        GutendexResponse response = new GutendexResponse();
        response.setResults(List.of(sampleBook));
        response.setCount(1);

        when(gutendexClient.search("frankenstein", 1)).thenReturn(response);

        var result = bookService.searchBooks("frankenstein", 1);

        assertThat(result.books()).hasSize(1);
        assertThat(result.books().get(0).getId()).isEqualTo(84);
        assertThat(result.books().get(0).getTitle()).isEqualTo("Frankenstein");
        assertThat(result.page()).isEqualTo(1);
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void searchBooks_returnsEmptyList_whenGutendexReturnsNoResults() {
        GutendexResponse response = new GutendexResponse();
        response.setResults(null);
        response.setCount(0);

        when(gutendexClient.search("xyz123", 1)).thenReturn(response);

        var result = bookService.searchBooks("xyz123", 1);

        assertThat(result.books()).isEmpty();
    }

    @Test
    void addReview_savesReview_whenBookExists() {
        when(gutendexClient.getBookById(84)).thenReturn(sampleBook);

        ReviewRequest request = new ReviewRequest();
        request.setBookId(84);
        request.setRating(5);
        request.setReview("Amazing book!");

        bookService.addReview(request);

        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void addReview_throwsBookNotFoundException_whenBookDoesNotExist() {
        when(gutendexClient.getBookById(9999)).thenThrow(new BookNotFoundException("Book not found with id 9999"));

        ReviewRequest request = new ReviewRequest();
        request.setBookId(9999);
        request.setRating(4);
        request.setReview("Nice");

        assertThatThrownBy(() -> bookService.addReview(request))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("9999");

        verify(reviewRepository, never()).save(any());
    }

    @Test
    void getBookDetails_returnsAverageRating_whenReviewsExist() {
        Review r1 = reviewWith(84, 4, "Good");
        Review r2 = reviewWith(84, 5, "Excellent");

        when(gutendexClient.getBookById(84)).thenReturn(sampleBook);
        when(reviewRepository.findByBookId(84)).thenReturn(List.of(r1, r2));

        BookDetailResponse detail = bookService.getBookDetails(84);

        assertThat(detail.getRating()).isEqualTo(4.5);
        assertThat(detail.getReviews()).containsExactly("Good", "Excellent");
        assertThat(detail.getTitle()).isEqualTo("Frankenstein");
    }

    @Test
    void getBookDetails_returnsZeroRating_whenNoReviewsExist() {
        when(gutendexClient.getBookById(84)).thenReturn(sampleBook);
        when(reviewRepository.findByBookId(84)).thenReturn(List.of());

        BookDetailResponse detail = bookService.getBookDetails(84);

        assertThat(detail.getRating()).isEqualTo(0.0);
        assertThat(detail.getReviews()).isEmpty();
    }

    @Test
    void getBookDetails_roundsAverageRatingToOneDecimal() {
        Review r1 = reviewWith(84, 4, "Good");
        Review r2 = reviewWith(84, 4, "Also good");
        Review r3 = reviewWith(84, 5, "Great");

        when(gutendexClient.getBookById(84)).thenReturn(sampleBook);
        when(reviewRepository.findByBookId(84)).thenReturn(List.of(r1, r2, r3));

        BookDetailResponse detail = bookService.getBookDetails(84);

        assertThat(detail.getRating()).isEqualTo(4.3);
    }

    private Review reviewWith(int bookId, int rating, String text) {
        Review r = new Review();
        r.setBookId(bookId);
        r.setRating(rating);
        r.setReview(text);
        r.setCreatedAt(LocalDateTime.now());
        return r;
    }
}
