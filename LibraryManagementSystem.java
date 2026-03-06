import java.sql.*;
import java.util.Scanner;

public class LibraryManagementSystem {
    private static final String URL = "jdbc:mysql://localhost:3306/school_library";
    private static final String USER = "root";  // replace with your MySQL username
    private static final String PASSWORD = "password"; // replace with your MySQL password

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Add a new book
    public void addBook(String title, String author, String publisher, int year) {
        String query = "INSERT INTO books (title, author, publisher, year) VALUES (?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setString(3, publisher);
            stmt.setInt(4, year);
            stmt.executeUpdate();
            System.out.println("Book added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Issue a book to a student
    public void issueBook(int bookId, int studentId) {
        String updateBook = "UPDATE books SET available = FALSE WHERE book_id = ?";
        String insertIssue = "INSERT INTO issued_books (book_id, student_id, issue_date) VALUES (?, ?, CURDATE())";

        try (Connection conn = connect()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt1 = conn.prepareStatement(updateBook);
                 PreparedStatement stmt2 = conn.prepareStatement(insertIssue)) {
                stmt1.setInt(1, bookId);
                stmt1.executeUpdate();

                stmt2.setInt(1, bookId);
                stmt2.setInt(2, studentId);
                stmt2.executeUpdate();

                conn.commit();
                System.out.println("Book issued successfully!");
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Return a book
    public void returnBook(int bookId) {
        String updateBook = "UPDATE books SET available = TRUE WHERE book_id = ?";
        String updateIssue = "UPDATE issued_books SET return_date = CURDATE() WHERE book_id = ? AND return_date IS NULL";

        try (Connection conn = connect()) {
            try (PreparedStatement stmt1 = conn.prepareStatement(updateBook);
                 PreparedStatement stmt2 = conn.prepareStatement(updateIssue)) {
                stmt1.setInt(1, bookId);
                stmt1.executeUpdate();

                stmt2.setInt(1, bookId);
                stmt2.executeUpdate();

                System.out.println("Book returned successfully!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Display all books
    public void displayBooks() {
        String query = "SELECT * FROM books";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                System.out.println(rs.getInt("book_id") + " | " +
                                   rs.getString("title") + " | " +
                                   rs.getString("author") + " | " +
                                   (rs.getBoolean("available") ? "Available" : "Issued"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Main menu
    public static void main(String[] args) {
        LibraryManagementSystem lms = new LibraryManagementSystem();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- School Library Management ---");
            System.out.println("1. Add Book");
            System.out.println("2. Issue Book");
            System.out.println("3. Return Book");
            System.out.println("4. Display Books");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine(); // consume newline
                    System.out.print("Enter title: ");
                    String title = sc.nextLine();
                    System.out.print("Enter author: ");
                    String author = sc.nextLine();
                    System.out.print("Enter publisher: ");
                    String publisher = sc.nextLine();
                    System.out.print("Enter year: ");
                    int year = sc.nextInt();
                    lms.addBook(title, author, publisher, year);
                    break;
                case 2:
                    System.out.print("Enter book ID: ");
                    int bookId = sc.nextInt();
                    System.out.print("Enter student ID: ");
                    int studentId = sc.nextInt();
                    lms.issueBook(bookId, studentId);
                    break;
                case 3:
                    System.out.print("Enter book ID: ");
                    int returnId = sc.nextInt();
                    lms.returnBook(returnId);
                    break;
                case 4:
                    lms.displayBooks();
                    break;
                case 5:
                    System.out.println("Exiting...");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
