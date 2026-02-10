package M5GroupProject.dao.impl;

import M5GroupProject.dao.BookDAO;
import M5GroupProject.db.DBConnection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import M5GroupProject.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAOImpl implements BookDAO { 
    private static final Logger log = LoggerFactory.getLogger(BookDAOImpl.class);

    @Override
    public boolean insert(Book book) {
        final String sql = "INSERT INTO books (id, title, author, is_available) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, book.getId());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setBoolean(4, book.isAvailable());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Insert book failed", e);
            return false;
        }
    }

    @Override
    public boolean update(Book book) {
        final String sql = "UPDATE books SET title = ?, author = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setInt(3, book.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Update book failed", e);
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        final String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Delete book failed", e);
            return false;
        }
    }

    @Override
    public boolean markAvailability(int bookId, boolean available) {
        final String sql = "UPDATE books SET is_available = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt(2, bookId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Mark Availability failed", e);
            return false;
        }
    }

    @Override
    public Book findById(int id) {
        String sql = "SELECT id, title, author, is_available FROM books WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            log.error("find by Id failed", e);
        }
        return null;
    }

    @Override
    public boolean existsById(int id) {
        String sql = "SELECT 1 FROM books WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            log.error("exists by Id failed", e);
            return false;
        }
    }

    @Override
    public List<Book> findAll() {
        String sql = "SELECT id, title, author, is_available FROM books ORDER BY id ASC";
        List<Book> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            log.error("find all failed", e);
        }
        return list;
    }

    @Override
    public List<Book> findAvailable() {
        String sql = "SELECT id, title, author, is_available FROM books WHERE is_available = TRUE ORDER BY id ASC";
        List<Book> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            log.error("find available failed", e);
        }
        return list;
    }

    private Book map(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getBoolean("is_available")
        );
    }
}