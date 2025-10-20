package db;

import models.Book;
import models.Student;
import java.sql.*;

public class DBHandler {
    private static final String DB_URL = "jdbc:sqlite:data/library.db";

    // ===== Connect to DB =====
    public static Connection connect() {
        try {
            Class.forName("org.sqlite.JDBC");
            return DriverManager.getConnection(DB_URL);
        } catch (ClassNotFoundException e) {
            System.out.println("SQLite JDBC driver not found!");
        } catch (SQLException e) {
            System.out.println("Error connecting to DB: " + e.getMessage());
        }
        return null;
    }

    // ===== Initialize DB =====
    public static void initialize() {
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS books (" +
                    "id INTEGER PRIMARY KEY, " +
                    "title TEXT NOT NULL, " +
                    "author TEXT NOT NULL, " +
                    "isIssued INTEGER DEFAULT 0)");

            stmt.execute("CREATE TABLE IF NOT EXISTS students (" +
                    "id INTEGER PRIMARY KEY, " +
                    "name TEXT NOT NULL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS transactions (" +
                    "bookId INTEGER, " +
                    "studentId INTEGER, " +
                    "FOREIGN KEY(bookId) REFERENCES books(id), " +
                    "FOREIGN KEY(studentId) REFERENCES students(id))");

            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }
    }

    // ===== Add Book =====
    public static void addBook(Book book) {
        String query = "INSERT INTO books(id, title, author) VALUES(?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, book.getId());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.executeUpdate();
            System.out.println("Book added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== Add Student =====
    public static void addStudent(Student student) {
        String query = "INSERT INTO students(id, name) VALUES(?, ?)";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, student.getId());
            ps.setString(2, student.getName());
            ps.executeUpdate();
            System.out.println("Student added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== Check if Book ID exists =====
    public static boolean isBookIdExists(int id) {
        String query = "SELECT 1 FROM books WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== Check if Student ID exists =====
    public static boolean isStudentIdExists(int id) {
        String query = "SELECT 1 FROM students WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== View Books Sorted by Title =====
    public static void viewBooksSortedByTitle() {
        String query = "SELECT * FROM books ORDER BY title ASC";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("BookID | Title | Author | Status");
            System.out.println("-------------------------------------");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " +
                        rs.getString("title") + " | " +
                        rs.getString("author") + " | " +
                        (rs.getInt("isIssued") == 1 ? "Issued" : "Available"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== View Students Sorted by Name =====
    public static void viewStudentsSortedByName() {
        String query = "SELECT * FROM students ORDER BY name ASC";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("StudentID | Name");
            System.out.println("-----------------");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " + rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== Search Books =====
    public static void searchBooks(String queryText) {
        String query = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            String likeQuery = "%" + queryText + "%";
            ps.setString(1, likeQuery);
            ps.setString(2, likeQuery);
            ResultSet rs = ps.executeQuery();

            System.out.println("BookID | Title | Author | Status");
            System.out.println("-------------------------------------");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(rs.getInt("id") + " | " +
                        rs.getString("title") + " | " +
                        rs.getString("author") + " | " +
                        (rs.getInt("isIssued") == 1 ? "Issued" : "Available"));
            }
            if (!found) System.out.println("No books found for: " + queryText);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== Issue Book =====
    public static void issueBook(int bookId, int studentId) {
        try (Connection conn = connect()) {
            if (!isBookIdExists(bookId)) { System.out.println("Book ID not found!"); return; }
            if (!isStudentIdExists(studentId)) { System.out.println("Student ID not found!"); return; }

            try (PreparedStatement psCheck = conn.prepareStatement("SELECT isIssued FROM books WHERE id=?")) {
                psCheck.setInt(1, bookId);
                ResultSet rs = psCheck.executeQuery();
                if (rs.next() && rs.getInt("isIssued") == 1) {
                    System.out.println("Book already issued!");
                    return;
                }
            }

            try (PreparedStatement psUpdate = conn.prepareStatement("UPDATE books SET isIssued=1 WHERE id=?")) {
                psUpdate.setInt(1, bookId);
                psUpdate.executeUpdate();
            }

            try (PreparedStatement psTrans = conn.prepareStatement("INSERT INTO transactions(bookId, studentId) VALUES(?, ?)")) {
                psTrans.setInt(1, bookId);
                psTrans.setInt(2, studentId);
                psTrans.executeUpdate();
            }

            System.out.println("Book issued successfully!");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ===== Return Book =====
    public static void returnBook(int bookId, int studentId) {
        try (Connection conn = connect()) {
            if (!isBookIdExists(bookId)) { System.out.println("Book ID not found!"); return; }
            if (!isStudentIdExists(studentId)) { System.out.println("Student ID not found!"); return; }

            try (PreparedStatement psCheck = conn.prepareStatement("SELECT isIssued FROM books WHERE id=?")) {
                psCheck.setInt(1, bookId);
                ResultSet rs = psCheck.executeQuery();
                if (rs.next() && rs.getInt("isIssued") == 0) {
                    System.out.println("Book is not issued currently!");
                    return;
                }
            }

            try (PreparedStatement psUpdate = conn.prepareStatement("UPDATE books SET isIssued=0 WHERE id=?")) {
                psUpdate.setInt(1, bookId);
                psUpdate.executeUpdate();
            }

            System.out.println("Book returned successfully!");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ===== View Transactions =====
    public static void viewTransactions() {
        String query = "SELECT t.bookId, b.title, t.studentId, s.name " +
                       "FROM transactions t " +
                       "JOIN books b ON t.bookId = b.id " +
                       "JOIN students s ON t.studentId = s.id";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("BookID | Book Title | StudentID | Student Name");
            System.out.println("----------------------------------------------");
            while (rs.next()) {
                System.out.println(rs.getInt("bookId") + " | " +
                                   rs.getString("title") + " | " +
                                   rs.getInt("studentId") + " | " +
                                   rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== Delete Book =====
    public static boolean deleteBook(int bookId) {
        String query = "DELETE FROM books WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, bookId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting book: " + e.getMessage());
            return false;
        }
    }

    // ===== Delete Student =====
    public static boolean deleteStudent(int studentId) {
        String query = "DELETE FROM students WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, studentId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting student: " + e.getMessage());
            return false;
        }
    }
}
