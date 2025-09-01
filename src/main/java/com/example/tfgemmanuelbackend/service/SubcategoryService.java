package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.Categoria;
import com.example.tfgemmanuelbackend.entity.Subcategoria;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubcategoryService {
    List<Subcategoria> findAll();
    List<Subcategoria> getAllByCategoria_Id(Integer categoriaId);
    Optional<Subcategoria> findById(Integer id);
    Optional<Categoria> findCategoriaBySubcategoriaId(Integer subcategoriaId);
    boolean existsById(Integer id);
}
