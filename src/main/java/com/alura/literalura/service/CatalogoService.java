package com.alura.literalura.service;

import com.alura.literalura.model.*;
import com.alura.literalura.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CatalogoService {
    private static final String BASE_URL = "https://gutendex.com/books/";

    private final LibroRepository libroRepo;
    private final AutorRepository autorRepo;
    private final ConsumoAPI consumoAPI;
    private final IConvierteDatos conversor;

    public CatalogoService(LibroRepository libroRepo, AutorRepository autorRepo) {
        this.libroRepo = libroRepo;
        this.autorRepo = autorRepo;
        this.consumoAPI = new ConsumoAPI();
        this.conversor = new ConvierteDatos();
    }

    public Optional<Libro> buscarYGuardarPorTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) return Optional.empty();

        String json = consumoAPI.get(BASE_URL, Map.of("search", titulo));
        BooksResponse page = conversor.obtenerDatos(json, BooksResponse.class);
        List<Book> resultados = page.getResults();
        if (resultados.isEmpty()) return Optional.empty();

        Book b = resultados.get(0);
        String tituloNorm = safe(b.getTitle());

        // Autor (primer resultado)
        String autorNombre = "-";
        Integer birth = null, death = null;
        if (!b.getAuthors().isEmpty()) {
            Person p = b.getAuthors().get(0);
            if (p != null) {
                autorNombre = safe(p.getName());
                birth = p.getBirthYear();
                death = p.getDeathYear();
            }
        }
        final String autorNombreKey = autorNombre;

        // Idioma (primer resultado)
        String idioma = b.getLanguages().isEmpty() ? "-" : safe(b.getLanguages().get(0));
        Integer descargas = b.getDownloadCount() == null ? 0 : b.getDownloadCount();

        // Upsert Autor
        Autor autor = upsertAutor(autorNombre, birth, death);

        // Evitar duplicado de libro por título + autor
        if (!libroRepo.existsByTituloIgnoreCaseAndAutor_NombreIgnoreCase(tituloNorm, autorNombre)) {
            Libro nuevo = new Libro(tituloNorm, autor, idioma, descargas);
            return Optional.of(libroRepo.save(nuevo));
        } else {
            return libroRepo.findAllWithAutor().stream()
                    .filter(l -> l.getTitulo().equalsIgnoreCase(tituloNorm)
                            && l.getAutor() != null
                            && l.getAutor().getNombre().equalsIgnoreCase(autorNombreKey))
                    .findFirst();
        }
    }

    private Autor upsertAutor(String nombre, Integer birthYear, Integer deathYear) {
        final String nombreKey = (nombre == null || nombre.isBlank()) ? "-" : nombre;

        return autorRepo.findFirstByNombreIgnoreCaseAndBirthYearAndDeathYear(nombreKey, birthYear, deathYear)
                .or(() -> autorRepo.findFirstByNombreIgnoreCase(nombreKey))
                .orElseGet(() -> autorRepo.save(new Autor(nombreKey, birthYear, deathYear)));
    }

    // ====== Usar fetch join para evitar LazyInitializationException fuera del Service ======

    public List<Libro> listarTodosLibros() {
        return libroRepo.findAllWithAutor();
    }

    public List<Libro> listarPorIdioma(String idioma) {
        if (idioma == null || idioma.isBlank()) return List.of();
        return libroRepo.findByIdiomaIgnoreCaseFetch(idioma.trim());
    }

    public List<Autor> listarAutores() {
        return autorRepo.findAllByOrderByNombreAsc();
    }

    public List<Autor> listarAutoresVivosEn(Integer year) {
        if (year == null) return List.of();

        LinkedHashSet<Autor> vivos = new LinkedHashSet<>();
        vivos.addAll(autorRepo.findByBirthYearLessThanEqualAndDeathYearGreaterThanEqualOrderByNombreAsc(year, year));
        vivos.addAll(autorRepo.findByBirthYearIsNullAndDeathYearGreaterThanEqualOrderByNombreAsc(year));
        vivos.addAll(autorRepo.findByBirthYearLessThanEqualAndDeathYearIsNullOrderByNombreAsc(year));
        vivos.addAll(autorRepo.findByBirthYearIsNullAndDeathYearIsNullOrderByNombreAsc());
        return new ArrayList<>(vivos);
    }

    public Map<String, Long> contarPorIdiomas(List<String> idiomas) {
        if (idiomas == null || idiomas.isEmpty()) return Map.of();
        Map<String, Long> res = new LinkedHashMap<>();
        for (String i : idiomas) {
            if (i == null || i.isBlank()) continue;
            String key = i.trim();
            long count = libroRepo.countByIdiomaIgnoreCase(key);
            res.put(key, count);
        }
        return res;
    }

    public List<IdiomaConteo> contarTodosAgrupadoPorIdioma() {
        return libroRepo.countLibrosPorIdioma();
    }

    private String safe(String s) {
        return s == null ? "-" : s;
    }
}
