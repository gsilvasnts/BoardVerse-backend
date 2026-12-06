package br.com.boardverse.boardverse_backend.service.chatbot;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import br.com.boardverse.boardverse_backend.database.model.ProdutoEntity;
import br.com.boardverse.boardverse_backend.service.chatbot.recomendador.ModeloRecomendacao;

@Service
public class RecomendadorService {

    private volatile ModeloRecomendacao modelo = ModeloRecomendacao.vazio();

    public void ativar(ModeloRecomendacao novo) {
        this.modelo = novo;
    }

    public List<ProdutoEntity> recomendar(Integer clienteId, List<ProdutoEntity> candidatos, int n) {
        ModeloRecomendacao m = this.modelo;
        return candidatos.stream()
                .sorted(Comparator.comparingDouble((ProdutoEntity p) -> {
                    Double score = m.score(clienteId, p.getId());
                    return score != null ? score : m.popularidade(p.getId()) - 1000;
                }).reversed().thenComparing(ProdutoEntity::getId))
                .limit(n)
                .toList();
    }
}
