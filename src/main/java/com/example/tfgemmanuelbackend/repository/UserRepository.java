package com.example.tfgemmanuelbackend.repository;

import com.example.tfgemmanuelbackend.entity.FileData;
import com.example.tfgemmanuelbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Integer> {

    Optional<User> getByEmail(String email);

    Optional<User> getByTelefono(String telefono);
    Optional<User> getByEmailAndPassword(String email, String password);

    Optional<User> getByEmailOrTelefono(String email, String telefono);

    boolean existsByEmailOrTelefono(String email, String telefono);


}
