package com.example.tfgemmanuelbackend.entity;

import com.example.tfgemmanuelbackend.dto.UserDto;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter

@Entity
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "id") //Para evitar problemas de referencia circular
@JsonIgnoreProperties({"fileDataList","hibernateLazyInitializer","handler"})
@NoArgsConstructor
@Table(name = "user", schema = "tfg-emmanuel")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ColumnDefault("'USER'")
    @Column(name = "role", length = 45)
    @Pattern(regexp = "USER|EMPLOYER", message = "El rol debe ser USER o EMPLOYER")
    private String role;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(name = "nombre", length = 45 ,nullable = false)
    private String nombre;

    @Column(name = "apellido1", length = 45)
    private String apellido1;

    @Column(name = "apellido2", length = 45)
    private String apellido2;

    @Email(message = "El formato del email no es válido")
    @NotBlank(message = "El email es obligatorio")
    @Column(name = "email", length = 45,unique = true)
    private String email;

    @Pattern(regexp = "^\\d{9,15}$", message = "El teléfono debe contener entre 9 y 15 dígitos")
    @NotBlank(message = "El teléfono es obligatorio")
    @Column(name = "telefono", length = 45,unique = true) //TODO: hacer claves unicas en BD
    private String telefono;

    // Para el password (al menos 8 caracteres, debe incluir número y letra)
    //@Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$",
      //      message = "La contraseña debe tener al menos 8 caracteres y contener al menos una letra y un número")
    @NotBlank(message = "La contraseña es obligatoria")
    @Column(name = "password", length = 100)
    private String password;


    @Column(name = "edad")
    private Integer edad;

    @Column(name = "sexo", length = 45)
    private String sexo;

    @Column(name = "valoracion")
    private Integer valoracion;

  //  @Column(name = "image_url", length = 100)
   // private String imageUrl;

    @OneToMany(mappedBy = "user",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<FileData> fileDataList = new ArrayList<>();

    @Column(name = "situacion_laboral", length = 45)
    private String situacionLaboral;

    @Lob
    @Column(name = "estudios")
    private String estudios;

    @Column(name = "nacionalidad", length = 45)
    private String nacionalidad;

    @Column(name = "direccion", length = 100)
    private String direccion;

    @Lob
    @Column(name = "experiencia")
    private String experiencia;

    //UserDto to User
    public User(UserDto userDto){
        this.role = userDto.getRole();
        this.nombre = userDto.getNombre();
        this.apellido1 = userDto.getApellido1();
        this.apellido2 = userDto.getApellido2();
        this.email = userDto.getEmail();
        this.telefono = userDto.getTelefono();
        this.password = userDto.getPassword();
        this.edad = userDto.getEdad();
        this.sexo = userDto.getSexo();
        this.valoracion = userDto.getValoracion();
        this.situacionLaboral = userDto.getSituacionLaboral();
        this.estudios = userDto.getEstudios();
        this.nacionalidad = userDto.getNacionalidad();
        this.direccion = userDto.getDireccion();
        this.experiencia = userDto.getExperiencia();
    }

    @Transient
    private boolean isEdadValid() {
        // Si es EMPLOYER, edad puede ser null
        if ("EMPLOYER".equals(role)) {
            return true;
        }
        // Si es USER, edad debe estar entre 16 y 100
        return edad != null && edad >= 16 && edad <= 100;
    }

    @AssertTrue(message = "La edad debe estar entre 16 y 100 años para usuarios normales")
    public boolean getEdadValid() {
        return isEdadValid();
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", role='" + role + '\'' +
                ", nombre='" + nombre + '\'' +
                ", apellido1='" + apellido1 + '\'' +
                ", apellido2='" + apellido2 + '\'' +
                ", email='" + email + '\'' +
                ", telefono='" + telefono + '\'' +
                ", password='" + password + '\'' +
                ", edad=" + edad +
                ", sexo='" + sexo + '\'' +
                ", valoracion=" + valoracion +
                ", situacionLaboral='" + situacionLaboral + '\'' +
                ", estudios='" + estudios + '\'' +
                ", nacionalidad='" + nacionalidad + '\'' +
                ", direccion='" + direccion + '\'' +
                ", experiencia='" + experiencia + '\'' +
                '}';
    }
}