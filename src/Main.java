import java.sql.*;
import java.util.ArrayList;
import java.util.Scanner;

// --- ANA SINIF (Dosya adı Main.java olmak zorundadır) ---
public class
        Main {
    public static void main(String[] args) {
        // 1. Veritabanını hazırla
        Database.createNewDatabase();

        // 2. Repository nesnelerini oluştur
        BookRepository bookRepo = new BookRepository();
        StudentRepository studentRepo = new StudentRepository();
        LoanRepository loanRepo = new LoanRepository();

        Scanner scanner = new Scanner(System.in);

        boolean running = true;
        while (running) {
            System.out.println("\n===== SMART LIBRARY SİSTEMİ =====");
            System.out.println("1. Kitap Ekle");
            System.out.println("2. Kitapları Listele");
            System.out.println("3. Öğrenci Ekle");
            System.out.println("4. Öğrencileri Listele");
            System.out.println("5. Kitap Ödünç Ver");
            System.out.println("6. Ödünç Listesini Görüntüle");
            System.out.println("7. Kitap Geri Teslim Al");
            System.out.println("8. Çıkış");
            System.out.print("Seçiminiz: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Kitap Başlığı: ");
                    String title = scanner.nextLine();
                    System.out.print("Yazar: ");
                    String author = scanner.nextLine();
                    System.out.print("Yıl: ");
                    try {
                        int year = Integer.parseInt(scanner.nextLine());
                        bookRepo.add(title, author, year);
                    } catch (NumberFormatException e) {
                        System.out.println("Hata: Yıl sayı olmalıdır!");
                    }
                    break;

                case "2":
                    System.out.println("--- Kitap Listesi ---");
                    for (Book b : bookRepo.getAll()) {
                        System.out.println(b);
                    }
                    break;

                case "3":
                    System.out.print("Öğrenci Adı: ");
                    String name = scanner.nextLine();
                    System.out.print("Bölüm: ");
                    String dept = scanner.nextLine();
                    studentRepo.add(name, dept);
                    break;

                case "4":
                    System.out.println("--- Öğrenci Listesi ---");
                    for (Student s : studentRepo.getAll()) {
                        System.out.println(s);
                    }
                    break;

                case "5":
                    try {
                        System.out.print("Öğrenci ID: ");
                        int sId = Integer.parseInt(scanner.nextLine());
                        System.out.print("Kitap ID: ");
                        int bId = Integer.parseInt(scanner.nextLine());
                        System.out.print("Tarih (gg-aa-yyyy): ");
                        String date = scanner.nextLine();
                        loanRepo.lendBook(bId, sId, date);
                    } catch (NumberFormatException e) {
                        System.out.println("Hata: ID'ler sayı olmalıdır!");
                    }
                    break;

                case "6":
                    System.out.println("--- Ödünç Listesi ---");
                    for (Loan l : loanRepo.getAll()) {
                        System.out.println(l);
                    }
                    break;

                case "7":
                    try {
                        System.out.print("Teslim Alınacak Kitap ID: ");
                        int returnBookId = Integer.parseInt(scanner.nextLine());
                        System.out.print("Teslim Tarihi: ");
                        String returnDate = scanner.nextLine();
                        loanRepo.returnBook(returnBookId, returnDate);
                    } catch (NumberFormatException e) {
                        System.out.println("Hata: ID sayı olmalıdır!");
                    }
                    break;

                case "8":
                    System.out.println("Çıkış yapılıyor...");
                    running = false;
                    break;

                default:
                    System.out.println("Geçersiz seçim!");
            }
        }
        scanner.close();
    }
}

// --- YARDIMCI SINIFLAR (Hepsi tek dosyada olduğu için 'public' kaldırıldı) ---

// 1. DATABASE SINIFI
class Database {
    private static final String URL = "jdbc:sqlite:smartlibrary.db";

    public static Connection connect() {
        Connection conn = null;
        try {
            // Sürücüyü yükle
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(URL);
        } catch (Exception e) {
            System.out.println("Bağlantı hatası: " + e.getMessage());
        }
        return conn;
    }

