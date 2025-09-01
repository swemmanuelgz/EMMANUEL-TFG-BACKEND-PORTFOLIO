package com.example.tfgemmanuelbackend.exception;

import lombok.Getter;

@Getter
public class ValoracionException extends BaseException {
  private final String codigo;

  public static final String VALORACION_NO_ENCONTRADA = "VALORACION-001";
  public static final String VALORACION_YA_EXISTE = "VALORACION-002";
  public static final String USUARIO_NO_AUTORIZADO = "VALORACION-003";
  public static final String PUNTUACION_INVALIDA = "VALORACION-004";
  public static final String ERROR_GUARDADO_VALORACION = "VALORACION-005";
  public static final String USUARIO_NO_ENCONTRADO = "VALORACION-006";
  public static final String ENTIDAD_NO_ENCONTRADA = "VALORACION-007";

  private ValoracionException(String message, String codigo) {
    super(message);
    this.codigo = codigo;
  }

  public static ValoracionException valoracionNoEncontrada(Integer valoracionId) {
    return new ValoracionException("Valoración no encontrada con ID: " + valoracionId, VALORACION_NO_ENCONTRADA);
  }

  public static ValoracionException valoracionYaExiste(Integer usuarioId, Integer entidadId) {
    return new ValoracionException("Ya existe una valoración del usuario " + usuarioId + " para la entidad " + entidadId, VALORACION_YA_EXISTE);
  }

  public static ValoracionException usuarioNoAutorizado(Integer usuarioId) {
    return new ValoracionException("El usuario con ID " + usuarioId + " no está autorizado para realizar esta valoración", USUARIO_NO_AUTORIZADO);
  }

  public static ValoracionException puntuacionInvalida(Integer puntuacion) {
    return new ValoracionException("La puntuación " + puntuacion + " es inválida", PUNTUACION_INVALIDA);
  }

  public static ValoracionException errorGuardadoValoracion(String detalle) {
    return new ValoracionException("Error al guardar valoración: " + detalle, ERROR_GUARDADO_VALORACION);
  }

  public static ValoracionException usuarioNoEncontrado(Integer usuarioId) {
    return new ValoracionException("Usuario no encontrado con ID: " + usuarioId, USUARIO_NO_ENCONTRADO);
  }

  public static ValoracionException entidadNoEncontrada(Integer entidadId, String tipoEntidad) {
    return new ValoracionException(tipoEntidad + " no encontrada con ID: " + entidadId, ENTIDAD_NO_ENCONTRADA);
  }
}