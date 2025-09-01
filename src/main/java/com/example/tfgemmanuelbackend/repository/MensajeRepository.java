package com.example.tfgemmanuelbackend.repository;

import com.example.tfgemmanuelbackend.dto.MessageDto;
import com.example.tfgemmanuelbackend.entity.Chat;
import com.example.tfgemmanuelbackend.entity.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje,String> {
    List<Mensaje> findByIdChat_IdOrderByFechaAsc(String mensajeId);

    Optional<Mensaje> findById(String id);
   Mensaje save(Mensaje mensaje);

    boolean existsMensajeByIdIgnoreCase(String id);
}
