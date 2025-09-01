package com.example.tfgemmanuelbackend.service;

import com.example.tfgemmanuelbackend.dto.OfertaDto;
import com.example.tfgemmanuelbackend.entity.Oferta;
import com.example.tfgemmanuelbackend.entity.User;
import com.example.tfgemmanuelbackend.repository.OfertaRepository;
import com.example.tfgemmanuelbackend.utils.AnsiColors;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class OfertaServiceImpl implements OfertaService {

    private final OfertaRepository ofertaRepository;


    private final FileDataServiceImpl fileDataService;


    private final UserServiceImpl userService;
    private final Logger logger = Logger.getLogger(getClass().getName());

    @Transactional
    @Override //subimos también aqui el archivo por si falla hacer rollback
    public Oferta saveOferta(MultipartFile file, OfertaDto oferta) {
        User user = userService.get(oferta.getIdCreador()).get(); //todo: validar
        AnsiColors.infoLog(logger,"Guardando oferta "+oferta.getTitulo());

        //se le pone el objeto de subcategoria tambien
        Oferta ofertaDb =ofertaRepository.save(oferta.toOferta(user));
        //subimos la imagen con la oferta
        fileDataService.uploadImageToFileSystem(file,ofertaDb);
        return ofertaDb;
    }

    @Transactional(readOnly = true)
    public Page<Oferta> listar(Pageable pageable){
        return ofertaRepository.findAll(pageable);
                //.map(oferta -> new Oferta());
    }

    @Transactional(readOnly = true)
    @Override
    public Page<Oferta> getByTituloContainsIgnoreCase(String titulo,Pageable pageable) {
        return ofertaRepository.getOfertaByTituloContainsIgnoreCase(titulo,pageable);
    }

    @Override
    @Transactional
    public Oferta saveOferta(Oferta oferta) {
        return ofertaRepository.save(oferta);
    }

    @Override
    @Transactional
    public Oferta saveOferta(MultipartFile file, Oferta oferta) {
        fileDataService.uploadImageToFileSystem(file, oferta);
        return ofertaRepository.save(oferta);
    }

    @Override
    public Page<Oferta> findByCriteria(Map<String,Object> criteria,
                                       Pageable pageable){

        Specification<Oferta> spec = createSpecification(criteria);
        return ofertaRepository.findAll(spec,pageable);

    }

    private Specification<Oferta> createSpecification(Map<String, Object> criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Título (búsqueda parcial, no distingue mayúsculas/minúsculas)
            if (criteria.containsKey("titulo")) {
                predicates.add(cb.like(
                        cb.lower(root.get("titulo")),
                        "%" + criteria.get("titulo").toString().toLowerCase() + "%"));
            }

            // Descripción (búsqueda parcial)
            if (criteria.containsKey("descripcion")) {
                predicates.add(cb.like(
                        cb.lower(root.get("descripcion")),
                        "%" + criteria.get("descripcion").toString().toLowerCase() + "%"));
            }

            // Salario
            if (criteria.containsKey("salario")) {
                predicates.add(cb.like(
                        root.get("salario"),
                        "%" + criteria.get("salario").toString() + "%"));
            }

            // Jornada (búsqueda exacta)
            if (criteria.containsKey("jornada")) {
                predicates.add(cb.equal(
                        root.get("jornada"),
                        criteria.get("jornada").toString()));
            }

            // Ubicación
            if (criteria.containsKey("ubicacion")) {
                predicates.add(cb.like(
                        cb.lower(root.get("ubicacion")),
                        "%" + criteria.get("ubicacion").toString().toLowerCase() + "%"));
            }

            // ID de categoría
            if (criteria.containsKey("categoriaId")) {
                predicates.add(cb.equal(
                        root.get("categoria").get("id"),
                        Integer.valueOf(criteria.get("categoriaId").toString())));
            }

            // ID del creador
            if (criteria.containsKey("idCreador")) {
                predicates.add(cb.equal(
                        root.get("idCreador").get("id"),
                        Integer.valueOf(criteria.get("idCreador").toString())));
            }

            // Valoración mínima
            if (criteria.containsKey("valoracionMin")) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("valoracion"),
                        Integer.valueOf(criteria.get("valoracionMin").toString())));
            }

            // Visitas mínimas
            if (criteria.containsKey("visitasMin")) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("visitas"),
                        Long.valueOf(criteria.get("visitasMin").toString())));
            }

            // Fecha de creación desde
            if (criteria.containsKey("fechaCreacionDesde")) {
                try {
                    Instant fecha = Instant.parse(criteria.get("fechaCreacionDesde").toString());
                    predicates.add(cb.greaterThanOrEqualTo(
                            root.get("fechaCreacion"), fecha));
                } catch (Exception e) {
                    AnsiColors.errorLog(logger,"Error criteria: "+e.getMessage());
                }
            }

            return predicates.isEmpty() ? null : cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    @Transactional
    public List<Oferta> saveAll(List<Oferta> ofertas) {
        AnsiColors.successLog(logger,"Guardando "+ofertas.size()+" en base de datos");
        return ofertaRepository.saveAll(ofertas);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Oferta> get(Integer id) {
        return  ofertaRepository.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Oferta> getById(Integer id) {
        return ofertaRepository.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Oferta> getByTitulo(String titulo) {
        return ofertaRepository.getOfertaByTitulo(titulo);
    }



    @Transactional(readOnly = true)
    @Override
    public Page<Oferta> getByIdCreador(Integer idCreador,Pageable pageable) {
        return ofertaRepository.getOfertaByIdCreador_id(idCreador,pageable);
    }

    @Transactional
    @Override
    public void incrementarVisitas(Integer ofertaId) {
        ofertaRepository.incrementarVisitas(ofertaId);
    }

    @Override
    @Transactional
    public Page<Oferta> findBySubcategoria_Categoria_Id(Integer categoriaId, Pageable pageable){
        return ofertaRepository.findBySubcategoria_Categoria_Id(categoriaId,pageable);
    }

    @Transactional
    @Override
    public void updateOferta(Oferta oferta) {
        ofertaRepository.save(oferta);
    }

    @Transactional
    @Override
    public void deleteOferta(Integer id) {
        ofertaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Oferta> findById(Integer ofertaID) {
        return ofertaRepository.findById(ofertaID);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Oferta> findAll() {
        return ofertaRepository.findAll();
    }

    @Override
    public Integer countAlLBy() {
        return ofertaRepository.countAlLBy();
    }

    @Override
    public boolean existsById(Integer id) {
        return ofertaRepository.existsById(id);
    }
}
