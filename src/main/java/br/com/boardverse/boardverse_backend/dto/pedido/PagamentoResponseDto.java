package br.com.boardverse.boardverse_backend.dto.pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagamentoResponseDto {
    private Integer id;
    private Integer cartaoId;
    private String numeroCartaoMascarado;
    private String bandeira;
    private BigDecimal valor;
    private LocalDateTime dataPagamento;
}
