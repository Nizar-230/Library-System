package library.strategy;

import library.model.Loan;

import java.time.LocalDate;

public interface FineCalculationStrategy {
    double calculate(Loan loan);
    double calculate(Loan loan, LocalDate returnDate);
    String getPolicyName();
}
