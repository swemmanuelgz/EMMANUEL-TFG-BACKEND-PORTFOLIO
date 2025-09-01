package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    List<Categoria> findAll();
    Page<Categoria> listar(Pageable pageable);
    Optional<Categoria> findByNombreIgnoreCase(String nombre);
    Optional<Categoria> findById(Integer id);

}
