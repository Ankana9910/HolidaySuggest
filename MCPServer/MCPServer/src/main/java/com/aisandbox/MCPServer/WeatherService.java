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

    @Tool(description = "Get current weather and forecast for any location using latitude and longitude")
    public String getWeatherForecastByLocation(
            @ToolParam(description = "Latitude of the location") double latitude,
            @ToolParam(description = "Longitude of the location") double longitude) {

        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/forecast")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("current",
                                    "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m")
                            .queryParam("hourly",
                                    "temperature_2m,precipitation_probability,weather_code")
                            .queryParam("forecast_days", 3)
                            .build())
                    .retrieve()
                    .body(String.class);

        } catch (Exception e) {
            return "Error fetching weather: " + e.getMessage();
        }
    }

    @Tool(description = "Suggest holiday destinations based on current weather and user preference")
    public String suggestHolidayDestinations(
            @ToolParam(description = "Latitude of user's location") double latitude,
            @ToolParam(description = "Longitude of user's location") double longitude,
            @ToolParam(description = "Preference: hot, cold, tropical, temperate") String preference) {

        // Get actual weather
        String weatherJson = getWeatherForecastByLocation(latitude, longitude);

        /*
         * For now we use a default temperature.
         * In production, parse weatherJson using Jackson.
         */
        double currentTemp = 25;
        String condition = "clear";

        WeatherInfo weather = new WeatherInfo(currentTemp, condition);

        List<DestinationScore> scored = destinations().stream()
                .map(d -> new DestinationScore(
                        d,
                        score(d, weather, preference)))
                .sorted((a, b) -> Double.compare(b.score, a.score))
                .collect(Collectors.toList());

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
                    .append(String.format("%.2f", ds.score))
                    .append("\n");
        }

        return sb.toString();
    }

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

    private double score(
            Destination d,
            WeatherInfo w,
            String preference) {

        double score = 0;

        // Preference match
        if (d.climate.equalsIgnoreCase(preference)) {
            score += 50;
        }

        // Temperature similarity
        score += 20 - Math.abs(d.idealTemp - w.temperature);

        // Weather condition bonus
        if (w.condition.toLowerCase().contains("sun")) {
            score += 10;
        }

        if (w.condition.toLowerCase().contains("clear")) {
            score += 10;
        }

        return score;
    }

    static class DestinationScore {

        Destination destination;
        double score;

        DestinationScore(Destination destination, double score) {
            this.destination = destination;
            this.score = score;
        }
    }
}