/*
 * 1. Upon application start, ask user to create one User
 * 2. Create one Library object
 * 3. Initialize 5 Book objects and add it to all Library slots
 * 4. Display options:
 * 
 * - [1] Display All Books
 * - [2] Display Available Books
 * - [3] Display All Borrowed Books
 * - [4] Borrow Book
 * - [5] Return Book
 * - [6] Exit
 * 
 * - user selects the number of the option
 * ===============================================
 * 
 *	 [1] Display All Books
 * - Display all Books (ID, Title and Author) regardless if there is a Loan existing for that Book.
 *   
 *   [2] Display Available Books
 * - Display Books that do not have a Loan slot
 * 
 *   [3] Display All Borrowed Books 
 * - Display Books that have a Loan equivalent.
 * - Display the Book title and the User name of borrower
 *   
 *	 [4] Borrow Book
 * - Displays all available books and User selects what book to borrow
 * - Create a Loan object, set Loan id set Book and set User to current user
 * 
 * 	 [5] Return Book
 * - Display all Loans, user selects the Loan and removes that from the slot
 * 
 *   [6] Exit
 * - Stops the program  
 * */
package M5GroupProject;

import java.util.List;
import java.util.Scanner;
import org.slf4j.Logger; 
import org.slf4j.LoggerFactory;

import M5GroupProject.dao.BookDAO;
import M5GroupProject.dao.LoanDAO;
import M5GroupProject.dao.UserDAO;
import M5GroupProject.dao.impl.BookDAOImpl;
import M5GroupProject.dao.impl.LoanDAOImpl;
import M5GroupProject.dao.impl.UserDAOImpl;
import M5GroupProject.model.Book;
import M5GroupProject.model.Loan;
import M5GroupProject.model.User;
import M5GroupProject.service.Library;

public class LibraryApplication {
    
    private User user;
    private Library library;
    static Scanner input = new Scanner(System.in);
    private static final Logger log = LoggerFactory.getLogger(LibraryApplication.class);

    private BookDAO bookDAO; 
    private LoanDAO loanDAO; 
    private UserDAO userDAO;
    
    // Main Application Logic, call this in your Main.java
    public void start() {
        bookDAO = new BookDAOImpl();
        loanDAO = new LoanDAOImpl();
        userDAO = new UserDAOImpl();

        // initial user creation
        String myUser = checkEmpty("Enter your name : ","Name");
        this.user = userDAO.findOrCreateByName(myUser);
        log.info("Username : " + myUser);

        System.out.println("*=========================*");
        System.out.println("|   Library Application   |");
        System.out.println("*=========================*");
        // initial library creation
        this.library = new Library(bookDAO, loanDAO);
        
        // Initialize 5 Books
        initializeBooks();
        
        boolean loopin = true;
        while (loopin) {
            printMenu();
            Scanner choiceMenu = new Scanner(System.in);
            System.out.print("Choice : ");
            String choice = choiceMenu.nextLine();
            switch (choice) {
                case "1":
                    displayAllBooks();
                    break;
                case "2":
                    displayAvailableBooks();
                    break;
                case "3":
                    displayBorrowedBooks();
                    break;
                case "4":
                    borrowBook();
                    break;
                case "5":
                    returnBook();
                    break;
                case "6":
                    addBook();
                    break;
                case "7":
                    removeBook();
                    break;
                case "8":
                    updateBook();
                    break;
                case "9":
                    System.out.println("Exiting...");
                    log.info("User : " + user.getName() + " Exiting...");
                    loopin = false;
                    break;
                default:
                	System.out.println("Invalid choice. Please select 1, 2, 3, 4, 5, 6, 7, 8, or 9.");
            }
        }

    }
    
    private void initializeBooks() {
        maybeAdd(1, "One Piece", "Eiichiro Oda");
        maybeAdd(2, "Naruto", "Masashi Kishimoto"); 
        maybeAdd(3, "Dragon Ball", "Akira Toriyama");
        maybeAdd(4, "Fairy Tail", "Hiro Mashima");
        maybeAdd(5, "Bleach", "Tite Kubo"); 
        log.info("Initialized 5 books"); 
    }

