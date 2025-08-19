package com.alura.literalura.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Book {
    private Integer id;
    private String title;

    private List<String> subjects;
    private List<Person> authors;
    private List<String> summaries;
    private List<Person> translators;
    private List<String> bookshelves;
    private List<String> languages;

    private Boolean copyright;

    @JsonAlias("media_type")
    private String mediaType;

    private Map<String, String> formats;

    @JsonAlias("download_count")
    private Integer downloadCount;

    public Book() {
    }

    // --------- Getters / Setters ---------

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<String> getSubjects() { return subjects == null ? Collections.emptyList() : subjects; }
    public void setSubjects(List<String> subjects) { this.subjects = subjects; }

    public List<Person> getAuthors() { return authors == null ? Collections.emptyList() : authors; }
    public void setAuthors(List<Person> authors) { this.authors = authors; }

    public List<String> getSummaries() { return summaries == null ? Collections.emptyList() : summaries; }
    public void setSummaries(List<String> summaries) { this.summaries = summaries; }

    public List<Person> getTranslators() { return translators == null ? Collections.emptyList() : translators; }
    public void setTranslators(List<Person> translators) { this.translators = translators; }

    public List<String> getBookshelves() { return bookshelves == null ? Collections.emptyList() : bookshelves; }
    public void setBookshelves(List<String> bookshelves) { this.bookshelves = bookshelves; }

    public List<String> getLanguages() { return languages == null ? Collections.emptyList() : languages; }
    public void setLanguages(List<String> languages) { this.languages = languages; }

    public Boolean getCopyright() { return copyright; }
    public void setCopyright(Boolean copyright) { this.copyright = copyright; }

    public String getMediaType() { return mediaType; }
    public void setMediaType(String mediaType) { this.mediaType = mediaType; }

    public Map<String, String> getFormats() { return formats; }
    public void setFormats(Map<String, String> formats) { this.formats = formats; }

    public Integer getDownloadCount() { return downloadCount; }
    public void setDownloadCount(Integer downloadCount) { this.downloadCount = downloadCount; }

    // --------- Helpers útiles para consola ---------

    /** Devuelve sólo los nombres de autores (para imprimir). */
    public List<String> getAuthorNames() {
        List<String> names = new ArrayList<>();
        for (Person p : getAuthors()) {
            if (p != null && p.getName() != null) {
                names.add(p.getName());
            }
        }
        return names;
    }

    /** Busca una URL cuyo MIME empiece por el prefijo indicado. */
    public String findFormatUrlByPrefix(String mimePrefix) {
        if (formats == null || formats.isEmpty() || mimePrefix == null) return null;
        for (Map.Entry<String, String> e : formats.entrySet()) {
            if (e.getKey() != null && e.getKey().startsWith(mimePrefix)) {
                return e.getValue();
            }
        }
        return null;
    }

    /** Intenta elegir una URL legible por preferencia. */
    public String findBestTextUrl() {
        String url = findFormatUrlByPrefix("text/html");
        if (url != null) return url;
        url = findFormatUrlByPrefix("text/plain");
        if (url != null) return url;
        url = findFormatUrlByPrefix("application/epub+zip");
        if (url != null) return url;
        url = findFormatUrlByPrefix("application/x-mobipocket-ebook");
        if (url != null) return url;
        url = findFormatUrlByPrefix("application/pdf");
        return url;
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", authors=" + getAuthorNames() +
                ", languages=" + getLanguages() +
                ", downloadCount=" + downloadCount +
                '}';
    }
}
