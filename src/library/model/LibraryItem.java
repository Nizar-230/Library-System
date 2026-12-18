package library.model;

import java.time.LocalDate;

public abstract class LibraryItem {
    private final String itemId;
    private String title;
    private int publicationYears;
    private boolean available;

    public LibraryItem(String itemId, String title, int publicationYears) {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("ID koleksi tidak boleh kosong.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Judul koleksi tidak boleh kosong.");
        }
        int currentYear = LocalDate.now().getYear();
        if (publicationYears < 1500 || publicationYears > currentYear) {
            throw new IllegalArgumentException("Tahun terbit harus antara 1500 dan " + currentYear + ".");
        }
        this.itemId = itemId.trim();
        this.title = title.trim();
        this.publicationYears = publicationYears;
        this.available = true;
    }

    public abstract int getLoanPeriodDays();

    public String getItemId() {
        return itemId;
    }

    public String getTitle() {
        return title;
    }

    public int getPublicationYears() {
        return publicationYears;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Judul koleksi tidak boleh kosong.");
        }
        this.title = title.trim();
    }

    public void markBorrowed() {
        if (!available) {
            throw new IllegalStateException("Koleksi '" + title + "' sedang dipinjam.");
        }
        this.available = false;
    }

    public void markReturned() {
        if (available) {
            throw new IllegalStateException("Koleksi '" + title + "' sudah berstatus tersedia.");
        }
        this.available = true;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%d) | Status: %s",
                itemId, title, publicationYears, available ? "Tersedia" : "Dipinjam");
    }
}
