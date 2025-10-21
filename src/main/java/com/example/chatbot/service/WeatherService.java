package com.example.chatbot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.Map;

@Service
public class WeatherService {
  private final WebClient webClient;
  private final String apiKey;

  public WeatherService(@Value("${app.weatherapi.base}") String base,
                        @Value("${app.weatherapi.api-key}") String apiKey) {
    this.webClient = WebClient.builder().baseUrl(base).build();
    this.apiKey = apiKey;
  }

  public Mono<String> getWeatherByCity(String city) {
    return webClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/current.json")
            .queryParam("key", apiKey)
            .queryParam("q", city)
            .build())
        .retrieve()
        .bodyToMono(Map.class)
        .map(map -> {
            if(!map.containsKey("current")) return "Weather data not available";
            Map current = (Map) map.get("current");
            Map condition = (Map) current.get("condition");
            double temp = current.get("temp_c") != null ? (Double) current.get("temp_c") : 0.0;
            String text = condition.get("text") != null ? condition.get("text").toString() : "Unknown";
            double wind = current.get("wind_kph") != null ? (Double) current.get("wind_kph") : 0.0;
            int humidity = current.get("humidity") != null ? (Integer) current.get("humidity") : 0;
            return String.format(
                "Weather in %s: %s, Temp: %.1f°C, Wind: %.1f kph, Humidity: %d%%",
                city, text, temp, wind, humidity
            );
        });
  }
}
