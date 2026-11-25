package kz.iitu.springlab.review;

import jakarta.persistence.*;

@Entity
@Table(
        name = "reviews",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"book_id", "reader"}
        )
)
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(nullable = false)
    private String reader;

    @Column(nullable = false)
    private String comment;

    @Column(nullable = false)
    private int rating;

    protected Review() {
    }

    public Review(Long bookId, String reader,
                  String comment, int rating) {
        this.bookId = bookId;
        this.reader = reader;
        this.comment = comment;
        this.rating = rating;
    }

    public Long getId() {
        return id;
    }

    public Long getBookId() {
        return bookId;
    }

    public String getReader() {
        return reader;
    }

    public String getComment() {
        return comment;
    }

    public int getRating() {
        return rating;
    }
}