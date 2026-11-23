package br.com.boardverse.boardverse_backend.dto.cupom;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CupomPromocionalRequestDto {

    @NotBlank(message = "O nome do cupom é obrigatório")
    private String nome;

    @NotBlank(message = "O código do cupom é obrigatório")
    @Pattern(regexp = "^[A-Za-z0-9_-]{3,30}$", message = "O código deve ter de 3 a 30 caracteres alfanuméricos")
    private String codigo;

    @NotNull(message = "O valor do cupom é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor do cupom deve ser maior que zero")
    private BigDecimal valor;

    @DecimalMin(value = "0.00", message = "O valor mínimo do pedido não pode ser negativo")
    private BigDecimal valorMinimoPedido;

    @FutureOrPresent(message = "A validade não pode estar no passado")
    private LocalDate validade;
}
