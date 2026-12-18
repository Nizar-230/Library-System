package library.model;

public class Student extends Member {
    private final String nim;
    private String studyProgram;

    private static final int BORROW_LIMIT = 3;
    private static final int LOAN_DAYS = 7;

    public Student(String memberId, String name, String email,
                   String nim, String studyProgram) {
        super(memberId, name, email);
        if (nim == null || !nim.matches("\\d+")) {
            throw new IllegalArgumentException("NIM tidak boleh kosong dan hanya boleh berisi angka.");
        }
        if (studyProgram == null || studyProgram.isBlank()) {
            throw new IllegalArgumentException("Program studi tidak boleh kosong.");
        }
        this.nim = nim.trim();
        this.studyProgram = studyProgram.trim();
    }

    @Override
    public int getBorrowLimit() {
        return BORROW_LIMIT;
    }

    @Override
    public int getLoanDurationDays() {
        return LOAN_DAYS;
    }

    public String getNim() {
        return nim;
    }

    public String getStudyProgram() {
        return studyProgram;
    }

    public void setStudyProgram(String studyProgram) {
        if (studyProgram == null || studyProgram.isBlank()) {
            throw new IllegalArgumentException("Program studi tidak boleh kosong.");
        }
        this.studyProgram = studyProgram.trim();
    }

    @Override
    public String toString() {
        return String.format("MAHASISWA | %s | NIM: %s | Prodi: %s",
                super.toString(), nim, studyProgram);
    }
}
