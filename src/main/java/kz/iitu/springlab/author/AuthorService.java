package kz.iitu.springlab.author;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CacheConfig;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@CacheConfig(cacheNames = "authors")
public class AuthorService {

    private static final Logger log =
            LoggerFactory.getLogger(AuthorService.class);

    private final AuthorRepository repository;

    public AuthorService(AuthorRepository repository) {
        this.repository = repository;
    }

    @Cacheable(key = "#id", unless = "#result == null")
    @Transactional(readOnly = true)
    public AuthorDto byId(long id) {

        log.info("CACHE MISS: loading author {} from database", id);

        Author author = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Author not found: " + id));

        return new AuthorDto(
                author.getId(),
                author.getName());
    }

    @Transactional
    public AuthorDto create(String name) {

        Author author = repository.save(
                new Author(name));

        return new AuthorDto(
                author.getId(),
                author.getName());
    }

    @CacheEvict(key = "#id")
    @Transactional
    public AuthorDto update(long id, String name) {

        Author author = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Author not found: " + id));

        author.setName(name);

        Author saved = repository.save(author);

        log.info("CACHE EVICT: author {}", id);

        return new AuthorDto(
                saved.getId(),
                saved.getName());
    }

    @CacheEvict(key = "#id")
    @Transactional
    public void delete(long id) {

        repository.deleteById(id);

        log.info("CACHE EVICT: deleted author {}", id);
    }
}