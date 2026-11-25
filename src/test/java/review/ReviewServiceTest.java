package kz.iitu.springlab.review;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository repository;

    @InjectMocks
    private ReviewService service;

    @Test
    void returnsExistingReview() {

        Review review = new Review(
                1L, "Reader1", "Good book", 5);

        when(repository.findById(1L))
                .thenReturn(Optional.of(review));

        Review result = service.byId(1L);

        assertThat(result.getComment())
                .isEqualTo("Good book");

        assertThat(result.getRating())
                .isEqualTo(5);
    }

    @Test
    void missingReviewThrowsException() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.byId(99L))
                .isInstanceOf(
                        ReviewNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void savesCorrectReviewUsingArgumentCaptor() {

        when(repository.existsByBookIdAndReader(
                1L, "Reader1"))
                .thenReturn(false);

        when(repository.save(any(Review.class)))
                .thenAnswer(
                        invocation -> invocation.getArgument(0));

        Review result = service.create(
                1L, "Reader1", "Excellent", 5);

        ArgumentCaptor<Review> captor =
                ArgumentCaptor.forClass(Review.class);

        verify(repository).save(captor.capture());

        Review saved = captor.getValue();

        assertThat(saved.getBookId()).isEqualTo(1L);
        assertThat(saved.getReader()).isEqualTo("Reader1");
        assertThat(saved.getComment()).isEqualTo("Excellent");
        assertThat(saved.getRating()).isEqualTo(5);
        assertThat(result).isSameAs(saved);
    }

    @Test
    void rejectsSecondReviewBySameReader() {

        when(repository.existsByBookIdAndReader(
                1L, "Reader1"))
                .thenReturn(true);

        assertThatThrownBy(() ->
                service.create(
                        1L, "Reader1", "Second review", 4))
                .isInstanceOf(
                        DuplicateReviewException.class)
                .hasMessageContaining("already reviewed");

        verify(repository, never())
                .save(any(Review.class));
    }

    @Test
    void rejectsBlankComment() {

        when(repository.existsByBookIdAndReader(
                1L, "Reader2"))
                .thenReturn(false);

        assertThatThrownBy(() ->
                service.create(
                        1L, "Reader2", "   ", 5))
                .isInstanceOf(
                        IllegalArgumentException.class)
                .hasMessageContaining(
                        "Comment cannot be empty");

        verify(repository, never())
                .save(any(Review.class));

        System.out.println("BLANK COMMENT TEST PASSED");
    }
}