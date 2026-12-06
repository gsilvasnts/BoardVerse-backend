package br.com.boardverse.boardverse_backend.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.config.ParametrosSistema;
import br.com.boardverse.boardverse_backend.converter.CarrinhoMapper;
import br.com.boardverse.boardverse_backend.database.enums.EstadoEnum;
import br.com.boardverse.boardverse_backend.database.model.CarrinhoEntity;
import br.com.boardverse.boardverse_backend.database.model.ClienteEntity;
import br.com.boardverse.boardverse_backend.database.model.ItemCarrinhoEntity;
import br.com.boardverse.boardverse_backend.database.model.ProdutoEntity;
import br.com.boardverse.boardverse_backend.database.repository.CarrinhoRepository;
import br.com.boardverse.boardverse_backend.dto.carrinho.CarrinhoResponseDto;
import br.com.boardverse.boardverse_backend.dto.frete.FreteResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarrinhoService {

    private final CarrinhoRepository carrinhoRepository;
    private final CarrinhoMapper carrinhoMapper;
    private final ClienteService clienteService;
    private final ProdutoService produtoService;
    private final EstoqueService estoqueService;
    private final NotificacaoService notificacaoService;
    private final FreteService freteService;

    @Transactional
    public CarrinhoResponseDto buscarCarrinho(Integer clienteId) {
        CarrinhoEntity carrinho = buscarOuCriarCarrinho(clienteId);
        expirarSeVencido(carrinho);
        return carrinhoMapper.toResponseDto(carrinho);
    }

    @Transactional
    public FreteResponseDto simularFrete(Integer clienteId, Integer enderecoId, EstadoEnum uf) {
        if ((enderecoId == null) == (uf == null)) {
            throw new BadRequestException("Informe um endereço cadastrado (enderecoId) OU a UF de entrega (uf)");
        }
        CarrinhoEntity carrinho = buscarCarrinhoExistente(clienteId);
        expirarSeVencido(carrinho);
        EstadoEnum destino = uf;
        if (enderecoId != null) {
            ClienteEntity cliente = clienteService.buscarEntidadePorId(clienteId);
            destino = clienteService.buscarEnderecoDoCliente(cliente, enderecoId).getCidade().getEstado();
        }
        return freteService.calcular(destino, quantidadeAtiva(carrinho));
    }

    @Transactional
    public CarrinhoResponseDto adicionarItem(Integer clienteId, Integer produtoId, Integer quantidade) {
        CarrinhoEntity carrinho = buscarOuCriarCarrinho(clienteId);
        expirarSeVencido(carrinho);
        ProdutoEntity produto = produtoService.buscarEntidadeAtiva(produtoId);

        Optional<ItemCarrinhoEntity> existente = carrinho.getItens().stream()
                .filter(i -> i.getProduto().getId().equals(produtoId))
                .findFirst();

        if (existente.isPresent()) {
            ItemCarrinhoEntity item = existente.get();
            if (item.isExpirado()) {
                estoqueService.reservar(produto, quantidade);
                item.setQuantidade(quantidade);
                item.setExpirado(false);
            } else {
                estoqueService.reservar(produto, quantidade);
                item.setQuantidade(item.getQuantidade() + quantidade);
            }
        } else {
            estoqueService.reservar(produto, quantidade);
            carrinho.getItens().add(ItemCarrinhoEntity.builder()
                    .carrinho(carrinho)
                    .produto(produto)
                    .quantidade(quantidade)
                    .expirado(false)
                    .build());
        }

        renovarReserva(carrinho);
        return carrinhoMapper.toResponseDto(carrinhoRepository.save(carrinho));
    }

    @Transactional
    public CarrinhoResponseDto alterarQuantidade(Integer clienteId, Integer itemId, Integer quantidade) {
        CarrinhoEntity carrinho = buscarCarrinhoExistente(clienteId);
        expirarSeVencido(carrinho);
        ItemCarrinhoEntity item = buscarItem(carrinho, itemId);

        if (item.isExpirado()) {
            throw new BadRequestException("A reserva deste jogo expirou. Adicione-o novamente ao carrinho.");
        }

        int diferenca = quantidade - item.getQuantidade();
        if (diferenca > 0) {
            estoqueService.reservar(item.getProduto(), diferenca);
        } else if (diferenca < 0) {
            estoqueService.liberarReserva(item.getProduto(), -diferenca);
        }
        item.setQuantidade(quantidade);
        return carrinhoMapper.toResponseDto(carrinhoRepository.save(carrinho));
    }

    @Transactional
    public CarrinhoResponseDto removerItem(Integer clienteId, Integer itemId) {
        CarrinhoEntity carrinho = buscarCarrinhoExistente(clienteId);
        ItemCarrinhoEntity item = buscarItem(carrinho, itemId);
        if (!item.isExpirado()) {
            estoqueService.liberarReserva(item.getProduto(), item.getQuantidade());
        }
        carrinho.getItens().remove(item);
        if (carrinho.getItens().stream().noneMatch(i -> !i.isExpirado())) {
            carrinho.setReservadoAte(null);
            carrinho.setAvisoExpiracaoEnviado(null);
        }
        return carrinhoMapper.toResponseDto(carrinhoRepository.save(carrinho));
    }

    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void expirarReservas() {
        carrinhoRepository.findByReservadoAteBefore(LocalDateTime.now()).forEach(this::expirarSeVencido);
    }

    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void avisarExpiracaoProxima() {
        LocalDateTime limite = LocalDateTime.now().plusMinutes(ParametrosSistema.AVISO_EXPIRACAO_CARRINHO_MINUTOS);
        carrinhoRepository.findParaAvisoDeExpiracao(limite).forEach(carrinho -> {
            if (quantidadeAtiva(carrinho) > 0) {
                notificacaoService.notificar(carrinho.getCliente(),
                        "Os jogos do seu carrinho serão liberados em até "
                                + ParametrosSistema.AVISO_EXPIRACAO_CARRINHO_MINUTOS
                                + " minutos. Finalize a compra para garantir sua reserva.");
            }
            carrinho.setAvisoExpiracaoEnviado(true);
            carrinhoRepository.save(carrinho);
        });
    }

    @Transactional
    public CarrinhoEntity buscarParaCheckout(Integer clienteId) {
        CarrinhoEntity carrinho = buscarCarrinhoExistente(clienteId);
        expirarSeVencido(carrinho);
        if (carrinho.getItens().stream().anyMatch(ItemCarrinhoEntity::isExpirado)) {
            throw new BadRequestException(
                    "O carrinho possui jogos com reserva expirada. Adicione-os novamente ou remova-os para finalizar a compra.");
        }
        if (carrinho.getItens().isEmpty()) {
            throw new BadRequestException("O carrinho está vazio");
        }
        return carrinho;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<String> revalidarEstoque(Integer clienteId) {
        CarrinhoEntity carrinho = buscarCarrinhoExistente(clienteId);
        expirarSeVencido(carrinho);
        List<String> alertas = new ArrayList<>();

        for (ItemCarrinhoEntity item : new ArrayList<>(carrinho.getItens())) {
            if (item.isExpirado()) {
                continue;
            }
            ProdutoEntity produto = item.getProduto();
            int garantidas = estoqueService.unidadesGarantidas(produto.getId(), item.getQuantidade());
            boolean inativo = !Boolean.TRUE.equals(produto.getAtivo());

            if (inativo || garantidas <= 0) {
                estoqueService.liberarReserva(produto, item.getQuantidade());
                carrinho.getItens().remove(item);
                alertas.add("O jogo \"" + produto.getTitulo() + "\" esgotou e foi removido do carrinho.");
            } else if (garantidas < item.getQuantidade()) {
                estoqueService.liberarReserva(produto, item.getQuantidade() - garantidas);
                alertas.add("A quantidade de \"" + produto.getTitulo() + "\" foi ajustada de " + item.getQuantidade()
                        + " para " + garantidas + " unidade(s) por falta de estoque.");
                item.setQuantidade(garantidas);
            }
        }
        carrinhoRepository.save(carrinho);
        return alertas;
    }

    @Transactional
    public void esvaziarAposCompra(CarrinhoEntity carrinho) {
        carrinho.getItens().clear();
        carrinho.setReservadoAte(null);
        carrinho.setAvisoExpiracaoEnviado(null);
        carrinhoRepository.save(carrinho);
    }

    private void expirarSeVencido(CarrinhoEntity carrinho) {
        if (carrinho.getReservadoAte() == null || carrinho.getReservadoAte().isAfter(LocalDateTime.now())) {
            return;
        }
        boolean houveExpiracao = false;
        for (ItemCarrinhoEntity item : carrinho.getItens()) {
            if (!item.isExpirado()) {
                estoqueService.liberarReserva(item.getProduto(), item.getQuantidade());
                item.setExpirado(true);
                houveExpiracao = true;
            }
        }
        carrinho.setReservadoAte(null);
        carrinho.setAvisoExpiracaoEnviado(null);
        carrinhoRepository.save(carrinho);

        if (houveExpiracao) {
            log.info("Reserva do carrinho {} expirada", carrinho.getId());
            notificacaoService.notificar(carrinho.getCliente(),
                    "O tempo de reserva do seu carrinho expirou e os jogos foram liberados. Adicione-os novamente para continuar a compra.");
        }
    }

    private void renovarReserva(CarrinhoEntity carrinho) {
        carrinho.setReservadoAte(LocalDateTime.now().plusMinutes(ParametrosSistema.TEMPO_RESERVA_CARRINHO_MINUTOS));
        carrinho.setAvisoExpiracaoEnviado(false);
    }

    private int quantidadeAtiva(CarrinhoEntity carrinho) {
        return carrinho.getItens().stream().filter(i -> !i.isExpirado()).mapToInt(ItemCarrinhoEntity::getQuantidade).sum();
    }

    private CarrinhoEntity buscarOuCriarCarrinho(Integer clienteId) {
        return carrinhoRepository.findByClienteId(clienteId).orElseGet(() -> {
            ClienteEntity cliente = clienteService.buscarEntidadePorId(clienteId);
            if (!Boolean.TRUE.equals(cliente.getAtivo())) {
                throw new BadRequestException("Cliente inativo");
            }
            return carrinhoRepository.save(CarrinhoEntity.builder()
                    .cliente(cliente)
                    .status(true)
                    .createdAt(LocalDateTime.now())
                    .build());
        });
    }

    private CarrinhoEntity buscarCarrinhoExistente(Integer clienteId) {
        return carrinhoRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new NotFoundException("Carrinho não encontrado"));
    }

    private ItemCarrinhoEntity buscarItem(CarrinhoEntity carrinho, Integer itemId) {
        return carrinho.getItens().stream().filter(i -> i.getId().equals(itemId)).findFirst()
                .orElseThrow(() -> new NotFoundException("Item não encontrado no carrinho"));
    }
}
