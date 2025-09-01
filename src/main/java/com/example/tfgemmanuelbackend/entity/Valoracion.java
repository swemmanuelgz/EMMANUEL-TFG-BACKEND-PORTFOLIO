package com.example.tfgemmanuelbackend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "valoracion", schema = "tfg-emmanuel", indexes = {
        @Index(name = "valoracion_fk_oferta_idx", columnList = "id_oferta"),
        @Index(name = "valoracion_fk_empleador_idx", columnList = "id_empleador"),
        @Index(name = "valoracion_fk_empleado_idx", columnList = "id_empleado"),
        @Index(name = "valoracion_id_user_valorado_idx", columnList = "id_user_valorado")
})
public class Valoracion {
    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "id_oferta", nullable = false)
    private Oferta idOferta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "id_empleador", nullable = false)
    private User idEmpleador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "id_empleado", nullable = false)
    private User idEmpleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "id_user_valorado")
    private User idUserValorado;

    @Column(name = "puntuacion")
    private Integer puntuacion;

    @Column(name = "comentario", length = 250)
    private String comentario;

}