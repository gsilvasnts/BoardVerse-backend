package br.com.boardverse.boardverse_backend.dto.estoque;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntradaEstoqueRequestDto {

    @NotNull(message = "O jogo de tabuleiro é obrigatório")
    private Integer produtoId;

    @NotNull(message = "A quantidade é obrigatória")
    @Min(value = 1, message = "A quantidade deve ser maior que zero")
    private Integer quantidade;

    @NotNull(message = "O valor de custo unitário é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor de custo deve ser maior que zero")
    private BigDecimal custoUnitario;

    @NotNull(message = "O fornecedor é obrigatório")
    private Integer fornecedorId;

    @NotNull(message = "A data de entrada é obrigatória")
    @PastOrPresent(message = "A data de entrada não pode estar no futuro")
    private LocalDate dataEntrada;
}
