package br.com.boardverse.boardverse_backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.database.model.LogTransacaoEntity;
import br.com.boardverse.boardverse_backend.database.repository.LogTransacaoRepository;
import br.com.boardverse.boardverse_backend.dto.auditoria.LogTransacaoResponseDto;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LogTransacaoService {

    private static final int LIMITE_PADRAO = 200;

    private final LogTransacaoRepository logTransacaoRepository;

    @Transactional(readOnly = true)
    public List<LogTransacaoResponseDto> listar(String entidade, String entidadeId, String usuario, Integer limite) {
        Specification<LogTransacaoEntity> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (entidade != null && !entidade.isBlank())
                p.add(cb.equal(cb.lower(root.get("entidade")), entidade.trim().toLowerCase()));
            if (entidadeId != null && !entidadeId.isBlank())
                p.add(cb.equal(root.get("entidadeId"), entidadeId.trim()));
            if (usuario != null && !usuario.isBlank())
                p.add(cb.equal(cb.upper(root.get("usuario")), usuario.trim().toUpperCase()));
            return cb.and(p.toArray(new Predicate[0]));
        };
        int tamanho = limite == null || limite <= 0 ? LIMITE_PADRAO : Math.min(limite, 1000);
        return logTransacaoRepository
                .findAll(spec, PageRequest.of(0, tamanho, Sort.by(Sort.Direction.DESC, "dataHora", "id")))
                .stream()
                .map(l -> LogTransacaoResponseDto.builder()
                        .id(l.getId()).dataHora(l.getDataHora()).usuario(l.getUsuario()).operacao(l.getOperacao())
                        .entidade(l.getEntidade()).entidadeId(l.getEntidadeId()).camposAlterados(l.getCamposAlterados())
                        .dadosAnteriores(l.getDadosAnteriores()).dadosNovos(l.getDadosNovos()).build())
                .toList();
    }
}