    private void maybeAdd(int id, String title, String author) {
        if (!bookDAO.existsById(id)) {
            library.addBook(new Book(id, title, author, true));
        }
    }
    
    private void printMenu() {
        System.out.println("[1] Display ALL Books");
        System.out.println("[2] Display Available Books");
        System.out.println("[3] Display All Borrowed Books");
        System.out.println("[4] Borrow Book");
        System.out.println("[5] Return Book");
        System.out.println("[6] Add Book");
        System.out.println("[7] Remove Book");
        System.out.println("[8] Update Book");
        System.out.println("[9] Exit");
    }
    
    private void displayAllBooks() {
        List<Book> books = library.getAllBooks();
        System.out.println("*=========================*");
        System.out.println("|        All Books        |");
        System.out.println("*=========================*");
        for (Book b : books) {
            System.out.println("Id     : " + b.getId());
            System.out.println("Title  : " + b.getTitle());
            System.out.println("Author : " + b.getAuthor());
            System.out.println("Status : " + b.getStatus());
            System.out.println("===========================");
        }
        if (books.isEmpty()) {
            System.out.println("No books in the library.");
        }
        log.info("Displayed total books : " + books.size());
    } // end of display of all book
    
    private void displayAvailableBooks() {
        List<Book> available = library.getAvailableBooks();
        System.out.println("*=========================*");
        System.out.println("|     Available Books     |");
        System.out.println("*=========================*");
        for (Book a : available) {
            System.out.println("Id     : " + a.getId());
            System.out.println("Title  : " + a.getTitle());
            System.out.println("Author : " + a.getAuthor());
            System.out.println("===========================");
        }
        if (available.isEmpty()) {
            System.out.println("No available books.");
        }
        log.info("Displayed available books : " + available.size());
    } // end of available book
    
