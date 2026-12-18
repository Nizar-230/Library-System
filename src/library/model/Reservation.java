package library.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Reservation {
    private final String reservationId;
    private final LibraryItem item;
    private final Member member;
    private final LocalDateTime reservedAt;
    private int queuePosition;
    private boolean active;

    public Reservation(String reservationId, LibraryItem item,
                       Member member, int queuePosition) {
        if (reservationId == null || reservationId.isBlank()) {
            throw new IllegalArgumentException("Reservation ID tidak boleh kosong.");
        }
        if (item == null || member == null) {
            throw new IllegalArgumentException("Koleksi dan anggota tidak boleh null.");
        }
        if (queuePosition < 1) {
            throw new IllegalArgumentException("Posisi antrean harus dimulai dari 1.");
        }
        this.reservationId = reservationId.trim();
        this.item = item;
        this.member = member;
        this.queuePosition = queuePosition;
        this.reservedAt = LocalDateTime.now();
        this.active = true;
    }

    public void confirm() {
        if (!active) {
            throw new IllegalStateException("Reservasi sudah tidak aktif.");
        }
        active = false;
    }

    public void expire() {
        if (!active) {
            throw new IllegalStateException("Reservasi sudah tidak aktif.");
        }
        active = false;
    }

    public void cancel() {
        if (!active) {
            throw new IllegalStateException("Reservasi sudah tidak aktif.");
        }
        active = false;
    }

    public void decrementQueuePosition() {
        if (queuePosition > 1) {
            queuePosition--;
        }
    }

    public String getReservationId() {
        return reservationId;
    }

    public LibraryItem getItem() {
        return item;
    }

    public Member getMember() {
        return member;
    }

    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    public int getQueuePosition() {
        return queuePosition;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("[%s] %s -> %s | Antrean: #%d | Waktu: %s | Status: %s",
                reservationId, member.getName(), item.getTitle(),
                queuePosition, reservedAt.format(fmt), active ? "Aktif" : "Selesai/Batal");
    }
}
