package br.com.boardverse.boardverse_backend.dto.pedido;

import java.util.List;

import br.com.boardverse.boardverse_backend.dto.endereco.EnderecoRequestDto;
import jakarta.validation.Valid;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckoutRequestDto {

    private Integer enderecoEntregaId;

    @Valid
    private EnderecoRequestDto novoEndereco;

    private Boolean salvarEndereco;

    @Valid
    private List<PagamentoCartaoRequestDto> cartoes;

    private String cupomPromocional;

    private List<Integer> cuponsTroca;
}
