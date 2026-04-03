package com.myword.service;

import com.myword.entity.User;
import java.util.List;

public interface UserService {
    User register(User user);
    User login(String username, String password);
    User findByUsername(String username);
    List<User> findAll();
    User update(User user);
    void delete(Long id);
    boolean isAdmin(Long userId);
}
