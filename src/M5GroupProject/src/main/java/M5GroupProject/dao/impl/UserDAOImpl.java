package M5GroupProject.dao.impl;

import M5GroupProject.dao.UserDAO;
import M5GroupProject.db.DBConnection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import M5GroupProject.model.User;

import java.sql.*;

public class UserDAOImpl implements UserDAO { 
    private static final Logger log = LoggerFactory.getLogger(UserDAOImpl.class); 
    @Override
    public User findByName(String name) {
        String sql = "SELECT id, name FROM users WHERE name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new User(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            log.error("Find by name failed", e);
        }
        return null;
    }

    @Override
    public User insert(User user) {
        String sql = "INSERT INTO users (name) VALUES (?) RETURNING id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                    return user;
                }
            }
        } catch (SQLException e) {
            log.error("Insert user failed", e);
        }
        return null;
    }

    @Override
    public User findOrCreateByName(String name) {
        User u = findByName(name);
        if (u != null) return u;
        return insert(new User(name));
    }
}