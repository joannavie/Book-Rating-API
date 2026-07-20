package com.example.bookrating.dto;

import java.util.List;

public record PagedBookSearchResponse(
        int count,
        int page,
        boolean hasNext,
        boolean hasPrevious,
        List<BookDto> books
) {}
