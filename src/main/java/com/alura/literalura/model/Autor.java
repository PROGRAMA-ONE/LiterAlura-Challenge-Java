package com.alura.literalura.model;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "autores")
public class Autor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre del autor (obligatorio)
    @Column(nullable = false)
    private String nombre;

    // Pueden venir nulos desde la API
    @Column(name = "birth_year")
    private Integer birthYear;

    @Column(name = "death_year")
    private Integer deathYear;

    public Autor() {}

    public Autor(String nombre, Integer birthYear, Integer deathYear) {
        this.nombre = nombre;
        this.birthYear = birthYear;
        this.deathYear = deathYear;
    }

    public Long getId() { return id; }

    public String getNombre() { return nombre; }

    public Integer getBirthYear() { return birthYear; }

    public Integer getDeathYear() { return deathYear; }

    public void setId(Long id) { this.id = id; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public void setBirthYear(Integer birthYear) { this.birthYear = birthYear; }

    public void setDeathYear(Integer deathYear) { this.deathYear = deathYear; }

    @Override
    public String toString() {
        return "Autor{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", birthYear=" + birthYear +
                ", deathYear=" + deathYear +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Autor autor)) return false;
        return Objects.equals(normalize(nombre), normalize(autor.nombre)) &&
                Objects.equals(birthYear, autor.birthYear) &&
                Objects.equals(deathYear, autor.deathYear);
    }

    @Override
    public int hashCode() {
        return Objects.hash(normalize(nombre), birthYear, deathYear);
    }

    private String normalize(String s) {
        return s == null ? null : s.trim().toLowerCase();
    }
}
