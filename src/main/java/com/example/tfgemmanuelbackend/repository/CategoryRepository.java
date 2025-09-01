package com.example.tfgemmanuelbackend.repository;

import com.example.tfgemmanuelbackend.entity.Categoria;
import com.example.tfgemmanuelbackend.entity.Subcategoria;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Categoria,Integer> {
    Optional<Categoria> findByNombreIgnoreCase(String nombre);
    Optional<Categoria> findById(Integer id);
}