    public static void createNewDatabase() {
        String sqlBook = "CREATE TABLE IF NOT EXISTS books (\n"
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + " title TEXT NOT NULL,\n"
                + " author TEXT,\n"
                + " year INTEGER\n"
                + ");";

        String sqlStudent = "CREATE TABLE IF NOT EXISTS students (\n"
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + " name TEXT NOT NULL,\n"
                + " department TEXT\n"
                + ");";

        String sqlLoan = "CREATE TABLE IF NOT EXISTS loans (\n"
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + " bookId INTEGER,\n"
                + " studentId INTEGER,\n"
                + " dateBorrowed TEXT,\n"
                + " dateReturned TEXT,\n"
                + " FOREIGN KEY (bookId) REFERENCES books (id),\n"
                + " FOREIGN KEY (studentId) REFERENCES students (id)\n"
                + ");";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            if (stmt != null) {
                stmt.execute(sqlBook);
                stmt.execute(sqlStudent);
                stmt.execute(sqlLoan);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}

// 2. MODEL SINIFLARI
class Book {
    private int id;
    private String title;
    private String author;
    private int year;

    public Book(int id, String title, String author, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
    }

    @Override
    public String toString() {
        return id + " | " + title + " (" + author + ", " + year + ")";
    }
}

class Student {
    private int id;
    private String name;
    private String department;

    public Student(int id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    @Override
    public String toString() {
        return id + " | " + name + " - " + department;
    }
}

class Loan {
    private int id;
    private int bookId;
    private int studentId;
    private String dateBorrowed;
    private String dateReturned;

    public Loan(int id, int bookId, int studentId, String dateBorrowed, String dateReturned) {
        this.id = id;
        this.bookId = bookId;
        this.studentId = studentId;
        this.dateBorrowed = dateBorrowed;
        this.dateReturned = dateReturned;
    }

    @Override
    public String toString() {
        String status = (dateReturned == null) ? "Ödünçte" : "Teslim Edildi: " + dateReturned;
        return "İşlem No: " + id + " | Kitap ID: " + bookId + " | Öğrenci ID: " + studentId + " | Tarih: " + dateBorrowed + " | Durum: " + status;
    }
}

// 3. REPOSITORY SINIFLARI

class BookRepository {
    public void add(String title, String author, int year) {
        String sql = "INSERT INTO books(title, author, year) VALUES(?,?,?)";
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn != null) {
                pstmt.setString(1, title);
                pstmt.setString(2, author);
                pstmt.setInt(3, year);
                pstmt.executeUpdate();
                System.out.println("Kitap eklendi.");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public ArrayList<Book> getAll() {
        ArrayList<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM books";
        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"), rs.getInt("year")));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return list;
    }
}

class StudentRepository {
    public void add(String name, String department) {
        String sql = "INSERT INTO students(name, department) VALUES(?,?)";
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn != null) {
                pstmt.setString(1, name);
                pstmt.setString(2, department);
                pstmt.executeUpdate();
                System.out.println("Öğrenci eklendi.");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public ArrayList<Student> getAll() {
        ArrayList<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Student(rs.getInt("id"), rs.getString("name"), rs.getString("department")));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return list;
    }
}

class LoanRepository {
    public boolean isBookBorrowed(int bookId) {
        String sql = "SELECT count(*) FROM loans WHERE bookId = ? AND dateReturned IS NULL";
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn != null) {
                pstmt.setInt(1, bookId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    public void lendBook(int bookId, int studentId, String date) {
        if (isBookBorrowed(bookId)) {
            System.out.println("HATA: Bu kitap şu an başkasında ödünçte!");
            return;
        }
        String sql = "INSERT INTO loans(bookId, studentId, dateBorrowed) VALUES(?,?,?)";
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn != null) {
                pstmt.setInt(1, bookId);
                pstmt.setInt(2, studentId);
                pstmt.setString(3, date);
                pstmt.executeUpdate();
                System.out.println("Kitap ödünç verildi.");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void returnBook(int bookId, String returnDate) {
        String sql = "UPDATE loans SET dateReturned = ? WHERE bookId = ? AND dateReturned IS NULL";
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn != null) {
                pstmt.setString(1, returnDate);
                pstmt.setInt(2, bookId);
                int rows = pstmt.executeUpdate();
                if (rows > 0) System.out.println("Kitap teslim alındı.");
                else System.out.println("Hata: Bu ID ile ödünçte olan bir kitap bulunamadı.");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public ArrayList<Loan> getAll() {
        ArrayList<Loan> list = new ArrayList<>();
        String sql = "SELECT * FROM loans";
        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Loan(
                        rs.getInt("id"), rs.getInt("bookId"), rs.getInt("studentId"),
                        rs.getString("dateBorrowed"), rs.getString("dateReturned")
                ));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return list;
    }
}