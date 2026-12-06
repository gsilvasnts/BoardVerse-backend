package br.com.boardverse.boardverse_backend.database.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "versao_modelo")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class VersaoModeloEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private Integer numero;

    @Column(nullable = false)
    private boolean ativa;

    @Column(name = "treinado_em", nullable = false)
    private LocalDateTime treinadoEm;

    @Column(name = "qtd_vendas")
    private Integer qtdVendas;

    @Column(name = "qtd_feedbacks")
    private Integer qtdFeedbacks;

    @Column(name = "hit_rate_at5")
    private Double hitRateAt5;

    @Column(name = "hit_rate_at5_popularidade")
    private Double hitRateAt5Popularidade;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String artefato;
}
