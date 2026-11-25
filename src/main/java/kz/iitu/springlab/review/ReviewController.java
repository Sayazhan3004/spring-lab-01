package kz.iitu.springlab.review;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Review getById(@PathVariable Long id) {
        return service.byId(id);
    }

    @GetMapping
    public List<Review> getByBook(
            @RequestParam Long bookId) {
        return service.byBook(bookId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Review create(
            @Valid @RequestBody ReviewRequest request) {

        return service.create(
                request.bookId(),
                request.reader(),
                request.comment(),
                request.rating()
        );
    }
}