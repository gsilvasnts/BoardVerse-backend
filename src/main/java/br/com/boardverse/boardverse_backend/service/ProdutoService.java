package br.com.boardverse.boardverse_backend.service;

import java.time.Year;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
import br.com.boardverse.boardverse_backend.dto.produto.ProdutoRequestDto;
import br.com.boardverse.boardverse_backend.dto.produto.ProdutoResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final GrupoPrecificacaoRepository grupoPrecificacaoRepository;
    private final ProdutoMapper produtoMapper;

    @Transactional
    public ProdutoResponseDto criar(ProdutoRequestDto dto) {
        validar(dto);
        ProdutoEntity produto = ProdutoEntity.builder().ativo(true).build();
        preencher(produto, dto);
        return produtoMapper.toResponseDto(produtoRepository.save(produto));
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDto buscarPorId(Integer id) {
        return produtoMapper.toResponseDto(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDto> listar(String titulo, String marca, Integer categoriaId, Integer faixaEtaria,
            Integer numeroJogadores, Boolean ativo) {
        Specification<ProdutoEntity> spec = (root, query, cb) -> {
            query.distinct(true);
            List<Predicate> p = new ArrayList<>();
            if (titulo != null && !titulo.isBlank())
                p.add(cb.like(cb.lower(root.get("titulo")), "%" + titulo.toLowerCase() + "%"));
            if (marca != null && !marca.isBlank())
                p.add(cb.like(cb.lower(root.get("marca")), "%" + marca.toLowerCase() + "%"));
            if (categoriaId != null)
                p.add(cb.equal(root.join("categorias").get("id"), categoriaId));
            if (faixaEtaria != null)
                p.add(cb.lessThanOrEqualTo(root.get("faixaEtaria"), faixaEtaria));
            if (numeroJogadores != null) {
                p.add(cb.lessThanOrEqualTo(root.get("minJogadores"), numeroJogadores));
                p.add(cb.greaterThanOrEqualTo(root.get("maxJogadores"), numeroJogadores));
            }
            if (ativo != null)
                p.add(cb.equal(root.get("ativo"), ativo));
            return cb.and(p.toArray(new Predicate[0]));
        };
        return produtoRepository.findAll(spec).stream().map(produtoMapper::toResponseDto).toList();
    }

    @Transactional
    public ProdutoResponseDto atualizar(Integer id, ProdutoRequestDto dto) {
        validar(dto);
        ProdutoEntity produto = buscarEntidade(id);
        // TODO RN0014: validar margem mínima do grupo de precificação quando houver valor de custo (estoque).
        preencher(produto, dto);
        return produtoMapper.toResponseDto(produtoRepository.save(produto));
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
        if (dto.getAnoLancamento() > Year.now().getValue()) {
            throw new BadRequestException("O ano de lançamento não pode estar no futuro");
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
        produto.setPreco(dto.getPreco());
        produto.setAnoLancamento(dto.getAnoLancamento());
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
    }

    private ProdutoEntity buscarEntidade(Integer id) {
        return produtoRepository.findById(id).orElseThrow(() -> new NotFoundException("Jogo não encontrado"));
    }
}
