package br.com.boardverse.boardverse_backend.dto.produto;

import java.math.BigDecimal;
import java.util.List;

import br.com.boardverse.boardverse_backend.dto.categoria.CategoriaResponseDto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProdutoResponseDto {
    private Integer id;
    private String titulo;
    private String descricao;
    private BigDecimal preco;
    private String edicao;
    private String marca;
    private List<CategoriaResponseDto> categorias;
    private Integer minJogadores;
    private Integer maxJogadores;
    private Integer faixaEtaria;
    private Integer minTempo;
    private Integer maxTempo;
    private GrupoPrecificacaoResponseDto grupoPrecificacao;
    private Boolean ativo;
    private String motivoStatus;
    private Integer saldoDisponivel;
}
