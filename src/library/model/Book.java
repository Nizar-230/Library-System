package library.model;

public class Book extends LibraryItem {
    private final String isbn;
    private String author;
    private String publisher;

    public Book(String itemId, String title, int publicationYears,
                String isbn, String author, String publisher) {
        super(itemId, title, publicationYears);
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN tidak boleh kosong.");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Penulis tidak boleh kosong.");
        }
        if (publisher == null || publisher.isBlank()) {
            throw new IllegalArgumentException("Penerbit tidak boleh kosong.");
        }
        this.isbn = isbn.trim();
        this.author = author.trim();
        this.publisher = publisher.trim();
    }

    @Override
    public int getLoanPeriodDays() {
        return 7;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Penulis tidak boleh kosong.");
        }
        this.author = author.trim();
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        if (publisher == null || publisher.isBlank()) {
            throw new IllegalArgumentException("Penerbit tidak boleh kosong.");
        }
        this.publisher = publisher.trim();
    }

    @Override
    public String toString() {
        return String.format("BUKU   | %s | Penulis: %s | ISBN: %s | Maks: %d hari",
                super.toString(), author, isbn, getLoanPeriodDays());
    }
}
