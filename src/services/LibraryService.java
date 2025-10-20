package services;

import db.DBHandler;
import models.Book;
import models.Student;

import java.util.Scanner;

public class LibraryService {
    private final Scanner sc = new Scanner(System.in);

    // ===== Add Book =====
    public void addBook() {
        System.out.print("Enter Book ID: ");
        int id = readInt();
        if (DBHandler.isBookIdExists(id)) {
            System.out.println("Book ID already exists! Try again.");
            return;
        }

        System.out.print("Enter Book Title: ");
        String title = sc.nextLine().trim();
        System.out.print("Enter Book Author: ");
        String author = sc.nextLine().trim();

        DBHandler.addBook(new Book(id, title, author));
    }

    // ===== View All Books =====
    public void viewAllBooks() {
        DBHandler.viewBooksSortedByTitle();
    }

    // ===== Search Books =====
    public void searchBooks() {
        System.out.print("Enter search query (Title/Author): ");
        String query = sc.nextLine().trim();
        DBHandler.searchBooks(query);
    }

    // ===== Add Student =====
    public void addStudent() {
        System.out.print("Enter Student ID: ");
        int id = readInt();
        if (DBHandler.isStudentIdExists(id)) {
            System.out.println("Student ID already exists! Try again.");
            return;
        }

        System.out.print("Enter Student Name: ");
        String name = sc.nextLine().trim();

        DBHandler.addStudent(new Student(id, name));
    }

    // ===== View All Students =====
    public void viewAllStudents() {
        DBHandler.viewStudentsSortedByName();
    }

    // ===== Issue Book =====
    public void issueBook() {
        System.out.print("Enter Book ID: ");
        int bookId = readInt();
        System.out.print("Enter Student ID: ");
        int studentId = readInt();

        DBHandler.issueBook(bookId, studentId);
    }

    // ===== Return Book =====
    public void returnBook() {
        System.out.print("Enter Book ID: ");
        int bookId = readInt();
        System.out.print("Enter Student ID: ");
        int studentId = readInt();

        DBHandler.returnBook(bookId, studentId);
    }

    // ===== View Transactions =====
    public void viewTransactions() {
        DBHandler.viewTransactions();
    }

    // ===== Delete Book =====
    public void deleteBook() {
        System.out.print("Enter Book ID to delete: ");
        int bookId = readInt();
        if (DBHandler.deleteBook(bookId)) {
            System.out.println("Book deleted successfully!");
        } else {
            System.out.println("Failed to delete book. ID may not exist.");
        }
    }

    // ===== Delete Student =====
    public void deleteStudent() {
        System.out.print("Enter Student ID to delete: ");
        int studentId = readInt();
        if (DBHandler.deleteStudent(studentId)) {
            System.out.println("Student deleted successfully!");
        } else {
            System.out.println("Failed to delete student. ID may not exist.");
        }
    }

    // ===== Helper Method: Read Integer =====
    private int readInt() {
        while (true) {
            String input = sc.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Invalid input! Enter a valid number: ");
            }
        }
    }
}
