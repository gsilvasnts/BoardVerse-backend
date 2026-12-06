package br.com.boardverse.boardverse_backend.database.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.model.EntradaEstoqueEntity;

public interface EntradaEstoqueRepository extends JpaRepository<EntradaEstoqueEntity, Integer> {
    List<EntradaEstoqueEntity> findByProdutoIdOrderByDataEntradaDesc(Integer produtoId);

    List<EntradaEstoqueEntity> findAllByOrderByDataEntradaDesc();
}
