package com.literalura.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id")
    private Autor autor;

    @ElementCollection
    @CollectionTable(name = "libro_idiomas", joinColumns = @JoinColumn(name = "libro_id"))
    @Column(name = "idioma")
    private List<String> idiomas = new ArrayList<>();

    @Column(name = "numero_descargas")
    private Integer numeroDescargas;

    @Column(name = "gutendx_id", unique = true)
    private Long gutendxId;

    // Constructores
    public Libro() {}

    public Libro(String titulo, Autor autor, List<String> idiomas, Integer numeroDescargas, Long gutendxId) {
        this.titulo = titulo;
        this.autor = autor;
        this.idiomas = idiomas;
        this.numeroDescargas = numeroDescargas;
        this.gutendxId = gutendxId;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public Autor getAutor() { return autor; }
    public void setAutor(Autor autor) { this.autor = autor; }

    public List<String> getIdiomas() { return idiomas; }
    public void setIdiomas(List<String> idiomas) { this.idiomas = idiomas; }

    public Integer getNumeroDescargas() { return numeroDescargas; }
    public void setNumeroDescargas(Integer numeroDescargas) { this.numeroDescargas = numeroDescargas; }

    public Long getGutendxId() { return gutendxId; }
    public void setGutendxId(Long gutendxId) { this.gutendxId = gutendxId; }

    @Override
    public String toString() {
        return String.format("--- LIBRO ---\n" +
                        "Título: %s\n" +
                        "Autor: %s\n" +
                        "Idiomas: %s\n" +
                        "Descargas: %d\n",
                titulo,
                autor != null ? autor.getNombre() : "Desconocido",
                String.join(", ", idiomas),
                numeroDescargas != null ? numeroDescargas : 0
        );
    }
}