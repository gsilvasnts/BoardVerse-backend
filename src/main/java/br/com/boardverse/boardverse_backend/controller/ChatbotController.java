package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.chatbot.EnviarMensagemRequestDto;
import br.com.boardverse.boardverse_backend.dto.chatbot.FeedbackRequestDto;
import br.com.boardverse.boardverse_backend.dto.chatbot.MensagemChatResponseDto;
import br.com.boardverse.boardverse_backend.service.chatbot.ChatbotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/cliente/{clienteId}/chat")
public class ChatbotController {

    private final ChatbotService chatbotService;

    @PostMapping("/mensagens")
    @ResponseStatus(HttpStatus.CREATED)
    public MensagemChatResponseDto enviar(@PathVariable Integer clienteId,
            @Valid @RequestBody EnviarMensagemRequestDto dto) {
        return chatbotService.enviarMensagem(clienteId, dto.getTexto());
    }

    @GetMapping("/mensagens")
    public List<MensagemChatResponseDto> historico(@PathVariable Integer clienteId) {
        return chatbotService.historicoDoCliente(clienteId);
    }

    @PostMapping("/mensagens/{mensagemId}/feedback")
    public MensagemChatResponseDto avaliar(@PathVariable Integer clienteId, @PathVariable Integer mensagemId,
            @Valid @RequestBody FeedbackRequestDto dto) {
        return chatbotService.avaliar(clienteId, mensagemId, dto.getAvaliacao());
    }
}
