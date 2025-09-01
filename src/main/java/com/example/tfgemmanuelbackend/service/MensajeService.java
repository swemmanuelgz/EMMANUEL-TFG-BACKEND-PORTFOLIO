package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.Chat;
import com.example.tfgemmanuelbackend.entity.Mensaje;

import java.util.List;
import java.util.Optional;

public interface MensajeService {
    List<Mensaje> findByIdChat_IdOrderByFechaAsc(String chatId);
    Mensaje save(Mensaje mensaje);
    boolean existsMensajeByIdIgnoreCase(String id);
    Optional<Mensaje> findById(String id);
}
