package br.com.boardverse.boardverse_backend.dto.chatbot;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnviarMensagemRequestDto {

    @NotBlank(message = "A mensagem não pode ser vazia")
    @Size(max = 1000, message = "A mensagem deve ter no máximo 1000 caracteres")
    private String texto;
}
