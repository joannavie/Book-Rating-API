package com.example.bookrating.dto;

import java.util.List;

public class BookSearchResponse {

    private List<BookDto> books;

    public BookSearchResponse() {
    }

    public BookSearchResponse(List<BookDto> books) {
        this.books = books;
    }

    public List<BookDto> getBooks() {
        return books;
    }

    public void setBooks(List<BookDto> books) {
        this.books = books;
    }
}
