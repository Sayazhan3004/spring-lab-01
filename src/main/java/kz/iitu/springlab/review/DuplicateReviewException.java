package kz.iitu.springlab.review;

public class DuplicateReviewException
        extends RuntimeException {

    public DuplicateReviewException() {
        super("Reader has already reviewed this book");
    }
}