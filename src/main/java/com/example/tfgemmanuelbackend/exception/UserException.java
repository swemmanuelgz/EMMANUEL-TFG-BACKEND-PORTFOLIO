package com.example.tfgemmanuelbackend.exception;

import lombok.Getter;

@Getter
public class UserException extends BaseException {
    private String codigo;

    public static final String USUARIO_NO_ENCONTRADO = "USUARIO-001";
    public static final String USUARIO_YA_EXISTE = "USUARIO-002";
    public static final String USERDTO_BAD_FORMAT = "USUARIO-003";
    public static final String USUARIO_PASSWORD_INCORRECTO = "USUARIO-004";

    public UserException(String message, String codigo) {
        super(message);
        this.codigo = codigo;
    }

    public static UserException usuarioNoEncontradoID(Integer userID){
        return new UserException("Usuario no encontrado con ID: "+userID,USUARIO_NO_ENCONTRADO);
    }
    public static UserException usuarioNoEncontradoEmail(String email){
        return new UserException("Usuario no encontrado con email: "+email,USUARIO_NO_ENCONTRADO);
    }
    public static UserException usuarioNoEncontradoEmailPassword(String email,String pass){
        return new UserException("Usuario no encontrado con email: "+email+" Y password: "+pass,USUARIO_NO_ENCONTRADO);
    }
    public static UserException noHayUsuariosEnDB(){
        return new UserException("No hay usuarios en la base de datos aun",USUARIO_NO_ENCONTRADO);
    }

    public static UserException usuarioNoEncontradoTelefono(String telefono){
        return new UserException("Usuario no encontrado con telefono: "+telefono,USUARIO_NO_ENCONTRADO);
    }
    public static UserException jsonInvalido(){
        return new UserException("JSON invalido ",USERDTO_BAD_FORMAT);
    }

    public static UserException usuarioYaExiste(String email,String telefono){
        return new UserException("Usuario ya existe con email o telefono: "+email+" ,"+telefono,USUARIO_YA_EXISTE);
    }
    public static UserException usuarioPasswordIncorrecto(String email){
        return new UserException("Usuario o password incorrecto: "+email,USUARIO_PASSWORD_INCORRECTO);
    }
}
