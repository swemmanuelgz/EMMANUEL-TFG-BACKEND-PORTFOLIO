package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.dto.UserDto;
import com.example.tfgemmanuelbackend.entity.User;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UserService {
     User saveUser(User user);

    @Transactional
    List<User> saveUserList(List<User> user);

    Optional<User> get(Integer id);
     Optional<User> findById(Integer id);
     Optional<User> findByEmail(String email);
    Optional<User> findByEmailAndPassword(String email, String password);
     User updateUser(User user);
     void deleteUser(Integer id);
     List<User> findAll();
    Optional<User> findByTelefono(String telefono);
    Optional<User> getByEmailOrTelefono(String email, String telefono);
    boolean existsByEmailOrTelefono(String email, String telefono);
    boolean existsById(Integer idCreador);
}
