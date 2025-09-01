package com.example.tfgemmanuelbackend.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "candidaturas",
        schema = "tfg-emmanuel",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_candidatura_oferta_usuario",
                columnNames = {"id_oferta","id_usuario"}
        )
    )
public class Candidatura {
    @Id
    @Column(name = "id" , nullable = false,length = 100)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "id_oferta", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) //Hay que ignorar estas propiedades para que no se genere un error al serializar el objeto
    @JsonIdentityReference(alwaysAsId = true)
    private Oferta oferta;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "id_usuario",nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) //Hay que ignorar estas propiedades para que no se genere un error al serializar el objeto
    @JsonIdentityReference(alwaysAsId = true)
    private User user;

    @Column(name = "fecha",nullable = false)
    private Instant fecha = Instant.now();

    @Column(name = "visto" ,nullable = false)
    private Boolean visto = false;

    @Column(name = "estado",length = 45,nullable = false)
    @ColumnDefault("'PENDIENTE'")
    @Pattern(
            regexp = "^(ACEPTADA|RECHAZADA|PENDIENTE|VISTA)$",
            message = "El estado debe ser ACEPTADA, RECHAZADA, PENDIENTE o VISTA"
    )
    private String estado = "PENDIENTE";

    @Column(name = "fecha_visto")
    private Instant fechaVisto;

    @Column(name = "fecha_update")
    private Instant fechaUpdate;

    //constructor en base al usuario y la oferta
    public Candidatura(Oferta oferta,User user){
        this.id = UUID.randomUUID().toString();
        this.oferta = oferta;
        this.user = user;
       // this.fecha = Instant.now();
      //  this.visto = false;
       // this.estado = "PENDIENTE";
    }



    //metodo para marcarla como vista
    public void marcarComoVista(){
        this.visto = true;
        this.fechaVisto = Instant.now();
        this.fechaUpdate = Instant.now();
    }

    //cambiar el estado
    public void updateEstado(String nuevoEstado){
        this.estado = nuevoEstado;
        this.fechaUpdate = Instant.now();
    }


}
