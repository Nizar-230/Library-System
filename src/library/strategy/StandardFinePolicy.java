package library.strategy;

import library.model.Loan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class StandardFinePolicy implements FineCalculationStrategy {
    private final double ratePerDay;

    public StandardFinePolicy(double ratePerDay) {
        if (ratePerDay <= 0) {
            throw new IllegalArgumentException("Tarif denda per hari harus lebih dari 0.");
        }
        this.ratePerDay = ratePerDay;
    }

    @Override
    public double calculate(Loan loan) {
        LocalDate refDate = (loan.getReturnDate() != null) ? loan.getReturnDate() : LocalDate.now();
        return calculate(loan, refDate);
    }

    @Override
    public double calculate(Loan loan, LocalDate returnDate) {
        if (loan == null || returnDate == null || !returnDate.isAfter(loan.getDueDate())) {
            return 0;
        }
        long overdueDays = ChronoUnit.DAYS.between(loan.getDueDate(), returnDate);
        return overdueDays * ratePerDay;
    }

    public double getRatePerDay() {
        return ratePerDay;
    }

    @Override
    public String getPolicyName() {
        return String.format("Standard Fine Policy (Rp%.0f/hari)", ratePerDay);
    }
}
