package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.Candidatura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CandidaturaService {
    List<Candidatura>findAll();
    Optional<Candidatura> findById(String id);
    Page<Candidatura> findByUser_Id(Integer userId,Pageable pageable);
    Page<Candidatura> getCandidaturaByUser_Experiencia(String userExperiencia, Pageable pageable);
    Optional<List<Candidatura>> findByOferta_Id(Integer ofertaId);
    boolean existsById(String id);
    Candidatura save(Candidatura candidatura);
    void deleteById(String id);
    void deleteByIdAndUser_Id(String id, Integer userId);
    Page<Candidatura> findCandidaturaByOferta_Id(Integer ofertaId, Pageable pageable);
    String findEstadoById(String id);
    boolean existsByUserIdAndOfertaId(Integer userId, Integer ofertaId);
}
