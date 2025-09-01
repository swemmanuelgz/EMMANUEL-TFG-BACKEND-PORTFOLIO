package com.example.tfgemmanuelbackend.repository;

import com.example.tfgemmanuelbackend.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRepository extends JpaRepository<Chat,String> {
    //Buscar el chat POR LA ID DE LA OFERTA QUE ES INTEGER
    Optional<Chat> findByIdOferta_Id(Integer ofertaId);
    //lista de todos los chatsId del usuario
    @Query("SELECT distinct m.idChat from Mensaje m where m.idRemitente.id = :userId OR m.idReceptor.id = :userId")
    Optional<List<Chat>> findChatsByUserId(@Param("userId") Integer userId);
    @Query("SELECT CASE WHEN COUNT(*) > 0 THEN true ELSE false END " +
            "FROM Mensaje m " +
            "WHERE m.idChat.id = :chatId " +
            "AND (m.idRemitente.id = :userId OR m.idReceptor.id = :userId)")
    boolean isUserChat(@Param("chatId") String chatId, @Param("userId") Integer userId);
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END " +
            "FROM Mensaje m " +
            "JOIN m.idChat c " +
            "WHERE c.idOferta.id = :ofertaId " +
            "AND (m.idRemitente.id = :userId OR m.idReceptor.id = :userId)")
    boolean existsChatByUserIdAndOfertaId(@Param("userId") Integer userId, @Param("ofertaId") Integer ofertaId);

    @Query("SELECT m.idChat FROM Mensaje m WHERE m.id = :mensajeId")
    Optional<Chat> findChatByMensajeId(@Param("mensajeId") String mensajeId);
    //query para conseguir los chats ORDENADOS POR EL ÚLTIMO MENSAJE
//    @Query("SELECT DISTINCT m.idChat " +
//            "FROM Mensaje m " +
//            "WHERE m.idRemitente.id = :userId OR m.idReceptor.id = :userId " +
//            "ORDER BY (" +
//            "SELECT MAX(m2.fecha) " +
//            "FROM Mensaje m2 " +
//            "WHERE m2.idChat.id = m.idChat.id" +
//            ") DESC")
    // FIX: orden por último mensaje sin DISTINCT problemático
    @Query("""
           SELECT m.idChat
           FROM Mensaje m
           WHERE m.idRemitente.id = :userId OR m.idReceptor.id = :userId
           GROUP BY m.idChat.id, m.idChat.idOferta.id
           ORDER BY MAX(m.fecha) DESC
           """)
    Optional<List<Chat>> findChatsByUserIdOrderByLastMessage(@Param("userId") Integer userId);
   // Optional<List<String>> findDistinctIdChatIdByIdRemitenteIdOrIdReceptorId(String userId, String sameUserId);
}
