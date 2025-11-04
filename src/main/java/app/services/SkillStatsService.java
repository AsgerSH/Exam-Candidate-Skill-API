package app.services;

import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public class SkillStatsService {
    private static final String BASE =
            "https://apiprovider.cphbusinessapps.dk/api/v1/skills/stats?slugs=";

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public CandidateDTO attachSkillStats(CandidateDTO dto) {
        List<SkillDTO> skills = dto.getSkills();
        if (skills == null || skills.isEmpty()) return dto;

        // Collect slugs from DTO
        List<String> slugs = skills.stream()
                .map(SkillDTO::getSlug)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .distinct()
                .toList();
        if (slugs.isEmpty()) return dto;

        // Build URL: slugs=java,spring-boot,postgresql
        String url = BASE + String.join(",", slugs);

        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(8))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

            // If any other status codes than 200, it will still return with no error TODO: need to test
            if (resp.statusCode() != 200) return dto;

            ApiResponse parsed = mapper.readValue(resp.body(), ApiResponse.class);
            if (parsed == null || parsed.data == null) return dto;

            // Lookup by slug - if api return duplicate slug it will keep the first
            Map<String, StatItem> bySlug = parsed.data.stream()
                    .filter(si -> si.slug != null)
                    .collect(Collectors.toMap(si -> si.slug.toLowerCase(), si -> si, (a,b) -> a));

            // Apply stats to matching skills; unknown skills remain nulls (as required)
            for (SkillDTO s : skills) {
                String keyLowercase = s.getSlug() == null ? null : s.getSlug().toLowerCase();
                // If keyLowercase (slug to lowercase) is still null, skips this skill and moves on to the next
                if (keyLowercase == null) continue;

                StatItem si = bySlug.get(keyLowercase);
                if (si != null) {
                    s.setPopularityScore(si.popularityScore);
                    s.setAverageSalary(si.averageSalary);
                }
            }
            return dto;
        } catch (Exception e) {
            // Returns dto if it fails, US said we need to provide empty list if failed
            return dto;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ApiResponse {
        public List<StatItem> data;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StatItem {
        public String slug;
        public Integer popularityScore;
        public Integer averageSalary;
    }
}
