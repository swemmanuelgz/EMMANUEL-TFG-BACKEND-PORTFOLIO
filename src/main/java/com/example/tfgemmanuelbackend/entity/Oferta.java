package com.example.tfgemmanuelbackend.entity;

import com.example.tfgemmanuelbackend.dto.OfertaDto;
import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.http.ResponseEntity;

import java.time.Instant;

@Getter
@Setter
@Entity
@NoArgsConstructor
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "id"
)
@Table(name = "oferta", schema = "tfg-emmanuel", indexes = {
        @Index(name = "fk_oferta_id_idx", columnList = "id_creador")
})
public class Oferta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //Autoincremental
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_creador", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) //Hay que ignorar estas propiedades para que no se genere un error al serializar el objeto
    @JsonIdentityReference(alwaysAsId = true) //Siempre se serializa como un id
    private User idCreador;

    @Column(name = "titulo", length = 100)
    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "subcategoria_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JsonIdentityReference(alwaysAsId = true)
    private Subcategoria subcategoria;

    @Lob
    @Column(name = "descripcion",columnDefinition = "LONGTEXT")
    private String descripcion;

    @Column(name = "salario")
    private Integer salario;

    @Column(name = "jornada", length = 45)
    private String jornada;

    @Column(name = "ubicacion", length = 45)
    private String ubicacion;


    //todo : hacer entity empresa y hacer relación

    @Column(name = "valoracion")
    private Integer valoracion;

    @Column(name = "visitas")
    private Long visitas;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_update")
    private Instant fechaUpdate;




    public void updateFecha(){
        this.fechaUpdate = Instant.now();
    }

}