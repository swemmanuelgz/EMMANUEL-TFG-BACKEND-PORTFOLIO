package com.example.tfgemmanuelbackend.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "id"
)
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //Autoincremental
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nombre",nullable = false,unique = true)
    String nombre;


    @OneToMany(mappedBy = "categoria",cascade = CascadeType.ALL,orphanRemoval = true)
    @JsonIgnore
    private List<Subcategoria> subcategorias = new ArrayList<>();


}