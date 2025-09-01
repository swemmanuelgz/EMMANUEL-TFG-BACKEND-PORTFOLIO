package com.example.tfgemmanuelbackend.entity;

import com.example.tfgemmanuelbackend.dto.MessageDto;
import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "mensajes", schema = "tfg-emmanuel", indexes = {
        @Index(name = "mensajes_fk_chat_idx", columnList = "id_chat"),
        @Index(name = "mensajes_fk_remitente_idx", columnList = "id_remitente"),
        @Index(name = "mensajes_fk_receptor_idx", columnList = "id_receptor")
})
//Para ordenar las propiedades en el JSON
@JsonPropertyOrder({"idMensaje, idChat, idRemitente, idReceptor, mensaje, fecha, leido, tipo, imageUrl"})
public class Mensaje {
    @Id
    //@GeneratedValue(generator = GenerationType.UUID)
    @Column(name = "id", nullable = false, length = 100)
    //@JsonProperty("idMensaje") //renombramos aqui para que aparezca asi escrito en el json y sea intuitivo
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_chat", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "idOferta"})
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonProperty("idChat")
    @JsonIdentityReference(alwaysAsId = true) //para simplificar el json
    private Chat idChat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_remitente", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "fileDataList"})
    @JsonIdentityReference(alwaysAsId = true) // para que ponga solo el ID y no me mande el objeto completo
    private User idRemitente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_receptor", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "fileDataList"})
    @JsonIdentityReference(alwaysAsId = true)
    private User idReceptor;


    @Lob
    @Column(name = "mensaje", nullable = false)
    private String mensaje;

    @Column(name = "fecha", nullable = false)
    @CreationTimestamp
    //@Temporal(TemporalType.TIMESTAMP)
    private Instant fecha;

    @Column(name = "leido", nullable = false)
    private Byte leido;

    @Column(name = "tipo", nullable = false, length = 45)
    private String tipo;

    private String imageUrl;

    @OneToMany(mappedBy = "mensaje",cascade = CascadeType.ALL,orphanRemoval = true)
    @JsonIgnore
    private List<FileData> fileDataList = new ArrayList<>();

    public Mensaje(MessageDto messageDto){
        this.mensaje = messageDto.getMensaje();
        this.tipo = messageDto.getTipo() == null ? "text" : messageDto.getTipo();
        //TODO: hacer refactor para mapear la imagen
        //this.imageUrl = messageDto.getImageUrl() ;
        this.id = UUID.randomUUID().toString();
        this.fecha = Instant.now();
        this.leido = messageDto.isLeido() ? (byte)1:0 ;
        idChat = new Chat();

        idRemitente = new User();

        idReceptor = new User();



    }

    @Override
    public String toString() {
        return "Mensaje{" +
                "tipo='" + tipo + '\'' +
                ", leido=" + leido +
                ", fecha=" + fecha +
                ", mensaje='" + mensaje + '\'' +
                ", idReceptor=" + idReceptor +
                ", idRemitente=" + idRemitente +
                ", idChat=" + idChat +
                ", id='" + id + '\'' +
                '}';
    }
}