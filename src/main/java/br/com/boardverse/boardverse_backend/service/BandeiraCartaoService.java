package br.com.boardverse.boardverse_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.database.repository.BandeiraCartaoRepository;
import br.com.boardverse.boardverse_backend.dto.cartao.BandeiraCartaoResponseDto;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BandeiraCartaoService {

    private final BandeiraCartaoRepository bandeiraCartaoRepository;

    @Transactional(readOnly = true)
    public List<BandeiraCartaoResponseDto> listarTodas() {
        return bandeiraCartaoRepository.findAll().stream()
                .map(b -> BandeiraCartaoResponseDto.builder().id(b.getId()).nome(b.getNome()).build())
                .toList();
    }
}
