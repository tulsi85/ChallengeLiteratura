package com.literalura.service;

import com.literalura.model.Autor;
import com.literalura.repository.AutorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AutorService {

    @Autowired
    private AutorRepository autorRepository;

    public List<Autor> obtenerTodosLosAutores() {
        return autorRepository.findAllWithLibros();
    }

    public List<Autor> obtenerAutoresVivos() {
        return autorRepository.findAutoresVivos();
    }

    public List<Autor> obtenerAutoresVivosEnAnio(int anio) {
        LocalDate fecha = LocalDate.of(anio, 1, 1);
        return autorRepository.findAutoresVivosEnAnio(fecha);
    }
}