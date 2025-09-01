package com.example.tfgemmanuelbackend.controller;

import com.example.tfgemmanuelbackend.dto.FileDataDto;
import com.example.tfgemmanuelbackend.entity.FileData;
import com.example.tfgemmanuelbackend.entity.Oferta;
import com.example.tfgemmanuelbackend.entity.User;
import com.example.tfgemmanuelbackend.service.FileDataServiceImpl;
import com.example.tfgemmanuelbackend.service.OfertaService;
import com.example.tfgemmanuelbackend.service.UserService;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import java.util.logging.Logger;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/filedata") // http://localhost:8070/api/filedata
@RequiredArgsConstructor
public class FileDataController {

    private Logger logger = Logger.getLogger(FileDataController.class.getName());

    private final FileDataServiceImpl fileDataService;
    private final UserService userService;
    private final OfertaService ofertaService;

    //GET ALL
    @GetMapping
    public ResponseEntity<List<FileDataDto>> findAll() {
        AnsiColors.infoLog(logger, "Ejecutando el controlador de filedata");
        //cogemos los archivos
        List<FileData> fileDataList = fileDataService.findAll();
        if (fileDataList != null && !fileDataList.isEmpty()) {
            List<FileDataDto> dtoList = fileDataList.stream()
                    .map(FileDataDto::new)
                    .collect(Collectors.toList());
            return ResponseEntity.ok().body(dtoList);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    //GET BY OFERTA ID
    @GetMapping("/oferta/{ofertaId}")
    public ResponseEntity<List<FileDataDto>> getByOfertaId(@PathVariable Integer ofertaId) {

        //cogemos los archivos
        List<FileData> fileDataList = fileDataService.getByOfertaId(ofertaId);
        if (fileDataList != null && !fileDataList.isEmpty()) {
            AnsiColors.infoLog(logger, "Oferta: "+ofertaId+" tiene filedatas nª: "+fileDataList.size());
            List<FileDataDto> dtoList = fileDataList.stream()
                    .map(FileDataDto::new)
                    .collect(Collectors.toList());
            return ResponseEntity.ok().body(dtoList);
        } else {
            AnsiColors.errorLog(logger,"La oferta: "+ofertaId+" no tiene fileDatas");
            return ResponseEntity.notFound().build();
        }
    }
        //DOWNLOAD USER FOTO BY USERID
        @GetMapping("/user-profile/{userId}") // http://localhost:8070/api/filedata/user-profile
        public ResponseEntity<byte[]> findProfileImageByUserId(@PathVariable Integer userId) throws IOException {
            //comprobamos si existe el id del usuario
            if (userService.findById(userId).isEmpty()){
                AnsiColors.errorLog(logger,"El id "+userId+" de usuario no existe");
              return ResponseEntity.notFound().build();
            }
            AnsiColors.infoLog(logger,"Descargando imagen de usuario con id: "+userId);
            //comprobamos si tiene foto de perfil o no
            return fileDataService.findProfileImagesByUserId(userId);
        }


        //GET BY ID DOWNLOAD
        //todo: comprimir archivo , borrar metadata etc
        @GetMapping("/download/{id}")
        public ResponseEntity<byte[]> downloadById(@PathVariable Integer id){
            if (!fileDataService.existsById(id)){
                return ResponseEntity.notFound().build();
            }
            try {
                AnsiColors.infoLog(logger, "Descargando archivo con ID: " + id);

                return fileDataService.downloadImageFromFileSystem(id);
            } catch (IOException e) {
                AnsiColors.errorLog(logger, e.getMessage());
                return ResponseEntity.notFound().build();
            }
        }


        @PutMapping("/update")
        public ResponseEntity updateFile(@RequestParam("file")MultipartFile file,
                                                   @RequestParam("fileId") Integer fileId){
            AnsiColors.infoLog(logger,"actualizando imagen con ID: "+fileId);
        //conseguimos el nombre del archivo a partir de su ID
            String fileName = fileDataService.getById(fileId).get().getFileName();
            if (fileName == null) {
                AnsiColors.errorLog(logger,"Archivo no encontrado");
                return ResponseEntity.notFound().build();
            }
            //buscamos el fileData a partir de su ID
           FileData fileData= fileDataService.getById(fileId).get();
            //conseguimos el usuario a partir del fileData
            User user = userService.findById(fileData.getUser().getId()).get();
            //borramos el archivo y comprobamos que esté borrado
        if (!fileDataService.deleteImageFromSystem(fileName)){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al borrar la imagen");
        }
            //TODO: poner mensajes de respuesta 200 created
            //ahora subimos el nuevo dependiendo si es para USERS o OFERTAS
            if (fileData.getFilePath().contains("USERS")){
                return ResponseEntity.ok().body(fileDataService.uploadImageToFileSystem(file,user));
            }else if (fileData.getFilePath().contains("OFERTAS")){
                Oferta oferta = fileDataService.getOfertaByFileDataId(fileId).get() ;
                return ResponseEntity.ok().body(fileDataService.uploadImageToFileSystem(file,oferta));
            }else {
                //todo: meter servicio de archivos en mensajes(cuando se haga)
                return null;
            }

        }


    }
