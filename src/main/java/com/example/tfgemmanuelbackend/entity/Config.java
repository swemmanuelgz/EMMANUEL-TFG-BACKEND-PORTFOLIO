package com.example.tfgemmanuelbackend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "config", schema = "tfg-emmanuel")
public class Config {
    @Id
    @Column(name = "id_user", nullable = false)
    private Integer id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_user", nullable = false)
    private User user;

    @Column(name = "tema_oscuro")
    private Byte temaOscuro;

    @Column(name = "idioma", length = 45)
    private String idioma;

}