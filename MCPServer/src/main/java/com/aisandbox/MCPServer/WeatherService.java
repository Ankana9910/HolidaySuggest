package com.aisandbox.MCPServer;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service

public class WeatherService {

    private final RestClient restClient;

    public WeatherService(RestClient restClient) {
        this.restClient = restClient;
    }

    @Tool(description = "Get weather forecast for a specific latitude/longitude")
    public String getWeatherForecastByLocation(double latitude, double longitude) {

        return restClient.get()
            .uri("/points/{latitude},{longitude}", latitude, longitude)
            .retrieve()
            .body(String.class);
    }

    @Tool(description = "Get weather alerts for a US state")
    public String getAlerts(
        @ToolParam(description = "Two-letter US state code (e.g. CA, NY)") String state
    ) {
        try {
            return restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/alerts/active")
                    .queryParam("area", state)
                    .build()
                )
                .retrieve()
                .body(String.class);

        } catch (Exception e) {
            return "Error fetching alerts: " + e.getMessage();
        }
    }
//Suggest travel destinations based on weather conditions
    private List<Destination> destinations() {
        return List.of(
                new Destination("Bali", "Indonesia", 30, "tropical"),
                new Destination("Swiss Alps", "Switzerland", 5, "cold"),
                new Destination("Dubai", "UAE", 38, "hot"),
                new Destination("Paris", "France", 18, "temperate"),
                new Destination("Kerala", "India", 28, "tropical"),
                new Destination("Tokyo", "Japan", 20, "temperate")
        );
    }

    @Tool(description = "Suggest holiday destinations based on current weather and user preference")
    public String suggestHolidayDestinations(
            double latitude,
            double longitude,
            @ToolParam(description = "Preference: hot, cold, tropical, temperate") String preference
    ) {

        // 1. Get weather (raw JSON)
        String weatherJson = getWeatherForecastByLocation(latitude, longitude);

        // NOTE: For simplicity we fake parsing here.
        // In real version use Jackson JSON parsing.

        double currentTemp = 25; // fallback if parsing not implemented
        String condition = "clear";

        WeatherInfo weather = new WeatherInfo(currentTemp, condition);

        // 2. Score destinations
        List<DestinationScore> scored = destinations().stream()
                .map(d -> new DestinationScore(d, score(d, weather, preference)))
                .sorted((a, b) -> Double.compare(b.score, a.score))
                .collect(Collectors.toList());

        // 3. Build response
        StringBuilder sb = new StringBuilder();
        sb.append("🌍 Top Holiday Recommendations:\n\n");

        for (int i = 0; i < Math.min(3, scored.size()); i++) {
            DestinationScore ds = scored.get(i);
            sb.append(i + 1)
                    .append(". ")
                    .append(ds.destination.name)
                    .append(" (")
                    .append(ds.destination.country)
                    .append(") - Score: ")
                    .append(ds.score)
                    .append("\n");
        }

        return sb.toString();
    }

    // ---------------- SCORING ----------------

    private double score(Destination d, WeatherInfo w, String preference) {

        double score = 0;

        // preference match
        if (d.climate.equalsIgnoreCase(preference)) {
            score += 50;
        }

        // temperature similarity
        score += 20 - Math.abs(d.idealTemp - w.temperature);

        // bonus for good weather conditions
        if (w.condition.contains("sun")) score += 10;
        if (w.condition.contains("clear")) score += 10;

        return score;
    }

    // ---------------- HELPER CLASS ----------------

    static class DestinationScore {
        Destination destination;
        double score;

        DestinationScore(Destination d, double s) {
            this.destination = d;
            this.score = s;
        }
    }


}