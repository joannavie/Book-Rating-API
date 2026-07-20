package com.example.bookrating.dto;

import java.util.List;

public record TopBookResponse(
        Integer id,
        String title,
        List<String> authors,
        Double averageRating,
        Long reviewCount
) {}
