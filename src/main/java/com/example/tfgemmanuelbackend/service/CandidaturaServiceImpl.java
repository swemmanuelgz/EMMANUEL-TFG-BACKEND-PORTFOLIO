package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.Candidatura;
import com.example.tfgemmanuelbackend.entity.Oferta;
import com.example.tfgemmanuelbackend.repository.CandidaturaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CandidaturaServiceImpl implements CandidaturaService {
    @Autowired
    CandidaturaRepository candidaturaRepository;

    @Transactional(readOnly = true)
    @Override
    public List<Candidatura> findAll() {
        return candidaturaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Candidatura> listar(Pageable pageable){
        return candidaturaRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Candidatura> findById(String id) {
        return candidaturaRepository.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<Candidatura> findByUser_Id(Integer userId, Pageable pageable) {
        return candidaturaRepository.findByUser_Id(userId,pageable);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<Candidatura> getCandidaturaByUser_Experiencia(String userExperiencia, Pageable pageable) {
        return candidaturaRepository.getCandidaturaByUser_Experiencia( userExperiencia, pageable);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<List<Candidatura>> findByOferta_Id(Integer ofertaId) {
        return candidaturaRepository.findByOferta_Id(ofertaId);
    }

    @Override
    public boolean existsById(String id) {
        return candidaturaRepository.existsById(id);
    }

    @Transactional
    @Override
    public Candidatura save(Candidatura candidatura) {
        return candidaturaRepository.save(candidatura);
    }

    @Transactional
    @Override
    public void deleteById(String candidaturaID) {
        candidaturaRepository.deleteById(candidaturaID);
    }

    @Override
    @Transactional
    public void deleteByIdAndUser_Id(String id, Integer userId) {
        candidaturaRepository.deleteByIdAndUser_Id(id, userId);
    }

    @Override
    public Page<Candidatura> findCandidaturaByOferta_Id(Integer ofertaId, Pageable pageable) {
        return candidaturaRepository.findCandidaturaByOferta_Id(ofertaId, pageable);
    }

    @Transactional(readOnly = true)
    @Override
    public String findEstadoById(String id) {
        return candidaturaRepository.findEstadoById(id);
    }

    @Override
    public boolean existsByUserIdAndOfertaId(Integer userId, Integer ofertaId) {
        return candidaturaRepository.existsByUserIdAndOfertaId(userId, ofertaId);
    }
}
