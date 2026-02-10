package M5GroupProject.dao;

import java.util.List;

import M5GroupProject.model.Loan;

public interface LoanDAO {
    Loan create(Loan loan);
    boolean deleteById(int id);
    boolean deleteByBookId(int bookId);
    Loan findById(int id);
    Loan findActiveByBookId(int bookId);
    List<Loan> findAll();
}