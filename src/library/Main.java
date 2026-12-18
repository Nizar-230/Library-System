package library;

import library.exception.ItemNotAvailableException;
import library.exception.MemberNotEligibleException;
import library.model.ActivityLog;
import library.model.Book;
import library.model.Journal;
import library.model.Lecturer;
import library.model.Librarian;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;
import library.model.Student;
import library.service.LibraryService;
import library.strategy.FineCalculationStrategy;
import library.strategy.StandardFinePolicy;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static LibraryService libraryService;
    private static Librarian activeLibrarian;

    public static void main(String[] args) {
        FineCalculationStrategy defaultPolicy = new StandardFinePolicy(1000);
        libraryService = new LibraryService(defaultPolicy);
        activeLibrarian = new Librarian("STF01", "Pustakawan Utama");
        seedInitialData();

        boolean running = true;
        while (running) {
            System.out.println("\n====================================================");
            System.out.println("       SISTEM MANAJEMEN PERPUSTAKAAN (CLI)          ");
            System.out.println("   Kebijakan Denda: " + libraryService.getFinePolicy().getPolicyName());
            System.out.println("====================================================");
            System.out.println("1. Masuk sebagai Anggota (Mahasiswa / Dosen)");
            System.out.println("2. Masuk sebagai Pustakawan");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> loginAndRunMemberMenu();
                case "2" -> runLibrarianMenu();
                case "0" -> {
                    running = false;
                    System.out.println("Terima kasih telah menggunakan Sistem Manajemen Perpustakaan.");
                }
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void seedInitialData() {
        libraryService.addItem(new Book("B01", "Pemrograman Berorientasi Objek", 2024, "9786020001", "Abdul Kadir", "Andi Publisher"));
        libraryService.addItem(new Book("B02", "Clean Code", 2008, "9780132350884", "Robert C. Martin", "Prentice Hall"));
        libraryService.addItem(new Book("B03", "Basis Data Relasional", 2023, "9786020003", "Fathansyah", "Informatika"));
        libraryService.addItem(new Journal("J01", "Jurnal Teknik Informatika Vol.10", 2025, "2085-1588", 10, 2));
        libraryService.addItem(new Journal("J02", "Jurnal Sistem Informasi Vol.5", 2026, "2442-6571", 5, 1));

        libraryService.addMember(new Student("M01", "Muhammad Nizar", "nizar@student.umk.ac.id", "202551076", "Teknik Informatika"));
        libraryService.addMember(new Student("M02", "Siti Aisyah", "siti@student.umk.ac.id", "202551080", "Teknik Informatika"));
        libraryService.addMember(new Lecturer("D01", "Dr. Ahmad Abdul Chamid", "ahmad@umk.ac.id", "0616109101", "Fakultas Teknik"));
    }

    // ==================== MENU ANGGOTA ====================
    private static void loginAndRunMemberMenu() {
        System.out.println("\n--- Daftar Anggota Terdaftar ---");
        for (Member m : libraryService.getMembers()) {
            System.out.println("  " + m);
        }
        System.out.print("Masukkan ID Anggota (contoh: M01 / D01): ");
        String memberId = scanner.nextLine().trim();
        Member member = libraryService.findMemberById(memberId);
        if (member == null) {
            System.out.println("Anggota tidak ditemukan.");
            return;
        }

        boolean back = false;
        while (!back) {
            System.out.println("\n----------------------------------------------------");
            System.out.println("MENU ANGGOTA: " + member.getName() + " (" + member.getMemberId() + ")");
            System.out.println("Kuota: " + member.getActiveLoanCount() + "/" + member.getBorrowLimit()
                    + " | Status: " + (member.isActive() ? "Aktif" : "Nonaktif")
                    + " | Denda: Rp" + String.format("%.0f", member.getUnpaidFine()));
            System.out.println("----------------------------------------------------");
            System.out.println("1. Lihat Katalog Koleksi");
            System.out.println("2. Cari Koleksi");
            System.out.println("3. Pinjam Buku / Jurnal");
            System.out.println("4. Perpanjang Peminjaman");
            System.out.println("5. Reservasi Koleksi");
            System.out.println("6. Lihat Pinjaman & Notifikasi Saya");
            System.out.println("0. Kembali ke Menu Utama");
            System.out.print("Pilih menu: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> showAllItems();
                case "2" -> searchCatalog();
                case "3" -> handleBorrowItem(member);
                case "4" -> handleExtendLoan(member);
                case "5" -> handleReserveItem(member);
                case "6" -> showMemberSummary(member);
                case "0" -> back = true;
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void handleBorrowItem(Member member) {
        showAllItems();
        System.out.print("Masukkan ID Koleksi yang ingin dipinjam: ");
        String itemId = scanner.nextLine().trim();
        LibraryItem item = libraryService.findItemById(itemId);
        try {
            Loan loan = libraryService.borrowItem(member, item);
            System.out.println("BERHASIL: " + loan);
        } catch (MemberNotEligibleException | ItemNotAvailableException e) {
            System.out.println("DITOLAK [" + e.getClass().getSimpleName() + "]: " + e.getMessage());
            if (e instanceof ItemNotAvailableException && item != null) {
                System.out.print("Apakah ingin melakukan reservasi koleksi ini? (y/n): ");
                if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                    try {
                        Reservation res = libraryService.reserveItem(member, item);
                        System.out.println("RESERVASI BERHASIL: " + res);
                    } catch (Exception ex) {
                        System.out.println("GAGAL RESERVASI: " + ex.getMessage());
                    }
                }
            }
        }
    }

    private static void handleExtendLoan(Member member) {
        List<Loan> allLoans = libraryService.getLoans();
        boolean found = false;
        System.out.println("\n--- Pinjaman Aktif Anda ---");
        for (Loan l : allLoans) {
            if (l.getMember().equals(member) && !l.isClosed()) {
                System.out.println("  " + l);
                found = true;
            }
        }
        if (!found) {
            System.out.println("Anda tidak memiliki pinjaman aktif.");
            return;
        }
        System.out.print("Masukkan ID Transaksi (contoh: LN001): ");
        String loanId = scanner.nextLine().trim();
        Loan loan = libraryService.findLoanById(loanId);
        if (loan == null || !loan.getMember().equals(member)) {
            System.out.println("Transaksi tidak ditemukan.");
            return;
        }
        try {
            libraryService.extendLoan(loan);
            System.out.println("BERHASIL DIPERPANJANG: " + loan);
        } catch (Exception e) {
            System.out.println("GAGAL: " + e.getMessage());
        }
    }

    private static void handleReserveItem(Member member) {
        showAllItems();
        System.out.print("Masukkan ID Koleksi yang ingin direservasi: ");
        String itemId = scanner.nextLine().trim();
        LibraryItem item = libraryService.findItemById(itemId);
        try {
            Reservation res = libraryService.reserveItem(member, item);
            System.out.println("BERHASIL: " + res);
        } catch (Exception e) {
            System.out.println("GAGAL: " + e.getMessage());
        }
    }

    private static void showMemberSummary(Member member) {
        System.out.println("\n--- Riwayat Peminjaman Anda ---");
        boolean hasLoan = false;
        for (Loan l : libraryService.getLoans()) {
            if (l.getMember().equals(member)) {
                System.out.println("  " + l);
                hasLoan = true;
            }
        }
        if (!hasLoan) System.out.println("  Belum ada transaksi peminjaman.");

        System.out.println("\n--- Notifikasi Anda ---");
        if (member.getNotifications().isEmpty()) {
            System.out.println("  Belum ada notifikasi.");
        } else {
            for (String n : member.getNotifications()) {
                System.out.println("  - " + n);
            }
        }
    }

    // ==================== MENU PUSTAKAWAN ====================
    private static void runLibrarianMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----------------------------------------------------");
            System.out.println("MENU PUSTAKAWAN: " + activeLibrarian.getName());
            System.out.println("----------------------------------------------------");
            System.out.println("1. Lihat Katalog Koleksi");
            System.out.println("2. Tambah Koleksi (Buku / Jurnal)");
            System.out.println("3. Lihat Data Anggota");
            System.out.println("4. Tambah Anggota (Mahasiswa / Dosen)");
            System.out.println("5. Ubah Status Keanggotaan (Aktif/Nonaktif)");
            System.out.println("6. Proses Pengembalian & Hitung Denda");
            System.out.println("7. Catat Pembayaran Denda");
            System.out.println("8. Lihat Semua Peminjaman & Reservasi");
            System.out.println("9. Lihat Log Aktivitas");
            System.out.println("10. Ubah Tarif Denda Harian");
            System.out.println("0. Kembali ke Menu Utama");
            System.out.print("Pilih menu: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> showAllItems();
                case "2" -> handleAddItem();
                case "3" -> showAllMembers();
                case "4" -> handleAddMember();
                case "5" -> handleToggleMemberStatus();
                case "6" -> handleReturnItem();
                case "7" -> handlePayFine();
                case "8" -> showLoansAndReservations();
                case "9" -> showActivityLogs();
                case "10" -> handleChangeFineRate();
                case "0" -> back = true;
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void handleAddItem() {
        try {
            System.out.print("Jenis Koleksi (1 = Buku, 2 = Jurnal): ");
            String type = scanner.nextLine().trim();
            System.out.print("ID Koleksi: ");
            String id = scanner.nextLine().trim();
            System.out.print("Judul: ");
            String title = scanner.nextLine().trim();
            System.out.print("Tahun Terbit: ");
            int year = Integer.parseInt(scanner.nextLine().trim());

            if (type.equals("1")) {
                System.out.print("ISBN: ");
                String isbn = scanner.nextLine().trim();
                System.out.print("Penulis: ");
                String author = scanner.nextLine().trim();
                System.out.print("Penerbit: ");
                String publisher = scanner.nextLine().trim();
                libraryService.addItem(new Book(id, title, year, isbn, author, publisher));
                System.out.println("Buku berhasil ditambahkan.");
            } else if (type.equals("2")) {
                System.out.print("ISSN: ");
                String issn = scanner.nextLine().trim();
                System.out.print("Volume: ");
                int vol = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Nomor Edisi: ");
                int issue = Integer.parseInt(scanner.nextLine().trim());
                libraryService.addItem(new Journal(id, title, year, issn, vol, issue));
                System.out.println("Jurnal berhasil ditambahkan.");
            } else {
                System.out.println("Jenis koleksi tidak valid.");
            }
        } catch (Exception e) {
            System.out.println("GAGAL MENAMBAH KOLEKSI: " + e.getMessage());
        }
    }

    private static void handleAddMember() {
        try {
            System.out.print("Jenis Anggota (1 = Mahasiswa, 2 = Dosen): ");
            String type = scanner.nextLine().trim();
            System.out.print("ID Anggota: ");
            String id = scanner.nextLine().trim();
            System.out.print("Nama Lengkap: ");
            String name = scanner.nextLine().trim();
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            if (type.equals("1")) {
                System.out.print("NIM (hanya angka): ");
                String nim = scanner.nextLine().trim();
                System.out.print("Program Studi: ");
                String prodi = scanner.nextLine().trim();
                libraryService.addMember(new Student(id, name, email, nim, prodi));
                System.out.println("Mahasiswa berhasil ditambahkan.");
            } else if (type.equals("2")) {
                System.out.print("NIDN: ");
                String nidn = scanner.nextLine().trim();
                System.out.print("Fakultas: ");
                String faculty = scanner.nextLine().trim();
                libraryService.addMember(new Lecturer(id, name, email, nidn, faculty));
                System.out.println("Dosen berhasil ditambahkan.");
            } else {
                System.out.println("Jenis anggota tidak valid.");
            }
        } catch (Exception e) {
            System.out.println("GAGAL MENAMBAH ANGGOTA: " + e.getMessage());
        }
    }

    private static void handleToggleMemberStatus() {
        showAllMembers();
        System.out.print("Masukkan ID Anggota: ");
        Member m = libraryService.findMemberById(scanner.nextLine().trim());
        if (m == null) {
            System.out.println("Anggota tidak ditemukan.");
            return;
        }
        m.setActive(!m.isActive());
        System.out.println("Status " + m.getName() + " sekarang: " + (m.isActive() ? "Aktif" : "Nonaktif"));
    }

    private static void handleReturnItem() {
        boolean found = false;
        System.out.println("\n--- Daftar Peminjaman Aktif ---");
        for (Loan l : libraryService.getLoans()) {
            if (!l.isClosed()) {
                System.out.println("  " + l);
                found = true;
            }
        }
        if (!found) {
            System.out.println("Tidak ada peminjaman aktif.");
            return;
        }
        System.out.print("Masukkan ID Transaksi (contoh: LN001): ");
        Loan loan = libraryService.findLoanById(scanner.nextLine().trim());
        if (loan == null || loan.isClosed()) {
            System.out.println("Transaksi tidak ditemukan atau sudah ditutup.");
            return;
        }

        System.out.print("Tanggal kembali (YYYY-MM-DD, kosongkan untuk hari ini): ");
        String dateInput = scanner.nextLine().trim();
        LocalDate returnDate = LocalDate.now();
        if (!dateInput.isEmpty()) {
            try {
                returnDate = LocalDate.parse(dateInput);
            } catch (DateTimeParseException e) {
                System.out.println("Format tanggal tidak valid. Gunakan YYYY-MM-DD.");
                return;
            }
        }

        try {
            activeLibrarian.processReturn(loan);
            double fine = libraryService.returnItem(loan, returnDate);
            System.out.println("PENGEMBALIAN BERHASIL. Total Denda: Rp" + String.format("%.0f", fine));
        } catch (Exception e) {
            System.out.println("GAGAL: " + e.getMessage());
        }
    }

    private static void handlePayFine() {
        showAllMembers();
        System.out.print("Masukkan ID Anggota yang membayar denda: ");
        Member member = libraryService.findMemberById(scanner.nextLine().trim());
        if (member == null) {
            System.out.println("Anggota tidak ditemukan.");
            return;
        }
        if (member.getUnpaidFine() == 0) {
            System.out.println("Anggota ini tidak memiliki tunggakan denda.");
            return;
        }
        System.out.print("Nominal pembayaran (Maks Rp" + String.format("%.0f", member.getUnpaidFine()) + "): ");
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            libraryService.payMemberFine(member, amount);
        } catch (Exception e) {
            System.out.println("GAGAL: " + e.getMessage());
        }
    }

    private static void handleChangeFineRate() {
        System.out.print("Masukkan tarif denda baru per hari (Rp): ");
        try {
            double rate = Double.parseDouble(scanner.nextLine().trim());
            libraryService.setFinePolicy(new StandardFinePolicy(rate));
            System.out.println("Kebijakan denda diperbarui: " + libraryService.getFinePolicy().getPolicyName());
        } catch (Exception e) {
            System.out.println("GAGAL: " + e.getMessage());
        }
    }

    // ==================== HELPER TAMPILAN ====================
    private static void showAllItems() {
        System.out.println("\n--- Katalog Koleksi Perpustakaan ---");
        for (LibraryItem item : libraryService.getItems()) {
            System.out.println("  " + item);
        }
    }

    private static void searchCatalog() {
        System.out.print("Masukkan kata kunci judul / ID: ");
        String keyword = scanner.nextLine().trim();
        List<LibraryItem> results = libraryService.searchItems(keyword);
        System.out.println("\n--- Hasil Pencarian ('" + keyword + "') ---");
        if (results.isEmpty()) {
            System.out.println("  Tidak ada koleksi yang cocok.");
        } else {
            for (LibraryItem item : results) {
                System.out.println("  " + item);
            }
        }
    }

    private static void showAllMembers() {
        System.out.println("\n--- Data Anggota Perpustakaan ---");
        for (Member m : libraryService.getMembers()) {
            System.out.println("  " + m);
        }
    }

    private static void showLoansAndReservations() {
        System.out.println("\n--- Seluruh Transaksi Peminjaman ---");
        if (libraryService.getLoans().isEmpty()) {
            System.out.println("  Belum ada transaksi peminjaman.");
        } else {
            for (Loan l : libraryService.getLoans()) {
                System.out.println("  " + l);
            }
        }
        System.out.println("\n--- Seluruh Antrean Reservasi ---");
        if (libraryService.getReservations().isEmpty()) {
            System.out.println("  Belum ada reservasi.");
        } else {
            for (Reservation r : libraryService.getReservations()) {
                System.out.println("  " + r);
            }
        }
    }

    private static void showActivityLogs() {
        System.out.println("\n--- Log Aktivitas Sistem ---");
        for (ActivityLog log : libraryService.getActivityLogs()) {
            System.out.println("  " + log);
        }
    }
}
