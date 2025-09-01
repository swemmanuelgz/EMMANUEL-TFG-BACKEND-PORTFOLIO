package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.Candidatura;
import com.example.tfgemmanuelbackend.entity.Chat;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatService {
    //Buscar el chat POR LA ID DE LA OFERTA QUE ES INTEGER
    Optional<Chat> findByIdOferta_Id(Integer ofertaId);

    Chat save(Chat newChat);
    Optional<Chat> findById(String chatID);
    Optional<List<Chat>> findChatsByUserId(Integer userId);
    boolean isUserChat( String chatId,  Integer userId);
    boolean existsChatByUserIdAndOfertaId( Integer userId,  Integer ofertaId);
    Optional<Chat> findChatByMensajeId(String mensajeId);
    Optional<List<Chat>> findChatsByUserIdOrderByLastMessage( Integer userId);


}
