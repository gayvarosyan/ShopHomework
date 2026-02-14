package com.example.shophomework.service;

import com.example.shophomework.dto.UserDTO;
import com.example.shophomework.entity.User;

import java.util.List;

public interface UserService {
    List<UserDTO> getAllUsers();
    UserDTO getUserById(Long id);
    User findUserEntityById(Long id);
    User findByEmail(String email);
    User save(User user);
    boolean existsByEmail(String email);
}

