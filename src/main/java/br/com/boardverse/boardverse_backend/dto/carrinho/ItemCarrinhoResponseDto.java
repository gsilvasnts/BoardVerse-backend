package br.com.boardverse.boardverse_backend.dto.carrinho;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemCarrinhoResponseDto {
    private Integer itemId;
    private Integer produtoId;
    private String tituloProduto;
    private Integer quantidade;
    private BigDecimal precoUnitario;
    private BigDecimal subtotal;
    private boolean expirado;
}
