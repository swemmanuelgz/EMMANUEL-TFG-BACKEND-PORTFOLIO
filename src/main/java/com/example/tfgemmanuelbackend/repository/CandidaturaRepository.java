package com.example.tfgemmanuelbackend.repository;

import com.example.tfgemmanuelbackend.entity.Candidatura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidaturaRepository extends JpaRepository<Candidatura, String> {

    @Override
    Optional<Candidatura> findById(String id);
    //filtramos por experiencia
    Page<Candidatura> getCandidaturaByUser_Experiencia(String userExperiencia, Pageable pageable);
    Page<Candidatura> findByUser_Id(Integer userId,Pageable pageable);

    Optional<List<Candidatura>> findByOferta_Id(Integer ofertaId);

    boolean existsById(String id);

    void deleteById(String id);
    @Override
    Candidatura save(Candidatura candidatura);
    boolean existsByUserIdAndOfertaId(Integer userId, Integer ofertaId);
    void deleteByIdAndUser_Id(String id, Integer userId);
    //coger las candidaturas en base al id de la oferta
    Page<Candidatura> findCandidaturaByOferta_Id(Integer ofertaId, Pageable pageable);


    @Query("SELECT c.estado FROM Candidatura c WHERE c.id = :id")
    String findEstadoById(@Param("id") String id);
    //todo: hacer método para rechazar o aceptar una candidatura(update)

}