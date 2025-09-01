package com.example.tfgemmanuelbackend.controller;

import com.example.tfgemmanuelbackend.entity.Categoria;
import com.example.tfgemmanuelbackend.service.CategoryServiceImpl;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {
    private final Logger logger = Logger.getLogger(getClass().getName());
    private final CategoryServiceImpl categoryService;

    @GetMapping
    public ResponseEntity<List<Categoria>> findAll(){
        AnsiColors.infoLog(logger,"Ejecutando controllador de categorias");
        if (categoryService.findAll() != null ){
            AnsiColors.successLog(logger,"Devolviendo TODAS las categorias");
            return ResponseEntity.ok(categoryService.findAll());
        }else {
            AnsiColors.errorLog(logger,"No hay categorias todavia");
            return ResponseEntity.notFound().build();
        }
    }
    //endpoint para page de todas las categorias
    @GetMapping("/page")
    public ResponseEntity<Page<Categoria>> listarCategorias(Pageable pageable) {
        AnsiColors.infoLog(logger, "Listando categorias con paginación");
        Page<Categoria> categorias = categoryService.listar(pageable);
        if (categorias.hasContent()) {
            AnsiColors.successLog(logger, "Devolviendo pagina de categorias");
            return ResponseEntity.ok(categorias);
        } else {
            AnsiColors.errorLog(logger, "No hay categorias para mostrar en esta pagina");
            return ResponseEntity.noContent().build();
        }
    }
}
