package br.com.boardverse.boardverse_backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.converter.EstoqueMapper;
import br.com.boardverse.boardverse_backend.database.model.FornecedorEntity;
import br.com.boardverse.boardverse_backend.database.repository.FornecedorRepository;
import br.com.boardverse.boardverse_backend.dto.estoque.FornecedorRequestDto;
import br.com.boardverse.boardverse_backend.dto.estoque.FornecedorResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

import static br.com.boardverse.boardverse_backend.util.FiltroUtils.likeIgnoreCase;

@Service
@RequiredArgsConstructor
public class FornecedorService {

    private final FornecedorRepository fornecedorRepository;
    private final EstoqueMapper estoqueMapper;

    @Transactional(readOnly = true)
    public List<FornecedorResponseDto> listar(String nome, String cnpj, Boolean ativo) {
        Specification<FornecedorEntity> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            likeIgnoreCase(p, cb, root.get("nome"), nome);
            likeIgnoreCase(p, cb, root.get("cnpj"), cnpj == null ? null : cnpj.replaceAll("\\D", ""));
            if (ativo != null)
                p.add(cb.equal(root.get("ativo"), ativo));
            return cb.and(p.toArray(new Predicate[0]));
        };
        return fornecedorRepository.findAll(spec, Sort.by("nome")).stream().map(estoqueMapper::toFornecedorDto).toList();
    }

    @Transactional(readOnly = true)
    public FornecedorResponseDto buscarPorId(Integer id) {
        return estoqueMapper.toFornecedorDto(buscarEntidade(id));
    }

    @Transactional
    public FornecedorResponseDto criar(FornecedorRequestDto dto) {
        if (fornecedorRepository.findByNomeIgnoreCase(dto.getNome().trim()).isPresent()) {
            throw new BadRequestException("Já existe um fornecedor com esse nome");
        }
        if (dto.getCnpj() != null && fornecedorRepository.existsByCnpj(dto.getCnpj())) {
            throw new BadRequestException("Já existe um fornecedor com esse CNPJ");
        }
        FornecedorEntity fornecedor = FornecedorEntity.builder().nome(dto.getNome().trim()).cnpj(dto.getCnpj()).build();
        return estoqueMapper.toFornecedorDto(fornecedorRepository.save(fornecedor));
    }

    @Transactional
    public FornecedorResponseDto inativar(Integer id, String motivo) {
        return alterarStatus(id, false, motivo);
    }

    @Transactional
    public FornecedorResponseDto ativar(Integer id, String motivo) {
        return alterarStatus(id, true, motivo);
    }

    public FornecedorEntity buscarEntidade(Integer id) {
        return fornecedorRepository.findById(id).orElseThrow(() -> new NotFoundException("Fornecedor não encontrado"));
    }

    private FornecedorResponseDto alterarStatus(Integer id, boolean ativo, String motivo) {
        FornecedorEntity fornecedor = buscarEntidade(id);
        if (Boolean.valueOf(ativo).equals(fornecedor.getAtivo())) {
            throw new BadRequestException("O fornecedor já está " + (ativo ? "ativo" : "inativo"));
        }
        fornecedor.setAtivo(ativo);
        fornecedor.setMotivoStatus(motivo.trim());
        return estoqueMapper.toFornecedorDto(fornecedorRepository.save(fornecedor));
    }
}
