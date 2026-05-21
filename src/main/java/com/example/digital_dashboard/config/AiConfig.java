package com.example.digital_dashboard.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
public class AiConfig {

    private static final Logger log = LoggerFactory.getLogger(AiConfig.class);

    @Value("${OLLAMA_BASE_URL:}")
    private String ollamaUrl;

    @Value("${OLLAMA_MODEL:qwen3:4b}")
    private String ollamaModel;

    @Value("${DEEPSEEK_API_KEY:}")
    private String deepseekKey;

    @Value("${ANTHROPIC_API_KEY:}")
    private String anthropicKey;

    public enum Provider { OLLAMA, DEEPSEEK, CLAUDE, NONE }

    private volatile Provider provider;
    private volatile String model;
    private volatile String baseUrl;
    private volatile String authHeader;

    public boolean isConfigured() {
        return getProvider() != Provider.NONE;
    }

    public Provider getProvider() {
        if (provider == null) {
            synchronized (this) {
                if (provider == null) {
                    if (ollamaUrl != null && !ollamaUrl.isBlank()) {
                        provider = Provider.OLLAMA;
                        model = ollamaModel;
                        baseUrl = ollamaUrl;
                        authHeader = null;
                        log.info("AI provider: Ollama (model: {}, url: {})", model, baseUrl);
                    } else if (deepseekKey != null && !deepseekKey.isBlank()) {
                        provider = Provider.DEEPSEEK;
                        model = "deepseek-chat";
                        baseUrl = "https://api.deepseek.com";
                        authHeader = "Bearer " + deepseekKey;
                        log.info("AI provider: DeepSeek (model: {})", model);
                    } else if (anthropicKey != null && !anthropicKey.isBlank()) {
                        provider = Provider.CLAUDE;
                        model = "claude-sonnet-4-6";
                        baseUrl = "https://api.anthropic.com";
                        authHeader = anthropicKey;
                        log.info("AI provider: Claude (model: {})", model);
                    } else {
                        provider = Provider.NONE;
                        log.warn("No AI configured. Set OLLAMA_BASE_URL, DEEPSEEK_API_KEY, or ANTHROPIC_API_KEY.");
                    }
                }
            }
        }
        return provider;
    }

    public String getModel() { getProvider(); return model; }
    public String getBaseUrl() { getProvider(); return baseUrl; }
    public Provider getProviderType() { return getProvider(); }

    @Bean
    public RestClient aiRestClient() {
        getProvider();
        return RestClient.builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
