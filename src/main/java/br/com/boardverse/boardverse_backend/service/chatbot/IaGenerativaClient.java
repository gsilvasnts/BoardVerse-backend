package br.com.boardverse.boardverse_backend.service.chatbot;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import br.com.boardverse.boardverse_backend.config.IaProperties;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class IaGenerativaClient {

    public record Mensagem(String papel, String conteudo) {
    }

    private final IaProperties props;
    private final RestClient restClient;
    private final JsonMapper json = JsonMapper.builder().build();

    public IaGenerativaClient(IaProperties props) {
        this.props = props;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(props.getTimeoutSegundos()));
        RestClient.Builder builder = RestClient.builder().requestFactory(factory);
        if (props.configurado()) {
            builder.baseUrl(props.getBaseUrl());
        }
        if (props.getApiKey() != null && !props.getApiKey().isBlank()) {
            builder.defaultHeader("Authorization", "Bearer " + props.getApiKey());
        }
        this.restClient = builder.build();
    }

    public boolean configurado() {
        return props.configurado();
    }

    public String modelo() {
        return props.getModelo();
    }

    public String gerar(String systemPrompt, List<Mensagem> historico) {
        List<Map<String, String>> mensagens = new ArrayList<>();
        mensagens.add(Map.of("role", "system", "content", systemPrompt));
        historico.forEach(m -> mensagens.add(Map.of("role", m.papel(), "content", m.conteudo())));

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("model", props.getModelo());
        corpo.put("messages", mensagens);
        corpo.put("temperature", 0.4);
        corpo.put("max_tokens", props.getMaxTokens());
        if (props.getEsforcoRaciocinio() != null && !props.getEsforcoRaciocinio().isBlank()) {
            corpo.put("reasoning_effort", props.getEsforcoRaciocinio());
        }

        String resposta = restClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(json.writeValueAsString(corpo))
                .retrieve()
                .body(String.class);

        JsonNode texto = json.readTree(resposta).path("choices").path(0).path("message").path("content");
        if (texto.isMissingNode() || texto.asString().isBlank()) {
            throw new IllegalStateException("A IA retornou uma resposta vazia");
        }
        return texto.asString().trim();
    }
}
