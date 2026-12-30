package edu.itc.library.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * A bibliographic work. The Book "1" *-- "1..*" Copy association is composition:
 * the book creates its copies (see {@link #addCopy}), cascades persistence to
 * them and removes them when they leave the collection.
 */
@Entity
public class Book {
    @Id
    private String isbn;
    private String title;

    // Book "1" *-- "1..*" Copy : copies   (composition)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "book_isbn", nullable = false)
    private List<Copy> copies = new ArrayList<>();

    protected Book() {                         // JPA only
    }

    public Book(String isbn, String title) {
        this.isbn = isbn;
        this.title = title;
    }

    public String isbn() { return isbn; }

    public String title() { return title; }

    /** The whole creates the part: a copy cannot exist without its book. */
    public Copy addCopy(String barcode, String shelf) {
        Copy c = new Copy(barcode, shelf);
        copies.add(c);
        return c;
    }

    public List<Copy> copies() { return List.copyOf(copies); }
}