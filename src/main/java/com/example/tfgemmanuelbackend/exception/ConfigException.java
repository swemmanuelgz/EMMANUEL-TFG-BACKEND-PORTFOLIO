package com.example.tfgemmanuelbackend.exception;

import lombok.Getter;

@Getter
public class ConfigException extends BaseException {
    private final String codigo;

    // Códigos de error para Config
    public static final String CONFIG_NO_ENCONTRADA = "CONFIG-001";
    public static final String USUARIO_NO_ENCONTRADO = "CONFIG-002";
    public static final String ERROR_GUARDADO_CONFIG = "CONFIG-003";
    public static final String TEMA_INVALIDO = "CONFIG-004";
    public static final String IDIOMA_INVALIDO = "CONFIG-005";

    private ConfigException(String message, String codigo) {
        super(message);
        this.codigo = codigo;
    }

    public static ConfigException configNoEncontrada(Integer userId) {
        return new ConfigException("Configuración no encontrada para el usuario con ID: " + userId, CONFIG_NO_ENCONTRADA);
    }

    public static ConfigException usuarioNoEncontrado(Integer userId) {
        return new ConfigException("Usuario no encontrado con ID: " + userId, USUARIO_NO_ENCONTRADO);
    }

    public static ConfigException errorGuardadoConfig(String detalle) {
        return new ConfigException("Error al guardar configuración: " + detalle, ERROR_GUARDADO_CONFIG);
    }

    public static ConfigException temaInvalido(Byte tema) {
        return new ConfigException("Tema inválido: " + tema, TEMA_INVALIDO);
    }

    public static ConfigException idiomaInvalido(String idioma) {
        return new ConfigException("Idioma inválido: " + idioma, IDIOMA_INVALIDO);
    }
}