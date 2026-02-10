package M5GroupProject.service;

import M5GroupProject.dao.BookDAO;
import M5GroupProject.dao.LoanDAO;
import M5GroupProject.model.Book;
import M5GroupProject.model.Loan;

import java.util.List;

public class Library {
    private final BookDAO bookDAO;
    private final LoanDAO loanDAO;

    public Library(BookDAO bookDAO, LoanDAO loanDAO) {
        this.bookDAO = bookDAO;
        this.loanDAO = loanDAO;
    }

    public void addBook(Book book) {
        bookDAO.insert(book);
    }

    public List<Book> getAllBooks() {
        return bookDAO.findAll();
    }

    public Book findBookById(int id) {
        return bookDAO.findById(id);
    }

    public boolean addLoan(Loan loan) {
        if (loan == null || loan.getBook() == null) return false;
        return loanDAO.create(loan) != null; 
    }

    public List<Book> getAvailableBooks() {
        return bookDAO.findAvailable();
    }

    public List<Loan> getAllLoans() {
        return loanDAO.findAll();
    }

    public boolean returnByLoanId(int loanId) {
        Loan l = loanDAO.findById(loanId);
        if (l == null) return false;   
        Book b = l.getBook();         
        if (b != null) bookDAO.markAvailability(b.getId(), true); 
        return loanDAO.deleteById(loanId);
    }

    public void updateBookById(int id, String newTitle, String newAuthor) {
        Book book = findBookById(id);
        book.setTitle(newTitle.trim());
        book.setAuthor(newAuthor.trim());
        bookDAO.update(book);
    }

    public void removeBookById(int bookId) {
        removeLoansByBookId(bookId);
        bookDAO.deleteById(bookId); 
    }

    public void removeLoansByBookId(int bookId) {
        loanDAO.deleteByBookId(bookId);
    }
}