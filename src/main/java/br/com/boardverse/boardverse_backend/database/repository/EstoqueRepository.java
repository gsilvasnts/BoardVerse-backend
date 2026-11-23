package br.com.boardverse.boardverse_backend.database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.model.EstoqueEntity;

public interface EstoqueRepository extends JpaRepository<EstoqueEntity, Integer> {
    Optional<EstoqueEntity> findByProdutoId(Integer produtoId);
}
