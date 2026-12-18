package library.service;

import library.exception.ItemNotAvailableException;
import library.exception.MemberNotEligibleException;
import library.model.ActivityLog;
import library.model.Fine;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;
import library.strategy.FineCalculationStrategy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LibraryService {
    private final List<LibraryItem> items;
    private final List<Member> members;
    private final List<Loan> loans;
    private final List<Reservation> reservations;
    private final List<Fine> fines;
    private final List<ActivityLog> activityLogs;
    private FineCalculationStrategy finePolicy;

    private int loanCounter = 1;
    private int reservationCounter = 1;
    private int fineCounter = 1;
    private int logCounter = 1;

    public LibraryService(FineCalculationStrategy finePolicy) {
        if (finePolicy == null) {
            throw new IllegalArgumentException("Kebijakan denda tidak boleh null.");
        }
        this.items = new ArrayList<>();
        this.members = new ArrayList<>();
        this.loans = new ArrayList<>();
        this.reservations = new ArrayList<>();
        this.fines = new ArrayList<>();
        this.activityLogs = new ArrayList<>();
        this.finePolicy = finePolicy;
    }

    public void addItem(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Koleksi tidak boleh null.");
        }
        if (findItemById(item.getItemId()) != null) {
            throw new IllegalArgumentException("ID koleksi '" + item.getItemId() + "' sudah terdaftar.");
        }
        items.add(item);
        recordLog("Tambah koleksi: " + item.getTitle(), "LIBRARIAN");
    }

    public void addMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Anggota tidak boleh null.");
        }
        if (findMemberById(member.getMemberId()) != null) {
            throw new IllegalArgumentException("ID anggota '" + member.getMemberId() + "' sudah terdaftar.");
        }
        members.add(member);
        recordLog("Tambah anggota: " + member.getName(), "LIBRARIAN");
    }

    public LibraryItem findItemById(String itemId) {
        if (itemId == null) return null;
        for (LibraryItem item : items) {
            if (item.getItemId().equalsIgnoreCase(itemId.trim())) {
                return item;
            }
        }
        return null;
    }

    public Member findMemberById(String memberId) {
        if (memberId == null) return null;
        for (Member member : members) {
            if (member.getMemberId().equalsIgnoreCase(memberId.trim())) {
                return member;
            }
        }
        return null;
    }

    public Loan findLoanById(String loanId) {
        if (loanId == null) return null;
        for (Loan loan : loans) {
            if (loan.getLoanId().equalsIgnoreCase(loanId.trim())) {
                return loan;
            }
        }
        return null;
    }

    public List<LibraryItem> searchItems(String keyword) {
        List<LibraryItem> results = new ArrayList<>();
        String q = (keyword == null) ? "" : keyword.trim().toLowerCase();
        for (LibraryItem item : items) {
            if (item.getItemId().toLowerCase().contains(q)
                    || item.getTitle().toLowerCase().contains(q)) {
                results.add(item);
            }
        }
        return results;
    }

    public Loan borrowItem(Member member, LibraryItem item)
            throws MemberNotEligibleException, ItemNotAvailableException {
        if (member == null) {
            throw new MemberNotEligibleException("Data anggota tidak ditemukan.");
        }
        if (!member.isActive()) {
            throw new MemberNotEligibleException("Keanggotaan " + member.getName() + " sedang tidak aktif.");
        }
        if (member.getUnpaidFine() > 0) {
            throw new MemberNotEligibleException("Anggota masih memiliki denda belum dibayar sebesar Rp" + String.format("%.0f", member.getUnpaidFine()) + ".");
        }
        if (member.getActiveLoanCount() >= member.getBorrowLimit()) {
            throw new MemberNotEligibleException("Kuota peminjaman telah penuh (" + member.getActiveLoanCount() + "/" + member.getBorrowLimit() + ").");
        }
        if (item == null || !item.isAvailable()) {
            throw new ItemNotAvailableException("Koleksi sedang tidak tersedia / sedang dipinjam anggota lain.");
        }

        int loanDays = Math.min(item.getLoanPeriodDays(), member.getLoanDurationDays());
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(loanDays);
        String loanId = String.format("LN%03d", loanCounter++);

        Loan loan = new Loan(loanId, item, member, borrowDate, dueDate);
        item.markBorrowed();
        member.incrementLoanCount();
        loans.add(loan);

        recordLog("Peminjaman " + loanId + ": " + item.getTitle(), member.getMemberId());
        member.sendNotification("Peminjaman '" + item.getTitle() + "' berhasil (" + loanId + "). Jatuh tempo: " + dueDate + ".");
        return loan;
    }

    public double returnItem(Loan loan) {
        return returnItem(loan, LocalDate.now());
    }

    public double returnItem(Loan loan, LocalDate returnDate) {
        if (loan == null || loan.isClosed()) {
            throw new IllegalArgumentException("Transaksi peminjaman tidak ditemukan atau sudah dikembalikan.");
        }
        double fineAmount = loan.isOverdue(returnDate) ? finePolicy.calculate(loan, returnDate) : 0;
        loan.closeLoan(returnDate, fineAmount);
        loan.getItem().markReturned();
        loan.getMember().decrementLoanCount();

        if (fineAmount > 0) {
            loan.getMember().addFine(fineAmount);
            String fineId = String.format("FN%03d", fineCounter++);
            fines.add(new Fine(fineId, fineAmount));
            loan.getMember().sendNotification("Pengembalian '" + loan.getItem().getTitle() + "' terlambat. Denda: Rp" + String.format("%.0f", fineAmount) + ".");
        } else {
            loan.getMember().sendNotification("Pengembalian '" + loan.getItem().getTitle() + "' tepat waktu. Terima kasih!");
        }

        recordLog("Pengembalian " + loan.getLoanId() + ": " + loan.getItem().getTitle() + " (Denda: Rp" + String.format("%.0f", fineAmount) + ")", loan.getMember().getMemberId());
        processReservationQueue(loan.getItem());
        return fineAmount;
    }

    public void extendLoan(Loan loan) {
        if (loan == null) {
            throw new IllegalArgumentException("Transaksi peminjaman tidak ditemukan.");
        }
        loan.extendLoan();
        recordLog("Perpanjangan " + loan.getLoanId() + " hingga " + loan.getDueDate(), loan.getMember().getMemberId());
        loan.getMember().sendNotification("Peminjaman '" + loan.getItem().getTitle() + "' berhasil diperpanjang hingga " + loan.getDueDate() + ".");
    }

    public Reservation reserveItem(Member member, LibraryItem item) {
        if (member == null || item == null) {
            throw new IllegalArgumentException("Anggota dan koleksi wajib diisi.");
        }
        if (item.isAvailable()) {
            throw new IllegalStateException("Koleksi masih tersedia! Silakan langsung meminjam melalui menu Peminjaman.");
        }
        for (Reservation r : reservations) {
            if (r.isActive() && r.getMember().equals(member) && r.getItem().equals(item)) {
                throw new IllegalStateException("Anggota sudah berada dalam antrean reservasi untuk koleksi ini.");
            }
        }
        int position = 1;
        for (Reservation r : reservations) {
            if (r.isActive() && r.getItem().equals(item)) {
                position++;
            }
        }
        String resId = String.format("RS%03d", reservationCounter++);
        Reservation reservation = new Reservation(resId, item, member, position);
        reservations.add(reservation);
        recordLog("Reservasi " + resId + ": " + item.getTitle() + " (Antrean #" + position + ")", member.getMemberId());
        member.sendNotification("Reservasi '" + item.getTitle() + "' tercatat pada antrean #" + position + ".");
        return reservation;
    }

    private void processReservationQueue(LibraryItem item) {
        Reservation next = null;
        for (Reservation r : reservations) {
            if (r.isActive() && r.getItem().equals(item)) {
                if (next == null || r.getQueuePosition() < next.getQueuePosition()) {
                    next = r;
                }
            }
        }
        if (next != null) {
            next.confirm();
            next.getMember().sendNotification("Koleksi reservasi Anda '" + item.getTitle() + "' kini TERSEDIA! Silakan segera meminjam.");
            recordLog("Notifikasi reservasi tersedia: " + next.getReservationId(), next.getMember().getMemberId());
            for (Reservation r : reservations) {
                if (r.isActive() && r.getItem().equals(item) && r.getQueuePosition() > next.getQueuePosition()) {
                    r.decrementQueuePosition();
                }
            }
        }
    }

    public void payMemberFine(Member member, double amount) {
        if (member == null) {
            throw new IllegalArgumentException("Data anggota tidak ditemukan.");
        }
        member.payFine(amount);
        recordLog("Pembayaran denda Rp" + String.format("%.0f", amount) + " oleh " + member.getName(), member.getMemberId());
        member.sendNotification("Pembayaran denda sebesar Rp" + String.format("%.0f", amount) + " berhasil. Sisa denda: Rp" + String.format("%.0f", member.getUnpaidFine()) + ".");
    }

    private void recordLog(String action, String actorId) {
        String logId = String.format("LG%03d", logCounter++);
        ActivityLog log = new ActivityLog(logId, action, actorId);
        log.record();
        activityLogs.add(log);
    }

    public FineCalculationStrategy getFinePolicy() {
        return finePolicy;
    }

    public void setFinePolicy(FineCalculationStrategy finePolicy) {
        if (finePolicy == null) {
            throw new IllegalArgumentException("Kebijakan denda tidak boleh null.");
        }
        this.finePolicy = finePolicy;
        recordLog("Ubah kebijakan denda ke: " + finePolicy.getPolicyName(), "LIBRARIAN");
    }

    public List<LibraryItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    public List<Fine> getFines() {
        return Collections.unmodifiableList(fines);
    }

    public List<ActivityLog> getActivityLogs() {
        return Collections.unmodifiableList(activityLogs);
    }
}
