package com.example.tfgemmanuelbackend.dto;

import com.example.tfgemmanuelbackend.entity.Oferta;
import com.example.tfgemmanuelbackend.entity.Subcategoria;
import com.example.tfgemmanuelbackend.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OfertaDto {
    // todos los atributos menos el ID
    private Integer id;
    private Integer idCreador;
    private String titulo;
    private String descripcion;
    private Integer salario;
    private String jornada;
    private String ubicacion;
    private Integer valoracion;
    private Long visitas;
    @Nullable
    private Instant fechaCreacion;
    private Instant fechaUpdate;

    private Integer subcategoria;
    @Nullable
    private Subcategoria subcategoriaEntity;


    public OfertaDto(Oferta oferta) {
        this.idCreador = oferta.getIdCreador().getId();
        this.titulo = oferta.getTitulo();
        this.descripcion = oferta.getDescripcion();
        this.jornada = oferta.getJornada();
        this.ubicacion = oferta.getUbicacion();
        this.salario = oferta.getSalario();
    }

    public Oferta toOferta(User user) {
        Oferta oferta = new Oferta();
        oferta.setId(this.id);
        oferta.setFechaCreacion(Instant.now()); // Fecha de creación actual
        oferta.setIdCreador(user);
        oferta.setTitulo(this.titulo);
        oferta.setDescripcion(this.descripcion);
        oferta.setJornada(this.jornada);
        oferta.setUbicacion(this.ubicacion);
        oferta.setSalario(this.salario);
        oferta.setValoracion(this.valoracion);
        oferta.setVisitas(this.visitas);
        oferta.setSubcategoria(subcategoriaEntity);
        return oferta;
    }
    //todo: usar mappers
    //para pasar el json del requestParam a oferta
    public OfertaDto (String json){
        ObjectMapper mapper = new ObjectMapper();
        OfertaDto oferta;

        try {
            //pasamos el json a ofertaDto
            oferta = mapper.readValue(json,OfertaDto.class);
            this.id = oferta.getId();
            this.idCreador = oferta.getIdCreador();
            this.titulo = oferta.getTitulo();
            this.descripcion = oferta.getDescripcion();
            this.jornada = oferta.getJornada();
            this.ubicacion = oferta.getUbicacion();
            this.salario = oferta.getSalario();
            this.valoracion = oferta.getValoracion();
            this.visitas = oferta.getVisitas();
            this.fechaCreacion = oferta.getFechaCreacion();
            this.fechaUpdate = oferta.getFechaUpdate();
            this.subcategoria = oferta.getSubcategoria();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
