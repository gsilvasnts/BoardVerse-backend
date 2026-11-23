package br.com.boardverse.boardverse_backend.dto.estoque;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.com.boardverse.boardverse_backend.database.enums.TipoEntradaEstoqueEnum;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntradaEstoqueResponseDto {
    private Integer id;
    private Integer produtoId;
    private String tituloProduto;
    private Integer quantidade;
    private BigDecimal custoUnitario;
    private String fornecedor;
    private LocalDate dataEntrada;
    private TipoEntradaEstoqueEnum tipo;
}
