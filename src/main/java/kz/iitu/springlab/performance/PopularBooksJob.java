package kz.iitu.springlab.performance;

import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.BookRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class PopularBooksJob {

    private static final Logger log =
            LoggerFactory.getLogger(PopularBooksJob.class);

    private final BookRepository repository;

    private final Map<Long, Long> views =
            new ConcurrentHashMap<>();

    private volatile List<Book> popularBooks = List.of();

    public PopularBooksJob(BookRepository repository) {
        this.repository = repository;
    }

    public void recordView(long id) {
        views.merge(id, 1L, Long::sum);
    }

    public List<Book> getPopularBooks() {
        return popularBooks;
    }

    @Scheduled(
            fixedRate = 10,
            timeUnit = TimeUnit.MINUTES
    )
    public void refreshPopularBooks() {

        popularBooks = repository.findAll()
                .stream()
                .sorted(Comparator.comparingLong(
                                (Book book) ->
                                        views.getOrDefault(
                                                book.id(), 0L))
                        .reversed()
                        .thenComparing(Book::id))
                .limit(5)
                .toList();

        log.info(
                "POPULAR BOOKS REFRESH: count={}, thread={}",
                popularBooks.size(),
                Thread.currentThread().getName());

        log.info("POPULAR BOOKS: {}", popularBooks);
    }
}