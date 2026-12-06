package br.com.boardverse.boardverse_backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.config.ParametrosSistema;
import br.com.boardverse.boardverse_backend.converter.PedidoMapper;
import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import br.com.boardverse.boardverse_backend.database.model.*;
import br.com.boardverse.boardverse_backend.database.repository.PedidoRepository;
import br.com.boardverse.boardverse_backend.dto.endereco.EnderecoResponseDto;
import br.com.boardverse.boardverse_backend.dto.cartao.CartaoResponseDto;
import br.com.boardverse.boardverse_backend.dto.pedido.CheckoutRequestDto;
import br.com.boardverse.boardverse_backend.dto.pedido.PagamentoCartaoRequestDto;
import br.com.boardverse.boardverse_backend.dto.pedido.PedidoResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.ConflictException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PedidoMapper pedidoMapper;
    private final ClienteService clienteService;
    private final CarrinhoService carrinhoService;
    private final EstoqueService estoqueService;
    private final CupomService cupomService;
    private final NotificacaoService notificacaoService;
    private final FreteService freteService;

    @Transactional
    public PedidoResponseDto finalizarCompra(Integer clienteId, CheckoutRequestDto dto) {
        List<String> alertas = carrinhoService.revalidarEstoque(clienteId);
        if (!alertas.isEmpty()) {
            throw new ConflictException("O estoque de alguns jogos mudou. Revise o carrinho antes de finalizar.", alertas);
        }

        ClienteEntity cliente = clienteService.buscarEntidadePorId(clienteId);
        if (!Boolean.TRUE.equals(cliente.getAtivo())) {
            throw new BadRequestException("Cliente inativo");
        }
        CarrinhoEntity carrinho = carrinhoService.buscarParaCheckout(clienteId);

        EnderecoEntity endereco = resolverEndereco(cliente, dto);

        BigDecimal subtotal = carrinho.getItens().stream()
                .map(i -> i.getProduto().getPreco().multiply(BigDecimal.valueOf(i.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int quantidadeJogos = carrinho.getItens().stream().mapToInt(ItemCarrinhoEntity::getQuantidade).sum();
        BigDecimal frete = freteService.calcular(endereco.getCidade().getEstado(), quantidadeJogos).getValorFrete();
        BigDecimal total = subtotal.add(frete);

        List<CupomEntity> cupons = resolverCupons(cliente, dto, subtotal);
        BigDecimal somaCupons = cupons.stream().map(CupomEntity::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        validarCuponsExcedentes(cupons, somaCupons, total);

        BigDecimal valorCupons = somaCupons.min(total);
        BigDecimal restante = total.subtract(valorCupons);
        BigDecimal excedente = somaCupons.subtract(total).max(BigDecimal.ZERO);

        PedidoEntity pedido = PedidoEntity.builder()
                .cliente(cliente)
                .enderecoEntrega(EnderecoPedidoEmbeddable.de(endereco))
                .subtotal(subtotal)
                .custoEnvio(frete)
                .valorCupons(valorCupons)
                .total(total)
                .status(StatusPedidoEnum.EM_PROCESSAMENTO)
                .criadoEm(LocalDateTime.now())
                .atualizadoEm(LocalDateTime.now())
                .build();
        pedido.getCupons().addAll(cupons);
        pedido.getPagamentos().addAll(resolverPagamentos(cliente, pedido, dto.getCartoes(), restante, !cupons.isEmpty()));

        carrinho.getItens().forEach(i -> pedido.getItens().add(ItemPedidoEntity.builder()
                .pedido(pedido)
                .produto(i.getProduto())
                .quantidade(i.getQuantidade())
                .precoUnitario(i.getProduto().getPreco())
                .quantidadeTrocada(0)
                .build()));

        PedidoEntity salvo = pedidoRepository.save(pedido);

        cupomService.marcarComoUtilizados(cupons);
        CupomEntity troco = null;
        if (excedente.compareTo(BigDecimal.ZERO) > 0) {
            troco = cupomService.gerarCupomTroco(cliente, excedente, salvo);
        }

        carrinhoService.esvaziarAposCompra(carrinho);
        notificacaoService.notificar(cliente, "Pedido #" + salvo.getId() + " recebido e EM PROCESSAMENTO."
                + (troco != null ? " O cupom de troco de R$ " + troco.getValor()
                        + " será liberado após a aprovação do pagamento." : ""));
        return pedidoMapper.toResponseDto(salvo, troco);
    }

    @Transactional(readOnly = true)
    public PedidoResponseDto buscarPorId(Integer pedidoId) {
        return paraDto(buscarEntidade(pedidoId));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDto> listarDoCliente(Integer clienteId) {
        clienteService.buscarEntidadePorId(clienteId);
        return pedidoRepository.findByClienteIdOrderByCriadoEmDesc(clienteId).stream().map(pedidoMapper::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDto> listar(StatusPedidoEnum status) {
        List<PedidoEntity> pedidos = status == null
                ? pedidoRepository.findAllByOrderByCriadoEmDesc()
                : pedidoRepository.findByStatusOrderByCriadoEmAsc(status);
        return pedidos.stream().map(pedidoMapper::toResponseDto).toList();
    }

    @Transactional
    public PedidoResponseDto aprovar(Integer pedidoId) {
        PedidoEntity pedido = buscarEntidade(pedidoId);
        alterarStatus(pedido, StatusPedidoEnum.APROVADA);
        pedido.getItens().forEach(i -> estoqueService.baixar(i.getProduto(), i.getQuantidade()));
        cupomService.liberarTroco(pedido);
        notificacaoService.notificar(pedido.getCliente(), "O pagamento do pedido #" + pedido.getId() + " foi APROVADO.");
        return paraDto(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponseDto reprovar(Integer pedidoId) {
        PedidoEntity pedido = buscarEntidade(pedidoId);
        alterarStatus(pedido, StatusPedidoEnum.REPROVADA);
        pedido.getItens().forEach(i -> estoqueService.liberarReserva(i.getProduto(), i.getQuantidade()));
        cupomService.estornar(pedido);
        notificacaoService.notificar(pedido.getCliente(), "O pagamento do pedido #" + pedido.getId()
                + " foi REPROVADO. Os cupons de troca utilizados foram devolvidos à sua conta.");
        return paraDto(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponseDto despachar(Integer pedidoId) {
        PedidoEntity pedido = buscarEntidade(pedidoId);
        alterarStatus(pedido, StatusPedidoEnum.EM_TRANSPORTE);
        notificacaoService.notificar(pedido.getCliente(), "O pedido #" + pedido.getId() + " está EM TRANSPORTE.");
        return paraDto(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponseDto confirmarEntrega(Integer pedidoId) {
        PedidoEntity pedido = buscarEntidade(pedidoId);
        alterarStatus(pedido, StatusPedidoEnum.ENTREGUE);
        notificacaoService.notificar(pedido.getCliente(), "O pedido #" + pedido.getId() + " foi ENTREGUE.");
        return paraDto(pedidoRepository.save(pedido));
    }

    public void alterarStatus(PedidoEntity pedido, StatusPedidoEnum destino) {
        if (!pedido.getStatus().podeTransitarPara(destino)) {
            throw new BadRequestException("Não é possível alterar o pedido #" + pedido.getId() + " de "
                    + pedido.getStatus() + " para " + destino);
        }
        pedido.setStatus(destino);
        pedido.setAtualizadoEm(LocalDateTime.now());
    }

    // Resposta de um pedido com o cupom de troco (RN0036), que não fica na entidade do pedido
    private PedidoResponseDto paraDto(PedidoEntity pedido) {
        return pedidoMapper.toResponseDto(pedido, cupomService.buscarTroco(pedido.getId()));
    }

    public PedidoEntity buscarEntidade(Integer pedidoId) {
        return pedidoRepository.findById(pedidoId).orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
    }

    private EnderecoEntity resolverEndereco(ClienteEntity cliente, CheckoutRequestDto dto) {
        if (dto.getEnderecoEntregaId() != null && dto.getNovoEndereco() != null) {
            throw new BadRequestException("Informe um endereço cadastrado OU um novo endereço, não ambos");
        }
        if (dto.getEnderecoEntregaId() != null) {
            return clienteService.buscarEnderecoDoCliente(cliente, dto.getEnderecoEntregaId());
        }
        if (dto.getNovoEndereco() != null) {
            if (Boolean.TRUE.equals(dto.getSalvarEndereco())) {
                EnderecoResponseDto salvo = clienteService.adicionarEndereco(cliente.getId(), dto.getNovoEndereco());
                return clienteService.buscarEnderecoDoCliente(cliente, salvo.getId());
            }
            return clienteService.montarEnderecoAvulso(cliente, dto.getNovoEndereco());
        }
        throw new BadRequestException("Selecione ou informe um endereço de entrega");
    }

    private List<CupomEntity> resolverCupons(ClienteEntity cliente, CheckoutRequestDto dto, BigDecimal subtotal) {
        List<CupomEntity> cupons = new ArrayList<>();
        if (dto.getCupomPromocional() != null && !dto.getCupomPromocional().isBlank()) {
            cupons.add(cupomService.validarPromocional(dto.getCupomPromocional(), subtotal));
        }
        if (dto.getCuponsTroca() != null) {
            Set<Integer> ids = new HashSet<>();
            for (Integer id : dto.getCuponsTroca()) {
                if (!ids.add(id)) {
                    throw new BadRequestException("O cupom de troca " + id + " foi informado mais de uma vez");
                }
                cupons.add(cupomService.validarTroca(id, cliente));
            }
        }
        return cupons;
    }

    private void validarCuponsExcedentes(List<CupomEntity> cupons, BigDecimal somaCupons, BigDecimal total) {
        if (cupons.size() < 2) {
            return;
        }
        for (CupomEntity cupom : cupons) {
            if (somaCupons.subtract(cupom.getValor()).compareTo(total) >= 0) {
                throw new BadRequestException("O cupom " + cupom.getCodigo() + " (R$ " + cupom.getValor()
                        + ") é desnecessário: os demais cupons já cobrem o total da compra (R$ " + total + ").");
            }
        }
    }

    private List<PagamentoEntity> resolverPagamentos(ClienteEntity cliente, PedidoEntity pedido,
            List<PagamentoCartaoRequestDto> cartoes, BigDecimal restante, boolean usouCupons) {
        List<PagamentoCartaoRequestDto> lista = cartoes == null ? List.of() : cartoes;

        if (restante.compareTo(BigDecimal.ZERO) == 0) {
            if (!lista.isEmpty()) {
                throw new BadRequestException("O total da compra já foi coberto pelos cupons; não informe cartões");
            }
            return List.of();
        }
        if (lista.isEmpty()) {
            throw new BadRequestException("Informe ao menos um cartão de crédito para pagar R$ " + restante);
        }

        BigDecimal soma = lista.stream().map(PagamentoCartaoRequestDto::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (soma.compareTo(restante) != 0) {
            throw new BadRequestException("A soma dos valores nos cartões (R$ " + soma
                    + ") deve ser igual ao valor restante da compra (R$ " + restante + ")");
        }

        boolean residualAbaixoDoMinimo = usouCupons && restante.compareTo(ParametrosSistema.VALOR_MINIMO_POR_CARTAO) < 0;
        if (residualAbaixoDoMinimo && lista.size() > 1) {
            throw new BadRequestException("O saldo restante de R$ " + restante
                    + " após os cupons deve ser cobrado em um único cartão");
        }

        Set<Integer> cartoesUsados = new HashSet<>();
        List<PagamentoEntity> pagamentos = new ArrayList<>();
        for (PagamentoCartaoRequestDto p : lista) {
            if (!residualAbaixoDoMinimo && p.getValor().compareTo(ParametrosSistema.VALOR_MINIMO_POR_CARTAO) < 0) {
                throw new BadRequestException("O valor mínimo cobrado em cada cartão é R$ "
                        + ParametrosSistema.VALOR_MINIMO_POR_CARTAO);
            }

            CartaoEntity cartao = resolverCartao(cliente, p);
            if (cartao.getId() != null && !cartoesUsados.add(cartao.getId())) {
                throw new BadRequestException("O mesmo cartão foi informado mais de uma vez");
            }
            validarValidade(cartao);

            pagamentos.add(PagamentoEntity.builder()
                    .pedido(pedido)
                    .cartao(cartao.getId() != null ? cartao : null)
                    .numeroCartaoMascarado(mascarar(cartao.getNumero()))
                    .bandeira(cartao.getBandeira().getNome())
                    .nomeImpresso(cartao.getNomeImpresso())
                    .valor(p.getValor())
                    .dataPagamento(LocalDateTime.now())
                    .build());
        }
        return pagamentos;
    }

    private CartaoEntity resolverCartao(ClienteEntity cliente, PagamentoCartaoRequestDto p) {
        if (p.getCartaoId() != null && p.getNovoCartao() != null) {
            throw new BadRequestException("Informe um cartão cadastrado OU um novo cartão em cada pagamento");
        }
        if (p.getCartaoId() != null) {
            return clienteService.buscarCartaoDoCliente(cliente, p.getCartaoId());
        }
        if (p.getNovoCartao() != null) {
            if (Boolean.TRUE.equals(p.getSalvarCartao())) {
                CartaoResponseDto salvo = clienteService.adicionarCartao(cliente.getId(), p.getNovoCartao());
                return clienteService.buscarCartaoDoCliente(cliente, salvo.getId());
            }
            return clienteService.montarCartaoAvulso(cliente, p.getNovoCartao());
        }
        throw new BadRequestException("Informe o cartão de crédito de cada pagamento");
    }

    private void validarValidade(CartaoEntity cartao) {
        String[] partes = cartao.getValidade().split("/");
        YearMonth validade = YearMonth.of(2000 + Integer.parseInt(partes[1]), Integer.parseInt(partes[0]));
        if (validade.isBefore(YearMonth.now())) {
            throw new BadRequestException("O cartão final " + ultimos4(cartao.getNumero()) + " está vencido");
        }
    }

    private String mascarar(String numero) {
        return "**** **** **** " + ultimos4(numero);
    }

    private String ultimos4(String numero) {
        return numero.length() > 4 ? numero.substring(numero.length() - 4) : numero;
    }
}
