package br.com.boardverse.boardverse_backend.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.model.ItemCarrinhoEntity;

public interface ItemCarrinhoRepository extends JpaRepository<ItemCarrinhoEntity, Integer> {
}
