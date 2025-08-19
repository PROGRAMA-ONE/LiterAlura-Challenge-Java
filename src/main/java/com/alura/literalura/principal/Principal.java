package com.alura.literalura.principal;

import com.alura.literalura.model.Autor;
import com.alura.literalura.model.Libro;
import com.alura.literalura.repository.IdiomaConteo;
import com.alura.literalura.service.CatalogoService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

@Component
public class Principal {
    private final Scanner scanner = new Scanner(System.in);
    private final CatalogoService catalogo;

    public Principal(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    public void mostrarMenu() {
        while (true) {
            System.out.println("\n=== LITERALURA ===");
            System.out.println("1. Buscar libro por título (y guardar)");
            System.out.println("2. Listar libros registrados");
            System.out.println("3. Listar autores registrados");
            System.out.println("4. Listar autores vivos en un determinado año");
            System.out.println("5. Listar libros por idioma");
            System.out.println("6. Estadísticas: cantidad de libros por idioma (en/es)");
            System.out.println("0. Salir");
            System.out.print("Selecciona una opción: ");

            String entrada = scanner.nextLine().trim();
            int opcion;
            try {
                opcion = Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Selecciona una de las opciones disponibles (0-6).");
                continue;
            }

            switch (opcion) {
                case 1 -> buscarYGuardarLibroPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosEnAnio();
                case 5 -> listarLibrosPorIdioma();
                case 6 -> mostrarEstadisticasPorIdioma();
                case 0 -> {
                    System.out.println("👋 Saliendo de Literalura. ¡Hasta luego!");
                    return;
                }
                default -> System.out.println("⚠️ No existe la opción seleccionada. Intenta nuevamente (0-6).");
            }
        }
    }

    private void buscarYGuardarLibroPorTitulo() {
        System.out.print("Ingresa el título o palabras clave: ");
        String query = scanner.nextLine().trim();
        if (query.isBlank()) {
            System.out.println("⚠️ El título no puede estar vacío.");
            return;
        }

        var guardado = catalogo.buscarYGuardarPorTitulo(query);
        if (guardado.isPresent()) {
            System.out.println("✅ Libro guardado/recuperado:");
            System.out.println(guardado.get());
        } else {
            System.out.println("🔎 No se encontró ningún resultado para: " + query);
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = catalogo.listarTodosLibros();
        if (libros.isEmpty()) {
            System.out.println("ℹ️ Aún no hay libros guardados. Usa la opción 1 para agregar.");
            return;
        }
        System.out.println("\n=== Libros registrados ===");
        libros.forEach(l -> System.out.printf("- (%d) %s | %s | %s | ↓ %d%n",
                l.getId(), l.getTitulo(),
                l.getAutor() != null ? l.getAutor().getNombre() : "-",
                l.getIdioma(), l.getDescargas()));
        System.out.println("(Total: " + libros.size() + ")");
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = catalogo.listarAutores();
        if (autores.isEmpty()) {
            System.out.println("ℹ️ Aún no hay autores guardados. Usa la opción 1 para agregar libros con autores.");
            return;
        }
        System.out.println("\n=== Autores registrados ===");
        autores.forEach(a -> System.out.printf("- (%d) %s | nacimiento: %s | fallecimiento: %s%n",
                a.getId(), a.getNombre(),
                a.getBirthYear() == null ? "-" : a.getBirthYear(),
                a.getDeathYear() == null ? "-" : a.getDeathYear()));
        System.out.println("(Total: " + autores.size() + ")");
    }

    private void listarAutoresVivosEnAnio() {
        System.out.print("Ingresa el año (por ejemplo 1900): ");
        String entrada = scanner.nextLine().trim();
        int anio;
        try {
            anio = Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            System.out.println("⚠️ Debes ingresar un número de año válido.");
            return;
        }

        List<Autor> vivos = catalogo.listarAutoresVivosEn(anio);
        if (vivos.isEmpty()) {
            System.out.println("ℹ️ No se encontraron autores vivos en " + anio + ".");
            return;
        }
        System.out.println("\n=== Autores vivos en " + anio + " ===");
        vivos.forEach(a -> System.out.printf("- %s (nac: %s, def: %s)%n",
                a.getNombre(),
                a.getBirthYear() == null ? "-" : a.getBirthYear(),
                a.getDeathYear() == null ? "-" : a.getDeathYear()));
        System.out.println("(Total: " + vivos.size() + ")");
    }

    private void listarLibrosPorIdioma() {
        System.out.print("Ingresa el código de idioma (ej: en, es, fr): ");
        String lang = scanner.nextLine().trim();
        if (lang.isBlank()) {
            System.out.println("⚠️ Debes ingresar un código de idioma.");
            return;
        }
        List<Libro> libros = catalogo.listarPorIdioma(lang);
        if (libros.isEmpty()) {
            System.out.println("ℹ️ No hay libros guardados para el idioma: " + lang);
            return;
        }
        System.out.println("\n=== Libros por idioma (" + lang + ") ===");
        libros.forEach(l -> System.out.printf("- (%d) %s | %s | %s | ↓ %d%n",
                l.getId(), l.getTitulo(),
                l.getAutor() != null ? l.getAutor().getNombre() : "-",
                l.getIdioma(), l.getDescargas()));
        System.out.println("(Total: " + libros.size() + ")");
    }

    private void mostrarEstadisticasPorIdioma() {
        List<String> idiomas = List.of("en", "es");
        Map<String, Long> conteo = catalogo.contarPorIdiomas(idiomas);

        System.out.println("\n=== Estadísticas: cantidad de libros por idioma ===");
        for (String lang : idiomas) {
            long c = conteo.getOrDefault(lang, 0L);
            System.out.printf("- %s: %d libro(s)%n", lang, c);
        }
    }
}
