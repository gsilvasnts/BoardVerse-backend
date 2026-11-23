package br.com.boardverse.boardverse_backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.converter.PedidoMapper;
import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import br.com.boardverse.boardverse_backend.database.model.CupomEntity;
import br.com.boardverse.boardverse_backend.database.model.ItemPedidoEntity;
import br.com.boardverse.boardverse_backend.database.model.ItemTrocaEntity;
import br.com.boardverse.boardverse_backend.database.model.PedidoEntity;
import br.com.boardverse.boardverse_backend.database.model.SolicitacaoTrocaEntity;
import br.com.boardverse.boardverse_backend.database.repository.SolicitacaoTrocaRepository;
import br.com.boardverse.boardverse_backend.dto.troca.ItemTrocaRequestDto;
import br.com.boardverse.boardverse_backend.dto.troca.SolicitarTrocaRequestDto;
import br.com.boardverse.boardverse_backend.dto.troca.TrocaResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrocaService {

    private final SolicitacaoTrocaRepository solicitacaoTrocaRepository;
    private final PedidoService pedidoService;
    private final EstoqueService estoqueService;
    private final CupomService cupomService;
    private final NotificacaoService notificacaoService;
    private final PedidoMapper pedidoMapper;

    @Transactional
    public TrocaResponseDto solicitar(Integer clienteId, Integer pedidoId, SolicitarTrocaRequestDto dto) {
        PedidoEntity pedido = pedidoService.buscarEntidade(pedidoId);
        if (pedido.getCliente() == null || !pedido.getCliente().getId().equals(clienteId)) {
            throw new NotFoundException("Pedido não encontrado para este cliente");
        }
        if (pedido.getStatus() != StatusPedidoEnum.ENTREGUE) {
            throw new BadRequestException("Somente pedidos ENTREGUES podem receber solicitação de troca");
        }

        SolicitacaoTrocaEntity troca = SolicitacaoTrocaEntity.builder()
                .pedido(pedido)
                .status(StatusPedidoEnum.EM_TROCA)
                .motivo(dto.getMotivo())
                .valorTotal(BigDecimal.ZERO)
                .criadoEm(LocalDateTime.now())
                .atualizadoEm(LocalDateTime.now())
                .build();

        Map<Integer, Integer> emTrocaAtiva = quantidadesEmTrocaAtiva(pedido.getId());

        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            pedido.getItens().stream()
                    .filter(i -> saldoTrocavel(i, emTrocaAtiva) > 0)
                    .forEach(i -> adicionarItem(troca, i, saldoTrocavel(i, emTrocaAtiva)));
        } else {
            Set<Integer> ids = new HashSet<>();
            for (ItemTrocaRequestDto item : dto.getItens()) {
                if (!ids.add(item.getItemPedidoId())) {
                    throw new BadRequestException("O item " + item.getItemPedidoId() + " foi informado mais de uma vez");
                }
                ItemPedidoEntity itemPedido = pedido.getItens().stream()
                        .filter(i -> i.getId().equals(item.getItemPedidoId())).findFirst()
                        .orElseThrow(() -> new NotFoundException("Item " + item.getItemPedidoId() + " não pertence ao pedido"));
                int saldo = saldoTrocavel(itemPedido, emTrocaAtiva);
                if (item.getQuantidade() > saldo) {
                    throw new BadRequestException("Quantidade para troca de \"" + itemPedido.getProduto().getTitulo()
                            + "\" excede o disponível (" + saldo + ")");
                }
                adicionarItem(troca, itemPedido, item.getQuantidade());
            }
        }

        if (troca.getItens().isEmpty()) {
            throw new BadRequestException("Não há itens disponíveis para troca neste pedido");
        }

        troca.setTrocaTotal(emTrocaAtiva.isEmpty() && abrangeTodoSaldo(pedido, troca));
        if (troca.getTrocaTotal()) {
            pedidoService.alterarStatus(pedido, StatusPedidoEnum.EM_TROCA);
        }
        return pedidoMapper.toTrocaDto(solicitacaoTrocaRepository.save(troca));
    }

    @Transactional(readOnly = true)
    public List<TrocaResponseDto> listar(StatusPedidoEnum status) {
        List<SolicitacaoTrocaEntity> trocas = status == null
                ? solicitacaoTrocaRepository.findAllByOrderByCriadoEmDesc()
                : solicitacaoTrocaRepository.findByStatusOrderByCriadoEmAsc(status);
        return trocas.stream().map(pedidoMapper::toTrocaDto).toList();
    }

    @Transactional(readOnly = true)
    public List<TrocaResponseDto> listarDoCliente(Integer clienteId) {
        return solicitacaoTrocaRepository.findByPedidoClienteIdOrderByCriadoEmDesc(clienteId).stream()
                .map(pedidoMapper::toTrocaDto).toList();
    }

    @Transactional(readOnly = true)
    public TrocaResponseDto buscarPorId(Integer trocaId) {
        return pedidoMapper.toTrocaDto(buscarEntidade(trocaId));
    }

    @Transactional
    public TrocaResponseDto autorizar(Integer trocaId) {
        SolicitacaoTrocaEntity troca = buscarEntidade(trocaId);
        exigirStatus(troca, StatusPedidoEnum.EM_TROCA);

        if (troca.getTrocaTotal()) {
            pedidoService.alterarStatus(troca.getPedido(), StatusPedidoEnum.TROCA_AUTORIZADA);
        }
        troca.setStatus(StatusPedidoEnum.TROCA_AUTORIZADA);
        troca.setAtualizadoEm(LocalDateTime.now());

        notificacaoService.notificar(troca.getPedido().getCliente(), "Sua troca #" + troca.getId() + " do pedido #"
                + troca.getPedido().getId() + " foi AUTORIZADA. Envie os jogos para análise.");
        return pedidoMapper.toTrocaDto(solicitacaoTrocaRepository.save(troca));
    }

    @Transactional
    public TrocaResponseDto confirmarRecebimento(Integer trocaId, boolean retornarEstoque) {
        SolicitacaoTrocaEntity troca = buscarEntidade(trocaId);
        exigirStatus(troca, StatusPedidoEnum.TROCA_AUTORIZADA);
        PedidoEntity pedido = troca.getPedido();

        for (ItemTrocaEntity item : troca.getItens()) {
            ItemPedidoEntity itemPedido = item.getItemPedido();
            int jaTrocado = itemPedido.getQuantidadeTrocada() == null ? 0 : itemPedido.getQuantidadeTrocada();
            itemPedido.setQuantidadeTrocada(jaTrocado + item.getQuantidade());
            if (retornarEstoque) {
                estoqueService.reentrada(itemPedido.getProduto(), item.getQuantidade());
            }
        }

        CupomEntity cupom = cupomService.gerarCupomTroca(pedido.getCliente(), troca.getValorTotal(), pedido,
                "Troca #" + troca.getId() + " do pedido #" + pedido.getId());

        if (troca.getTrocaTotal()) {
            pedidoService.alterarStatus(pedido, StatusPedidoEnum.TROCADO);
        }
        troca.setStatus(StatusPedidoEnum.TROCADO);
        troca.setRetornouEstoque(retornarEstoque);
        troca.setCupomGerado(cupom);
        troca.setAtualizadoEm(LocalDateTime.now());

        notificacaoService.notificar(pedido.getCliente(), "Recebemos os jogos da troca #" + troca.getId()
                + ". Um cupom de troca de R$ " + cupom.getValor() + " (" + cupom.getCodigo()
                + ") foi disponibilizado na sua conta.");
        return pedidoMapper.toTrocaDto(solicitacaoTrocaRepository.save(troca));
    }

    private Map<Integer, Integer> quantidadesEmTrocaAtiva(Integer pedidoId) {
        Map<Integer, Integer> quantidades = new HashMap<>();
        solicitacaoTrocaRepository.findByPedidoIdAndStatusIn(pedidoId, StatusPedidoEnum.STATUS_TROCA_ATIVA)
                .forEach(t -> t.getItens().forEach(i ->
                        quantidades.merge(i.getItemPedido().getId(), i.getQuantidade(), Integer::sum)));
        return quantidades;
    }

    private int saldoTrocavel(ItemPedidoEntity itemPedido, Map<Integer, Integer> emTrocaAtiva) {
        return itemPedido.getQuantidadeDisponivelParaTroca() - emTrocaAtiva.getOrDefault(itemPedido.getId(), 0);
    }

    private boolean abrangeTodoSaldo(PedidoEntity pedido, SolicitacaoTrocaEntity troca) {
        Map<Integer, Integer> nestaTroca = new HashMap<>();
        troca.getItens().forEach(i -> nestaTroca.merge(i.getItemPedido().getId(), i.getQuantidade(), Integer::sum));
        return pedido.getItens().stream()
                .allMatch(i -> i.getQuantidadeDisponivelParaTroca() - nestaTroca.getOrDefault(i.getId(), 0) <= 0);
    }

    private void adicionarItem(SolicitacaoTrocaEntity troca, ItemPedidoEntity itemPedido, int quantidade) {
        troca.getItens().add(ItemTrocaEntity.builder().solicitacao(troca).itemPedido(itemPedido).quantidade(quantidade).build());
        troca.setValorTotal(troca.getValorTotal().add(itemPedido.getPrecoUnitario().multiply(BigDecimal.valueOf(quantidade))));
    }

    private void exigirStatus(SolicitacaoTrocaEntity troca, StatusPedidoEnum esperado) {
        if (troca.getStatus() != esperado) {
            throw new BadRequestException("A troca #" + troca.getId() + " está com status " + troca.getStatus()
                    + "; esperado " + esperado);
        }
    }

    private SolicitacaoTrocaEntity buscarEntidade(Integer trocaId) {
        return solicitacaoTrocaRepository.findById(trocaId).orElseThrow(() -> new NotFoundException("Troca não encontrada"));
    }
}
