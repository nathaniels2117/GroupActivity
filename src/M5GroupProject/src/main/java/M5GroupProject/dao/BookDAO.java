package M5GroupProject.dao;

import java.util.List;

import M5GroupProject.model.Book;

public interface BookDAO {
    boolean insert(Book book);
    boolean update(Book book);
    boolean deleteById(int id);
    boolean markAvailability(int bookId, boolean available);
    Book findById(int id);
    boolean existsById(int id);
    List<Book> findAll();
    List<Book> findAvailable();
}