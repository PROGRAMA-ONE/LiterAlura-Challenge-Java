package com.alura.literalura.repository;


import com.alura.literalura.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long>{
    boolean existsByTituloIgnoreCaseAndAutor_NombreIgnoreCase(String titulo, String autorNombre);

    List<Libro> findByIdiomaIgnoreCase(String idioma);

    long countByIdiomaIgnoreCase(String idioma);

    @Query("""
           select lower(l.idioma) as idioma, count(l) as cantidad
           from Libro l
           where l.idioma is not null and l.idioma <> ''
           group by lower(l.idioma)
           order by cantidad desc
           """)
    List<IdiomaConteo> countLibrosPorIdioma();

    // ====== FIX LazyInitializationException (fetch join del autor) ======
    @Query("select l from Libro l join fetch l.autor")
    List<Libro> findAllWithAutor();

    @Query("select l from Libro l join fetch l.autor where lower(l.idioma) = lower(:idioma)")
    List<Libro> findByIdiomaIgnoreCaseFetch(@Param("idioma") String idioma);
}
