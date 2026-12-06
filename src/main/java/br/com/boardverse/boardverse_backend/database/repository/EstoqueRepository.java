package br.com.boardverse.boardverse_backend.database.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.boardverse.boardverse_backend.database.model.EstoqueEntity;

public interface EstoqueRepository extends JpaRepository<EstoqueEntity, Integer> {
    Optional<EstoqueEntity> findByProdutoId(Integer produtoId);

    @Query("select e.produto.id as produtoId, (e.quantidadeDisponivel - e.quantidadeReservada) as saldo "
            + "from EstoqueEntity e where e.produto.id in :ids")
    List<SaldoProduto> saldosLivres(@Param("ids") Collection<Integer> ids);

    interface SaldoProduto {
        Integer getProdutoId();

        Integer getSaldo();
    }
}
