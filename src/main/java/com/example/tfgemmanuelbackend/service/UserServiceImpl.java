package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.User;
import com.example.tfgemmanuelbackend.repository.UserRepository;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;

    Logger logger = Logger.getLogger(getClass().getName());


    @Transactional
    @Override
    public User saveUser(User user) {

       return userRepository.save(user);
    }
    @Transactional
    @Override
    public List<User> saveUserList(List<User> user) {
        user.forEach(user1 -> {
            AnsiColors.infoLog(logger,"guardando usuario "+ user1.getNombre());
        });
        return userRepository.saveAll(user);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> get(Integer id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> findById(Integer id) {
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.getByEmail(email);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> findByEmailAndPassword(String email, String password) {
        return userRepository.getByEmailAndPassword(email, password);
    }

    @Transactional
    @Override
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    @Transactional
    @Override
    public void deleteUser(Integer id) {
        userRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> findByTelefono(String telefono) {
        return userRepository.getByTelefono(telefono);
    }

    @Override
    public Optional<User> getByEmailOrTelefono(String email, String telefono) {
        return userRepository.getByEmailOrTelefono(email, telefono);
    }

    @Override
    public boolean existsByEmailOrTelefono(String email, String telefono) {
        return userRepository.existsByEmailOrTelefono(email, telefono);
    }

    @Override
    public boolean existsById(Integer id) {
        return userRepository.existsById(id);
    }
}