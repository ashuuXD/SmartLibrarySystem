package services;

import db.DBHandler;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting Smart Library Management System...");
        DBHandler.initialize();

        LibraryService service = new LibraryService();
        Scanner sc = new Scanner(System.in);

        try {
            while (true) {
                System.out.println("\n===== Smart Library Management System =====");
                System.out.println("1. Add Book");
                System.out.println("2. View All Books (Sorted by Title)");
                System.out.println("3. Search Books (Title/Author)");
                System.out.println("4. Add Student");
                System.out.println("5. View All Students (Sorted by Name)");
                System.out.println("6. Issue Book");
                System.out.println("7. Return Book");
                System.out.println("8. View Transactions");
                System.out.println("9. Delete Book");
                System.out.println("10. Delete Student");
                System.out.println("11. Exit");
                System.out.print("Enter your choice: ");

                String input = sc.nextLine().trim();
                int choice;
                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Please enter a number between 1 and 11.");
                    continue;
                }

                switch (choice) {
                    case 1 -> service.addBook();
                    case 2 -> service.viewAllBooks();
                    case 3 -> service.searchBooks();
                    case 4 -> service.addStudent();
                    case 5 -> service.viewAllStudents();
                    case 6 -> service.issueBook();
                    case 7 -> service.returnBook();
                    case 8 -> service.viewTransactions();
                    case 9 -> service.deleteBook();
                    case 10 -> service.deleteStudent();
                    case 11 -> {
                        System.out.println("Exiting system...");
                        sc.close(); // ✅ fixed resource leak
                        return;
                    }
                    default -> System.out.println("Invalid choice! Enter 1–11.");
                }
            }
        } finally {
            if (sc != null) sc.close();
        }
    }
}
