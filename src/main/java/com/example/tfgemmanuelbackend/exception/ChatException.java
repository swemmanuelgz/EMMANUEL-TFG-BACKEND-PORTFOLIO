package com.example.tfgemmanuelbackend.exception;

import lombok.Getter;

@Getter
public class ChatException extends BaseException {
    private final String codigo;

    // Códigos de error para Chats
    public static final String CHAT_NO_ENCONTRADO = "CHAT-001";
    public static final String USUARIO_NO_EN_CHAT = "CHAT-002";
    public static final String ERROR_CREACION_CHAT = "CHAT-003";
    public static final String PARTICIPANTES_INVALIDOS = "CHAT-004";
    public static final String CHAT_YA_EXISTE = "CHAT-005";

    private ChatException(String message, String codigo) {
        super(message);
        this.codigo = codigo;
    }

    // Excepciones específicas
    public static ChatException chatNoEncontrado(Long chatId) {
        return new ChatException("Chat no encontrado con ID: " + chatId, CHAT_NO_ENCONTRADO);
    }

    public static ChatException usuarioNoEnChat(Integer usuarioId, Long chatId) {
        return new ChatException("El usuario con ID: " + usuarioId + " no pertenece al chat con ID: " + chatId, USUARIO_NO_EN_CHAT);
    }

    public static ChatException errorCreacionChat(String detalle) {
        return new ChatException("Error durante la creación del chat: " + detalle, ERROR_CREACION_CHAT);
    }

    public static ChatException participantesInvalidos(String detalle) {
        return new ChatException("Participantes inválidos para el chat: " + detalle, PARTICIPANTES_INVALIDOS);
    }

    public static ChatException chatYaExiste(Integer usuario1Id, Integer usuario2Id) {
        return new ChatException("Ya existe un chat entre el usuario " + usuario1Id + " y el usuario " + usuario2Id, CHAT_YA_EXISTE);
    }
}
