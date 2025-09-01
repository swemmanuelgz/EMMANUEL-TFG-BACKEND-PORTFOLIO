package com.example.tfgemmanuelbackend.controller;

import com.example.tfgemmanuelbackend.dto.CandidaturaDto;
import com.example.tfgemmanuelbackend.entity.Candidatura;
import com.example.tfgemmanuelbackend.entity.Oferta;
import com.example.tfgemmanuelbackend.entity.User;
import com.example.tfgemmanuelbackend.exception.CandidaturaException;
import com.example.tfgemmanuelbackend.exception.UserException;
import com.example.tfgemmanuelbackend.service.CandidaturaServiceImpl;
import com.example.tfgemmanuelbackend.service.OfertaServiceImpl;
import com.example.tfgemmanuelbackend.service.UserServiceImpl;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/candidatura")
@RequiredArgsConstructor
public class CandidaturaController {

    private final Logger logger = Logger.getLogger(getClass().getName());

    private final CandidaturaServiceImpl candidaturaService;
    private final UserServiceImpl userService;
    private final OfertaServiceImpl ofertaService;

    @GetMapping("/all")
    public ResponseEntity<List<Candidatura>> findAll(){

        List<Candidatura> candidaturas = candidaturaService.findAll();

        if (!candidaturas.isEmpty()){
            AnsiColors.successLog(logger,"Candidaturas encontradas: "+candidaturas.size());
            return ResponseEntity.ok().body(candidaturas);
        }
        AnsiColors.infoLog(logger," No hay candidaturas");
        return ResponseEntity.noContent().build();

    }
    @GetMapping
    public ResponseEntity<Page<Candidatura>> listar(Pageable pageable){

        if (!candidaturaService.findAll().isEmpty()){
            AnsiColors.successLog( logger,"Devolviendo: "+pageable.getPageSize()+" elementos por página");
            return ResponseEntity.ok().body(candidaturaService.listar(pageable));
        }
        throw CandidaturaException.bdVacia();
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<Candidatura>> findByUserId(@PathVariable Integer userId,Pageable pageable){
        AnsiColors.infoLog(logger,"Buscando candidaturas para el usuario: "+userId);
        if (!candidaturaService.findByUser_Id(userId,pageable).isEmpty()){
            AnsiColors.successLog( logger," Candidaturas encontradas para el usuario: "+userId);
            return ResponseEntity.ok().body(candidaturaService.findByUser_Id(userId,pageable));
        }
        AnsiColors.errorLog(logger,"El usuario "+userId+" no tiene candidaturas");
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/experiencia/{experiencia}")
    public ResponseEntity<Page<Candidatura>> getCandidaturaByUser_Experiencia(@PathVariable String experiencia,Pageable pageable){
            AnsiColors.infoLog(logger, "Buscando candidaturas con experiencia: "+experiencia);
            if ( !candidaturaService.getCandidaturaByUser_Experiencia( experiencia,pageable).isEmpty()){
                return ResponseEntity.ok().body(candidaturaService.getCandidaturaByUser_Experiencia(experiencia,pageable));
            }
            AnsiColors.errorLog(logger,"No hay candidaturas con experiencia: "+experiencia);
            return ResponseEntity.notFound().build();
    }

    @GetMapping("/oferta/{ofertaId}")
    public ResponseEntity<Page<Candidatura>> findCandidaturaByOferta_Id(@PathVariable Integer ofertaId,
                                                                        @PageableDefault(size = 10) Pageable pageable){
            if (ofertaService.existsById(ofertaId)){
                //si no tiene candidaturas se manda un noContent
                Page<Candidatura> candidaturaPage =candidaturaService.findCandidaturaByOferta_Id(ofertaId, pageable);
                if (!candidaturaPage.isEmpty()){
                    return ResponseEntity.ok().body(candidaturaPage);
                }
               return ResponseEntity.noContent().build();
            }
            return ResponseEntity.notFound().build();
    }
    @GetMapping("{id}")
    public ResponseEntity<Candidatura> findById(@PathVariable String id){

        if (candidaturaService.findById(id).isPresent()){
            AnsiColors.infoLog(logger,"Candidatura con id "+id+" encontrado");
            return ResponseEntity.ok().body(candidaturaService.findById(id).get());
        }
        AnsiColors.errorLog(logger,"Candidatura no encontrada con id: "+id);
        return ResponseEntity.notFound().build();
    }
    @PostMapping("/save")
    public ResponseEntity<Candidatura> saveCandidatura(@RequestParam Integer userId,
                                                       @RequestParam Integer ofertaId){

            User   user = userService.findById(userId)
                    .orElseThrow(() -> CandidaturaException.usuarioNoEncontrado(userId));
            Oferta oferta = ofertaService.findById(ofertaId)
                    .orElseThrow(() -> CandidaturaException.ofertaNoEncontrada(ofertaId));
            //validaciones
            if (user.getRole().equalsIgnoreCase("EMPLOYER")){
                throw  CandidaturaException.empresarioNoPuedePostular(userId);
            }

            if (candidaturaService.existsByUserIdAndOfertaId(userId,ofertaId)){
                throw CandidaturaException.candidaturaDuplicada(userId, ofertaId);
            }
        // Verificar si ya existe una candidatura para este usuario y oferta
        if (candidaturaService.existsByUserIdAndOfertaId(userId, ofertaId)) {
            AnsiColors.errorLog(logger,"Candidatura duplicada en Oferta: "+ofertaId+" UsuarioID: "+userId);
            throw CandidaturaException.candidaturaDuplicada(userId, ofertaId);
        }

        try {
            //ahora creamos la candidatura
            Candidatura candidatura = new Candidatura(oferta,user);

            while (candidaturaService.findById(candidatura.getId()).isPresent()){
                //hacemos un bucle por si existe ya el ID y que se genere otro
                candidatura.setId(UUID.randomUUID().toString());
            }
            //guardamos la candidatura
            AnsiColors.successLog(logger,"Guardando candidatura");
            return ResponseEntity.ok().body(candidaturaService.save(candidatura));
        } catch (Exception e) {
            throw CandidaturaException.errorGuardado(e.getMessage());
        }

    }
    @GetMapping("/exists")
    public ResponseEntity<Boolean> existeCandidatura(@RequestParam Integer userId,
                                                     @RequestParam Integer ofertaId) {
        AnsiColors.infoLog(logger, "Verificando si existe candidatura para usuario: " + userId + " y oferta: " + ofertaId);
        boolean existe = candidaturaService.existsByUserIdAndOfertaId(userId, ofertaId);
        return ResponseEntity.ok(existe);
    }

    //todo: poner un 204 no content en TODOS los deleteMaping
    @DeleteMapping("/delete/{candidaturaID}")
    public ResponseEntity<Candidatura> deleteCandidatura(@PathVariable("candidaturaID") String candidaturaId){

        if (candidaturaService.existsById(candidaturaId)){
             candidaturaService.deleteById(candidaturaId);
             AnsiColors.successLog(logger,"Candidatura eliminada con id: "+candidaturaId);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build(); //usamos no content porque estamos borrando
        }
        throw CandidaturaException.candidaturasNoEncontradas();
    }
    //todo: probar esto
    @PutMapping("/update")
    public ResponseEntity<Candidatura> updateCandidatura(@RequestParam("json") String candidaturaJson ){
        CandidaturaDto candidaturaDto = new CandidaturaDto(candidaturaJson);
        if (candidaturaService.existsById(candidaturaDto.getId())){
            //comprobamos que la candidatura NO HA SIDO ACEPTADA
            if (candidaturaService.findEstadoById(candidaturaDto.getId()).equalsIgnoreCase("ACEPTADA")){
                    throw CandidaturaException.candidaturaYaAceptada(candidaturaDto.getId());
            }
            //Todo: aplicar mas validaciones
            //buscamos su usuario y oferta
            User user = userService.findById(candidaturaDto.getUserId())
                    .orElseThrow(() -> UserException.usuarioNoEncontradoID(candidaturaDto.getUserId()));

            Oferta oferta = ofertaService.getById(candidaturaDto.getOfertaId()).get();
            //cogemos la fecha de la candidatura anterior
            Instant fecha = candidaturaService.findById(candidaturaDto.getId()).get().getFecha();
            //construimos la candidatura con oferta y el usuario
            Candidatura candidatura = candidaturaDto.toCandidatura(user,oferta);
            //actualizamos la fecha de update
            candidatura.setFechaUpdate(Instant.now());
            candidatura.setFecha(fecha);
            //ahora guardamos
            AnsiColors.successLog( logger,"Guardando candidatura");
           return  ResponseEntity.ok().body(candidaturaService.save(candidatura));
        }
        AnsiColors.errorLog(logger,"Candidatura no encontrada con id: "+candidaturaDto.getId());
        throw CandidaturaException.candidaturasNoEncontradas();
    }
    @DeleteMapping("/delete/user/{userId}/candidatura/{candidaturaId}")
    public ResponseEntity<?> deleteCandidaturaByIdAndUserId(@PathVariable String candidaturaId,
                                                          @PathVariable Integer userId) {
        AnsiColors.infoLog(logger, "Intentando eliminar candidatura con id: " + candidaturaId +
                          " del usuario con id: " + userId);

        if (!candidaturaService.existsById(candidaturaId)) {
            AnsiColors.errorLog(logger, "Candidatura no encontrada con id: " + candidaturaId);
            throw CandidaturaException.candidaturasNoEncontradas();
        }

        // Verificar que la candidatura pertenece al usuario antes de eliminarla
        boolean candidaturaExiste = candidaturaService.findById(candidaturaId)
                .map(candidatura -> candidatura.getUser().getId().equals(userId))
                .orElse(false);

        if (!candidaturaExiste) {
            AnsiColors.errorLog(logger, "La candidatura con id: " + candidaturaId +
                              " no pertenece al usuario con id: " + userId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                "La candidatura no pertenece al usuario especificado");
        }

        try {
            candidaturaService.deleteByIdAndUser_Id(candidaturaId, userId);
            AnsiColors.successLog(logger, "Candidatura con id: " + candidaturaId +
                                " eliminada correctamente para el usuario con id: " + userId);
            return ResponseEntity.ok("Candidatura eliminada correctamente");
        } catch (Exception e) {
            AnsiColors.errorLog(logger, "Error al eliminar la candidatura: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al eliminar la candidatura: " + e.getMessage());
        }
    }
}
