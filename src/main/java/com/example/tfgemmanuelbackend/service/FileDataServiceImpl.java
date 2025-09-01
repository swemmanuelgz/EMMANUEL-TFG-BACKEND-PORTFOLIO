package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.entity.FileData;
import com.example.tfgemmanuelbackend.entity.Oferta;
import com.example.tfgemmanuelbackend.entity.User;
import com.example.tfgemmanuelbackend.exception.FileDataException;
import com.example.tfgemmanuelbackend.repository.FileDataRepository;
import com.example.tfgemmanuelbackend.repository.OfertaRepository;
import com.example.tfgemmanuelbackend.repository.UserRepository;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
public class FileDataServiceImpl implements FileDataService {

    @Autowired
    private FileDataRepository fileDataRepository;

    @Autowired
    private UserRepository userRepository;
    //ruta windows:C:/TFG-IMAGES/OFERTAS
    //C:/TFG-IMAGES/USERS

    private final String FOLDER_PATH_OFERTAS_MACOS= "/Users/emmanuelobaseki/Documents/TFG-IMAGES/OFERTAS";
    private final String FOLDER_PATH_USERS_MACOS= "/Users/emmanuelobaseki/Documents/TFG-IMAGES/USERS";

    //ruta mac:/Users/emmanuel/Documents/TFG-IMAGES/USERS

    private final String FOLDER_PATH_OFERTAS = "C:/TFG-IMAGES/OFERTAS";
    private final String FOLDER_PATH_USERS = "C:/TFG-IMAGES/USERS";
    private Logger logger = Logger.getLogger(getClass().getName());
    @Autowired
    private OfertaRepository ofertaRepository;



