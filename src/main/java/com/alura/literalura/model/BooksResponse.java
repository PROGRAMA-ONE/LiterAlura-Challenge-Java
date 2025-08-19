package com.alura.literalura.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Collections;
import java.util.List;

public class BooksResponse {
    private Integer count;

    private String next;

    private String previous;

    @JsonAlias("results")
    private List<Book> results;

    public BooksResponse() {
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public String getNext() {
        return next;
    }

    public void setNext(String next) {
        this.next = next;
    }

    public String getPrevious() {
        return previous;
    }

    public void setPrevious(String previous) {
        this.previous = previous;
    }

    public List<Book> getResults() {
        return results == null ? Collections.emptyList() : results;
    }

    public void setResults(List<Book> results) {
        this.results = results;
    }

    public boolean hasNextPage() {
        return next != null && !next.isBlank();
    }

    public boolean isEmpty() {
        return getResults().isEmpty();
    }

    @Override
    public String toString() {
        return "BooksResponse{" +
                "count=" + count +
                ", next='" + next + '\'' +
                ", previous='" + previous + '\'' +
                ", results=" + getResults().size() +
                '}';
    }
}
