package com.example.cat.service;

import com.example.cat.api.CatApiClient;
import com.example.cat.model.Breed;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class CatService {
    private final CatApiClient api;

    private final Cache<String, List<Breed>> breedsCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofHours(12))
            .maximumSize(2)
            .build();

    private volatile Map<String, Breed> breedIndex = new ConcurrentHashMap<>();

    private final Cache<String, String> catOfDayCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofDays(1))
            .maximumSize(10)
            .build();

    public CatService(CatApiClient api) {
        this.api = api;
    }

    public List<Breed> getBreeds(boolean hypoOnly) {
        List<Breed> all = breedsCache.get("all", k -> {
            List<Breed> list = api.get("/v1/breeds", new com.fasterxml.jackson.core.type.TypeReference<>() {}, "GET /v1/breeds");
            Map<String, Breed> idx = list.stream().filter(b -> b.id() != null).collect(Collectors.toMap(Breed::id, b -> b, (a, b) -> a));
            breedIndex = new ConcurrentHashMap<>(idx);
            return list;
        });

        if (!hypoOnly) return all;

        return all.stream()
                .filter(b -> b.hypoallergenic() != null && b.hypoallergenic() == 1)
                .toList();
    }

    public Map<String, Object> getBreedDetails(String breedId) {
        if (breedId == null || breedId.isBlank()) {
            throw new IllegalArgumentException("Parameter 'id' is required");
        }

        getBreeds(false);

        Breed b = breedIndex.get(breedId);
        if (b == null) throw new IllegalArgumentException("Unknown breed: " + breedId);

        List<String> images = api.getRandomImageUrls(breedId, 6);
        return Map.of(
                "breed", b,
                "images", images
        );
    }

    public List<String> getRandomCats(int limit) {
        int lim = Math.max(1, Math.min(50, limit));
        return api.getRandomImageUrls(null, lim);
    }

    public String getCatOfTheDayUrl() {
        return catOfDayCache.get("catOfDay", k -> {
            List<String> urls = api.getRandomImageUrls(null, 1);
            return urls.isEmpty() ? "" : urls.get(0);
        });
    }
}
