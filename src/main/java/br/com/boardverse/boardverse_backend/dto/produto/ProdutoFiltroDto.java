package br.com.boardverse.boardverse_backend.dto.produto;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProdutoFiltroDto {

    private Integer id;

    private String titulo;
    private String descricao;
    private String edicao;
    private String marca;

    private Integer categoriaId;
    private Integer grupoPrecificacaoId;

    private Integer faixaEtaria;

    private Integer numeroJogadores;

    private Integer tempoPartida;

    private BigDecimal precoMin;
    private BigDecimal precoMax;

    private Boolean ativo;
}
