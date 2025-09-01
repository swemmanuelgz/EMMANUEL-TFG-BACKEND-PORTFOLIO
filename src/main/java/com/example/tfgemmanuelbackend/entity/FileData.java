package com.example.tfgemmanuelbackend.entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "id"
)
@Table(name = "file_data", schema = "tfg-emmanuel")
@Builder
public class FileData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne //opcional
    @JoinColumn(name = "id_user")
    private User user;

    // Relación con Oferta (opcional)
    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "oferta_id")
    private Oferta oferta;

    @ManyToOne
    @JoinColumn(name = "mensaje_id")
    private Mensaje mensaje;

    // Nombre de archivo, ej: "user_1.png" o "offer_5.png"
    @Column(name = "file_name", length = 100)
    private String fileName;

    // Ruta física completa,
    @Column(name = "file_path", length = 255) //TODO: refactor quitar esto de la BD , redundante
    private String filePath;

    // Tipo MIME, ej: "image/png"
    @Column(name = "content_type", length = 50)
    private String contentType;

    // Tamaño en bytes
    @Column(name = "size")
    private Long size;

    @Override
    public String toString() {
        return "FileData{" +
                "id=" + id +
                ", user=" + user +
                ", oferta=" + oferta +
                ", mensaje=" + mensaje +
                ", fileName='" + fileName + '\'' +
                ", filePath='" + filePath + '\'' +
                ", contentType='" + contentType + '\'' +
                ", size=" + size +
                '}';
    }
}
