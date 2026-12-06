package br.com.boardverse.boardverse_backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.converter.CategoriaMapper;
import br.com.boardverse.boardverse_backend.database.model.CategoriaEntity;
import br.com.boardverse.boardverse_backend.database.repository.CategoriaRepository;
import br.com.boardverse.boardverse_backend.database.repository.ProdutoRepository;
import br.com.boardverse.boardverse_backend.dto.categoria.CategoriaRequestDto;
import br.com.boardverse.boardverse_backend.dto.categoria.CategoriaResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

import static br.com.boardverse.boardverse_backend.util.FiltroUtils.likeIgnoreCase;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;
    private final CategoriaMapper categoriaMapper;

    @Transactional(readOnly = true)
    public List<CategoriaResponseDto> listarTodas(String nome, String descricao) {
        Specification<CategoriaEntity> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            likeIgnoreCase(p, cb, root.get("nome"), nome);
            likeIgnoreCase(p, cb, root.get("descricao"), descricao);
            return cb.and(p.toArray(new Predicate[0]));
        };
        return categoriaRepository.findAll(spec, Sort.by("nome")).stream().map(categoriaMapper::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDto buscarPorId(Integer id) {
        return categoriaMapper.toResponseDto(buscarEntidade(id));
    }

    @Transactional
    public CategoriaResponseDto criar(CategoriaRequestDto dto) {
        if (categoriaRepository.existsByNomeIgnoreCase(dto.getNome().trim())) {
            throw new BadRequestException("Já existe uma categoria com esse nome");
        }
        return categoriaMapper.toResponseDto(categoriaRepository.save(categoriaMapper.toEntity(dto)));
    }

    @Transactional
    public CategoriaResponseDto atualizar(Integer id, CategoriaRequestDto dto) {
        CategoriaEntity categoria = buscarEntidade(id);
        if (categoriaRepository.existsByNomeIgnoreCaseAndIdNot(dto.getNome().trim(), id)) {
            throw new BadRequestException("Já existe uma categoria com esse nome");
        }
        categoria.setNome(dto.getNome().trim());
        categoria.setDescricao(dto.getDescricao());
        return categoriaMapper.toResponseDto(categoriaRepository.save(categoria));
    }

    @Transactional
    public void excluir(Integer id) {
        CategoriaEntity categoria = buscarEntidade(id);
        if (produtoRepository.existsByCategorias_Id(id)) {
            throw new BadRequestException("Não é possível excluir uma categoria vinculada a jogos");
        }
        categoriaRepository.delete(categoria);
    }

    private CategoriaEntity buscarEntidade(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
    }
}
