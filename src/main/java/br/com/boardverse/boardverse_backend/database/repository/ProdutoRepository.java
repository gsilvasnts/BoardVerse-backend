package br.com.boardverse.boardverse_backend.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import br.com.boardverse.boardverse_backend.database.model.ProdutoEntity;

public interface ProdutoRepository extends JpaRepository<ProdutoEntity, Integer>, JpaSpecificationExecutor<ProdutoEntity> {
    boolean existsByCategorias_Id(Integer categoriaId);

    java.util.Optional<ProdutoEntity> findFirstByTituloIgnoreCase(String titulo);
}
