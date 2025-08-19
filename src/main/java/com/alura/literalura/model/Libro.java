package com.alura.literalura.model;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "libros")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Título del libro (de Gutendex)
    @Column(nullable = false)
    private String titulo;

    // Primer idioma (regla del desafío)
    @Column(nullable = false, length = 5)
    private String idioma;

    // Número de descargas (download_count)
    @Column(nullable = false)
    private Integer descargas;

    // Nuevo: referencia al autor persistido
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Autor autor;

    public Libro() {}

    public Libro(String titulo, Autor autor, String idioma, Integer descargas) {
        this.titulo = titulo;
        this.autor = autor;
        this.idioma = idioma;
        this.descargas = descargas == null ? 0 : descargas;
    }

    public Long getId() { return id; }

    public String getTitulo() { return titulo; }

    public String getIdioma() { return idioma; }

    public Integer getDescargas() { return descargas; }

    public Autor getAutor() { return autor; }

    public void setId(Long id) { this.id = id; }

    public void setTitulo(String titulo) { this.titulo = titulo; }

    public void setIdioma(String idioma) { this.idioma = idioma; }

    public void setDescargas(Integer descargas) { this.descargas = descargas; }

    public void setAutor(Autor autor) { this.autor = autor; }

    @Override
    public String toString() {
        return "Libro{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", autor=" + (autor != null ? autor.getNombre() : "-") +
                ", idioma='" + idioma + '\'' +
                ", descargas=" + descargas +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Libro libro)) return false;
        return Objects.equals(titulo, libro.titulo) &&
                Objects.equals(autor, libro.autor) &&
                Objects.equals(idioma, libro.idioma);
    }

    @Override
    public int hashCode() {
        return Objects.hash(titulo, autor, idioma);
    }
}
