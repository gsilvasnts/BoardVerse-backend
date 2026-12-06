package br.com.boardverse.boardverse_backend.database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import br.com.boardverse.boardverse_backend.database.model.FornecedorEntity;

public interface FornecedorRepository extends JpaRepository<FornecedorEntity, Integer>, JpaSpecificationExecutor<FornecedorEntity> {
    Optional<FornecedorEntity> findByNomeIgnoreCase(String nome);

    boolean existsByCnpj(String cnpj);
}
