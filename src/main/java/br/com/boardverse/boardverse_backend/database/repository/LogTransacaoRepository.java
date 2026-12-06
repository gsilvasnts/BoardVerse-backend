package br.com.boardverse.boardverse_backend.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import br.com.boardverse.boardverse_backend.database.model.LogTransacaoEntity;

public interface LogTransacaoRepository extends JpaRepository<LogTransacaoEntity, Long>, JpaSpecificationExecutor<LogTransacaoEntity> {
}
