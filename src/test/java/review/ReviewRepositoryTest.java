package kz.iitu.springlab.review;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class ReviewRepositoryTest {

    @Autowired
    private ReviewRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    void findsReviewsSortedByRatingDescending() {

        em.persist(new Review(
                10L, "ReaderA", "Average", 3));

        em.persist(new Review(
                10L, "ReaderB", "Excellent", 5));

        em.persist(new Review(
                10L, "ReaderC", "Good", 4));

        em.flush();
        em.clear();

        var result =
                repository.findByBookIdOrderByRatingDesc(10L);

        assertThat(result)
                .extracting(Review::getRating)
                .containsExactly(5, 4, 3);

        System.out.println("SORTING TEST PASSED");

        System.out.println("Ratings: " +
                result.stream()
                        .map(Review::getRating)
                        .toList());
    }

    @Test
    void excludesReviewsOfOtherBooks() {

        em.persist(new Review(
                10L, "ReaderA", "Good", 5));

        em.persist(new Review(
                20L, "ReaderB", "Another book", 4));

        em.flush();
        em.clear();

        var result =
                repository.findByBookIdOrderByRatingDesc(10L);

        assertThat(result).hasSize(1);

        assertThat(result)
                .extracting(Review::getBookId)
                .containsExactly(10L);

        System.out.println("NEGATIVE TEST PASSED");

        System.out.println("Only reviews for book 10 returned");
    }
}