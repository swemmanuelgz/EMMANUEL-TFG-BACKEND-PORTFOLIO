package com.example.tfgemmanuelbackend.controller;

import com.example.tfgemmanuelbackend.dto.OfertaDto;
import com.example.tfgemmanuelbackend.entity.*;
import com.example.tfgemmanuelbackend.exception.CandidaturaException;
import com.example.tfgemmanuelbackend.exception.OfertaException;
import com.example.tfgemmanuelbackend.repository.OfertaRepository;
import com.example.tfgemmanuelbackend.security.JwtUserDetails;
import com.example.tfgemmanuelbackend.service.*;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.Param;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.management.relation.InvalidRoleInfoException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/oferta") // http://localhost:8070/api/oferta
@RequiredArgsConstructor
public class OfertaController {

    private Logger logger = Logger.getLogger(getClass().getName());

    private final OfertaServiceImpl ofertaService;

    private final UserServiceImpl userService;

    private final FileDataServiceImpl fileDataService;

    private final CategoryServiceImpl categoryService;
    private final SubcategoryServiceImpl subcategoryService;
    //TODO: cambias .isPresent() por ExistsBYId etc
    @GetMapping("/all")
    public ResponseEntity<List<Oferta>> findAll() {
        AnsiColors.infoLog(logger,"Ejecutando el controlador de ofertas, hay: "+ofertaService.countAlLBy());
        if (!ofertaService.findAll().isEmpty()) {
            return ResponseEntity.ok(ofertaService.findAll());
        }
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping
    public ResponseEntity<Page<Oferta>> listarOfertas(
            @PageableDefault(size = 10,sort = "fechaCreacion",direction = Sort.Direction.DESC)
            Pageable pageable){

        if (!ofertaService.findAll().isEmpty()){
            AnsiColors.successLog(logger,"Devolviendo: "+pageable.getPageSize()+" paginas");
            return ResponseEntity.ok().body(ofertaService.listar(pageable));
        }
        return ResponseEntity.noContent().build();
    }
    //GET by id
    @GetMapping("/{id}")
    public ResponseEntity<Oferta> findById(@PathVariable int id) {
        AnsiColors.infoLog(logger,"Consiguiendo oferta por id "+id);

        if (!ofertaService.getById(id).isEmpty()) {
            return ResponseEntity.ok(ofertaService.getById(id).get());
        }
        AnsiColors.errorLog(logger,"Oferta no encontrada con id: "+id);
        return ResponseEntity.noContent().build();
    }
    //todo: HACER CRITERIA QUERY
    @GetMapping("/search")
    public ResponseEntity<Page<Oferta>> searchProducts(@RequestParam Map<String,Object> criteria,
                                                       @PageableDefault(size = 10) Pageable pageable){
        AnsiColors.infoLog(logger, "Buscando ofertas con criterios: " + criteria);

        Page<Oferta> ofertas = ofertaService.findByCriteria(criteria, pageable);

        if (ofertas.isEmpty()) {
            AnsiColors.infoLog(logger, "No se encontraron ofertas con los criterios especificados");
            return ResponseEntity.noContent().build();
        }

        AnsiColors.successLog(logger, "Se encontraron " + ofertas.getTotalElements() + " ofertas");
        return ResponseEntity.ok(ofertas);

    }
    //GET by tituloContainsIgnoreCase
    @GetMapping("/titulo/{titulo}")
    public ResponseEntity<Page<Oferta>> findByTituloContainsIgnoreCase(@PathVariable String titulo,Pageable pageable) {
        AnsiColors.infoLog(logger,"Consiguiendo oferta por titulo "+titulo);

        if (!ofertaService.getByTituloContainsIgnoreCase(titulo,pageable).isEmpty()) {
            AnsiColors.infoLog(logger,"Devolviendo "+pageable.getPageSize()+" ofertas");
            return ResponseEntity.ok(ofertaService.getByTituloContainsIgnoreCase(titulo,pageable));
        }
        AnsiColors.errorLog(logger,"No se han encontrado ofertas con el titulo: "+titulo);
        throw OfertaException.tituloNoEncontrado(titulo);
    }
    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<Page<Oferta>> findBySubcategoria_Categoria_Id(@PathVariable Integer categoriaId,Pageable pageable){

        return ResponseEntity.ok(ofertaService.findBySubcategoria_Categoria_Id(categoriaId, pageable));
    }

    //GET by idCreador
    @GetMapping("/idCreador/{idCreador}")
    public ResponseEntity<Page<Oferta>> getByIdCreador(@PathVariable int idCreador,Pageable pageable) {
        AnsiColors.infoLog(logger,"Consiguiendo oferta por idCreador "+idCreador);

        if (!ofertaService.getByIdCreador(idCreador,pageable).isEmpty()) {
            return ResponseEntity.ok(ofertaService.getByIdCreador(idCreador,pageable));
        }
        AnsiColors.errorLog(logger,"No se han encontrado ofertas con el idCreador: "+idCreador);
       throw  OfertaException.usuarioNoEncontrado(idCreador);
    }

    //Save OfertaDto
    @PostMapping("/save/no-image")
    public ResponseEntity<Oferta> saveOferta(@RequestBody OfertaDto ofertaDto) {
        User user = userService.findById(ofertaDto.getIdCreador())
                .orElseThrow(() ->  OfertaException.usuarioNoEncontrado(ofertaDto.getIdCreador()));

        //validamos el rol del creador
        if ("EMPLOYER".equalsIgnoreCase(user.getRole())){
            throw OfertaException.rolInvalido(user.getRole());
        }

        AnsiColors.infoLog(logger,"Guardando oferta "+ofertaDto.getTitulo());

        Oferta oferta = ofertaDto.toOferta(user);
        return ResponseEntity.ok(ofertaService.saveOferta(oferta));
    }
    //Save OfertaDto
   // @PreAuthorize("#ofertaDto.idCreador == principal.claims['id']") //verificamos que el id del usuario autenticado sea el del creador de la oferta
    @PostMapping("/save")
    public ResponseEntity<Oferta> saveOferta(@RequestParam("json") String ofertaDtoJson ,
                                             @RequestParam(value = "file",required = false) MultipartFile file) throws InvalidRoleInfoException {

        //todo:refactor , usar consturctor con json
        ObjectMapper mapper = new ObjectMapper();
        OfertaDto ofertaDto;


        try {
            //pasamos el json a ofertaDto
            ofertaDto = mapper.readValue(ofertaDtoJson,OfertaDto.class);
        } catch (Exception e) {
            throw OfertaException.jsonInvalido(e.getMessage());
        }

        // Obtener usuario autenticado por su email
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object principal = auth.getPrincipal();

        String userEmail = ((JwtUserDetails) principal).getEmail();
        AnsiColors.infoLog(logger,"Email: "+userEmail);
        User user = userService.findByEmail(userEmail)
                .orElseThrow(() -> OfertaException.usuarioNoEncontrado(ofertaDto.getIdCreador()));

        // Validar que el usuario autenticado sea el mismo que intenta crear la oferta
        if (!ofertaDto.getIdCreador().equals(user.getId())) {
            throw new AccessDeniedException("No tienes permiso para crear ofertas con este ID de creador");
        }

        //validamos el rol del creador
        if (!"EMPLOYER".equalsIgnoreCase(user.getRole())){
            throw OfertaException.rolInvalido(user.getRole());
        }
        //cogemos la categoria
        //Categoria categoria = categoryService.findById(ofertaDto.getCategoria()).get();
        Subcategoria subcategoria = subcategoryService.findById(ofertaDto.getSubcategoria()).get();
        //le colocamos la subcategoria a la categoria
        //todo: hacer refactor para que la oferta pertenezca a una subcategoria IMPORTANTE
        Oferta oferta = new Oferta();
        oferta.setSubcategoria(subcategoria);
        ofertaDto.setSubcategoriaEntity(subcategoria); //por si se guarda con imagen la oferta
        //si tiene imagen usamos un método y si no el otro
        if(file != null && !file.isEmpty()){

            oferta =ofertaService.saveOferta(file,ofertaDto);
        }else {
            oferta = ofertaDto.toOferta(user);
            oferta = ofertaService.saveOferta(oferta);
            AnsiColors.successLog(logger,"Oferta guardada: "+oferta.getTitulo());
        }

        return ResponseEntity.ok().body(oferta);

    }
    @DeleteMapping("/delete/{ofertaId}")
    @Transactional
    //@PreAuthorize("authentication.principal.id == #id") //solo el usuario auth puede acceder
    public ResponseEntity<?> deleteOferta(@PathVariable int ofertaId) {
        //cogemos la oferta
        Oferta oferta = ofertaService.getById(ofertaId).orElseThrow(() -> OfertaException.ofertaNoEncontrada(ofertaId));
        try {
            List<FileData> fileDataList =fileDataService.getByOferta(oferta);

            //borramos su imagen si existe
            if (!fileDataList.isEmpty()){
                for (FileData fileData : fileDataList){
                    fileDataService.deleteFileData(fileData.getId());
                    fileDataService.deleteImageFromSystem(fileData.getFileName());

                }
            }

            ofertaService.deleteOferta(ofertaId);
            AnsiColors.successLog(logger,"Oferta "+oferta.getTitulo()+" borrada con éxito!");
            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            AnsiColors.errorLog(logger,"Error eliminando oferta: "+e.getMessage());
            throw new RuntimeException(e);
        }
    }
    //SAVE oferta LIST
    @PostMapping("/save/list")
    public ResponseEntity<List<Oferta>> saveOfertaList(@RequestBody List<OfertaDto> ofertaDtos){
        List<Oferta> ofertas = new ArrayList<>();
        
        for (OfertaDto ofertaDto : ofertaDtos){
            User user = userService.findById(ofertaDto.getIdCreador()).get();
            ofertas.add(ofertaDto.toOferta(user));
            AnsiColors.infoLog(logger,"Oferta añadida: "+ofertaDto.getTitulo());
        }
       return ResponseEntity.ok().body(ofertaService.saveAll(ofertas));
    }
    //UPDATE
    //todo: refarctor y usar Q
    @PutMapping("/update")
    public ResponseEntity<Oferta> updateOferta(@RequestParam("json")String ofertaJson,
                                             @RequestParam(value = "file",required = false) MultipartFile file) {
        OfertaDto ofertaDto = new OfertaDto(ofertaJson);
        User user;

        //TODO: poner early return en los métodos
        if (userService.existsById(ofertaDto.getIdCreador())){
            user = userService.get(ofertaDto.getIdCreador()).get();
        } else {
            throw CandidaturaException.usuarioNoEncontrado(ofertaDto.getIdCreador());

        }
        Oferta oferta = ofertaDto.toOferta(user);
        AnsiColors.infoLog(logger,"oferta id: "+oferta.getIdCreador().getId());

        if (!ofertaService.existsById(oferta.getId())){
            AnsiColors.errorLog(logger,"el id de la oferta no existe");
            throw OfertaException.ofertaNoEncontrada(ofertaDto.getId());
        }
        //colocamos la subcategoria
        AnsiColors.infoLog(logger,"Subcategoria ID: "+ofertaDto.getSubcategoria());
        Subcategoria subcategoria= subcategoryService.findById(ofertaDto.getSubcategoria()).get();
        oferta.setSubcategoria(subcategoria);

        AnsiColors.infoLog(logger,"Actualizando oferta "+oferta.getTitulo());
        //todo: probar que actualice la fecha y que la cree

        oferta.updateFecha(); //ponemos la fecha actual de actualización
        if (file != null && !file.isEmpty()){
            return ResponseEntity.ok(ofertaService.saveOferta(file,oferta));
        }
        return ResponseEntity.ok(ofertaService.saveOferta(oferta));
    }

    @PostMapping("/visitas/{ofertaId}")
    public ResponseEntity<?> incrementarVisitas(@PathVariable Integer ofertaId){
        if (ofertaService.existsById(ofertaId)) {
            ofertaService.incrementarVisitas(ofertaId);
            //AnsiColors.successLog(logger,"Visita incrementada en oferta: "+ofertaId);
           return ResponseEntity.ok().build();
        }
        throw OfertaException.ofertaNoEncontrada(ofertaId);
    }
}
