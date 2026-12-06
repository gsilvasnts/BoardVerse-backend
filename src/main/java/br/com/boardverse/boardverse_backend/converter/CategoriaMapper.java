package br.com.boardverse.boardverse_backend.converter;

import org.springframework.stereotype.Component;

import br.com.boardverse.boardverse_backend.database.model.CategoriaEntity;
import br.com.boardverse.boardverse_backend.dto.categoria.CategoriaRequestDto;
import br.com.boardverse.boardverse_backend.dto.categoria.CategoriaResponseDto;

@Component
public class CategoriaMapper {

    public CategoriaResponseDto toResponseDto(CategoriaEntity e) {
        return CategoriaResponseDto.builder().id(e.getId()).nome(e.getNome()).descricao(e.getDescricao()).build();
    }

    public CategoriaEntity toEntity(CategoriaRequestDto dto) {
        return CategoriaEntity.builder().nome(dto.getNome().trim()).descricao(dto.getDescricao()).build();
    }
}
