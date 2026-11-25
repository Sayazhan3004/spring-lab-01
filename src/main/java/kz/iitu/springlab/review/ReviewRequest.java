package kz.iitu.springlab.review;

import jakarta.validation.constraints.*;

public record ReviewRequest(

        @NotNull
        @Positive
        Long bookId,

        @NotBlank
        String reader,

        @NotBlank
        String comment,

        @Min(1)
        @Max(5)
        int rating
) {
}