package br.com.boardverse.boardverse_backend.converter;

import java.util.Comparator;

import org.springframework.stereotype.Component;

import br.com.boardverse.boardverse_backend.database.model.CategoriaEntity;
import br.com.boardverse.boardverse_backend.database.model.GrupoPrecificacaoEntity;
import br.com.boardverse.boardverse_backend.database.model.ProdutoEntity;
import br.com.boardverse.boardverse_backend.dto.produto.GrupoPrecificacaoResponseDto;
import br.com.boardverse.boardverse_backend.dto.produto.ProdutoResponseDto;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProdutoMapper {

    private final CategoriaMapper categoriaMapper;

    public ProdutoResponseDto toResponseDto(ProdutoEntity p) {
        return ProdutoResponseDto.builder()
                .id(p.getId())
                .titulo(p.getTitulo())
                .descricao(p.getDescricao())
                .preco(p.getPreco())
                .anoLancamento(p.getAnoLancamento())
                .edicao(p.getEdicao())
                .marca(p.getMarca())
                .categorias(p.getCategorias().stream()
                        .sorted(Comparator.comparing(CategoriaEntity::getNome))
                        .map(categoriaMapper::toResponseDto).toList())
                .minJogadores(p.getMinJogadores())
                .maxJogadores(p.getMaxJogadores())
                .faixaEtaria(p.getFaixaEtaria())
                .minTempo(p.getMinTempo())
                .maxTempo(p.getMaxTempo())
                .grupoPrecificacao(toGrupoDto(p.getGrupoPrecificacao()))
                .ativo(p.getAtivo())
                .motivoStatus(p.getMotivoStatus())
                .build();
    }

    public GrupoPrecificacaoResponseDto toGrupoDto(GrupoPrecificacaoEntity g) {
        return GrupoPrecificacaoResponseDto.builder()
                .id(g.getId()).nome(g.getNome()).margemMinima(g.getMargemMinima()).build();
    }
}
