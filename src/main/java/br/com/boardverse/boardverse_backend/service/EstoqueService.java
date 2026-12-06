package br.com.boardverse.boardverse_backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.converter.EstoqueMapper;
import br.com.boardverse.boardverse_backend.database.enums.TipoEntradaEstoqueEnum;
import br.com.boardverse.boardverse_backend.database.model.EntradaEstoqueEntity;
import br.com.boardverse.boardverse_backend.database.model.EstoqueEntity;
import br.com.boardverse.boardverse_backend.database.model.FornecedorEntity;
import br.com.boardverse.boardverse_backend.database.model.ProdutoEntity;
import br.com.boardverse.boardverse_backend.database.repository.EntradaEstoqueRepository;
import br.com.boardverse.boardverse_backend.database.repository.EstoqueRepository;
import br.com.boardverse.boardverse_backend.database.repository.EstoqueRepository.SaldoProduto;
import br.com.boardverse.boardverse_backend.database.repository.ProdutoRepository;
import br.com.boardverse.boardverse_backend.dto.estoque.EntradaEstoqueRequestDto;
import br.com.boardverse.boardverse_backend.dto.estoque.EntradaEstoqueResponseDto;
import br.com.boardverse.boardverse_backend.dto.estoque.EstoqueResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EstoqueService {

    private final EstoqueRepository estoqueRepository;
    private final EntradaEstoqueRepository entradaEstoqueRepository;
    private final ProdutoRepository produtoRepository;
    private final FornecedorService fornecedorService;
    private final EstoqueMapper estoqueMapper;

    @Transactional(readOnly = true)
    public EstoqueResponseDto consultar(Integer produtoId) {
        ProdutoEntity produto = buscarProduto(produtoId);
        return estoqueMapper.toEstoqueDto(produto, estoqueRepository.findByProdutoId(produtoId).orElse(null));
    }

    @Transactional(readOnly = true)
    public List<EntradaEstoqueResponseDto> listarEntradas(Integer produtoId) {
        List<EntradaEstoqueEntity> entradas = produtoId == null
                ? entradaEstoqueRepository.findAllByOrderByDataEntradaDesc()
                : entradaEstoqueRepository.findByProdutoIdOrderByDataEntradaDesc(produtoId);
        return entradas.stream().map(estoqueMapper::toEntradaDto).toList();
    }

    @Transactional(readOnly = true)
    public int saldoLivre(Integer produtoId) {
        return estoqueRepository.findByProdutoId(produtoId).map(EstoqueEntity::getSaldoLivre).orElse(0);
    }

    @Transactional(readOnly = true)
    public Map<Integer, Integer> saldosLivres(Collection<Integer> produtoIds) {
        if (produtoIds.isEmpty()) {
            return Map.of();
        }
        return estoqueRepository.saldosLivres(produtoIds).stream()
                .collect(Collectors.toMap(SaldoProduto::getProdutoId, SaldoProduto::getSaldo));
    }

    @Transactional(readOnly = true)
    public BigDecimal maiorCusto(Integer produtoId) {
        return estoqueRepository.findByProdutoId(produtoId).map(EstoqueEntity::getMaiorCusto).orElse(BigDecimal.ZERO);
    }

    @Transactional
    public EntradaEstoqueResponseDto registrarEntrada(EntradaEstoqueRequestDto dto) {
        if (dto.getQuantidade() == null || dto.getQuantidade() <= 0) {
            throw new BadRequestException("A quantidade de entrada deve ser maior que zero");
        }
        if (dto.getCustoUnitario() == null || dto.getCustoUnitario().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("O valor de custo unitário é obrigatório e deve ser maior que zero");
        }
        if (dto.getDataEntrada() == null) {
            throw new BadRequestException("A data de entrada é obrigatória");
        }

        ProdutoEntity produto = buscarProduto(dto.getProdutoId());
        FornecedorEntity fornecedor = fornecedorService.buscarEntidade(dto.getFornecedorId());
        if (!Boolean.TRUE.equals(fornecedor.getAtivo())) {
            throw new BadRequestException("O fornecedor \"" + fornecedor.getNome()
                    + "\" está inativo e não pode registrar entrada de estoque");
        }

        EstoqueEntity estoque = obterOuCriar(produto);
        estoque.setQuantidadeDisponivel(estoque.getQuantidadeDisponivel() + dto.getQuantidade());
        if (dto.getCustoUnitario().compareTo(estoque.getMaiorCusto()) > 0) {
            estoque.setMaiorCusto(dto.getCustoUnitario());
        }
        estoqueRepository.save(estoque);

        produto.setPreco(calcularPrecoVenda(estoque.getMaiorCusto(), produto.getGrupoPrecificacao().getMargemMinima()));
        produtoRepository.save(produto);

        EntradaEstoqueEntity entrada = entradaEstoqueRepository.save(EntradaEstoqueEntity.builder()
                .produto(produto)
                .quantidade(dto.getQuantidade())
                .custoUnitario(dto.getCustoUnitario())
                .fornecedor(fornecedor)
                .dataEntrada(dto.getDataEntrada())
                .tipo(TipoEntradaEstoqueEnum.ENTRADA)
                .criadoEm(LocalDateTime.now())
                .build());
        return estoqueMapper.toEntradaDto(entrada);
    }

    @Transactional
    public void reentrada(ProdutoEntity produto, int quantidade) {
        EstoqueEntity estoque = obterOuCriar(produto);
        estoque.setQuantidadeDisponivel(estoque.getQuantidadeDisponivel() + quantidade);
        estoqueRepository.save(estoque);

        entradaEstoqueRepository.save(EntradaEstoqueEntity.builder()
                .produto(produto)
                .quantidade(quantidade)
                .custoUnitario(estoque.getMaiorCusto().compareTo(BigDecimal.ZERO) > 0 ? estoque.getMaiorCusto()
                        : produto.getPreco())
                .dataEntrada(LocalDate.now())
                .tipo(TipoEntradaEstoqueEnum.REENTRADA_TROCA)
                .criadoEm(LocalDateTime.now())
                .build());
    }

    @Transactional
    public void reservar(ProdutoEntity produto, int quantidade) {
        if (quantidade <= 0) {
            return;
        }
        EstoqueEntity estoque = estoqueRepository.findByProdutoId(produto.getId())
                .orElseThrow(() -> new BadRequestException("O jogo \"" + produto.getTitulo() + "\" está sem estoque"));
        if (estoque.getSaldoLivre() < quantidade) {
            throw new BadRequestException("Estoque insuficiente para \"" + produto.getTitulo()
                    + "\". Disponível: " + Math.max(estoque.getSaldoLivre(), 0));
        }
        estoque.setQuantidadeReservada(estoque.getQuantidadeReservada() + quantidade);
        estoqueRepository.save(estoque);
    }

    @Transactional
    public void liberarReserva(ProdutoEntity produto, int quantidade) {
        if (quantidade <= 0) {
            return;
        }
        estoqueRepository.findByProdutoId(produto.getId()).ifPresent(estoque -> {
            estoque.setQuantidadeReservada(Math.max(0, estoque.getQuantidadeReservada() - quantidade));
            estoqueRepository.save(estoque);
        });
    }

    @Transactional
    public void baixar(ProdutoEntity produto, int quantidade) {
        EstoqueEntity estoque = estoqueRepository.findByProdutoId(produto.getId())
                .orElseThrow(() -> new BadRequestException("Estoque não encontrado para \"" + produto.getTitulo() + "\""));
        if (estoque.getQuantidadeDisponivel() < quantidade) {
            throw new BadRequestException("Estoque insuficiente para baixa de \"" + produto.getTitulo() + "\"");
        }
        estoque.setQuantidadeDisponivel(estoque.getQuantidadeDisponivel() - quantidade);
        estoque.setQuantidadeReservada(Math.max(0, estoque.getQuantidadeReservada() - quantidade));
        estoqueRepository.save(estoque);
    }

    @Transactional(readOnly = true)
    public int unidadesGarantidas(Integer produtoId, int quantidadeReservadaPeloCliente) {
        return estoqueRepository.findByProdutoId(produtoId)
                .map(e -> Math.min(quantidadeReservadaPeloCliente,
                        e.getQuantidadeDisponivel() - (e.getQuantidadeReservada() - quantidadeReservadaPeloCliente)))
                .map(q -> Math.max(q, 0))
                .orElse(0);
    }

    public static BigDecimal calcularPrecoVenda(BigDecimal custo, BigDecimal margemPercentual) {
        return custo.multiply(BigDecimal.ONE.add(margemPercentual.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private EstoqueEntity obterOuCriar(ProdutoEntity produto) {
        return estoqueRepository.findByProdutoId(produto.getId())
                .orElseGet(() -> EstoqueEntity.builder().produto(produto).build());
    }

    private ProdutoEntity buscarProduto(Integer produtoId) {
        return produtoRepository.findById(produtoId).orElseThrow(() -> new NotFoundException("Jogo não encontrado"));
    }
}
