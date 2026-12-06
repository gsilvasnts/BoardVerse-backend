package br.com.boardverse.boardverse_backend.dto.carrinho;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class CarrinhoResponseDto {
    private Integer clienteId;
    private List<ItemCarrinhoResponseDto> itens;
    private BigDecimal subtotal;
    private Integer quantidadeItens;
    private LocalDateTime reservadoAte;
    private Long minutosRestantes;
    private boolean alertaExpiracao;
    private boolean possuiItensExpirados;
    private boolean podeFinalizar;
}
