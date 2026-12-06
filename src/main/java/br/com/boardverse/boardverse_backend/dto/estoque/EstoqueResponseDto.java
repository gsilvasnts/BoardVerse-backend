package br.com.boardverse.boardverse_backend.dto.estoque;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstoqueResponseDto {
    private Integer produtoId;
    private String tituloProduto;
    private Integer quantidadeDisponivel;
    private Integer quantidadeReservada;
    private Integer saldoLivre;
    private BigDecimal maiorCusto;
    private BigDecimal precoVenda;
}
