package br.com.boardverse.boardverse_backend.dto.pedido;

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
public class PedidoResponseDto {
    private Integer id;
    private Integer clienteId;
    private String nomeCliente;
    private StatusPedidoEnum status;
    private EnderecoPedidoResponseDto enderecoEntrega;
    private List<ItemPedidoResponseDto> itens;
    private BigDecimal subtotal;
    private BigDecimal custoEnvio;
    private BigDecimal total;
    private BigDecimal valorCupons;
    private BigDecimal valorCartoes;
    private List<CupomResponseDto> cuponsUtilizados;
    private List<PagamentoResponseDto> pagamentos;
    private CupomResponseDto cupomTrocoGerado;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;
}
