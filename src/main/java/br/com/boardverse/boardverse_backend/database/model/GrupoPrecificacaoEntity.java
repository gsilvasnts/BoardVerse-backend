package br.com.boardverse.boardverse_backend.database.model;

import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "grupo_precificacao")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class GrupoPrecificacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String nome;

    /** Margem de lucro mínima (em %) sobre o custo. Ex.: 30 = 30%. */
    @Column(name = "margem_minima", nullable = false)
    private BigDecimal margemMinima;
}
