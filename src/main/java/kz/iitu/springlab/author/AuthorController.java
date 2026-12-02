package kz.iitu.springlab.author;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService service;

    public AuthorController(AuthorService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public AuthorDto byId(@PathVariable long id) {
        return service.byId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorDto create(
            @Valid @RequestBody AuthorRequest request) {

        return service.create(request.name());
    }

    @PutMapping("/{id}")
    public AuthorDto update(
            @PathVariable long id,
            @Valid @RequestBody AuthorRequest request) {

        return service.update(id, request.name());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}