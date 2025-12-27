package com.example.cat.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CatApiClient {
    private static final Logger log = LoggerFactory.getLogger(CatApiClient.class);

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper om = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final String baseUrl;
    private final String apiKey;

    public CatApiClient(String baseUrl, String apiKey) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }

    public <T> T get(String pathWithQuery, TypeReference<T> type, String opName) {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + pathWithQuery))
                .header("x-api-key", apiKey)
                .GET()
                .build();
        return sendJson(req, type, opName);
    }

    public List<String> getRandomImageUrls(String breedId, int limit) {
        String url = "/v1/images/search?limit=" + limit;
        if (breedId != null && !breedId.isBlank()) {
            url += "&breed_ids=" + breedId;
        }
        List<Map<String, Object>> arr = get(url, new TypeReference<>() {}, "GET " + url);
        List<String> out = new ArrayList<>();
        for (Map<String, Object> m : arr) {
            Object u = m.get("url");
            if (u instanceof String s) out.add(s);
        }
        return out;
    }

    private <T> T sendJson(HttpRequest req, TypeReference<T> type, String opName) {
        try {
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() / 100 != 2) {
                log.error("CatAPI error: op={} status={} ts={} body={}",
                        opName, res.statusCode(), Instant.now(), trim(res.body()));
                throw new RuntimeException("CatAPI status " + res.statusCode());
            }
            return om.readValue(res.body(), type);
        } catch (Exception e) {
            log.error("CatAPI exception: op={} ts={} msg={}", opName, Instant.now(), e.toString(), e);
            throw new RuntimeException(e);
        }
    }

    private String trim(String s) {
        if (s == null) return "";
        return s.length() > 700 ? s.substring(0, 700) + "..." : s;
    }
}
