package com.literalura.service;

import com.literalura.model.Autor;
import com.literalura.model.Libro;
import com.literalura.model.dto.AutorDto;
import com.literalura.model.dto.LibroDto;
import com.literalura.repository.AutorRepository;
import com.literalura.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LibroService {

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private GutendxService gutendxService;

    public Optional<Libro> buscarYGuardarLibro(String titulo) {
        // Primero buscar en la base de datos local
        Optional<Libro> libroLocal = libroRepository.findByTitulo(titulo);
        if (libroLocal.isPresent()) {
            return libroLocal;
        }

        // Si no existe localmente, buscar en Gutendx
        Optional<List<LibroDto>> librosDto = gutendxService.buscarLibrosPorTitulo(titulo);

        if (librosDto.isPresent() && !librosDto.get().isEmpty()) {
            LibroDto primerLibro = librosDto.get().get(0);
            return Optional.of(convertirYGuardarLibro(primerLibro));
        }

        return Optional.empty();
    }

    public List<Libro> obtenerTodosLosLibros() {
        return libroRepository.findAll();
    }

    public List<Libro> buscarLibrosPorIdioma(String idioma) {
        return libroRepository.findByIdioma(idioma);
    }

    public List<Libro> buscarLibrosPorAutor(String nombreAutor) {
        return libroRepository.findByAutorNombreContaining(nombreAutor);
    }

    public List<Libro> obtenerTopLibros(int limite) {
        return libroRepository.findTopLibrosPorDescargas(limite);
    }

    public List<String> obtenerIdiomasDisponibles() {
        return libroRepository.findAllIdiomas();
    }

    private Libro convertirYGuardarLibro(LibroDto libroDto) {
        // Verificar si el libro ya existe por Gutendx ID
        Optional<Libro> libroExistente = libroRepository.findByGutendxId(libroDto.id());
        if (libroExistente.isPresent()) {
            return libroExistente.get();
        }

        Autor autor = null;
        if (!libroDto.autores().isEmpty()) {
            AutorDto autorDto = libroDto.autores().get(0);
            autor = obtenerOCrearAutor(autorDto);
        }

        Libro libro = new Libro(
                libroDto.titulo(),
                autor,
                libroDto.idiomas(),
                libroDto.numeroDescargas(),
                libroDto.id()
        );

        return libroRepository.save(libro);
    }

    private Autor obtenerOCrearAutor(AutorDto autorDto) {
        Optional<Autor> autorExistente = autorRepository.findByNombre(autorDto.nombre());

        if (autorExistente.isPresent()) {
            return autorExistente.get();
        }

        LocalDate fechaNacimiento = autorDto.anioNacimiento() != null ?
                LocalDate.of(autorDto.anioNacimiento(), 1, 1) : null;
        LocalDate fechaFallecimiento = autorDto.anioFallecimiento() != null ?
                LocalDate.of(autorDto.anioFallecimiento(), 1, 1) : null;

        Autor nuevoAutor = new Autor(autorDto.nombre(), fechaNacimiento, fechaFallecimiento);
        return autorRepository.save(nuevoAutor);
    }
}