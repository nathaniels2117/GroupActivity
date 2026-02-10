package M5GroupProject.dao.impl;

import M5GroupProject.dao.LoanDAO;
import M5GroupProject.db.DBConnection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import M5GroupProject.model.Book;
import M5GroupProject.model.Loan;
import M5GroupProject.model.User;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LoanDAOImpl implements LoanDAO { 
    private static final Logger log = LoggerFactory.getLogger(LoanDAOImpl.class);

    @Override
    public Loan create(Loan loan) {
        String sql = "INSERT INTO loans (user_id, book_id) VALUES (?, ?) RETURNING id, created_at";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loan.getUser().getId());
            ps.setInt(2, loan.getBook().getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    loan.setId(rs.getInt("id"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) loan.setLoanedAt(ts.toLocalDateTime());
                    return loan;
                }
            }
        } catch (SQLException e) {
            log.error("Create loan failed", e);
        }
        return null;
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM loans WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            log.error("Delete by Id failed", e);
            return false;
        }
    }

    @Override
    public boolean deleteByBookId(int bookId) {
        String sql = "DELETE FROM loans WHERE book_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            int rows = ps.executeUpdate();
            return rows > 0;    
        } catch (SQLException e) {
            log.error("Delete by Book Id failed", e);
            return false;
        }
    }

    @Override
    public Loan findById(int id) {
        String sql = 
            "SELECT l.id, l.created_at, u.id AS uid, u.name, " +
            "       b.id AS bid, b.title, b.author, b.is_available " +
            "FROM loans l " +
            "JOIN users u ON u.id = l.user_id " +
            "JOIN books b ON b.id = l.book_id " +
            "WHERE l.id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            log.error("Find by Id failed", e);
        }
        return null;
    }

    @Override
    public Loan findActiveByBookId(int bookId) {
        String sql =
            "SELECT l.id, l.created_at, u.id AS uid, u.name, " +
            "       b.id AS bid, b.title, b.author, b.is_available " +
            "FROM loans l " +
            "JOIN users u ON u.id = l.user_id " +
            "JOIN books b ON b.id = l.book_id " +
            "WHERE b.id = ? " +
            "LIMIT 1"; 

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            log.error("Find active by book Id failed", e);
        }
        return null;
    }

    @Override
    public List<Loan> findAll() {
        String sql = 
            "SELECT l.id, l.created_at, u.id AS uid, u.name, " +
            "       b.id AS bid, b.title, b.author, b.is_available " +
            "FROM loans l " +
            "JOIN users u ON u.id = l.user_id " +
            "JOIN books b ON b.id = l.book_id " +
            "ORDER BY l.id ASC";

        List<Loan> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            log.error("find all failed", e);
        }
        return list;
    }

    private Loan map(ResultSet rs) throws SQLException {
        User u = new User(rs.getInt("uid"), rs.getString("name"));
        Book b = new Book(
                rs.getInt("bid"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getBoolean("is_available")
        );
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime at = ts == null ? null : ts.toLocalDateTime();
        return new Loan(rs.getInt("id"), u, b, at);
    }
}