package kz.iitu.springlab.performance;

import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.BookRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/popular-books")
public class PopularBooksController {

    private final PopularBooksJob job;
    private final BookRepository repository;

    public PopularBooksController(
            PopularBooksJob job,
            BookRepository repository) {

        this.job = job;
        this.repository = repository;
    }

    @GetMapping
    public List<Book> popular() {
        return job.getPopularBooks();
    }

    @GetMapping("/view/{id}")
    public Book view(@PathVariable long id) {

        Book book = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND));

        job.recordView(id);

        return book;
    }
}