package com.literalura.controller;

import com.literalura.model.Autor;
import com.literalura.model.Libro;
import com.literalura.service.AutorService;
import com.literalura.service.LibroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Controller
public class ConsolaController {

    @Autowired
    private LibroService libroService;

    @Autowired
    private AutorService autorService;

    private final Scanner scanner = new Scanner(System.in);

    public void buscarLibroPorTitulo() {
        System.out.println("\n--- BUSCAR LIBRO POR TÍTULO ---");
        System.out.print("Ingrese el título del libro: ");
        String titulo = scanner.nextLine().trim();

        if (titulo.isEmpty()) {
            System.out.println("El título no puede estar vacío.");
            return;
        }

        System.out.println("Buscando libro...");
        Optional<Libro> libro = libroService.buscarYGuardarLibro(titulo);

        if (libro.isPresent()) {
            System.out.println("\n✓ Libro encontrado y guardado:");
            System.out.println(libro.get());
        } else {
            System.out.println("✗ No se encontró ningún libro con ese título.");
        }
    }

    public void listarLibrosRegistrados() {
        System.out.println("\n--- LIBROS REGISTRADOS ---");
        List<Libro> libros = libroService.obtenerTodosLosLibros();

        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en la base de datos.");
            return;
        }

        System.out.printf("Total de libros: %d\n\n", libros.size());
        libros.forEach(System.out::println);
    }

    public void listarAutoresRegistrados() {
        System.out.println("\n--- AUTORES REGISTRADOS ---");
        List<Autor> autores = autorService.obtenerTodosLosAutores();

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados en la base de datos.");
            return;
        }

        System.out.printf("Total de autores: %d\n\n", autores.size());
        autores.forEach(autor -> {
            System.out.println(autor);
            System.out.printf("Libros escritos: %d\n", autor.getLibros().size());
            System.out.println("----------------------------------------");
        });
    }

    public void listarAutoresVivosEnAnio() {
        System.out.println("\n--- AUTORES VIVOS EN DETERMINADO AÑO ---");
        System.out.print("Ingrese el año: ");

        try {
            int anio = Integer.parseInt(scanner.nextLine());
            List<Autor> autoresVivos = autorService.obtenerAutoresVivosEnAnio(anio);

            if (autoresVivos.isEmpty()) {
                System.out.printf("No se encontraron autores vivos en el año %d.\n", anio);
                return;
            }

            System.out.printf("\nAutores vivos en %d: %d\n\n", anio, autoresVivos.size());
            autoresVivos.forEach(System.out::println);

        } catch (NumberFormatException e) {
            System.out.println("Por favor, ingrese un año válido.");
        }
    }

    public void listarLibrosPorIdioma() {
        System.out.println("\n--- LIBROS POR IDIOMA ---");

        List<String> idiomas = libroService.obtenerIdiomasDisponibles();
        if (idiomas.isEmpty()) {
            System.out.println("No hay idiomas disponibles.");
            return;
        }

        System.out.println("Idiomas disponibles:");
        for (int i = 0; i < idiomas.size(); i++) {
            System.out.printf("%d - %s\n", i + 1, idiomas.get(i));
        }

        System.out.print("Seleccione un idioma (número): ");
        try {
            int seleccion = Integer.parseInt(scanner.nextLine());
            if (seleccion < 1 || seleccion > idiomas.size()) {
                System.out.println("Selección no válida.");
                return;
            }

            String idiomaSeleccionado = idiomas.get(seleccion - 1);
            List<Libro> libros = libroService.buscarLibrosPorIdioma(idiomaSeleccionado);

            System.out.printf("\nLibros en %s: %d\n\n", idiomaSeleccionado, libros.size());
            libros.forEach(System.out::println);

        } catch (NumberFormatException e) {
            System.out.println("Por favor, ingrese un número válido.");
        }
    }
}