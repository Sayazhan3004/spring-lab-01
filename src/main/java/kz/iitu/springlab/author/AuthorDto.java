package kz.iitu.springlab.author;

import java.io.Serializable;

public record AuthorDto(
        Long id,
        String name
) implements Serializable {
}