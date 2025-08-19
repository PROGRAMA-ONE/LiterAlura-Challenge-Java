package com.alura.literalura.repository;

import com.alura.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long>{
    Optional<Autor> findFirstByNombreIgnoreCaseAndBirthYearAndDeathYear(String nombre, Integer birthYear, Integer deathYear);

    Optional<Autor> findFirstByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndBirthYearAndDeathYear(String nombre, Integer birthYear, Integer deathYear);

    List<Autor> findAllByOrderByNombreAsc();

    // ===== Derived queries para "autores vivos en un año" (sin @Query) =====
    List<Autor> findByBirthYearLessThanEqualAndDeathYearGreaterThanEqualOrderByNombreAsc(Integer birthYear, Integer deathYear);

    List<Autor> findByBirthYearIsNullAndDeathYearGreaterThanEqualOrderByNombreAsc(Integer deathYear);

    List<Autor> findByBirthYearLessThanEqualAndDeathYearIsNullOrderByNombreAsc(Integer birthYear);

    List<Autor> findByBirthYearIsNullAndDeathYearIsNullOrderByNombreAsc();
}
