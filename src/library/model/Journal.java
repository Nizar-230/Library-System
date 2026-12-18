package library.model;

public class Journal extends LibraryItem {
    private final String issn;
    private int volume;
    private int issueNumber;

    public Journal(String itemId, String title, int publicationYears,
                   String issn, int volume, int issueNumber) {
        super(itemId, title, publicationYears);
        if (issn == null || issn.isBlank()) {
            throw new IllegalArgumentException("ISSN tidak boleh kosong.");
        }
        if (volume <= 0 || issueNumber <= 0) {
            throw new IllegalArgumentException("Volume dan nomor edisi harus lebih dari 0.");
        }
        this.issn = issn.trim();
        this.volume = volume;
        this.issueNumber = issueNumber;
    }

    @Override
    public int getLoanPeriodDays() {
        return 3;
    }

    public String getIssn() {
        return issn;
    }

    public int getVolume() {
        return volume;
    }

    public void setVolume(int volume) {
        if (volume <= 0) {
            throw new IllegalArgumentException("Volume harus lebih dari 0.");
        }
        this.volume = volume;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Nomor edisi harus lebih dari 0.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String toString() {
        return String.format("JURNAL | %s | Vol.%d No.%d | ISSN: %s | Maks: %d hari",
                super.toString(), volume, issueNumber, issn, getLoanPeriodDays());
    }
}
