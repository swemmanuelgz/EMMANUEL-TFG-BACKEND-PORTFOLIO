package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.dto.OfertaDto;
import com.example.tfgemmanuelbackend.entity.Oferta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OfertaService {
     Oferta saveOferta(MultipartFile file, OfertaDto ofertaDto);
     Oferta saveOferta( Oferta oferta);
     Oferta saveOferta(MultipartFile file,Oferta oferta);
     List<Oferta> saveAll(List<Oferta> ofertas);
     Optional<Oferta> get(Integer id);
      Optional<Oferta> getById(Integer id);
     Optional<Oferta> getByTitulo(String titulo);
     public Page<Oferta> findByCriteria(Map<String,Object> criteria, Pageable pageable);
     Page<Oferta> getByTituloContainsIgnoreCase(String titulo, Pageable pageable);
     Page<Oferta> getByIdCreador(Integer idCreador,Pageable pageable);
     void incrementarVisitas( Integer ofertaId);
     Page<Oferta> findBySubcategoria_Categoria_Id(Integer categoriaId, Pageable pageable);
     void updateOferta(Oferta oferta);
     void deleteOferta(Integer id);
     Optional<Oferta> findById(Integer ofertaID);
     List<Oferta> findAll();
     Integer countAlLBy();
     boolean existsById(Integer id);

}
