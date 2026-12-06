package br.com.boardverse.boardverse_backend.dto.pedido;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemPedidoResponseDto {
    private Integer itemId;
    private Integer produtoId;
    private String tituloProduto;
    private Integer quantidade;
    private Integer quantidadeTrocada;
    private BigDecimal precoUnitario;
    private BigDecimal subtotal;
}
