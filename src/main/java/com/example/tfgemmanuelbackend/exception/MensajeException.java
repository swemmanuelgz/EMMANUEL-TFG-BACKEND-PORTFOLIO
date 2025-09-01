package com.example.tfgemmanuelbackend.exception;

import lombok.Getter;

@Getter
public class MensajeException extends BaseException {
    private final String codigo;

    // Códigos de error para Mensajes
    public static final String MENSAJE_VACIO = "MENSAJE-001";
    public static final String REMITENTE_NO_ENCONTRADO = "MENSAJE-002";
    public static final String DESTINATARIO_NO_ENCONTRADO = "MENSAJE-003";
    public static final String CHAT_NO_ENCONTRADO_PARA_MENSAJE = "MENSAJE-004";
    public static final String ERROR_GUARDADO_MENSAJE = "MENSAJE-005";
    public static final String CHAT_YA_CREADO = "MENSAJE-006";

    private MensajeException(String message, String codigo) {
        super(message);
        this.codigo = codigo;
    }

    // Excepciones específicas
    public static MensajeException mensajeVacio() {
        return new MensajeException("El contenido del mensaje no puede estar vacío.", MENSAJE_VACIO);
    }

    public static MensajeException remitenteNoEncontrado(Integer remitenteId) {
        return new MensajeException("El remitente con ID: " + remitenteId + " no fue encontrado.", REMITENTE_NO_ENCONTRADO);
    }

    public static MensajeException destinatarioNoEncontrado(Integer destinatarioId) {
        return new MensajeException("El destinatario con ID: " + destinatarioId + " no fue encontrado.", DESTINATARIO_NO_ENCONTRADO);
    }

    public static MensajeException chatNoEncontradoParaMensaje(Long chatId) {
        return new MensajeException("El chat con ID: " + chatId + " no fue encontrado para enviar el mensaje.", CHAT_NO_ENCONTRADO_PARA_MENSAJE);
    }

    public static MensajeException errorGuardadoMensaje(String detalle) {
        return new MensajeException("Error al guardar el mensaje: " + detalle, ERROR_GUARDADO_MENSAJE);
    }
    public static MensajeException chatYaCreado(Integer userId, Integer ofertaId) {
        return new MensajeException("El chat ya ha sido creado para el usuario con ID: " + userId + " y la oferta con ID: " + ofertaId, CHAT_YA_CREADO);
    }
}
