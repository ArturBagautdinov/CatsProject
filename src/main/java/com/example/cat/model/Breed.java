package com.example.cat.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Breed(
        String id,
        String name,
        String description,
        String temperament,
        String origin,
        String life_span,
        Integer hypoallergenic,
        Integer adaptability,
        Integer affection_level,
        Integer intelligence
) {}
