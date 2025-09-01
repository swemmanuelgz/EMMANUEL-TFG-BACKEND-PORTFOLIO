package com.example.tfgemmanuelbackend.dto;

import com.example.tfgemmanuelbackend.entity.Candidatura;
import com.example.tfgemmanuelbackend.entity.Oferta;
import com.example.tfgemmanuelbackend.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CandidaturaDto {

    private String id;
    private Integer ofertaId;
    private Integer userId;
    private Instant fecha;
    private Boolean visto = false;
    private String estado;
    private Instant fechaVisto;
    private Instant fechaUpdate;

    public CandidaturaDto(String candidaturaJson){
        ObjectMapper mapper = new ObjectMapper();
        CandidaturaDto candidaturaDto;
        // Registrar el módulo para manejar tipos de fecha/hora de Java 8

        mapper.registerModule(new JavaTimeModule());
        // Configurar para usar formato ISO para fechas
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        try {
            candidaturaDto = mapper.readValue(candidaturaJson, CandidaturaDto.class);
            this.id = candidaturaDto.getId();
            this.ofertaId = candidaturaDto.getOfertaId();
            this.userId = candidaturaDto.getUserId();
            this.fecha = candidaturaDto.getFecha();
            this.visto = candidaturaDto.getVisto();
            this.estado = candidaturaDto.getEstado();
            this.fechaVisto = candidaturaDto.getFechaVisto();
            this.fechaUpdate = candidaturaDto.getFechaUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Error al procesar json: "+e);
        }
    }
    public Candidatura toCandidatura(User user, Oferta oferta){
        Candidatura candidatura = new Candidatura();
        candidatura.setId(this.id);
        candidatura.setOferta(oferta);
        candidatura.setUser(user);
        candidatura.setFecha(this.fecha);
        candidatura.setVisto(this.visto);
        candidatura.setEstado(this.estado);
        candidatura.setFechaVisto(this.fechaVisto);
        candidatura.setFechaUpdate(this.fechaUpdate);

        return candidatura;
    }
}
