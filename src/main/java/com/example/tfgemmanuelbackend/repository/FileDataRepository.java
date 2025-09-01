package com.example.tfgemmanuelbackend.repository;

import com.example.tfgemmanuelbackend.entity.FileData;
import com.example.tfgemmanuelbackend.entity.Oferta;
import com.example.tfgemmanuelbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileDataRepository extends JpaRepository<FileData, Integer> {
    List<FileData> findByUser(User user);
    List<FileData> findByUser_Nombre(String userNombre); // Buscar por nombre de usuario

    List<FileData> findByUser_Id(Integer userId);
    List<FileData> findByOferta(Oferta oferta);
    List<FileData> findByOferta_Id(Integer ofertaId);

    Optional<FileData> findByFileName(String fileName);

    Optional<FileData> findByFilePath(String filePath);
    @Query("SELECT f FROM FileData f WHERE f.user.id = :userId AND f.oferta IS NULL AND f.filePath LIKE %:folderPath% ")
    Optional<FileData> findProfileImagesByUserId(@Param("userId") Integer userId, @Param("folderPath") String folderPath);

    boolean existsById(Integer id);

    boolean existsByOferta_Id(Integer ofertaId);
    Optional<List<FileData>> getFileDataByOferta(Oferta oferta);

    Optional<FileData> getFileDataByUser(User user);
}