    private void borrowBook() {
        System.out.println("*=============================================*");
        System.out.println("|                 Borrow Book                 |");
        System.out.println("*=============================================*");
        System.out.printf("%5s | %-16s | %-22s%n", "Id", "Title", "Author");
        
        List<Book> available = library.getAvailableBooks();
        
        if (available.isEmpty()) {
            System.out.println("No available books to borrow.");
            log.info("Borrow attempted but no available books");
            return;
        }
        
        for (Book a : available) {
            System.out.printf("%" + 4 + "d  |  %-"+ 15 +"s | %-"+ 10 +"s%n",
                    a.getId(), a.getTitle(), a.getAuthor());
        }
        
        try {
             System.out.print("Select book ID to borrow : ");
             String borrow = input.nextLine().trim();
             int id = Integer.parseInt(borrow);
             
             Book pickedId = library.findBookById(id);
                if (pickedId == null) {
                    System.out.println("Book not found.");
                    log.warn("Borrow failed, Book ID " + id + " not found");
                }
                else {
                    if (!pickedId.isAvailable()) {
                        System.out.println("Book is not available. Status : " + pickedId.getStatus());
                        log.warn("Borrow failed, Book is " + pickedId.getStatus());
                    }
                    else {
                        System.out.println("Book is Available.");
                        pickedId.setAvailable(false);

                        Loan loan = new Loan(user, pickedId);
                        if (library.addLoan(loan)) {
                            bookDAO.markAvailability(pickedId.getId(), false); 
                            System.out.println("Successfully borrowed book : " + loan.getBook().getTitle() + " by " + loan.getBook().getAuthor());
                            log.info("Borrow success, " + "borrowed book : " + loan.getBook().getTitle() + " by " + loan.getBook().getAuthor());
                        } else {
                            System.out.println("Failed to create loan.");
                            log.warn("Borrow failed, could not insert loan");
                        }
                    }
                }
        }catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid numeric Book ID.");
            log.warn("Invalid numeric input for Book Id", e); 
        } catch (Exception e) {
            System.out.println("An error occurred while borrowing");
            log.error("Unexpected error in borrowing book", e); 
        }
    } // end of borrow book
    
    private void displayBorrowedBooks() {
        List<Loan> loans = library.getAllLoans();
        System.out.println("*=========================*");
        System.out.println("|     Borrowed Books     |");
        System.out.println("*=========================*");
        for (Loan l : loans) {
            Book b = l.getBook();
            System.out.println("Loan Id : " + l.getId());
            System.out.println("Book Id : " + b.getId());
            System.out.println("Title   : " + b.getTitle());
            System.out.println("Author  : " + b.getAuthor());
            System.out.println("Borrower: " + l.getUser().getName());
            System.out.println("===========================");
        }
        if (loans.isEmpty()) {
            System.out.println("No borrowed books.");
        }
    } // end of display borrowed books
    
    private void returnBook() {
        System.out.println("*=============================================*");
        System.out.println("|                 Return Book                 |");
        System.out.println("*=============================================*");
        System.out.printf("%5s | %-16s | %-22s%n", "Loan Id", "Title", "Author");
        
        List<Loan> loans = library.getAllLoans();
        if (loans.isEmpty()) {
            System.out.println("No borrowed books.");
            log.info("Return attempted but loan is empty");
        }else {
            for (Loan l : loans) {
                Book b = l.getBook();
                System.out.printf("%" + 4 + "d    | %-"+ 16 +"s | %-"+ 10 +"s%n",
                        l.getId(), b.getTitle(), b.getAuthor());
            }
            
            try {
                System.out.print("Select Loan Id to return : ");
                String id = input.nextLine().trim();
                int loanId = Integer.parseInt(id);
                boolean status = library.returnByLoanId(loanId);
                if (status) {
                    System.out.println("Returned successfully.");
                     log.info("Return success, " + "loan Id : " + loanId);
                }else {
                    System.out.println("Loan Id not found.");
                     log.info("Return failed, " + "loan Id : " + loanId + " not found ");
                }     
            } catch (NumberFormatException e) {
                System.out.println("Invalid Loan Id.");
                log.warn("Invalid numeric input for Loan Id", e);
            } catch (Exception e) {
                System.out.println("An error occurred while returning");
                log.error("Unexpected error in return book", e);
            }
        }
    } // end of return book by Loan Id
    
    private void addBook() {
        System.out.println("*=============================================*");
        System.out.println("|                   Add Book                  |");
        System.out.println("*=============================================*");
        
        displayBooks();
        try {
            System.out.print("Enter new Book ID : ");
            String id = input.nextLine().trim();
            int bid = Integer.parseInt(id);    
            
            if (library.findBookById(bid) != null) {
                System.out.println("Book ID already exists");
                log.warn("Add book failed, Book ID already exists");
            }else {
                String title = checkEmpty("Enter Title : ", "Title");
                String author = checkEmpty("Enter Author : ", "Author");
                library.addBook(new Book(bid, title, author, true));
                System.out.println("Book added successfully.");
                log.info("Add book success, " + "Book : " + title + " by " + author);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid Book Id.");
            log.warn("Invalid numeric input for Book Id", e); 
        } catch (Exception e) {
            System.out.println("An error occurred while adding book.");
            log.error("Unexpected error in add book", e); 
        }        
    } // end of add book

    private void updateBook() {
        System.out.println("*=============================================*");
        System.out.println("|                 Update Book                 |");
        System.out.println("*=============================================*");
        
        displayBooks();
        
        try {
            System.out.print("Enter Book ID to update : ");
            String id = input.nextLine().trim();
            int bid = Integer.parseInt(id); 
            
            Book book = library.findBookById(bid);
    
            if (book == null) {
                System.out.println("Book not found.");
                log.info("Update failed, " + "Book Id : " + bid + " not found ");
                return;
            }
            
            if (!book.isAvailable()) {
                System.out.println("Book is currently borrowed and cannot be updated.");
                log.info("Update failed, Book is currently borrowed and cannot be updated.");
                return;
            }

            System.out.print("Enter New Title ( current: " + book.getTitle() + " ) : ");
            String newTitle = input.nextLine();
            System.out.print("Enter New Author ( current: " + book.getAuthor() + " ) : ");
            String newAuthor = input.nextLine();

            if (newTitle.isBlank()) newTitle = book.getTitle(); 
            if (newAuthor.isBlank()) newAuthor = book.getAuthor();

            library.updateBookById(bid, newTitle, newAuthor);
            System.out.println("Book updated sucessfully.");
            log.info("Update book success, " + "Book : " + newTitle + " by " + newAuthor);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Book Id.");
            log.warn("Invalid numeric input for Book Id", e);
        } catch (Exception e) {
            System.out.println("An error occurred while updating");
            log.error("Unexpected error in updateBook", e);
        }
    } // end of update book

    private void removeBook() {
        System.out.println("*===========================================================================*");
        System.out.println("|                                Remove Book                                |");
        System.out.println("*===========================================================================*");
        System.out.printf("%5s   | %-16s | %-22s | %-22s%n", "Id", "Title", "Author", "Status");
        List<Book> books = library.getAllBooks();
        for (Book b : books) {
            System.out.printf("%4d    | %-16s | %-22s | %-10s%n",
                    b.getId(), b.getTitle(), b.getAuthor(), b.getStatus());
        }
        
        if (books.isEmpty()) {
            System.out.println("No available books.");
            return;
        }
        
        try {
            System.out.print("Enter Book ID to remove : ");
            String id = input.nextLine().trim();
            int bid = Integer.parseInt(id);
            
            Book book = library.findBookById(bid);
            if (book == null) {
                System.out.println("Book not found.");
                log.info("Remove failed, " + "Book Id : " + bid + " not found ");
                return;
            }

            if (!book.isAvailable()) {
                System.out.print("Book is currently borrowed are you sure you want to remove? [Y/N] : ");
                String c = input.nextLine().toUpperCase();
                switch (c) {
                case "Y":
                    library.removeBookById(bid);
                    System.out.println("Book and any associated loans sucessfully removed.");
                    log.info("Remove book success, Book and any associated loans sucessfully removed.");
                    break;
                case "N":
                    log.info("User cancelled remove for Book Id : " +  bid);
                    break;
                default:
                    System.out.println("Invalid choice, Please select Y or N.");
                }
            } else {
                library.removeBookById(bid);
                System.out.println("Book sucessfully removed.");
                log.info("Remove book success, Book sucessfully removed.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid Book Id.");
            log.warn("Invalid numeric input for Book Id", e);
        } catch (Exception e) {
            System.out.println("An error occurred while removing book.");
            log.error("Unexpected error in remove book", e);
        }
    } // end of remove book
    
    private void displayBooks() {
        System.out.printf("%5s | %-16s | %-22s%n", "Book Id", "Title", "Author");
        
        List<Book> books = library.getAllBooks();
        for (Book b : books) {
            System.out.printf("%4d    | %-16s | %-22s%n",
                    b.getId(), b.getTitle(), b.getAuthor());
        }
        if (books.isEmpty()) {
            System.out.println("No available books.");
        }
    }
    
    public static int readInt(String prompt, String promptMes) {
        while (true) {
            System.out.print(prompt);
            String s = input.nextLine().trim();
            if (s.isEmpty()) {
                System.out.println(promptMes + " cannot be empty.");     
                log.warn("Attempting empty " + promptMes.toLowerCase());
            }
            else {
                try {         
                    int d = Integer.parseInt(s);
                    if (d < 0) {
                        System.out.println(promptMes + " cannot be negative.");
                        log.warn("Attempting negative " + promptMes.toLowerCase());
                    }else {
                        return d;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                }
            }
        }
    } // End of validation of readInt.
    
    public static String checkEmpty(String prompt, String promptMes) {
        while (true) {
            System.out.print(prompt);
            String s = input.nextLine().trim();
            if (s.isEmpty()) {
                System.out.println(promptMes + " cannot be empty.");
                log.warn("Attempting empty " + promptMes.toLowerCase());
            } else {
                return s;
            }
        }
    } // End of validation check empty
}