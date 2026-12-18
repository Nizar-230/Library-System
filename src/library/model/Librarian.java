package library.model;

public class Librarian {
    private final String staffId;
    private String name;

    public Librarian(String staffId, String name) {
        if (staffId == null || staffId.isBlank()) {
            throw new IllegalArgumentException("Staff ID tidak boleh kosong.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama pustakawan tidak boleh kosong.");
        }
        this.staffId = staffId.trim();
        this.name = name.trim();
    }

    public void processReturn(Loan loan) {
        if (loan == null) {
            throw new IllegalArgumentException("Transaksi peminjaman tidak boleh null.");
        }
        System.out.println("[PUSTAKAWAN " + name + "] Memproses pengembalian transaksi: " + loan.getLoanId());
    }

    public void recordFinePayment(Fine fine) {
        if (fine == null) {
            throw new IllegalArgumentException("Data denda tidak boleh null.");
        }
        fine.markAsPaid();
        System.out.println("[PUSTAKAWAN " + name + "] Mencatat pembayaran denda: " + fine.getFineId() + " (Rp" + String.format("%.0f", fine.getAmount()) + ")");
    }

    public String getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama pustakawan tidak boleh kosong.");
        }
        this.name = name.trim();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s", staffId, name);
    }
}
