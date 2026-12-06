package br.com.boardverse.boardverse_backend.dto.chatbot;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.com.boardverse.boardverse_backend.database.enums.AvaliacaoRespostaEnum;
import br.com.boardverse.boardverse_backend.database.enums.PapelMensagemEnum;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MensagemChatResponseDto {
    private Integer id;
    private PapelMensagemEnum papel;
    private String conteudo;
    private List<JogoCitado> jogos;
    private AvaliacaoRespostaEnum avaliacao;
    private String modeloIa;
    private LocalDateTime criadoEm;

    public record JogoCitado(Integer id, String titulo, BigDecimal preco) {
    }
}
