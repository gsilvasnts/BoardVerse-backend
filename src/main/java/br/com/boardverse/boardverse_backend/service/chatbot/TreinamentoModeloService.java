package br.com.boardverse.boardverse_backend.service.chatbot;

import static br.com.boardverse.boardverse_backend.config.ParametrosSistema.*;

import java.time.LocalDateTime;
import java.util.*;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.database.enums.AvaliacaoRespostaEnum;
import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import br.com.boardverse.boardverse_backend.database.model.*;
import br.com.boardverse.boardverse_backend.database.repository.*;
import br.com.boardverse.boardverse_backend.service.chatbot.recomendador.ModeloRecomendacao;
import br.com.boardverse.boardverse_backend.service.chatbot.recomendador.RecomendadorTreinador;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TreinamentoModeloService {

    private static final Set<StatusPedidoEnum> STATUS_VENDA = EnumSet.of(StatusPedidoEnum.ENTREGUE,
            StatusPedidoEnum.EM_TROCA, StatusPedidoEnum.TROCA_AUTORIZADA, StatusPedidoEnum.TROCADO);

    private final PedidoRepository pedidoRepository;
    private final FeedbackRespostaRepository feedbackRepository;
    private final ProdutoRepository produtoRepository;
    private final VersaoModeloRepository versaoModeloRepository;
    private final RecomendadorService recomendadorService;

    @Transactional
    public synchronized VersaoModeloEntity treinar() {
        List<Integer> jogos = produtoRepository.findAll().stream().map(ProdutoEntity::getId).toList();
        Map<Integer, Map<Integer, Double>> pesos = new HashMap<>();
        Map<Integer, Integer> ultimoComprado = new HashMap<>();

        List<PedidoEntity> vendas = pedidoRepository.findByStatusInOrderByCriadoEmAsc(STATUS_VENDA);
        for (PedidoEntity pedido : vendas) {
            Integer cliente = pedido.getCliente().getId();
            pedido.getItens().stream().sorted(Comparator.comparing(ItemPedidoEntity::getId))
                    .filter(item -> item.getQuantidadeDisponivelParaTroca() > 0)
                    .forEach(item -> {
                        pesos.computeIfAbsent(cliente, c -> new HashMap<>())
                                .merge(item.getProduto().getId(), PESO_COMPRA, Double::sum);
                        ultimoComprado.put(cliente, item.getProduto().getId());
                    });
        }

        List<FeedbackRespostaEntity> feedbacks = feedbackRepository.findAll();
        Map<Integer, Map<Integer, Double>> saldoFeedback = new HashMap<>();
        for (FeedbackRespostaEntity f : feedbacks) {
            Integer cliente = f.getMensagem().getCliente().getId();
            List<Integer> citados = ChatbotService.idsCitados(f.getMensagem().getConteudo());
            double peso = (f.getAvaliacao() == AvaliacaoRespostaEnum.UTIL ? PESO_FEEDBACK_UTIL : PESO_FEEDBACK_NAO_UTIL)
                    * (citados.size() <= 2 ? 1.0 : 2.0 / citados.size());
            for (Integer jogo : citados) {
                pesos.computeIfAbsent(cliente, c -> new HashMap<>()).merge(jogo, peso, Double::sum);
                saldoFeedback.computeIfAbsent(cliente, c -> new HashMap<>()).merge(jogo, peso, Double::sum);
            }
        }
        Map<Integer, Set<Integer>> negativos = new HashMap<>();
        saldoFeedback.forEach((cliente, saldos) -> saldos.forEach((jogo, saldo) -> {
            if (saldo < 0) {
                negativos.computeIfAbsent(cliente, c -> new HashSet<>()).add(jogo);
            }
        }));

        RecomendadorTreinador.Resultado r = RecomendadorTreinador.treinar(
                new RecomendadorTreinador.Dados(jogos, pesos, negativos, ultimoComprado),
                new RecomendadorTreinador.Hiperparametros(RECOMENDADOR_FATORES_LATENTES, RECOMENDADOR_EPOCAS,
                        RECOMENDADOR_TAXA_APRENDIZADO, RECOMENDADOR_REGULARIZACAO, RECOMENDADOR_SEMENTE));

        versaoModeloRepository.findByAtivaTrue().forEach(v -> v.setAtiva(false));
        VersaoModeloEntity versao = versaoModeloRepository.save(VersaoModeloEntity.builder()
                .numero(versaoModeloRepository.maiorNumero() + 1)
                .ativa(true)
                .treinadoEm(LocalDateTime.now())
                .qtdVendas(vendas.size())
                .qtdFeedbacks(feedbacks.size())
                .hitRateAt5(r.hitRate())
                .hitRateAt5Popularidade(r.hitRatePopularidade())
                .artefato(r.modelo().paraJson())
                .build());
        recomendadorService.ativar(r.modelo());
        log.info("Modelo de recomendação v{} treinado com {} vendas e {} feedbacks. hit-rate@5 = {} (mais vendidos = {})",
                versao.getNumero(), vendas.size(), feedbacks.size(), r.hitRate(), r.hitRatePopularidade());
        return versao;
    }

    @Transactional
    public void inicializar() {
        versaoModeloRepository.findFirstByAtivaTrueOrderByNumeroDesc().ifPresentOrElse(
                v -> recomendadorService.ativar(ModeloRecomendacao.deJson(v.getArtefato())),
                this::treinar);
    }

    @Scheduled(fixedDelay = RETREINO_INTERVALO_MS, initialDelay = RETREINO_INTERVALO_MS)
    @Transactional
    public void retreinarSeHouverDadosNovos() {
        LocalDateTime ultimoTreino = versaoModeloRepository.findFirstByAtivaTrueOrderByNumeroDesc()
                .map(VersaoModeloEntity::getTreinadoEm).orElse(LocalDateTime.of(2000, 1, 1, 0, 0));
        long novos = pedidoRepository.countByStatusInAndAtualizadoEmAfter(STATUS_VENDA, ultimoTreino)
                + feedbackRepository.countByAtualizadoEmAfter(ultimoTreino);
        if (novos > 0) {
            log.info("{} venda(s)/feedback(s) novos desde o último treino: retreinando o modelo", novos);
            treinar();
        }
    }
}
