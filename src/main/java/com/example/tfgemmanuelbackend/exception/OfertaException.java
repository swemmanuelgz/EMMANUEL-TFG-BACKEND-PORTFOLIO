package com.example.tfgemmanuelbackend.exception;

import lombok.Getter;

@Getter
public class OfertaException extends BaseException{
    private final String codigo;

    public static final String USUARIO_NO_ENCONTRADO = "OFERTA-001";
    public static final String OFERTA_NO_ENCONTRADA = "OFERTA-002";
    public static final String JSON_INVALIDO = "OFERTA-003";
    public static final String ROL_INVALIDO = "OFERTA-004";
    public static final String TITULO_DUPLICADO = "OFERTA-005";
    public static final String ERROR_GUARDADO = "OFERTA-006";
    public static final String ERROR_IMAGEN = "OFERTA-007";

    public OfertaException(String message,String codigo) {
        super(message);
        this.codigo = codigo;
    }
    //  excepciones específicas
    public static OfertaException usuarioNoEncontrado(Integer userId) {
        return new OfertaException("Usuario con ID " + userId + " no encontrado", USUARIO_NO_ENCONTRADO);
    }

    public static OfertaException ofertaNoEncontrada(Integer ofertaId) {
        return new OfertaException("Oferta con ID " + ofertaId + " no encontrada", OFERTA_NO_ENCONTRADA);
    }
    public static  OfertaException tituloNoEncontrado(String titulo){
        return new OfertaException("Oferta con titulo no encontrado: "+titulo,OFERTA_NO_ENCONTRADA);
    }

    public static OfertaException jsonInvalido(String detalle) {
        return new OfertaException("JSON inválido: " + detalle, JSON_INVALIDO);
    }

    public static OfertaException rolInvalido(String rol) {
        return new OfertaException("Solo usuarios con rol EMPLOYER pueden crear ofertas, rol actual: " + rol, ROL_INVALIDO);
    }

    public static OfertaException tituloDuplicado(String titulo) {
        return new OfertaException("Ya existe una oferta con el título: " + titulo, TITULO_DUPLICADO);
    }

    public static OfertaException errorGuardado(String mensaje) {
        return new OfertaException("Error al guardar oferta: " + mensaje, ERROR_GUARDADO);
    }

    public static OfertaException errorImagen(String mensaje) {
        return new OfertaException("Error al procesar la imagen de la oferta: " + mensaje, ERROR_IMAGEN);
    }
}
