package com.literalura.repository;

import com.literalura.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

    Optional<Libro> findByTitulo(String titulo);

    Optional<Libro> findByGutendxId(Long gutendxId);

    @Query("SELECT l FROM Libro l JOIN l.idiomas i WHERE i = :idioma")
    List<Libro> findByIdioma(@Param("idioma") String idioma);

    @Query("SELECT l FROM Libro l WHERE l.autor.nombre LIKE %:nombreAutor%")
    List<Libro> findByAutorNombreContaining(@Param("nombreAutor") String nombreAutor);

    @Query("SELECT l FROM Libro l ORDER BY l.numeroDescargas DESC LIMIT :limite")
    List<Libro> findTopLibrosPorDescargas(@Param("limite") Integer limite);

    @Query("SELECT DISTINCT l.idiomas FROM Libro l")
    List<String> findAllIdiomas();
}