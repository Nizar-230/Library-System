package library.model;

public class Lecturer extends Member {
    private final String nidn;
    private String faculty;

    private static final int BORROW_LIMIT = 5;
    private static final int LOAN_DAYS = 14;

    public Lecturer(String memberId, String name, String email,
                    String nidn, String faculty) {
        super(memberId, name, email);
        if (nidn == null || nidn.isBlank()) {
            throw new IllegalArgumentException("NIDN tidak boleh kosong.");
        }
        if (faculty == null || faculty.isBlank()) {
            throw new IllegalArgumentException("Fakultas tidak boleh kosong.");
        }
        this.nidn = nidn.trim();
        this.faculty = faculty.trim();
    }

    @Override
    public int getBorrowLimit() {
        return BORROW_LIMIT;
    }

    @Override
    public int getLoanDurationDays() {
        return LOAN_DAYS;
    }

    public String getNidn() {
        return nidn;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        if (faculty == null || faculty.isBlank()) {
            throw new IllegalArgumentException("Fakultas tidak boleh kosong.");
        }
        this.faculty = faculty.trim();
    }

    @Override
    public String toString() {
        return String.format("DOSEN     | %s | NIDN: %s | Fakultas: %s",
                super.toString(), nidn, faculty);
    }
}
