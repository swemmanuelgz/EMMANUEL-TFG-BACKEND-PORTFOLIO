package com.example.tfgemmanuelbackend.dto;

import com.example.tfgemmanuelbackend.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserDto {
    //private Integer id; no lleva id porque se genera automaticamente
    private String role;
    private String nombre;
    private String apellido1;
    private String apellido2;
    private String email;
    private String telefono;
    private String password;
    private Integer edad;
    private String sexo;
    private Integer valoracion;
    private String imageUrl;
    private String situacionLaboral;
    private String estudios;
    private String nacionalidad;
    private String direccion;
    private String experiencia;

    //User to UserDto
    public UserDto(User user){

        this.role = user.getRole();
        this.nombre = user.getNombre();
        this.apellido1 = user.getApellido1();
        this.apellido2 = user.getApellido2();
        this.email = user.getEmail();
        this.telefono = user.getTelefono();
        this.password = user.getPassword();
        this.edad = user.getEdad();
        this.sexo = user.getSexo();
        this.valoracion = user.getValoracion();
        this.situacionLaboral = user.getSituacionLaboral();
        this.estudios = user.getEstudios();
        this.nacionalidad = user.getNacionalidad();
        this.direccion = user.getDireccion();
        this.experiencia = user.getExperiencia();
    }


}