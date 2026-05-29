package com.posapp.dao;

import com.posapp.model.User;
import java.util.List;
import java.util.Optional;

public interface UserDAO {
    Optional<User> findById(Integer id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    List<User> findActiveUsers();
    List<User> findByRole(String role);
    User save(User user);
    void update(User user);
    void updatePassword(Integer userId, String newPasswordHash);
    void updateLastLogin(Integer userId);
    void deactivate(Integer userId);
    void activate(Integer userId);
    int count();
    boolean existsByUsername(String username);
}