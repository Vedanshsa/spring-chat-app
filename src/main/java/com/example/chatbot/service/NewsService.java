package com.example.chatbot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class NewsService {
    private final WebClient webClient;
    private final String apiKey;

    public NewsService(@Value("${app.newsapi.base}") String base,
                       @Value("${NEWSAPI_KEY:}") String apiKey) {
        this.webClient = WebClient.builder().baseUrl(base).build();
        this.apiKey = apiKey;}
    public Mono<Map> topHeadlines(String country) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/top-headlines")
                        .queryParam("country", country)
                        .queryParam("apiKey", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(Map.class);
    }
}
