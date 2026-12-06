package br.com.boardverse.boardverse_backend.dto.auditoria;

import java.time.LocalDateTime;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogTransacaoResponseDto {
    private Long id;
    private LocalDateTime dataHora;
    private String usuario;
    private String operacao;
    private String entidade;
    private String entidadeId;
    private String camposAlterados;
    private String dadosAnteriores;
    private String dadosNovos;
}
