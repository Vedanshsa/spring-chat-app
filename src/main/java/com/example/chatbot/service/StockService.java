package com.example.chatbot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class StockService {
    private final WebClient webClient;
    private final String apiKey;

    public StockService(@Value("${app.alphavantage.base}") String base,
                        @Value("${ALPHA_VANTAGE_KEY:}") String apiKey) {
        this.webClient = WebClient.builder().baseUrl(base).build();
        this.apiKey = apiKey;
    }

    public Mono<Double> getQuote(String symbol) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("function", "GLOBAL_QUOTE")
                        .queryParam("symbol", symbol)
                        .queryParam("apikey", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(Map.class)
                .map(map -> {
                    Object global = map.get("Global Quote");
                    if (!(global instanceof Map)) return null;
                    Map quote = (Map) global;
                    String priceStr = (String) quote.get("05. price");
                    if (priceStr == null) return null;
                    try { return Double.valueOf(priceStr); }
                    catch (Exception e) { return null; }});
    }
}
