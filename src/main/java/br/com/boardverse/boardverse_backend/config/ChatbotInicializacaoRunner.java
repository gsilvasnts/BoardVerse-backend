package br.com.boardverse.boardverse_backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import br.com.boardverse.boardverse_backend.service.chatbot.TreinamentoModeloService;
import lombok.RequiredArgsConstructor;

@Component
@Order(3)
@RequiredArgsConstructor
public class ChatbotInicializacaoRunner implements CommandLineRunner {

    private final TreinamentoModeloService treinamentoService;

    @Override
    public void run(String... args) {
        treinamentoService.inicializar();
    }
}
