package com.example.tfgemmanuelbackend.controller;

import com.example.tfgemmanuelbackend.entity.Categoria;
import com.example.tfgemmanuelbackend.entity.Subcategoria;
import com.example.tfgemmanuelbackend.service.SubcategoryServiceImpl;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.logging.Logger;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subcategory")
public class SubcategoryController {
    private Logger logger = Logger.getLogger(getClass().getName());
    private final SubcategoryServiceImpl subcategoryService;

    @GetMapping
    public ResponseEntity<List<Subcategoria>> findAll(){
        if (!subcategoryService.findAll().isEmpty()){
          return   ResponseEntity.ok().body(subcategoryService.findAll());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Subcategoria>> getAllByCategoriaId(@PathVariable Integer categoryId){
        if (!subcategoryService.getAllByCategoria_Id(categoryId).isEmpty()){
            AnsiColors.infoLog(logger,"Devolviendo "+subcategoryService.getAllByCategoria_Id(categoryId).size()+" subcategorias");
           return ResponseEntity.ok().body(subcategoryService.getAllByCategoria_Id(categoryId));
        }
        AnsiColors.errorLog(logger,"No se encontraron subcategorias");
        return ResponseEntity.notFound().build();
    }
    @GetMapping("/subcategory/{subcategoryId}")
    public ResponseEntity<Categoria> findCategoriaBySubcategoriaId(@PathVariable Integer subcategoryId){
        if (subcategoryService.existsById(subcategoryId)){
            AnsiColors.successLog(logger ,"Devolviendo categoria de la subcategoria: "+subcategoryId);
            return ResponseEntity.ok().body(subcategoryService.findCategoriaBySubcategoriaId(subcategoryId).get());
        }
        return ResponseEntity.notFound().build();
    }
}
