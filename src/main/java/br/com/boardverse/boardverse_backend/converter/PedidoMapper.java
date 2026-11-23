package br.com.boardverse.boardverse_backend.converter;

import java.math.BigDecimal;
import java.util.Comparator;

import org.springframework.stereotype.Component;

import br.com.boardverse.boardverse_backend.database.model.*;
import br.com.boardverse.boardverse_backend.dto.cupom.CupomResponseDto;
import br.com.boardverse.boardverse_backend.dto.pedido.*;
import br.com.boardverse.boardverse_backend.dto.troca.ItemTrocaResponseDto;
import br.com.boardverse.boardverse_backend.dto.troca.TrocaResponseDto;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PedidoMapper {

    private final CupomMapper cupomMapper;

    public PedidoResponseDto toResponseDto(PedidoEntity p, CupomEntity cupomTroco) {
        BigDecimal valorCartoes = p.getPagamentos().stream().map(PagamentoEntity::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        return PedidoResponseDto.builder()
                .id(p.getId())
                .clienteId(p.getCliente() != null ? p.getCliente().getId() : null)
                .nomeCliente(p.getCliente() != null ? p.getCliente().getNome() : null)
                .status(p.getStatus())
                .enderecoEntrega(toEnderecoDto(p.getEnderecoEntrega()))
                .itens(p.getItens().stream()
                        .sorted(Comparator.comparing(ItemPedidoEntity::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                        .map(this::toItemDto).toList())
                .subtotal(p.getSubtotal())
                .custoEnvio(p.getCustoEnvio())
                .total(p.getTotal())
                .valorCupons(p.getValorCupons())
                .valorCartoes(valorCartoes)
                .cuponsUtilizados(p.getCupons().stream().map(cupomMapper::toResponseDto).toList())
                .pagamentos(p.getPagamentos().stream().map(this::toPagamentoDto).toList())
                .cupomTrocoGerado(cupomTroco != null ? cupomMapper.toResponseDto(cupomTroco) : null)
                .criadoEm(p.getCriadoEm())
                .atualizadoEm(p.getAtualizadoEm())
                .build();
    }

    public PedidoResponseDto toResponseDto(PedidoEntity p) {
        return toResponseDto(p, null);
    }

    public ItemPedidoResponseDto toItemDto(ItemPedidoEntity i) {
        return ItemPedidoResponseDto.builder()
                .itemId(i.getId())
                .produtoId(i.getProduto().getId())
                .tituloProduto(i.getProduto().getTitulo())
                .quantidade(i.getQuantidade())
                .quantidadeTrocada(i.getQuantidadeTrocada() == null ? 0 : i.getQuantidadeTrocada())
                .precoUnitario(i.getPrecoUnitario())
                .subtotal(i.getPrecoUnitario().multiply(BigDecimal.valueOf(i.getQuantidade())))
                .build();
    }

    public PagamentoResponseDto toPagamentoDto(PagamentoEntity pg) {
        return PagamentoResponseDto.builder()
                .id(pg.getId())
                .cartaoId(pg.getCartao() != null ? pg.getCartao().getId() : null)
                .numeroCartaoMascarado(pg.getNumeroCartaoMascarado())
                .bandeira(pg.getBandeira())
                .valor(pg.getValor())
                .dataPagamento(pg.getDataPagamento())
                .build();
    }

    public EnderecoPedidoResponseDto toEnderecoDto(EnderecoPedidoEmbeddable e) {
        if (e == null) {
            return null;
        }
        return EnderecoPedidoResponseDto.builder()
                .apelido(e.getApelido())
                .tipoResidencia(e.getTipoResidencia())
                .tipoLogradouro(e.getTipoLogradouro())
                .logradouro(e.getLogradouro())
                .numero(e.getNumero())
                .bairro(e.getBairro())
                .cep(e.getCep())
                .cidade(e.getCidade())
                .estado(e.getEstado())
                .pais(e.getPais())
                .observacoes(e.getObservacoes())
                .build();
    }

    public TrocaResponseDto toTrocaDto(SolicitacaoTrocaEntity t) {
        CupomResponseDto cupom = t.getCupomGerado() != null ? cupomMapper.toResponseDto(t.getCupomGerado()) : null;
        ClienteEntity cliente = t.getPedido().getCliente();
        return TrocaResponseDto.builder()
                .id(t.getId())
                .pedidoId(t.getPedido().getId())
                .clienteId(cliente != null ? cliente.getId() : null)
                .nomeCliente(cliente != null ? cliente.getNome() : null)
                .status(t.getStatus())
                .motivo(t.getMotivo())
                .trocaTotal(t.getTrocaTotal())
                .itens(t.getItens().stream().map(i -> ItemTrocaResponseDto.builder()
                        .itemPedidoId(i.getItemPedido().getId())
                        .produtoId(i.getItemPedido().getProduto().getId())
                        .tituloProduto(i.getItemPedido().getProduto().getTitulo())
                        .quantidade(i.getQuantidade())
                        .valorUnitario(i.getItemPedido().getPrecoUnitario())
                        .build()).toList())
                .valorTotal(t.getValorTotal())
                .retornouEstoque(t.getRetornouEstoque())
                .cupomGerado(cupom)
                .criadoEm(t.getCriadoEm())
                .atualizadoEm(t.getAtualizadoEm())
                .build();
    }
}
