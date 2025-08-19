# Literalura – Catálogo de Libros y Autores (Java + Spring Boot + PostgreSQL)

> **Autor:** Martha Brmudez  
> Aplicación de consola que consulta la API de Gutendex, persiste libros y autores, y permite consultas/estadísticas usando Java 17, Spring Boot y PostgreSQL.

---

## 🧭 Tabla de contenidos
- [Características](#-características)
- [Tecnologías](#-tecnologías)
- [Arquitectura y paquetes](#-arquitectura-y-paquetes)
- [Modelo de datos](#-modelo-de-datos)
- [Configuración](#-configuración)
- [Ejecución](#-ejecución)
- [Menú de opciones](#-menú-de-opciones)
- [Ejemplos de uso](#-ejemplos-de-uso)
- [Solución de problemas](#-solución-de-problemas)
- [Buenas prácticas para un gran README](#-buenas-prácticas-para-un-gran-readme)
- [Licencia](#-licencia)

---

## ✨ Características
- Consulta de libros en **Gutendex** (`https://gutendex.com/books/`) con `HttpClient`.
- Conversión **JSON → objetos Java** con **Jackson**.
- Persistencia en **PostgreSQL** con **Spring Data JPA**.
- Catálogo interno con:
    - Búsqueda y **almacenamiento del primer resultado** (primer autor y primer idioma).
    - Listado de **libros** y **autores**.
    - **Autores vivos** en un año (derived queries).
    - **Estadísticas**: cantidad de libros por idioma.

---

## 🛠 Tecnologías
- **Java 17**
- **Spring Boot** (3.x)
    - spring-boot-starter
    - spring-boot-starter-data-jpa
- **PostgreSQL 16** (driver JDBC)
- **Jackson** (2.16.x)
- **Java HttpClient** (java.net.http)

---

## 🧱 Arquitectura y paquetes
src/main/java/com.alura.literalura/
├─ LiteraluraApplication.java # Entry point (CommandLineRunner)
├─ principal/
│ └─ Principal.java # Menú de consola / interacción usuario
├─ service/
│ ├─ ConsumoAPI.java # HttpClient + helpers
│ ├─ IConvierteDatos.java # Interfaz de conversión
│ ├─ ConvierteDatos.java # Jackson ObjectMapper
│ └─ CatalogoService.java # Lógica de dominio (API + repos + reglas)
├─ model/
│ ├─ Book.java # DTO externo (Gutendex)
│ ├─ BooksResponse.java # Wrapper paginado de Gutendex
│ ├─ Person.java # DTO persona (autor/traductor) de Gutendex
│ ├─ Autor.java # Entidad JPA Autor
│ └─ Libro.java # Entidad JPA Libro (ManyToOne Autor)
└─ repository/
├─ AutorRepository.java # JPA + derived queries (incl. vivos en año)
├─ LibroRepository.java # JPA + derived queries (incl. fetch join)
└─ IdiomaConteo.java # Proyección para estadísticas por idioma


---

## 🗃 Modelo de datos

**Autor**
- `id` (PK)
- `nombre` (String, requerido)
- `birthYear` (Integer, nullable)
- `deathYear` (Integer, nullable)

**Libro**
- `id` (PK)
- `titulo` (String, requerido)
- `idioma` (String, requerido, 2–5 chars)
- `descargas` (Integer, requerido)
- `autor` (**ManyToOne** Autor, requerido)

> Regla de negocio: se guarda **solo el primer autor** y **primer idioma** del resultado devuelto por la API.

---

## ⚙️ Configuración

### 1) Variables de entorno (recomendado)
Define en tu entorno (o `.env`, según tu IDE):
```bash
    DB_HOST=localhost
    DB_PORT=5432
    DB_NAME=literalura
    DB_USER=postgres
    DB_PASS=postgres
```

### 2) application.properties
```bash
    spring.application.name=literalura
    server.port=8080
    
    spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:literalura}
    spring.datasource.username=${DB_USER:postgres}
    spring.datasource.password=${DB_PASS:postgres}
    spring.datasource.driver-class-name=org.postgresql.Driver
    
    spring.jpa.hibernate.ddl-auto=update
    spring.jpa.show-sql=false
    spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
    spring.jpa.properties.hibernate.format_sql=false
    
    logging.level.org.hibernate.SQL=OFF
    logging.level.org.hibernate.type.descriptor.sql=OFF
    logging.level.org.hibernate.orm.jdbc.bind=OFF
    logging.level.org.springframework=INFO
    logging.level.com.alura.literalura=INFO
```
### 3) Base de datos
```bash
  CREATE DATABASE literalura;
```

---

## ▶️ Ejecución
Con Maven Wrapper (si está presente) o Maven:
```bash
    # compilar
    mvn clean package -DskipTests
    
    # ejecutar
    mvn spring-boot:run
```
Entrada principal: LiteraluraApplication.

Al iniciar, verás el menú de opciones en consola.

---

## 📜 Menú de opciones
```bash
    1. Buscar libro por título (y guardar)
    2. Listar libros registrados
    3. Listar autores registrados
    4. Listar autores vivos en un determinado año
    5. Listar libros por idioma
    6. Estadísticas: cantidad de libros por idioma
    0. Salir
```
1. busca en Gutendex, toma el primer resultado y lo guarda (si no existía).
2. lista libros desde la DB (usa join fetch para evitar LAZY issues).
3. lista autores guardados.
4. autores vivos en un año (derived queries con nulos contemplados).
5. pide código de idioma (en, es, fr, etc.) y lista libros guardados.
6. muestra conteo por idioma (consulta agrupada en DB).

## 🧪 Ejemplos de uso
1) Buscar libro por título (y guardar)
    ```bash
    Selecciona una opción: 1
    Ingresa el título o palabras clave: Nicholas Nickleby
    ✅ Libro guardado/recuperado:
    Libro{id=1, titulo='Nicholas Nickleby', autor=Dickens, Charles, idioma='en', descargas=15867}
    ```
2) Listar libros registrados
    ```bash
    Selecciona una opción: 2
    === Libros registrados ===
    - (1) Nicholas Nickleby | Dickens, Charles | en | ↓ 15867
    (Total: 1)
    ```
3) Listar autores registrados
    ```bash
   Selecciona una opción: 3
    === Autores registrados ===
    - (1) Dickens, Charles | nacimiento: 1812 | fallecimiento: 1870
    (Total: 1)
    ```
4) Listar autores vivos en un determinado año
    ```bash
    Selecciona una opción: 4
    Ingresa el año (por ejemplo 1900): 1850
    === Autores vivos en 1850 ===
    - Dickens, Charles (nac: 1812, def: 1870)
    (Total: 1)
    ```
5) Listar libros por idioma
    ```bash
    Selecciona una opción: 5
    Ingresa el código de idioma (ej: en, es, fr): en
    === Libros por idioma (en) ===
    - (1) Nicholas Nickleby | Dickens, Charles | en | ↓ 15867
    (Total: 1)
    ```
6) Estadísticas: cantidad de libros por idioma (en/es)
    ```bash
   Selecciona una opción: 6
    === Estadísticas: cantidad de libros por idioma ===
    Por derived queries (en/es):
    - en: 1 libro(s)
    - es: 0 libro(s)
    
    Por Streams (todos los idiomas guardados):
    - en: 1 libro(s)
    ```
7) Salir
    ```bash
    Selecciona una opción: 0
    👋 Saliendo de Literalura. ¡Hasta luego!
    ```

---

## 🩺 Solución de problemas
* Error 301 (redirección) al consultar Gutendex

    Asegúrate de que la base sea https://gutendex.com/books/ (con / final) y que HttpClient use followRedirects.
* LazyInitializationException al listar libros

  El repositorio usa join fetch (findAllWithAutor) y el service lo expone para lectura segura en consola.
* No persiste en DB 
  * Revisa credenciales/config de Postgres. 
  * Verifica que se ejecute buscarYGuardarPorTitulo(...) y aparezcan save(...) en el service. 
  * Comprueba con SQL:
  ```bash
    SELECT COUNT(*) FROM libros;
    SELECT COUNT(*) FROM autores;
  ```
* Demasiado SQL en consola

    spring.jpa.show-sql=false y niveles logging.level.org.hibernate.*=OFF ya lo silencian.