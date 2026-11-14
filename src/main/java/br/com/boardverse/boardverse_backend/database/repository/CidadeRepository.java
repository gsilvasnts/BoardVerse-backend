package br.com.boardverse.boardverse_backend.database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.enums.EstadoEnum;
import br.com.boardverse.boardverse_backend.database.model.CidadeEntity;

public interface CidadeRepository extends JpaRepository<CidadeEntity, Integer> {
    Optional<CidadeEntity> findByNomeIgnoreCaseAndEstado(String nome, EstadoEnum estado);
}
