package br.com.boardverse.boardverse_backend.dto.pedido;

import java.math.BigDecimal;

import br.com.boardverse.boardverse_backend.dto.cartao.CartaoRequestDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagamentoCartaoRequestDto {

    private Integer cartaoId;

    @Valid
    private CartaoRequestDto novoCartao;

    private Boolean salvarCartao;

    @NotNull(message = "Informe o valor a ser cobrado no cartão")
    @DecimalMin(value = "0.01", message = "O valor cobrado no cartão deve ser maior que zero")
    private BigDecimal valor;
}
