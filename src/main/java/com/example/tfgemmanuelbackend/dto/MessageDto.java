package com.example.tfgemmanuelbackend.dto;

import com.example.tfgemmanuelbackend.entity.Chat;
import com.example.tfgemmanuelbackend.entity.Mensaje;
import com.example.tfgemmanuelbackend.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageDto {

    private String id;
    private String idChat;
    private String mensaje;
    private Integer idRemitente; // ID del remitente
    private Integer idReceptor; // ID del receptor
    private String tipo = "text"; //texto por defecto
    private String imageUrl;
    private boolean leido;



}
