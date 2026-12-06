package br.com.boardverse.boardverse_backend.dto.chatbot;

import br.com.boardverse.boardverse_backend.database.enums.AvaliacaoRespostaEnum;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackRequestDto {

    @NotNull(message = "Informe se a resposta foi UTIL ou NAO_UTIL")
    private AvaliacaoRespostaEnum avaliacao;
}
