package br.com.boardverse.boardverse_backend.dto.troca;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemTrocaResponseDto {
    private Integer itemPedidoId;
    private Integer produtoId;
    private String tituloProduto;
    private Integer quantidade;
    private BigDecimal valorUnitario;
}
