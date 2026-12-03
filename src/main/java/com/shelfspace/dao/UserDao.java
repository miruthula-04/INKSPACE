package com.shelfspace.dao;

import com.shelfspace.model.User;
import java.util.List;
import java.util.Optional;

public interface UserDao {
    Optional<User> findByUsername(String username);
    Optional<User> findById(int id);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    int insert(User user);
    boolean update(User user);
    boolean updatePassword(int userId, String passwordHash);
    int countAdmins();
}
