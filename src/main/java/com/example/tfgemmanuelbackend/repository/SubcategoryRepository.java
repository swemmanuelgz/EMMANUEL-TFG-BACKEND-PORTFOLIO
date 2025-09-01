package com.example.tfgemmanuelbackend.repository;

import com.example.tfgemmanuelbackend.entity.Categoria;
import com.example.tfgemmanuelbackend.entity.Subcategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubcategoryRepository extends JpaRepository<Subcategoria,Integer> {
    List<Subcategoria> getAllByCategoria_Id(Integer categoriaId);
    @Query("SELECT s.categoria FROM Subcategoria s WHERE s.id = :subcategoriaId")
    Optional<Categoria> findCategoriaBySubcategoriaId(@Param("subcategoriaId") Integer subcategoriaId);
    Optional<Subcategoria> findById(Integer id);
    boolean existsById(Integer id);
}
