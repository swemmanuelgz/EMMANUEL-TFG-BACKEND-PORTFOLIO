package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.Chat;
import com.example.tfgemmanuelbackend.entity.Mensaje;
import com.example.tfgemmanuelbackend.repository.ChatRepository;
import com.example.tfgemmanuelbackend.repository.MensajeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MensajeServiceImpl implements MensajeService{

    private final MensajeRepository mensajeRepository;

    @Transactional(readOnly = true)
    @Override
    public List<Mensaje> findByIdChat_IdOrderByFechaAsc(String chatId) {
        return mensajeRepository.findByIdChat_IdOrderByFechaAsc(chatId);
    }

    @Transactional
    @Override
    public Mensaje save(Mensaje mensaje) {
        return mensajeRepository.save(mensaje);
    }



    @Transactional(readOnly = true)
    @Override
    public boolean existsMensajeByIdIgnoreCase(String id) {
        return mensajeRepository.existsMensajeByIdIgnoreCase(id);
    }

    @Override
    public Optional<Mensaje> findById(String id) {
        return mensajeRepository.findById(id);
    }
}
