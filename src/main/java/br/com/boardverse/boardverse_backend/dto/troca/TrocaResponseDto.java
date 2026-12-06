package br.com.boardverse.boardverse_backend.dto.troca;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import br.com.boardverse.boardverse_backend.dto.cupom.CupomResponseDto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrocaResponseDto {
    private Integer id;
    private Integer pedidoId;
    private Integer clienteId;
    private String nomeCliente;
    private StatusPedidoEnum status;
    private String motivo;
    private Boolean trocaTotal;
    private List<ItemTrocaResponseDto> itens;
    private BigDecimal valorTotal;
    private Boolean retornouEstoque;
    private CupomResponseDto cupomGerado;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;
}
