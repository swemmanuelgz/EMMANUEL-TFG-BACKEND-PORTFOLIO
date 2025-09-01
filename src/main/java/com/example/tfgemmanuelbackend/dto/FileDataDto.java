package com.example.tfgemmanuelbackend.dto;

import com.example.tfgemmanuelbackend.entity.FileData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileDataDto {
    private Integer id;
    private Integer userId;
    private Integer ofertaId;
    private String fileName;
    private String filePath;
    private String contentType;
    private Long size;

    public FileDataDto(FileData fileData) {
        this.id = fileData.getId();
        this.userId = fileData.getUser() != null ? fileData.getUser().getId() : null;
        this.ofertaId = fileData.getOferta() != null ? fileData.getOferta().getId() : null;
        this.fileName = fileData.getFileName();
        this.filePath = fileData.getFilePath();
        this.contentType = fileData.getContentType();
        this.size = fileData.getSize();
    }
}
