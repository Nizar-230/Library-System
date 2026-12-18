package library.model;

import java.time.LocalDate;

public class Loan {
    private final String loanId;
    private final LibraryItem item;
    private final Member member;
    private final LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fineAmount;
    private boolean extended;

    public Loan(String loanId, LibraryItem item, Member member,
                LocalDate borrowDate, LocalDate dueDate) {
        if (loanId == null || loanId.isBlank()) {
            throw new IllegalArgumentException("Loan ID tidak boleh kosong.");
        }
        if (item == null || member == null) {
            throw new IllegalArgumentException("Koleksi dan anggota tidak boleh null.");
        }
        if (borrowDate == null || dueDate == null || dueDate.isBefore(borrowDate)) {
            throw new IllegalArgumentException("Tanggal peminjaman atau jatuh tempo tidak valid.");
        }
        this.loanId = loanId.trim();
        this.item = item;
        this.member = member;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.fineAmount = 0;
        this.extended = false;
    }

    public void extendLoan() {
        if (isClosed()) {
            throw new IllegalStateException("Transaksi sudah ditutup dan tidak dapat diperpanjang.");
        }
        if (extended) {
            throw new IllegalStateException("Peminjaman hanya dapat diperpanjang satu kali.");
        }
        if (isOverdue()) {
            throw new IllegalStateException("Peminjaman yang sudah terlambat tidak dapat diperpanjang.");
        }
        int extraDays = Math.min(item.getLoanPeriodDays(), member.getLoanDurationDays());
        this.dueDate = this.dueDate.plusDays(extraDays);
        this.extended = true;
    }

    public void closeLoan(LocalDate returnDate, double fineAmount) {
        if (returnDate == null || returnDate.isBefore(borrowDate)) {
            throw new IllegalArgumentException("Tanggal pengembalian tidak valid.");
        }
        if (fineAmount < 0) {
            throw new IllegalArgumentException("Nominal denda tidak boleh negatif.");
        }
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
    }

    public boolean isOverdue() {
        LocalDate referenceDate = (returnDate != null) ? returnDate : LocalDate.now();
        return referenceDate.isAfter(dueDate);
    }

    public boolean isOverdue(LocalDate checkDate) {
        if (checkDate == null) {
            return isOverdue();
        }
        return checkDate.isAfter(dueDate);
    }

    public boolean isClosed() {
        return returnDate != null;
    }

    public String getLoanId() {
        return loanId;
    }

    public LibraryItem getItem() {
        return item;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public boolean isExtended() {
        return extended;
    }

    @Override
    public String toString() {
        String status = isClosed()
                ? "Kembali (" + returnDate + ") | Denda: Rp" + String.format("%.0f", fineAmount)
                : (isOverdue() ? "TERLAMBAT" : "Aktif");
        return String.format("[%s] %s -> %s | Pinjam: %s | Jatuh Tempo: %s | Perpanjang: %s | %s",
                loanId, member.getName(), item.getTitle(),
                borrowDate, dueDate, extended ? "Sudah" : "Belum", status);
    }
}
