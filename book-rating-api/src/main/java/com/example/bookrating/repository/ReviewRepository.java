package com.example.bookrating.repository;

import com.example.bookrating.dto.BookRatingSummary;
import com.example.bookrating.entity.Review;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByBookId(Integer bookId);

    @Query("SELECT r.bookId as bookId, AVG(r.rating) as avgRating, COUNT(r) as reviewCount FROM Review r GROUP BY r.bookId ORDER BY AVG(r.rating) DESC")
    List<BookRatingSummary> findTopByAverageRating(Pageable pageable);
}
