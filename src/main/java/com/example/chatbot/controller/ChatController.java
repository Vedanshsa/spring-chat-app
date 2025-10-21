package com.example.chatbot.controller;

import com.example.chatbot.dto.ChatRequest;
import com.example.chatbot.dto.ChatResponse;
import com.example.chatbot.service.GeminiService;
import com.example.chatbot.service.NewsService;
import com.example.chatbot.service.StockService;
import com.example.chatbot.service.WeatherService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final GeminiService gemini;
    private final StockService stock;
    private final WeatherService weather;
    private final NewsService news;
    private final ObjectMapper om = new ObjectMapper();

    public ChatController(GeminiService gemini, StockService stock, WeatherService weather, NewsService news) {
        this.gemini = gemini;
        this.stock = stock;
        this.weather = weather;
        this.news = news;
    }

    @PostMapping("/chat")
    public Mono<ResponseEntity<ChatResponse>> chat(@RequestBody ChatRequest req) {
        String userMsg = req.getMessage();
        String systemPrompt = """ When the user requests live data, respond ONLY with a JSON object indicating the tool to call.
      Examples:
      {"tool":"stock","symbol":"AAPL"}
      {"tool":"weather","city":"Mumbai"}
      {"tool":"news","country":"us"}
      Otherwise answer normally in plain text.
      """;

        String prompt = systemPrompt + "\nUser: " + userMsg;

        return Mono.fromCallable(() -> gemini.generateText(prompt))
                .flatMap(geminiResp -> {
                    try {
                        JsonNode node = om.readTree(geminiResp.trim());
                        if (node.has("tool")) {
                            String tool = node.get("tool").asText();
                            switch (tool) {
                                case "stock": {
                                    String symbol = node.get("symbol").asText();
                                    return stock.getQuote(symbol)
                                            .map(price -> new ChatResponse(symbol + " price: " + (price == null ? "N/A" : price.toString())))
                                            .map(ResponseEntity::ok);
                                }
                                case "weather": {
                                    String city = node.get("city").asText();
                                    return weather.currentWeatherByCity(city)
                                            .map(map -> {
                                                Object w = map.get("weather");
                                                Object main = map.get("main");
                                                Object temp = (main instanceof Map) ? ((Map)main).get("temp") : null;
                                                return new ChatResponse("Weather in " + city + ": " + w + ", temp: " + temp);
                                            }).map(ResponseEntity::ok);
                                }
                                case "news": {
                                    String country = node.has("country") ? node.get("country").asText() : "us";
                                    return news.topHeadlines(country)
                                            .map(map -> new ChatResponse("News: " + map.get("articles")))
                                            .map(ResponseEntity::ok);
                                }
                                default:
                                    return Mono.just(ResponseEntity.ok(new ChatResponse(geminiResp)));
                            }
                        }
                    } catch (Exception e) {
                        // not JSON → treat response as regular text
                    }
                    return Mono.just(ResponseEntity.ok(new ChatResponse(geminiResp)));
                });
    }
}
