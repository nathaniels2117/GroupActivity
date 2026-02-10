package M5GroupProject.model;

import java.time.LocalDateTime;

public class Loan {
    private int id = 0;
    private User user;
    private Book book;

    private LocalDateTime loanedAt;
    
    public Loan(User user, Book book) {
        this.user = user;
        this.book = book;
    }

    public Loan(int id, User user, Book book, LocalDateTime loanedAt) {
        this.id = id;
        this.user = user;
        this.book = book;
        this.loanedAt = loanedAt;
    }
    
    public int getId() { 
        return id; 
    }

    public void setId(int id) {
        this.id = id;
    }
    
    public User getUser() { 
        return user; 
    }
    
    public Book getBook() { 
        return book; 
    }

    public LocalDateTime getLoanedAt() {
        return loanedAt;
    }

    public void setLoanedAt(LocalDateTime loanedAt) {
        this.loanedAt = loanedAt;
    }
}