package br.com.boardverse.boardverse_backend.dto.cupom;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.com.boardverse.boardverse_backend.database.enums.TipoCupomEnum;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CupomResponseDto {
    private Integer id;
    private String nome;
    private String codigo;
    private BigDecimal valor;
    private BigDecimal valorMinimoPedido;
    private LocalDate validade;
    private TipoCupomEnum tipoCupom;
    private Boolean ativo;
    private Boolean utilizado;
    private Integer pedidoOrigemId;
}
