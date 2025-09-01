package com.example.tfgemmanuelbackend.entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@Entity

@NoArgsConstructor
@Table(name = "chat", schema = "tfg-emmanuel", indexes = {
        @Index(name = "chat_fk_oferta_idx", columnList = "id_oferta")
})
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "id") //Para evitar problemas de referencia circular
public class Chat {
    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) //todo: revisar
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "id_oferta", nullable = false)
    //@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JsonIdentityReference(alwaysAsId = true)
    private Oferta idOferta;

    @Override
    public String toString() {
        return "Chat{" +
                "id='" + id + '\'' +
                ", idOferta=" + idOferta +
                '}';
    }
}