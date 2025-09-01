package com.example.tfgemmanuelbackend.controller;

import com.example.tfgemmanuelbackend.dto.UserDto;
import com.example.tfgemmanuelbackend.entity.User;
import com.example.tfgemmanuelbackend.exception.UserException;
import com.example.tfgemmanuelbackend.security.JwtProvider;
import com.example.tfgemmanuelbackend.service.FileDataServiceImpl;
import com.example.tfgemmanuelbackend.service.UserServiceImpl;
import com.example.tfgemmanuelbackend.utils.AnsiColors;

import java.util.*;
import java.util.logging.Logger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/api/user") // http://localhost:8070/api/user
@RequiredArgsConstructor
public class UserController {

    private final Logger logger = Logger.getLogger(UserController.class.getName());

    private final UserServiceImpl userService;
    private final FileDataServiceImpl fileDataService;


    @GetMapping
    public ResponseEntity<List<User>> findAll() {
        AnsiColors.infoLog(logger,"Ejecutando el controlador de usuarios");

        if (userService.findAll() != null) {
            return ResponseEntity.ok().body(userService.findAll());
        } else {
            AnsiColors.errorLog( logger,"No se han encontrado usuarios");
            throw UserException.noHayUsuariosEnDB();
        }
    }

    //GET by id
    @GetMapping("/{id}")
    public ResponseEntity<User> findById(@PathVariable int id) {
        AnsiColors.infoLog(logger,"Consiguiendo usuario por id "+id);

        if (userService.get(id).isPresent()) {
            return ResponseEntity.ok().body(userService.get(id).get());
        }else {
            throw UserException.usuarioNoEncontradoID(id);
        }
    }
    //GET by email
    @GetMapping("/email/{email}")
    public ResponseEntity<User> findByEmail(@PathVariable String email) {

        AnsiColors.infoLog(logger,"Consiguiendo usuario por email "+email);
        User user = userService.findByEmail(email)
                .orElseThrow(() -> UserException.usuarioNoEncontradoEmail(email));

            //TODO: validar respuestas con un orElseThrow
            return ResponseEntity.ok().body(user);

    }
    //TODO: IMPLEMENTAR tambein conseguir el usuario por numero de telefono

    //GET by email y password
    @GetMapping("/email/{email}/password/{password}")
    public ResponseEntity<User> findByEmailAndPassword(@PathVariable String email, @PathVariable String password) {
        AnsiColors.infoLog(logger,"Consiguiendo usuario por email y password "+email );

         User user  = userService.findByEmailAndPassword(email, password)
                 .orElseThrow(() -> UserException.usuarioNoEncontradoEmailPassword(email, password));

            AnsiColors.errorLog(logger,"Usuario encontrado con email: "+email);
            return ResponseEntity.ok().body(user);

    }



    //SAVE LIST OF USERS
    @PostMapping("/save/no-image/list")
    public ResponseEntity<List<User>> saveUserList(@RequestBody List<UserDto> userList) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        //recorremos la lista con un stream y encriptamos las contraseña
        userList.stream().forEach(userDto -> {
            userDto.setPassword(encoder.encode(userDto.getPassword()));
        });

        List<User> listaUsuarios = userList.stream().map(userDto -> {
            return new User(userDto);
        }).toList();

        List<User> newList = new ArrayList<>();
        String email,telefono;

        for (User user : listaUsuarios){
            email = user.getEmail();
            telefono = user.getTelefono();

            if (userService.existsByEmailOrTelefono(email,telefono)){
                AnsiColors.errorLog(logger,"usuario ya existe: "+email );
               return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }else {
                newList.add(user);
            }
        }
        return  ResponseEntity.ok().body(userService.saveUserList(newList));
    }

    //UPDATE
    @PutMapping("/update/{userId}")
    @Transactional
    @PreAuthorize("authentication.principal.id == #userId") //solo el usuario auth puede acceder
    public ResponseEntity<User> updateUser(@RequestParam("json") String userJson,
                                           @PathVariable Integer userId,
                                           @RequestParam(value = "file" ,required = false) MultipartFile file) throws JsonProcessingException {

        //verificamos que existe el usuario
        if (!userService.existsById(userId)){
            throw UserException.usuarioNoEncontradoID(userId);
        }
        ObjectMapper mapper = new ObjectMapper();
        User user = mapper.readValue(userJson,User.class);

        User oldUser = userService.get(userId)
                .orElseThrow(() -> UserException.usuarioNoEncontradoID(userId));
        //ponemos su contraseña anterior cifrada
        user.setPassword(oldUser.getPassword());
        //todo: mandar userJson y una imagen opcional por si se quiere cambiar la foto
       AnsiColors.infoLog( logger,"Actualizando usuario por id "+user.getId());
       //si hay imagen se actualiza la imagen
        if (file != null && !file.isEmpty()){
            AnsiColors.successLog(logger,"Usuario actualizado con foto cambiada: "+user.getEmail());
             user =userService.updateUser(user);
            fileDataService.uploadImageToFileSystem(file,user);

            return ResponseEntity.ok(user);
        }
        AnsiColors.successLog(logger,"Usuario actualizado: "+user.toString());
        //le ponemos su antiguo filedata ya que no se ha modificado
        user.setFileDataList(oldUser.getFileDataList());
       return ResponseEntity.ok(userService.updateUser(user));
    }

    //DELETE
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("authentication.principal.id == #id") //todo: examinar esta anotacion
    public ResponseEntity<?> deleteUser(@PathVariable int id) {
        //cogemos el usuario
        Optional<User> user = userService.findById(id);

        if (user.isPresent()) {
            AnsiColors.infoLog( logger,"Borrando usuario por id " + id);
            userService.deleteUser(id);
            return ResponseEntity.ok().body("Usuario eliminado correctamente");
        } else {
            AnsiColors.errorLog(logger,"No se ha encontrado el usuario con id: "+id);
            throw UserException.usuarioNoEncontradoID(id);
        }
    }
}
