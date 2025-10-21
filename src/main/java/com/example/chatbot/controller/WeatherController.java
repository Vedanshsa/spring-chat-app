package com.example.chatbot.controller;

import com.example.chatbot.service.WeatherService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public Mono<String> getWeather(@RequestParam String city) {
        return weatherService.getWeatherByCity(city);
    }
}
