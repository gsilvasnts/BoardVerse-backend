package br.com.boardverse.boardverse_backend.database.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bandeira_cartao")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class BandeiraCartaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String nome;
}
