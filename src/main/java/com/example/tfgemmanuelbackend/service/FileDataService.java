package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.FileData;
import com.example.tfgemmanuelbackend.entity.Oferta;
import com.example.tfgemmanuelbackend.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface FileDataService  {
    FileData saveFileData(FileData fileData);
    Optional<FileData> getById(Integer id);
    List<FileData> getByUserId(Integer userId);
    List<FileData> getByOferta(Oferta oferta);
    List<FileData> getByOfertaId(Integer ofertaId);
    Optional<FileData> getByFileName(String fileName);
    Optional<FileData> getByFilePath(String filePath);
    void updateFileData(FileData fileData);
    void deleteFileData(Integer id);
    List<FileData> findAll();
    Optional<FileData> findProfileImagesByUserId(Integer userId,String folderpath);
    FileData uploadImageToFileSystem(MultipartFile file, Oferta oferta);
    FileData uploadImageToFileSystem(MultipartFile file, User user);
    ResponseEntity<byte[]> downloadImageFromFileSystem(Integer id) throws IOException;
    ResponseEntity<byte[]>  findProfileImagesByUserId(Integer userId) throws IOException;
    boolean deleteImageFromSystem(String filename);
    Optional<Oferta> getOfertaByFileDataId(Integer fileId);
    boolean existsById(Integer id);
    boolean existsByOferta_Id(Integer ofertaId);
}
