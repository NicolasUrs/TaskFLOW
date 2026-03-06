package com.taskflow.dao;

import com.taskflow.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {
    int create(User user);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    boolean deleteByEmail(String email);
    boolean updatePasswordByEmail(String email, String encodedPassword);
}
