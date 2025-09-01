package com.example.tfgemmanuelbackend.exception;

import lombok.Getter;

@Getter
public class CategoriaException extends BaseException {
    private final String codigo;

    public static final String CATEGORIA_NO_ENCONTRADA = "CATEGORIA-001";
    public static final String CATEGORIA_YA_EXISTE = "CATEGORIA-002";
    public static final String ERROR_GUARDADO_CATEGORIA = "CATEGORIA-003";
    public static final String SUBCATEGORIA_NO_ENCONTRADA = "CATEGORIA-004";
    public static final String SUBCATEGORIA_YA_EXISTE = "CATEGORIA-005";

    private CategoriaException(String message, String codigo) {
        super(message);
        this.codigo = codigo;
    }

    public static CategoriaException categoriaNoEncontrada(Integer categoriaId) {
        return new CategoriaException("Categoría no encontrada con ID: " + categoriaId, CATEGORIA_NO_ENCONTRADA);
    }

    public static CategoriaException categoriaNoEncontradaNombre(String nombre) {
        return new CategoriaException("Categoría no encontrada con nombre: " + nombre, CATEGORIA_NO_ENCONTRADA);
    }

    public static CategoriaException categoriaYaExiste(String nombre) {
        return new CategoriaException("Ya existe una categoría con el nombre: " + nombre, CATEGORIA_YA_EXISTE);
    }

    public static CategoriaException errorGuardadoCategoria(String detalle) {
        return new CategoriaException("Error al guardar categoría: " + detalle, ERROR_GUARDADO_CATEGORIA);
    }

    public static CategoriaException subcategoriaNoEncontrada(Integer subcategoriaId) {
        return new CategoriaException("Subcategoría no encontrada con ID: " + subcategoriaId, SUBCATEGORIA_NO_ENCONTRADA);
    }

    public static CategoriaException subcategoriaNoEncontradaNombre(String nombre) {
        return new CategoriaException("Subcategoría no encontrada con nombre: " + nombre, SUBCATEGORIA_NO_ENCONTRADA);
    }

    public static CategoriaException subcategoriaYaExiste(String nombre) {
        return new CategoriaException("Ya existe una subcategoría con el nombre: " + nombre, SUBCATEGORIA_YA_EXISTE);
    }
}
