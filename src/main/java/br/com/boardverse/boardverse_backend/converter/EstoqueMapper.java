package br.com.boardverse.boardverse_backend.converter;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import br.com.boardverse.boardverse_backend.database.model.EntradaEstoqueEntity;
import br.com.boardverse.boardverse_backend.database.model.EstoqueEntity;
import br.com.boardverse.boardverse_backend.database.model.FornecedorEntity;
import br.com.boardverse.boardverse_backend.database.model.ProdutoEntity;
import br.com.boardverse.boardverse_backend.dto.estoque.EntradaEstoqueResponseDto;
import br.com.boardverse.boardverse_backend.dto.estoque.EstoqueResponseDto;
import br.com.boardverse.boardverse_backend.dto.estoque.FornecedorResponseDto;

@Component
public class EstoqueMapper {

    public EstoqueResponseDto toEstoqueDto(ProdutoEntity produto, EstoqueEntity estoque) {
        if (estoque == null) {
            return EstoqueResponseDto.builder()
                    .produtoId(produto.getId()).tituloProduto(produto.getTitulo())
                    .quantidadeDisponivel(0).quantidadeReservada(0).saldoLivre(0)
                    .maiorCusto(BigDecimal.ZERO).precoVenda(produto.getPreco())
                    .build();
        }
        return EstoqueResponseDto.builder()
                .produtoId(produto.getId())
                .tituloProduto(produto.getTitulo())
                .quantidadeDisponivel(estoque.getQuantidadeDisponivel())
                .quantidadeReservada(estoque.getQuantidadeReservada())
                .saldoLivre(estoque.getSaldoLivre())
                .maiorCusto(estoque.getMaiorCusto())
                .precoVenda(produto.getPreco())
                .build();
    }

    public EntradaEstoqueResponseDto toEntradaDto(EntradaEstoqueEntity e) {
        return EntradaEstoqueResponseDto.builder()
                .id(e.getId())
                .produtoId(e.getProduto().getId())
                .tituloProduto(e.getProduto().getTitulo())
                .quantidade(e.getQuantidade())
                .custoUnitario(e.getCustoUnitario())
                .fornecedor(e.getFornecedor() != null ? e.getFornecedor().getNome() : null)
                .dataEntrada(e.getDataEntrada())
                .tipo(e.getTipo())
                .build();
    }

    public FornecedorResponseDto toFornecedorDto(FornecedorEntity f) {
        return FornecedorResponseDto.builder().id(f.getId()).nome(f.getNome()).cnpj(f.getCnpj())
                .ativo(f.getAtivo()).motivoStatus(f.getMotivoStatus()).build();
    }
}
