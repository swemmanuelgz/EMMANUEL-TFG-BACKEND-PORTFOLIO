package com.example.tfgemmanuelbackend.repository;

import com.example.tfgemmanuelbackend.dto.OfertaDto;
import com.example.tfgemmanuelbackend.entity.Oferta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OfertaRepository extends JpaRepository<Oferta,Integer>, JpaSpecificationExecutor<Oferta> {
    Optional<Oferta> getOfertaByTitulo(String titulo);

    Page<Oferta> findBySubcategoria_Categoria_Id(Integer categoriaId, Pageable pageable);
    List<Oferta> getOfertaByTituloContainsIgnoreCase(String titulo);
    Page<Oferta> getOfertaByIdCreador_id(Integer idCreador,Pageable pageable);
    Page<Oferta> getOfertaByTituloContainsIgnoreCase(String titulo, Pageable pageable);
    Oferta save(Oferta oferta);
    @Query("SELECT f.oferta FROM FileData f WHERE f.id = :fileDataId")
    Optional<Oferta> getOfertaByFileDataId(@Param("fileDataId") Integer fileDataId);

    @Modifying
    @Query("UPDATE Oferta o SET o.visitas = COALESCE(o.visitas, 0) + 1 WHERE o.id = :ofertaId")
    void incrementarVisitas(@Param("ofertaId") Integer ofertaId);
    Integer countAlLBy();
    boolean existsById(Integer id);
}
