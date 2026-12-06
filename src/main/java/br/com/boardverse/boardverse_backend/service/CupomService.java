package br.com.boardverse.boardverse_backend.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.converter.CupomMapper;
import br.com.boardverse.boardverse_backend.database.enums.TipoCupomEnum;
import br.com.boardverse.boardverse_backend.database.model.ClienteEntity;
import br.com.boardverse.boardverse_backend.database.model.CupomEntity;
import br.com.boardverse.boardverse_backend.database.model.PedidoEntity;
import br.com.boardverse.boardverse_backend.database.repository.CupomRepository;
import br.com.boardverse.boardverse_backend.dto.cupom.CupomPromocionalRequestDto;
import br.com.boardverse.boardverse_backend.dto.cupom.CupomResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CupomService {

    private final CupomRepository cupomRepository;
    private final CupomMapper cupomMapper;

    private static final String PREFIXO_TROCO = "Troco do pedido #";

    @Transactional
    public CupomResponseDto criarPromocional(CupomPromocionalRequestDto dto) {
        if (cupomRepository.existsByCodigoIgnoreCase(dto.getCodigo())) {
            throw new BadRequestException("Já existe um cupom com esse código");
        }
        CupomEntity cupom = CupomEntity.builder()
                .nome(dto.getNome())
                .codigo(dto.getCodigo().toUpperCase())
                .valor(dto.getValor())
                .valorMinimoPedido(dto.getValorMinimoPedido())
                .validade(dto.getValidade())
                .tipoCupom(TipoCupomEnum.PROMOCIONAL)
                .ativo(true)
                .utilizado(false)
                .criadoEm(LocalDateTime.now())
                .build();
        return cupomMapper.toResponseDto(cupomRepository.save(cupom));
    }

    @Transactional(readOnly = true)
    public List<CupomResponseDto> listarPromocionais() {
        return cupomRepository.findByTipoCupom(TipoCupomEnum.PROMOCIONAL).stream().map(cupomMapper::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public List<CupomResponseDto> listarDoCliente(Integer clienteId) {
        return cupomRepository.findByClienteIdOrderByCriadoEmDesc(clienteId).stream().map(cupomMapper::toResponseDto).toList();
    }

    @Transactional
    public void inativar(Integer cupomId) {
        CupomEntity cupom = cupomRepository.findById(cupomId).orElseThrow(() -> new NotFoundException("Cupom não encontrado"));
        cupom.setAtivo(false);
        cupomRepository.save(cupom);
    }

    public CupomEntity validarPromocional(String codigo, BigDecimal subtotalPedido) {
        CupomEntity cupom = cupomRepository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new BadRequestException("Cupom promocional \"" + codigo + "\" inválido"));
        if (cupom.getTipoCupom() != TipoCupomEnum.PROMOCIONAL) {
            throw new BadRequestException("O código \"" + codigo + "\" não é de um cupom promocional");
        }
        validarAtivoEVigente(cupom);
        if (cupom.getValorMinimoPedido() != null && subtotalPedido.compareTo(cupom.getValorMinimoPedido()) < 0) {
            throw new BadRequestException("O cupom \"" + codigo + "\" exige pedido mínimo de R$ " + cupom.getValorMinimoPedido());
        }
        return cupom;
    }

    public CupomEntity validarTroca(Integer cupomId, ClienteEntity cliente) {
        CupomEntity cupom = cupomRepository.findById(cupomId)
                .orElseThrow(() -> new BadRequestException("Cupom de troca " + cupomId + " inválido"));
        if (cupom.getTipoCupom() != TipoCupomEnum.TROCA) {
            throw new BadRequestException("O cupom " + cupomId + " não é um cupom de troca");
        }
        if (cupom.getCliente() == null || !cupom.getCliente().getId().equals(cliente.getId())) {
            throw new BadRequestException("O cupom de troca " + cupomId + " não pertence a este cliente");
        }
        if (Boolean.TRUE.equals(cupom.getUtilizado())) {
            throw new BadRequestException("O cupom de troca " + cupom.getCodigo() + " já foi utilizado");
        }
        validarAtivoEVigente(cupom);
        return cupom;
    }

    @Transactional
    public void marcarComoUtilizados(List<CupomEntity> cupons) {
        cupons.stream().filter(c -> c.getTipoCupom() == TipoCupomEnum.TROCA).forEach(c -> {
            c.setUtilizado(true);
            cupomRepository.save(c);
        });
    }

    @Transactional
    public void estornar(PedidoEntity pedido) {
        pedido.getCupons().stream().filter(c -> c.getTipoCupom() == TipoCupomEnum.TROCA).forEach(c -> {
            c.setUtilizado(false);
            cupomRepository.save(c);
        });
        cupomRepository.findByPedidoOrigemId(pedido.getId()).stream()
                .filter(c -> !Boolean.TRUE.equals(c.getUtilizado()))
                .forEach(c -> {
                    c.setAtivo(false);
                    cupomRepository.save(c);
                });
    }

    @Transactional
    public CupomEntity gerarCupomTroco(ClienteEntity cliente, BigDecimal valor, PedidoEntity pedidoOrigem) {
        CupomEntity cupom = gerarCupomTroca(cliente, valor, pedidoOrigem, PREFIXO_TROCO + pedidoOrigem.getId());
        cupom.setAtivo(false);
        return cupomRepository.save(cupom);
    }

    @Transactional(readOnly = true)
    public CupomEntity buscarTroco(Integer pedidoId) {
        return cupomRepository.findByPedidoOrigemId(pedidoId).stream()
                .filter(c -> c.getNome() != null && c.getNome().startsWith(PREFIXO_TROCO))
                .findFirst()
                .orElse(null);
    }

    @Transactional
    public void liberarTroco(PedidoEntity pedido) {
        cupomRepository.findByPedidoOrigemId(pedido.getId()).stream()
                .filter(c -> !Boolean.TRUE.equals(c.getAtivo()) && !Boolean.TRUE.equals(c.getUtilizado()))
                .forEach(c -> {
                    c.setAtivo(true);
                    cupomRepository.save(c);
                });
    }

    @Transactional
    public CupomEntity gerarCupomTroca(ClienteEntity cliente, BigDecimal valor, PedidoEntity pedidoOrigem, String nome) {
        CupomEntity cupom = CupomEntity.builder()
                .nome(nome)
                .codigo("TROCA-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase())
                .valor(valor)
                .tipoCupom(TipoCupomEnum.TROCA)
                .cliente(cliente)
                .ativo(true)
                .utilizado(false)
                .pedidoOrigem(pedidoOrigem)
                .criadoEm(LocalDateTime.now())
                .build();
        return cupomRepository.save(cupom);
    }

    private void validarAtivoEVigente(CupomEntity cupom) {
        if (!Boolean.TRUE.equals(cupom.getAtivo())) {
            throw new BadRequestException("O cupom " + cupom.getCodigo() + " está inativo");
        }
        if (cupom.getValidade() != null && cupom.getValidade().isBefore(LocalDate.now())) {
            throw new BadRequestException("O cupom " + cupom.getCodigo() + " está vencido");
        }
    }
}
