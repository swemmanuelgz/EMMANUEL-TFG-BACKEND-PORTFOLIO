package com.example.tfgemmanuelbackend.exception;

import lombok.Getter;

@Getter
public class FileDataException extends BaseException {
    private final String codigo;

    // Códigos de error para archivos
    public static final String ARCHIVO_NO_ENCONTRADO = "ARCHIVO-001";
    public static final String ERROR_SUBIDA_ARCHIVO = "ARCHIVO-002";
    public static final String FORMATO_INVALIDO = "ARCHIVO-003";
    public static final String TAMAÑO_EXCEDIDO = "ARCHIVO-004";
    public static final String ERROR_ELIMINAR_ARCHIVO = "ARCHIVO-005";
    public static final String ERROR_DESCARGAR_ARCHIVO = "ARCHIVO-006";
    public static final String ARCHIVO_CORRUPTO = "ARCHIVO-007";

    private FileDataException(String message, String codigo) {
        super(message);
        this.codigo = codigo;
    }

    // Excepciones específicas
    public static FileDataException archivoNoEncontrado(String nombreArchivo) {
        return new FileDataException("Archivo no encontrado: " + nombreArchivo, ARCHIVO_NO_ENCONTRADO);
    }

    public static FileDataException archivoNoEncontradoId(Integer fileId) {
        return new FileDataException("Archivo no encontrado con ID: " + fileId, ARCHIVO_NO_ENCONTRADO);
    }

    public static FileDataException errorSubidaArchivo(String detalle) {
        return new FileDataException("Error al subir archivo: " + detalle, ERROR_SUBIDA_ARCHIVO);
    }

    public static FileDataException formatoInvalido(String formato) {
        return new FileDataException("Formato de archivo inválido: " + formato, FORMATO_INVALIDO);
    }

    public static FileDataException tamañoExcedido(Long tamaño, Long limitePermitido) {
        return new FileDataException("Tamaño de archivo excedido: " + tamaño + " bytes. Límite: " + limitePermitido + " bytes", TAMAÑO_EXCEDIDO);
    }

    public static FileDataException errorEliminarArchivo(String detalle) {
        return new FileDataException("Error al eliminar archivo: " + detalle, ERROR_ELIMINAR_ARCHIVO);
    }

    public static FileDataException errorDescargarArchivo(String detalle) {
        return new FileDataException("Error al descargar archivo: " + detalle, ERROR_DESCARGAR_ARCHIVO);
    }

    public static FileDataException archivoCorrupto(String detalle) {
        return new FileDataException("El archivo está corrupto o dañado: " + detalle, ARCHIVO_CORRUPTO);
    }
}
