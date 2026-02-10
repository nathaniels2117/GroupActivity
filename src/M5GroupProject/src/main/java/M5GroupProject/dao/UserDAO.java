package M5GroupProject.dao;

import M5GroupProject.model.User;

public interface UserDAO {
    User findByName(String name);
    User insert(User user);
    User findOrCreateByName(String name);
}