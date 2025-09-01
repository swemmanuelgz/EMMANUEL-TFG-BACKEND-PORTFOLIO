package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.Categoria;
import com.example.tfgemmanuelbackend.repository.CandidaturaRepository;
import com.example.tfgemmanuelbackend.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService{

    private final CategoryRepository categoryRepository;
    @Override
    public List<Categoria> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Categoria> listar(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    @Override
    public Optional<Categoria> findByNombreIgnoreCase(String nombre) {
        return categoryRepository.findByNombreIgnoreCase(nombre);
    }

    @Override
    public Optional<Categoria> findById(Integer id) {
        return categoryRepository.findById(id);
    }


}
