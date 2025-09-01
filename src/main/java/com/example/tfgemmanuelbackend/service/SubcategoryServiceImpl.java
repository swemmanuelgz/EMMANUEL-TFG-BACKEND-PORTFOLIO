package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.Categoria;
import com.example.tfgemmanuelbackend.entity.Subcategoria;
import com.example.tfgemmanuelbackend.repository.SubcategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubcategoryServiceImpl implements SubcategoryService{

    private final SubcategoryRepository subcategoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Subcategoria> findAll() {
        return subcategoryRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Subcategoria> getAllByCategoria_Id(Integer categoriaId) {
        return subcategoryRepository.getAllByCategoria_Id(categoriaId);
    }

    @Override
    @Transactional
    public Optional<Subcategoria> findById(Integer id) {
        return subcategoryRepository.findById(id);
    }

    @Override
    @Transactional
    public Optional<Categoria> findCategoriaBySubcategoriaId(Integer subcategoriaId) {
        return subcategoryRepository.findCategoriaBySubcategoriaId(subcategoriaId);
    }

    @Override
    public boolean existsById(Integer id) {
        return subcategoryRepository.existsById(id);
    }
}