    @Transactional
    @Override
    public FileData saveFileData(FileData fileData) {
        return fileDataRepository.save(fileData);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<FileData> getById(Integer id) {
        return fileDataRepository.findById(id);
    }


    @Transactional(readOnly = true)
    @Override
    public List<FileData> getByUserId(Integer userId) {
        return fileDataRepository.findByUser_Id(userId);
    }


    @Transactional(readOnly = true)
    @Override
    public List<FileData> getByOferta(Oferta oferta) {
        return fileDataRepository.findByOferta(oferta);
    }


    @Transactional(readOnly = true)
    @Override
    public List<FileData> getByOfertaId(Integer ofertaId) {
        return fileDataRepository.findByOferta_Id(ofertaId);
    }


    @Transactional(readOnly = true)
    @Override
    public Optional<FileData> getByFileName(String fileName) {
        return fileDataRepository.findByFileName(fileName);
    }


    @Transactional(readOnly = true)
    @Override
    public Optional<FileData> getByFilePath(String filePath) {
        return fileDataRepository.findByFilePath(filePath);
    }


    @Transactional
    @Override
    public void updateFileData(FileData fileData) {
            fileDataRepository.save(fileData);
    }


    @Transactional
    @Override
    public void deleteFileData(Integer id) {
            fileDataRepository.deleteById(id);
    }


    @Transactional(readOnly = true)
    @Override
    public List<FileData> findAll() {
        return fileDataRepository.findAll();
    }

    @Override
    public Optional<FileData> findProfileImagesByUserId(Integer userId, String folderpath) {
        return fileDataRepository.findProfileImagesByUserId(userId,folderpath);
    }

    private  String getFilesystemPathOferta(){
        String system = System.getProperty("os.name").toLowerCase();
        if (system.contains("win")){
            AnsiColors.infoLog(logger,"Sistema : "+system);
            return FOLDER_PATH_OFERTAS;
        }else {
            AnsiColors.infoLog(logger,"Sistema : "+system);
            return FOLDER_PATH_OFERTAS_MACOS;
        }
    }
    private  String getFilesystemPathUser(){
        String system = System.getProperty("os.name").toLowerCase();
        if (system.contains("win")){
            AnsiColors.infoLog(logger,"Sistema : "+system);
            return FOLDER_PATH_USERS;
        }else {
            AnsiColors.infoLog(logger,"Sistema : "+system);
            return FOLDER_PATH_USERS_MACOS;
        }
    }



    @Transactional
    @Override
    public FileData uploadImageToFileSystem(MultipartFile file, Oferta oferta)  {
        try {
            String contentType = determineContentType(file.getOriginalFilename());

            //cojemos la extension del archivo
            String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.'));
        String newFilename = "oferta_"+oferta.getId()+"_"+extension;
        String oldFilename ="";
        String filepath = getFilesystemPathOferta()+File.separator +newFilename;
        String filePathOferta = getFilesystemPathOferta() + "/"+newFilename;
        FileData  fileData;

            //buscamos el usuario a partir de la oferta y creamos la ruta si no existe en el directorio
            User user = userRepository.findById(oferta.getIdCreador().getId())
            .orElseThrow(() -> new RuntimeException("User not found"));
            //colocamos el nombre al archivo

            //Creamos el directorio si no existe
            File directorio = new File(getFilesystemPathOferta());
            if (!directorio.exists()) {
                directorio.mkdirs();
            }
            //AnsiColors.infoLog(logger,"id oferta buscando: "+fileDataRepository.getFileDataByOferta(oferta).get().getFirst().getId());
            //buscamos si la oferta tiene un filedata para saber si se está actualizando o creando
            FileData fileDataExistente = null ;
            Optional<List<FileData>> fileDataOptional = fileDataRepository.getFileDataByOferta(oferta);

            // Primero verifica si el Optional contiene valor
            if (fileDataOptional.isPresent()) {
                List<FileData> fileDataList = fileDataOptional.get();
                // Luego verifica si la lista no está vacía
                if (!fileDataList.isEmpty()) {
                    fileDataExistente = fileDataList.getFirst();
                    oldFilename = fileDataExistente.getFileName();
                }
            }
            if (fileDataExistente != null){
                if (!deleteImageFromSystem(oldFilename)){
                    throw FileDataException.errorEliminarArchivo("Error al borrar el archivo: "+fileDataExistente.getFileName());
                } //borramos el anterior archivo

                //si ya tiene filedata e imagen actualizamos usando el ID
                //ACTUALIZA LOS DATOS DEL ARCHIVO EN LA BD
                  fileData = fileDataRepository.save(FileData.builder()
                        .id(fileDataExistente.getId()) //ponemos ID
                        .fileName(newFilename)
                        .filePath(filepath)
                        .contentType(contentType)
                        .size(file.getSize())
                        .oferta(oferta)
                        //.user(user)
                        .build());

                AnsiColors.successLog(logger,"imagen actualizada: "+fileData.getFileName());
            }else {
                //GUARDA LOS DATOS DEL ARCHIVO EN LA BD
                 fileData = fileDataRepository.save(FileData.builder()
                        .fileName(newFilename)
                        .filePath(filepath)
                        .contentType(file.getContentType())
                        .size(file.getSize())
                        .oferta(oferta)
                        //.user(user)
                        .build());
                AnsiColors.successLog(logger,"imagen guarda: "+fileData.getFileName());
            }
                //aqui transfiere el atchivo al sistema de archivos local CON EL NOMBRE DEL FILEDATA
                file.transferTo(new File(filepath));

            //para la relacion con la oferta y su filedata
                AnsiColors.successLog(logger,"imagen de oferta guardada con nombre: "+fileData.getFileName());
            return fileData;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }
//TODO: hacer otro upload para la carpeta de imagenes de los mensajes
    @Transactional
    @Override
    public FileData uploadImageToFileSystem(MultipartFile file, User user) {
        try {
            //validamos el contentType
            String contentType = determineContentType(file.getOriginalFilename());
            //cojemos la extension del archivo
            String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.'));
            String newFilename = "user_"+user.getId()+"_"+extension;
            String oldFilename ="";
            //String filepath = FOLDER_PATH_USERS+File.separator +newFilename;
            String filePathUser = getFilesystemPathUser() + File.separator+newFilename;
            FileData fileData;

            //buscamos el usuario a partir de la oferta y creamos la ruta si no existe en el directorio
            User userDb = userRepository.findById(user.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            //cogemos el filedata antiguo
            FileData fileDataExistente = null;
            if (fileDataRepository.getFileDataByUser(user).isPresent()){
                fileDataExistente       = fileDataRepository.getFileDataByUser(user).get();
            }
            if (fileDataExistente != null) {
                oldFilename = fileDataExistente.getFileName() ;
            }
            //Creamos el directorio si no existe
            File directorio = new File(getFilesystemPathUser());
            if (!directorio.exists()) {
                directorio.mkdirs();

            }


            //si existe
            if(fileDataExistente != null){
                if ( !deleteImageFromSystem(oldFilename)){
                    throw FileDataException.errorEliminarArchivo("Error al borrar el archivo: "+oldFilename);
                }
                //si EXISTE solo se actualiza
                 fileData = fileDataRepository.save(FileData.builder()
                        .id(fileDataExistente.getId()) //se pone el ID para que actualice
                        .fileName(newFilename)
                        .filePath(filePathUser)
                        .contentType(contentType)
                        .size(file.getSize())
                        //.oferta(null)
                        .user(userDb)
                        .build());
                AnsiColors.infoLog(logger,"Actualizando imagen con nombre: "+fileData.getFileName());
            }else {
                //GUARDA LOS DATOS DEL ARCHIVO EN LA BD
                 fileData = fileDataRepository.save(FileData.builder()
                        .fileName(newFilename)
                        .filePath(filePathUser)
                        .contentType(contentType)
                        .size(file.getSize())
                        //.oferta(null)
                        .user(userDb)
                        .build());
                 AnsiColors.successLog(logger,"Guardando imagen con nombre: "+fileData.toString());
            }
            //aqui transfiere el atchivo al sistema de archivos local CON EL NOMBRE DEL FILEDATA
            file.transferTo(new File(filePathUser));

            AnsiColors.successLog(logger,"foto de perfil con ID: "+fileData.getId());
            return fileData;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional
    @Override
    public boolean deleteImageFromSystem(String filename) {
            try {
                //dependiendo del archivo se busca una ruta u otra
                String rutaArchivo=null;
                if (filename.contains("user")){
                    rutaArchivo = getFilesystemPathUser();
                } else if (filename.contains("oferta")) {
                    rutaArchivo = getFilesystemPathOferta();
                }
                //conseguimos el archivo
                File file = new File(rutaArchivo+File.separator+filename);

                boolean borrado = file.delete();
                AnsiColors.infoLog(logger,"Borrando archivo: "+file.getAbsolutePath());

                //comprobamos si está borrado
                if (borrado){
                    AnsiColors.successLog(logger,"Imagen borrada con éxito: "+filename);
                    return  borrado;
                }else {

                    AnsiColors.errorLog(logger,"Error al borrar ");
                    return borrado;
                }

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Oferta> getOfertaByFileDataId(Integer fileId) {
        return ofertaRepository.getOfertaByFileDataId(fileId);
    }

    @Override
    public boolean existsById(Integer id) {
        return fileDataRepository.existsById(id);
    }

    @Override
    public boolean existsByOferta_Id(Integer ofertaId) {
        return fileDataRepository.existsByOferta_Id(ofertaId);
    }


    /**
     * @param id
     * @return
     */
    @Transactional(readOnly = true)
    @Override
    public ResponseEntity<byte[]> downloadImageFromFileSystem(Integer id) throws IOException {
       Optional<FileData> fileDataOptional = getById(id);

       if (fileDataOptional.isPresent()){

           FileData fileData = fileDataOptional.get();
           String filePath;

           if (fileData.getFileName().contains("oferta")){
               filePath = getFilesystemPathOferta();
           }else {
               filePath = getFilesystemPathUser();
           }
           //TODO: Revisar rutas de archivos , windows / mac
           //File file = new File(fileData.getFilePath());
           File file = new File(filePath+File.separator+fileData.getFileName());
            AnsiColors.infoLog(logger,"Filepath: "+file.getPath());
           //si el archivo existe
           if (file.exists()){
               //cogemos sus bytes
               byte[] fileBytes = Files.readAllBytes(file.toPath());
               HttpHeaders headers = new HttpHeaders();
               //ponemos el content type
               //devolvemos la respuesta
               String contentType = fileData.getContentType();
               headers.setContentType(MediaType.valueOf(contentType));

               AnsiColors.infoLog(logger,headers.getContentType().toString());

               headers.setContentDisposition(ContentDisposition.attachment()
                       .filename(fileData.getFileName())
                       .build());
               headers.setContentLength(fileBytes.length);
                AnsiColors.successLog(logger,"Descargando archivo: "+fileData.getFileName());

               //mandamos la respuesta
                return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
           }else {
               throw new IOException(AnsiColors.RED +"Archivo no encontrado: "+fileData.getFileName() + AnsiColors.RESET);
           }
       }else {
           //si no hay filedata se manda un NOCONTENT porque el usuario no tiene foto de perfil
           return ResponseEntity.noContent().build();
       }

    }

    @Transactional(readOnly = true)
    @Override
    public ResponseEntity<byte[]> findProfileImagesByUserId(Integer userId) throws IOException {
        byte[] foto;
        String userPath = getFilesystemPathUser();

        //comprobamos si el usuario tiene fileDatas para saber si tiene archivo asociado
        if (findProfileImagesByUserId(
                userId,
                userPath).isPresent()){

            return downloadImageFromFileSystem(findProfileImagesByUserId(
                    userId,
                    userPath).get().getId());
        }else {
            AnsiColors.errorLog(logger,"El usuario no tiene foto de perfil");
            return ResponseEntity.noContent().build();

        }


    }
    // Método auxiliar para determinar el tipo de contenido basado en la extensión
    private String determineContentType(String fileName) {//todo: optimizar cuando esté funcionando
        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "webp":
                return "image/webp";
            case "heic":
                return "image/heic";
            case "heif":
                return "image/heif";
            default:
                throw FileDataException.formatoInvalido(fileName);
        }
    }



}
