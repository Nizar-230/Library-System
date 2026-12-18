package library.model;

import library.interfaces.Notifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Member implements Notifiable {
    private final String memberId;
    private String name;
    private String email;
    private boolean active;
    private int activeLoanCount;
    private double unpaidFine;
    private final List<String> notifications;

    public Member(String memberId, String name, String email) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("ID anggota tidak boleh kosong.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama anggota tidak boleh kosong.");
        }
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        this.memberId = memberId.trim();
        this.name = name.trim();
        this.email = email.trim();
        this.active = true;
        this.activeLoanCount = 0;
        this.unpaidFine = 0;
        this.notifications = new ArrayList<>();
    }

    public abstract int getBorrowLimit();
    public abstract int getLoanDurationDays();

    public boolean canBorrow() {
        return active && activeLoanCount < getBorrowLimit() && unpaidFine == 0;
    }

    public void incrementLoanCount() {
        if (activeLoanCount >= getBorrowLimit()) {
            throw new IllegalStateException("Kuota peminjaman anggota telah penuh.");
        }
        activeLoanCount++;
    }

    public void decrementLoanCount() {
        if (activeLoanCount > 0) {
            activeLoanCount--;
        }
    }

    public void addFine(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Nominal denda harus lebih dari 0.");
        }
        unpaidFine += amount;
    }

    public void payFine(double amount) {
        if (amount <= 0 || amount > unpaidFine) {
            throw new IllegalArgumentException("Nominal pembayaran tidak valid (saldo denda: Rp" + String.format("%.0f", unpaidFine) + ").");
        }
        unpaidFine -= amount;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama anggota tidak boleh kosong.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        this.email = email.trim();
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getActiveLoanCount() {
        return activeLoanCount;
    }

    public double getUnpaidFine() {
        return unpaidFine;
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    @Override
    public void sendNotification(String message) {
        notifications.add(message);
        System.out.println("[NOTIFIKASI -> " + name + "] " + message);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | Status: %s | Pinjam: %d/%d | Denda: Rp%.0f",
                memberId, name, email, active ? "Aktif" : "Nonaktif",
                activeLoanCount, getBorrowLimit(), unpaidFine);
    }
}
