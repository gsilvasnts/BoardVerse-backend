package br.com.boardverse.boardverse_backend.dto.notificacao;

import java.time.LocalDateTime;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificacaoResponseDto {
    private Integer id;
    private String mensagem;
    private Boolean lida;
    private LocalDateTime criadoEm;
}
