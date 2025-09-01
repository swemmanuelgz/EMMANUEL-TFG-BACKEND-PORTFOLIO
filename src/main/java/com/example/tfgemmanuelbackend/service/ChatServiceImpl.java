package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.Chat;
import com.example.tfgemmanuelbackend.repository.ChatRepository;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService{


    private final ChatRepository chatRepository;

    @Transactional
    @Override
    public Optional<Chat> findByIdOferta_Id(Integer ofertaId) {
        Optional<Chat> chat = chatRepository.findByIdOferta_Id(ofertaId);
        return  chat;
    }

    @Transactional
    @Override
    public Chat save(Chat newChat) {

        return chatRepository.save(newChat);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Chat> findById(String chatID) {
        return chatRepository.findById(chatID);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<List<Chat>> findChatsByUserId(Integer userId) {
        return chatRepository.findChatsByUserId(userId);
    }

    @Override
    public boolean isUserChat(String chatId, Integer userId) {
        System.out.println("Usuario: "+userId+" Entrando en chatd: "+chatId);
        System.out.println("El usuario: "+userId+" es :"+chatRepository.isUserChat(chatId, userId));
        return chatRepository.isUserChat(chatId, userId);
    }

    @Override
    public boolean existsChatByUserIdAndOfertaId(Integer userId, Integer ofertaId) {
        return chatRepository.existsChatByUserIdAndOfertaId(userId,ofertaId);
    }

    @Override
    public Optional<Chat> findChatByMensajeId(String mensajeId) {
        return chatRepository.findChatByMensajeId(mensajeId);
    }

    @Override
    public Optional<List<Chat>> findChatsByUserIdOrderByLastMessage(Integer userId) {
        return chatRepository.findChatsByUserIdOrderByLastMessage(userId);
    }
}
