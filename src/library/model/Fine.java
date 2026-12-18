package library.model;

public class Fine {
    private final String fineId;
    private double amount;
    private boolean paid;

    public Fine(String fineId, double amount) {
        if (fineId == null || fineId.isBlank()) {
            throw new IllegalArgumentException("Fine ID tidak boleh kosong.");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Nominal denda tidak boleh negatif.");
        }
        this.fineId = fineId.trim();
        this.amount = amount;
        this.paid = false;
    }

    public void markAsPaid() {
        if (paid) {
            throw new IllegalStateException("Denda sudah lunas.");
        }
        paid = true;
    }

    public String getFineId() {
        return fineId;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isPaid() {
        return paid;
    }

    @Override
    public String toString() {
        return String.format("[%s] Nominal: Rp%.0f | Status: %s",
                fineId, amount, paid ? "Lunas" : "Belum Lunas");
    }
}
