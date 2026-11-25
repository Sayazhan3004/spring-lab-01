package kz.iitu.springlab.review;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository
        extends JpaRepository<Review, Long> {

    boolean existsByBookIdAndReader(
            Long bookId, String reader);

    List<Review> findByBookIdOrderByRatingDesc(
            Long bookId);
}