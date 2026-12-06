package br.com.boardverse.boardverse_backend.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import br.com.boardverse.boardverse_backend.database.model.CategoriaEntity;

public interface CategoriaRepository extends JpaRepository<CategoriaEntity, Integer>, JpaSpecificationExecutor<CategoriaEntity> {
    boolean existsByNomeIgnoreCase(String nome);

    java.util.Optional<CategoriaEntity> findFirstByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Integer id);
}
