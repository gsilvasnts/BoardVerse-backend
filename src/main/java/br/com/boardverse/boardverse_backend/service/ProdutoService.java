package br.com.boardverse.boardverse_backend.service;

import java.math.BigDecimal;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.converter.ProdutoMapper;
import br.com.boardverse.boardverse_backend.database.model.CategoriaEntity;
import br.com.boardverse.boardverse_backend.database.model.GrupoPrecificacaoEntity;
import br.com.boardverse.boardverse_backend.database.model.ProdutoEntity;
import br.com.boardverse.boardverse_backend.database.repository.CategoriaRepository;
import br.com.boardverse.boardverse_backend.database.repository.GrupoPrecificacaoRepository;
import br.com.boardverse.boardverse_backend.database.repository.ProdutoRepository;
import br.com.boardverse.boardverse_backend.dto.produto.GrupoPrecificacaoResponseDto;
import br.com.boardverse.boardverse_backend.dto.produto.ProdutoFiltroDto;
import br.com.boardverse.boardverse_backend.dto.produto.ProdutoRequestDto;
import br.com.boardverse.boardverse_backend.dto.produto.ProdutoResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

import static br.com.boardverse.boardverse_backend.util.FiltroUtils.likeIgnoreCase;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final GrupoPrecificacaoRepository grupoPrecificacaoRepository;
    private final ProdutoMapper produtoMapper;
    private final EstoqueService estoqueService;

    @Transactional
    public ProdutoResponseDto criar(ProdutoRequestDto dto) {
        validar(dto);
        ProdutoEntity produto = ProdutoEntity.builder().ativo(true).preco(BigDecimal.ZERO).build();
        preencher(produto, dto);
        return toDto(produtoRepository.save(produto));
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDto buscarPorId(Integer id) {
        return toDto(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDto> listar(ProdutoFiltroDto f) {
        if (f.getPrecoMin() != null && f.getPrecoMax() != null && f.getPrecoMin().compareTo(f.getPrecoMax()) > 0) {
            throw new BadRequestException("O preço mínimo do filtro não pode ser maior que o preço máximo");
        }
        Specification<ProdutoEntity> spec = (root, query, cb) -> {
            query.distinct(true);
            List<Predicate> p = new ArrayList<>();
            if (f.getId() != null)
                p.add(cb.equal(root.get("id"), f.getId()));
            likeIgnoreCase(p, cb, root.get("titulo"), f.getTitulo());
            likeIgnoreCase(p, cb, root.get("descricao"), f.getDescricao());
            likeIgnoreCase(p, cb, root.get("edicao"), f.getEdicao());
            likeIgnoreCase(p, cb, root.get("marca"), f.getMarca());
            if (f.getCategoriaId() != null)
                p.add(cb.equal(root.join("categorias").get("id"), f.getCategoriaId()));
            if (f.getGrupoPrecificacaoId() != null)
                p.add(cb.equal(root.get("grupoPrecificacao").get("id"), f.getGrupoPrecificacaoId()));
            if (f.getFaixaEtaria() != null)
                p.add(cb.lessThanOrEqualTo(root.get("faixaEtaria"), f.getFaixaEtaria()));
            if (f.getNumeroJogadores() != null) {
                p.add(cb.lessThanOrEqualTo(root.get("minJogadores"), f.getNumeroJogadores()));
                p.add(cb.greaterThanOrEqualTo(root.get("maxJogadores"), f.getNumeroJogadores()));
            }
            if (f.getTempoPartida() != null) {
                p.add(cb.lessThanOrEqualTo(root.get("minTempo"), f.getTempoPartida()));
                p.add(cb.greaterThanOrEqualTo(root.get("maxTempo"), f.getTempoPartida()));
            }
            if (f.getPrecoMin() != null)
                p.add(cb.greaterThanOrEqualTo(root.get("preco"), f.getPrecoMin()));
            if (f.getPrecoMax() != null)
                p.add(cb.lessThanOrEqualTo(root.get("preco"), f.getPrecoMax()));
            if (f.getAtivo() != null)
                p.add(cb.equal(root.get("ativo"), f.getAtivo()));
            return cb.and(p.toArray(new Predicate[0]));
        };
        List<ProdutoEntity> produtos = produtoRepository.findAll(spec);
        Map<Integer, Integer> saldos = estoqueService.saldosLivres(
                produtos.stream().map(ProdutoEntity::getId).toList());
        return produtos.stream().map(p -> toDto(p, saldos.getOrDefault(p.getId(), 0))).toList();
    }

    @Transactional
    public ProdutoResponseDto atualizar(Integer id, ProdutoRequestDto dto) {
        validar(dto);
        ProdutoEntity produto = buscarEntidade(id);
        preencher(produto, dto);
        return toDto(produtoRepository.save(produto));
    }

    @Transactional
    public void inativar(Integer id, String motivo) {
        ProdutoEntity produto = buscarEntidade(id);
        if (!Boolean.TRUE.equals(produto.getAtivo())) {
            throw new BadRequestException("O jogo já está inativo");
        }
        produto.setAtivo(false);
        produto.setMotivoStatus(motivo);
        produtoRepository.save(produto);
    }

    @Transactional
    public void ativar(Integer id, String motivo) {
        ProdutoEntity produto = buscarEntidade(id);
        if (Boolean.TRUE.equals(produto.getAtivo())) {
            throw new BadRequestException("O jogo já está ativo");
        }
        produto.setAtivo(true);
        produto.setMotivoStatus(motivo);
        produtoRepository.save(produto);
    }

    @Transactional(readOnly = true)
    public List<GrupoPrecificacaoResponseDto> listarGruposPrecificacao() {
        return grupoPrecificacaoRepository.findAll().stream().map(produtoMapper::toGrupoDto).toList();
    }

    private void validar(ProdutoRequestDto dto) {
        if (dto.getMinJogadores() > dto.getMaxJogadores()) {
            throw new BadRequestException("O número mínimo de jogadores não pode ser maior que o máximo");
        }
        if (dto.getMinTempo() > dto.getMaxTempo()) {
            throw new BadRequestException("O tempo mínimo de partida não pode ser maior que o máximo");
        }
    }

    private void preencher(ProdutoEntity produto, ProdutoRequestDto dto) {
        List<CategoriaEntity> encontradas = categoriaRepository.findAllById(dto.getCategoriaIds());
        if (encontradas.size() != dto.getCategoriaIds().size()) {
            throw new NotFoundException("Alguma das categorias informadas não existe");
        }
        GrupoPrecificacaoEntity grupo = grupoPrecificacaoRepository.findById(dto.getGrupoPrecificacaoId())
                .orElseThrow(() -> new NotFoundException("Grupo de precificação não encontrado"));

        produto.setTitulo(dto.getTitulo());
        produto.setDescricao(dto.getDescricao());
        produto.setEdicao(dto.getEdicao());
        produto.setMarca(dto.getMarca());
        Set<CategoriaEntity> categorias = new HashSet<>(encontradas);
        produto.setCategorias(categorias);
        produto.setMinJogadores(dto.getMinJogadores());
        produto.setMaxJogadores(dto.getMaxJogadores());
        produto.setFaixaEtaria(dto.getFaixaEtaria());
        produto.setMinTempo(dto.getMinTempo());
        produto.setMaxTempo(dto.getMaxTempo());
        produto.setGrupoPrecificacao(grupo);
        definirPreco(produto, dto);
    }

    private void definirPreco(ProdutoEntity produto, ProdutoRequestDto dto) {
        BigDecimal maiorCusto = produto.getId() == null ? BigDecimal.ZERO : estoqueService.maiorCusto(produto.getId());
        BigDecimal precoMinimo = EstoqueService.calcularPrecoVenda(maiorCusto, produto.getGrupoPrecificacao().getMargemMinima());

        if (dto.getPreco() == null) {
            if (maiorCusto.compareTo(BigDecimal.ZERO) > 0) {
                produto.setPreco(precoMinimo);
            }
            return;
        }

        if (maiorCusto.compareTo(BigDecimal.ZERO) > 0 && dto.getPreco().compareTo(precoMinimo) < 0
                && !Boolean.TRUE.equals(dto.getAutorizacaoGerente())) {
            throw new BadRequestException("O preço informado (R$ " + dto.getPreco()
                    + ") está abaixo da margem mínima do grupo de precificação (mínimo R$ " + precoMinimo
                    + "). É necessária a autorização do gerente de vendas.");
        }
        produto.setPreco(dto.getPreco());
    }

    private ProdutoResponseDto toDto(ProdutoEntity produto) {
        return toDto(produto, estoqueService.saldoLivre(produto.getId()));
    }

    private ProdutoResponseDto toDto(ProdutoEntity produto, int saldoDisponivel) {
        ProdutoResponseDto dto = produtoMapper.toResponseDto(produto);
        dto.setSaldoDisponivel(saldoDisponivel);
        return dto;
    }

    public ProdutoEntity buscarEntidadeAtiva(Integer id) {
        ProdutoEntity produto = buscarEntidade(id);
        if (!Boolean.TRUE.equals(produto.getAtivo())) {
            throw new BadRequestException("O jogo \"" + produto.getTitulo() + "\" está inativo");
        }
        return produto;
    }

    private ProdutoEntity buscarEntidade(Integer id) {
        return produtoRepository.findById(id).orElseThrow(() -> new NotFoundException("Jogo não encontrado"));
    }
}
