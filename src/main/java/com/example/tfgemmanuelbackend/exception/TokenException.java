package com.example.tfgemmanuelbackend.exception;

import lombok.Getter;

@Getter
public class TokenException extends RuntimeException {
    private final String codigo;

    // Códigos de error para tokens
    public static final String TOKEN_EXPIRADO = "TOKEN-001";
    public static final String TOKEN_INVALIDO = "TOKEN-002";
    public static final String TOKEN_NO_PROPORCIONADO = "TOKEN-003";
    public static final String TOKEN_MALFORMADO = "TOKEN-004";
    public static final String REFRESH_TOKEN_EXPIRADO = "TOKEN-005";
    public static final String REFRESH_TOKEN_INVALIDO = "TOKEN-006";
    public static final String FIRMA_TOKEN_INVALIDA = "TOKEN-007";
    public static final String NO_AUTORIZADO = "TOKEN-008";

    private TokenException(String message, String codigo) {
        super(message);
        this.codigo = codigo;
    }

    // Excepciones específicas
    public static TokenException tokenExpirado() {
        return new TokenException("El token ha expirado", TOKEN_EXPIRADO);
    }

    public static TokenException tokenInvalido() {
        return new TokenException("El token no es válido", TOKEN_INVALIDO);
    }

    public static TokenException tokenNoProporcionado() {
        return new TokenException("No se ha proporcionado un token de autenticación", TOKEN_NO_PROPORCIONADO);
    }

    public static TokenException tokenMalformado() {
        return new TokenException("El formato del token es incorrecto", TOKEN_MALFORMADO);
    }

    public static TokenException refreshTokenExpirado() {
        return new TokenException("El refresh token ha expirado", REFRESH_TOKEN_EXPIRADO);
    }

    public static TokenException refreshTokenInvalido() {
        return new TokenException("El refresh token no es válido", REFRESH_TOKEN_INVALIDO);
    }

    public static TokenException firmaTokenInvalida() {
        return new TokenException("La firma del token no es válida", FIRMA_TOKEN_INVALIDA);
    }

    public static TokenException noAutorizado() {
        return new TokenException("No tiene autorización para acceder a este recurso", NO_AUTORIZADO);
    }
}
