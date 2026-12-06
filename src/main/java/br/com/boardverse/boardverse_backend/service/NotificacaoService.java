package br.com.boardverse.boardverse_backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.database.model.ClienteEntity;
import br.com.boardverse.boardverse_backend.database.model.NotificacaoEntity;
import br.com.boardverse.boardverse_backend.database.repository.NotificacaoRepository;
import br.com.boardverse.boardverse_backend.dto.notificacao.NotificacaoResponseDto;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;

    @Transactional
    public void notificar(ClienteEntity cliente, String mensagem) {
        notificacaoRepository.save(NotificacaoEntity.builder()
                .cliente(cliente)
                .mensagem(mensagem)
                .lida(false)
                .criadoEm(LocalDateTime.now())
                .build());
    }

    @Transactional(readOnly = true)
    public List<NotificacaoResponseDto> listar(Integer clienteId) {
        return notificacaoRepository.findByClienteIdOrderByCriadoEmDesc(clienteId).stream()
                .map(n -> NotificacaoResponseDto.builder()
                        .id(n.getId()).mensagem(n.getMensagem()).lida(n.getLida()).criadoEm(n.getCriadoEm())
                        .build())
                .toList();
    }

    @Transactional
    public void marcarComoLida(Integer clienteId, Integer notificacaoId) {
        NotificacaoEntity notificacao = notificacaoRepository.findByIdAndClienteId(notificacaoId, clienteId)
                .orElseThrow(() -> new NotFoundException("Notificação não encontrada"));
        notificacao.setLida(true);
        notificacaoRepository.save(notificacao);
    }
}
