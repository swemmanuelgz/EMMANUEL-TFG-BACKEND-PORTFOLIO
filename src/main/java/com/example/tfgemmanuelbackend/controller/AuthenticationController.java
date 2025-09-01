package com.example.tfgemmanuelbackend.controller;

import com.example.tfgemmanuelbackend.dto.TokenRefreshRequest;
import com.example.tfgemmanuelbackend.dto.TokenRefreshResponse;
import com.example.tfgemmanuelbackend.dto.UserDto;
import com.example.tfgemmanuelbackend.entity.User;
import com.example.tfgemmanuelbackend.exception.UserException;
import com.example.tfgemmanuelbackend.security.JwtProvider;
import com.example.tfgemmanuelbackend.service.FileDataServiceImpl;
import com.example.tfgemmanuelbackend.service.UserServiceImpl;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    //todo: acabar esta clase , migrar el login aqui
    //todo: meter refresh de JWT con rotación
    private final Logger logger = Logger.getLogger(UserController.class.getName());

    private final JwtProvider jwtProvider;
    private final UserServiceImpl userService;
    private final FileDataServiceImpl fileDataService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam("username") String username,
                                   @RequestParam("password") String password){

            User user = userService.getByEmailOrTelefono(username,username)
                    .orElseThrow(() -> UserException.usuarioNoEncontradoEmail(username));
            AnsiColors.infoLog(logger,"Usuario encontrado con email: "+user.getEmail()+" y teleofono: "+user.getTelefono());
            //encoder de bcrypt
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            //hacemos un decode de la contraseña

            if (!encoder.matches(password,user.getPassword())){
                AnsiColors.errorLog(logger,"Contraseña incorrecta para usuario: "+ username);
                throw UserException.usuarioPasswordIncorrecto(username);
            }
            //token de acceso
            String AccessToken = jwtProvider.generateToken(user);
            //token de refresh
            String refreshToken = jwtProvider.generateRefreshToken(user);

            //mandamos ambos tokens en el Map
            Map<String,Object> response = new HashMap<>();
            response.put("accessToken",AccessToken);
            response.put("refreshToken",refreshToken);
            response.put("user",user);

            AnsiColors.successLog(logger,"Login realizado con éxito para: "+ username);
            return ResponseEntity.ok(response); //<- aquí enviamos el token generado

    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody TokenRefreshRequest request){
        AnsiColors.infoLog(logger,"Procesando solicitud de refreshToken");

        String requestRefreshToken = request.getRefreshToken();

        //primero validamos el refreshToken
        if (!jwtProvider.validateToken(requestRefreshToken)){
            return ResponseEntity.badRequest().body("Refresh token no válido o expirado");
        }
        //verificamos que sea refresh
        Claims claims = jwtProvider.getClaims(requestRefreshToken);
        // Verificamos que sea refresh token de forma segura
        Object tokenType = claims.get("tokenType");

        if (tokenType==null || !tokenType.equals("refresh")){
            return ResponseEntity.badRequest().body("Token no es un refresh token válido");
        }
        //ahora generamos el token apartir del email extraido
        String email = jwtProvider.getEmailFromToken(requestRefreshToken);
        User user = userService.findByEmail(email)
                .orElseThrow(() -> UserException.usuarioNoEncontradoEmail(email));
        //nuevos tokens
        String newAccessToken = jwtProvider.generateToken(user);
        String newRefreshToken = jwtProvider.generateRefreshToken(user);

        AnsiColors.successLog(logger,"Tokens generados y actualizados para el usuario con email: "+user.getEmail());
        return ResponseEntity.ok(new TokenRefreshResponse(newAccessToken,newRefreshToken));
    }
    @PostMapping("/change-password")
    public ResponseEntity<User> changePassword(@RequestParam("userId") Integer userId,
                                               @RequestParam("oldPassword") String oldPassword,
                                               @RequestParam("newPassword") String newPassword ){

        User user = userService.get(userId)
                .orElseThrow(() -> UserException.usuarioNoEncontradoID(userId));
        //si la contraseña antigua y la nueva coinciden se cambia la contraseña
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (encoder.matches(oldPassword,user.getPassword())){
            //encriptamos la nueva contarseña y guardamos el usuario
            user.setPassword(encoder.encode(newPassword));
            User userUpdated = userService.updateUser(user);
            AnsiColors.successLog(logger,"Usuario actualizado ");
            return ResponseEntity.ok(userUpdated);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    //SIGNUP
    @PostMapping("/signup")
    public ResponseEntity<?> saveUser(@RequestParam("json") String userDtoJson,
                                         @RequestParam(name = "file",required = false) MultipartFile file ) {
        //TODO:hacer refactor cuando incluyamos sesiones y JWT
        ObjectMapper mapper = new ObjectMapper();
        UserDto userDto;
        try {
            userDto = mapper.readValue(userDtoJson, UserDto.class);
        } catch (Exception e) {
            throw UserException.jsonInvalido();
        }

        //contraseña sin cifrar para hacer login
        String noEncodedPassWord = userDto.getPassword();

        //comprobamos que no exista el usuario en la base de datos
        //con su correo o numero de telefono
        if (!userService.existsByEmailOrTelefono(userDto.getEmail(),
                userDto.getTelefono())){

            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            userDto.setPassword(encoder.encode(userDto.getPassword()));

            AnsiColors.infoLog( logger,"Guardando usuario "+userDto.getNombre());
            //lo convierto a user , lo guarda y devuelve el usuario creado
            User userNew = userService.saveUser(new User(userDto));
            //guardamos la imagen si no es nula y vacía
            if (file != null && !file.isEmpty()) {

                fileDataService.uploadImageToFileSystem(file,userNew);
            }

            return login(userNew.getEmail(),noEncodedPassWord);
        }
        //si ya existe el usuario mandamos error 409 de conflicto
        throw UserException.usuarioYaExiste(userDto.getEmail(),userDto.getTelefono());
    }
    //SIGNUP NO IMAGE
    @PostMapping("/signup/no-image")
    public ResponseEntity<?> saveUser(@RequestBody UserDto userDto) {
        //contraseña sin cifrar para hacer login
        String noEncodedPassWord = userDto.getPassword();
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        userDto.setPassword(encoder.encode(userDto.getPassword()));
        //lo convierto a user
        User userNew = new User(userDto);
        if (!userService.existsByEmailOrTelefono(userNew.getEmail(),
                userNew.getTelefono())){
            AnsiColors.successLog( logger,"Guardando usuario "+userDto.getNombre());
            userService.saveUser(userNew);

            AnsiColors.infoLog(logger,"Hacinedo login para el usuario: "+userNew.getEmail());
            return login(userNew.getEmail(),noEncodedPassWord);
        }

        //devolvemos un CONFLICt porque el usuario ya existe
        AnsiColors.errorLog(logger,"El usuario ya existe: "+userNew.getEmail());
        throw UserException.usuarioYaExiste(userDto.getEmail(),userDto.getTelefono());
    }
}
