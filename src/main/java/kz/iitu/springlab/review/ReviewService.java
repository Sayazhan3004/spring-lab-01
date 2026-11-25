package kz.iitu.springlab.review;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository repository;

    public ReviewService(ReviewRepository repository) {
        this.repository = repository;
    }

    public Review byId(Long id) {
        return repository.findById(id)
                .orElseThrow(
                        () -> new ReviewNotFoundException(id)
                );
    }

    public List<Review> byBook(Long bookId) {
        return repository
                .findByBookIdOrderByRatingDesc(bookId);
    }

    @Transactional
    public Review create(Long bookId, String reader,
                         String comment, int rating) {

        if (repository.existsByBookIdAndReader(
                bookId, reader)) {
            throw new DuplicateReviewException();
        }

        if (comment.isBlank()) {
            throw new IllegalArgumentException(
                    "Comment cannot be empty");
        }

        Review review = new Review(
                bookId, reader, comment, rating);

        return repository.save(review);
    }
}