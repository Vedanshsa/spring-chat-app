package com.example.chatbot.config;

import com.google.genai.Client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GenAiConfig {

  private final String apiKey;

  public GenAiConfig(@Value("${gemini.api-key}") String apiKey) {
    this.apiKey = apiKey;
  }

  @Bean
  public Client genAiClient() {
    return new Client(apiKey);
  }
}
