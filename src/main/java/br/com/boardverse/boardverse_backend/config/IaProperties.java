package br.com.boardverse.boardverse_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "boardverse.ia")
public class IaProperties {

    private String baseUrl = "";

    private String apiKey = "";

    private String modelo = "";

    private int timeoutSegundos = 30;

    private int maxTokens = 4096;

    private String esforcoRaciocinio = "";

    public boolean configurado() {
        return baseUrl != null && !baseUrl.isBlank() && modelo != null && !modelo.isBlank();
    }
}
