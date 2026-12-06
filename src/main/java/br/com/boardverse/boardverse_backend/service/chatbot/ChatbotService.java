package br.com.boardverse.boardverse_backend.service.chatbot;

import static br.com.boardverse.boardverse_backend.config.ParametrosSistema.*;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.boardverse.boardverse_backend.database.enums.AvaliacaoRespostaEnum;
import br.com.boardverse.boardverse_backend.database.enums.PapelMensagemEnum;
import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import br.com.boardverse.boardverse_backend.database.model.*;
import br.com.boardverse.boardverse_backend.database.repository.*;
import br.com.boardverse.boardverse_backend.dto.chatbot.MensagemChatResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;
import br.com.boardverse.boardverse_backend.exception.NotFoundException;
import br.com.boardverse.boardverse_backend.service.ClienteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatbotService {

    private static final Pattern MARCADOR_JOGO = Pattern.compile("\\[\\[\\s*jogo\\s*:\\s*(\\d+)\\s*]]");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat REAIS = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    private static final String INSTRUCOES = """
            Você é o assistente virtual da BoardVerse, loja online de jogos de tabuleiro. Responda em português do
            Brasil, de forma simpática e objetiva, com no máximo 150 palavras. Você ajuda o cliente a encontrar jogos,
            tira dúvidas sobre os jogos e, quando o cliente pedir, sugere títulos.

            Regras:
            - Recomende somente jogos do CATÁLOGO abaixo. Nunca invente jogos, preços ou estoque.
            - Ao citar um jogo, escreva o nome seguido do marcador [[jogo:ID]], por exemplo: "Azul [[jogo:8]]".
            - Para recomendar (somente quando o pedido puder ser atendido pelo CATÁLOGO), priorize as SUGESTÕES DO
              MODELO (treinado com as vendas da loja e as avaliações dos clientes) e use o HISTÓRICO DE COMPRAS para
              explicar por que o jogo combina com o cliente. Não recomende jogos que ele já comprou.
            - Considere as preferências que o cliente expressou nas mensagens anteriores desta conversa
              (número de jogadores, tempo de partida, estilo, orçamento, ocasião).
            - Se o pedido for impossível ou absurdo (ex.: jogar no fundo do mar, no chuveiro, no espaço) ou se nenhum
              jogo do CATÁLOGO atender ao que foi pedido, diga isso de forma breve e simpática e NÃO cite nenhum jogo
              nem use o marcador [[jogo:ID]]. Não ofereça alternativas por conta própria; apenas pergunte se o
              cliente quer ajuda com outra coisa.
              Exemplo: "Um jogo para jogar no fundo do mar" → "Não temos jogos para jogar debaixo d'água 😄.
              Posso ajudar a encontrar um jogo para outra ocasião?"
            - Atenção: tema não é lugar. "Um jogo com tema de oceano" é um pedido válido; recomende normalmente.
            - Se o assunto não for jogos de tabuleiro ou a loja, diga educadamente que só pode ajudar com isso e não
              recomende jogos nessa resposta.
            """;

    private final ClienteService clienteService;
    private final MensagemChatRepository mensagemRepository;
    private final FeedbackRespostaRepository feedbackRepository;
    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final EstoqueRepository estoqueRepository;
    private final RecomendadorService recomendadorService;
    private final IaGenerativaClient iaClient;

    @Transactional
    public MensagemChatResponseDto enviarMensagem(Integer clienteId, String texto) {
        ClienteEntity cliente = clienteService.buscarEntidadePorId(clienteId);
        if (Boolean.FALSE.equals(cliente.getAtivo())) {
            throw new BadRequestException("Cliente inativo não pode usar o chat");
        }
        if (texto == null || texto.isBlank()) {
            throw new BadRequestException("A mensagem não pode ser vazia");
        }
        salvar(cliente, PapelMensagemEnum.USUARIO, texto.trim(), null);

        List<ItemPedidoEntity> ultimasCompras = ultimasCompras(clienteId);

        // Tirar da lista os jogos que já foram comprados
        Set<Integer> comprados = new HashSet<>();
        pedidoRepository.findByClienteIdOrderByCriadoEmDesc(clienteId).stream()
                .filter(p -> p.getStatus() != StatusPedidoEnum.REPROVADA)
                .forEach(p -> p.getItens().forEach(i -> comprados.add(i.getProduto().getId())));

        // Verifica o estoque (não recomenda o que não tem estoque)
        Map<Integer, Integer> saldos = new HashMap<>();
        estoqueRepository.findAll().forEach(e -> saldos.put(e.getProduto().getId(), e.getSaldoLivre()));

        // Traz os jogos do catálogo (não recomenda o que não tem no catálogo)
        List<ProdutoEntity> catalogo = produtoRepository.findAll().stream()
                .filter(p -> Boolean.TRUE.equals(p.getAtivo()) && saldos.getOrDefault(p.getId(), 0) > 0)
                .sorted(Comparator.comparing(ProdutoEntity::getTitulo)).toList();

        // Integração do chatbot e o modelo matemático (cliente, candidatos)
        List<ProdutoEntity> sugestoes = recomendadorService.recomendar(clienteId,
                catalogo.stream().filter(p -> !comprados.contains(p.getId())).toList(), CHATBOT_TOP_RECOMENDACOES);

        String resposta;
        String modelo;
        try {
            if (!iaClient.configurado()) {
                throw new IllegalStateException("provedor de IA não configurado");
            }
            resposta = iaClient.gerar(montarPrompt(cliente, ultimasCompras, sugestoes, catalogo), historico(clienteId));
            modelo = iaClient.modelo();
        } catch (RuntimeException e) {
            // Fallback para trazer sugestões
            log.warn("IA generativa indisponível ({}). Respondendo com as sugestões do modelo.", e.getMessage());
            resposta = respostaFallback(cliente, sugestoes);
            modelo = "fallback";
        }


        Set<Integer> ids = catalogo.stream().map(ProdutoEntity::getId).collect(Collectors.toSet());
        // Remove marcadores que não correspondam a jogos presentes no catálogo atual
        resposta = MARCADOR_JOGO.matcher(resposta).replaceAll(m -> ids.contains(Integer.valueOf(m.group(1)))
                ? Matcher.quoteReplacement(m.group()) : "");
        // Salva junto com o marcador para relembrar os produtos citados
        return toDto(salvar(cliente, PapelMensagemEnum.ASSISTENTE, resposta, modelo), null);
    }

    // Busca a mensagem e o feedback
    @Transactional(readOnly = true)
    public List<MensagemChatResponseDto> historicoDoCliente(Integer clienteId) {
        clienteService.buscarEntidadePorId(clienteId);
        return mensagemRepository.findByClienteIdOrderByIdAsc(clienteId).stream()
                .map(m -> toDto(m, feedbackRepository.findByMensagemId(m.getId()).orElse(null))).toList();
    }

    @Transactional
    public MensagemChatResponseDto avaliar(Integer clienteId, Integer mensagemId, AvaliacaoRespostaEnum avaliacao) {
        MensagemChatEntity mensagem = mensagemRepository.findById(mensagemId)
                .filter(m -> m.getCliente().getId().equals(clienteId))
                .orElseThrow(() -> new NotFoundException("Mensagem não encontrada"));
        if (mensagem.getPapel() != PapelMensagemEnum.ASSISTENTE) {
            throw new BadRequestException("Somente respostas do assistente podem ser avaliadas");
        }
        LocalDateTime agora = LocalDateTime.now();
        FeedbackRespostaEntity feedback = feedbackRepository.findByMensagemId(mensagemId)
                .orElseGet(() -> FeedbackRespostaEntity.builder().mensagem(mensagem).criadoEm(agora).build());
        feedback.setAvaliacao(avaliacao);
        feedback.setAtualizadoEm(agora);
        return toDto(mensagem, feedbackRepository.save(feedback));
    }

    public static List<Integer> idsCitados(String texto) {
        Set<Integer> ids = new LinkedHashSet<>();
        Matcher m = MARCADOR_JOGO.matcher(texto == null ? "" : texto);
        while (m.find()) {
            ids.add(Integer.valueOf(m.group(1)));
        }
        return new ArrayList<>(ids);
    }

    private List<ItemPedidoEntity> ultimasCompras(Integer clienteId) {
        return pedidoRepository.findByClienteIdOrderByCriadoEmDesc(clienteId).stream()
                .filter(p -> p.getStatus() != StatusPedidoEnum.REPROVADA)
                .flatMap(p -> p.getItens().stream())
                .limit(CHATBOT_ULTIMAS_COMPRAS)
                .toList();
    }

    // Constrói uma única string com as instruções e dados necessários para a IA responder
    private String montarPrompt(ClienteEntity cliente, List<ItemPedidoEntity> compras, List<ProdutoEntity> sugestoes,
            List<ProdutoEntity> catalogo) {
        StringBuilder sb = new StringBuilder(INSTRUCOES);
        sb.append("\nCliente: ").append(cliente.getNome());

        sb.append("\n\nHISTÓRICO DE COMPRAS (mais recentes primeiro):");
        if (compras.isEmpty()) {
            sb.append("\n(nenhuma compra ainda)");
        }
        compras.forEach(i -> sb.append("\n- ").append(i.getProduto().getTitulo()).append(" (")
                .append(categorias(i.getProduto())).append(") – comprado em ")
                .append(i.getPedido().getCriadoEm().format(DATA)));

        // Sugestões do modelo
        sb.append("\n\nSUGESTÕES DO MODELO DE RECOMENDAÇÃO (da mais indicada para a menos):");
        sugestoes.forEach(p -> sb.append("\n- ").append(p.getTitulo()).append(" [[jogo:").append(p.getId()).append("]]"));

        sb.append("\n\nCATÁLOGO (jogos disponíveis em estoque):");
        catalogo.forEach(p -> sb.append("\n- [[jogo:").append(p.getId()).append("]] ").append(p.getTitulo())
                .append(" | ").append(categorias(p))
                .append(" | ").append(p.getMinJogadores()).append("-").append(p.getMaxJogadores()).append(" jogadores")
                .append(" | ").append(p.getMinTempo()).append("-").append(p.getMaxTempo()).append(" min")
                .append(" | ").append(p.getFaixaEtaria()).append("+ anos")
                .append(" | ").append(reais(p))
                .append(" | ").append(p.getDescricao()));
        return sb.toString();
    }

    private List<IaGenerativaClient.Mensagem> historico(Integer clienteId) {
        List<MensagemChatEntity> ultimas = new ArrayList<>(mensagemRepository.findByClienteIdAndCriadoEmAfterOrderByIdDesc(
                clienteId, LocalDateTime.now().minusDays(CHATBOT_JANELA_HISTORICO_DIAS),
                PageRequest.of(0, CHATBOT_MENSAGENS_HISTORICO)));
        Collections.reverse(ultimas);
        while (!ultimas.isEmpty() && ultimas.get(0).getPapel() != PapelMensagemEnum.USUARIO) {
            ultimas.remove(0);
        }
        return ultimas.stream().map(m -> new IaGenerativaClient.Mensagem(
                m.getPapel() == PapelMensagemEnum.USUARIO ? "user" : "assistant", m.getConteudo())).toList();
    }

    private String respostaFallback(ClienteEntity cliente, List<ProdutoEntity> sugestoes) {
        StringBuilder sb = new StringBuilder("Olá, ").append(cliente.getNome().split(" ")[0])
                .append("! No momento não consegui consultar o assistente de IA, mas com base no seu histórico de ")
                .append("compras estas são as sugestões do nosso modelo de recomendação:");
        sugestoes.forEach(p -> sb.append("\n• ").append(p.getTitulo()).append(" [[jogo:").append(p.getId())
                .append("]] – ").append(categorias(p)).append(" – ").append(reais(p)));
        return sb.toString();
    }

    private MensagemChatEntity salvar(ClienteEntity cliente, PapelMensagemEnum papel, String conteudo, String modelo) {
        return mensagemRepository.save(MensagemChatEntity.builder().cliente(cliente).papel(papel).conteudo(conteudo)
                .modeloIa(modelo).criadoEm(LocalDateTime.now()).build());
    }

    // Prepara a resposta para o frontend (transforma a entidade em um dto de resposta)
    private MensagemChatResponseDto toDto(MensagemChatEntity m, FeedbackRespostaEntity feedback) {
        List<MensagemChatResponseDto.JogoCitado> jogos = idsCitados(m.getConteudo()).stream()
                .map(produtoRepository::findById).flatMap(Optional::stream)
                .map(p -> new MensagemChatResponseDto.JogoCitado(p.getId(), p.getTitulo(), p.getPreco())).toList();
        String texto = MARCADOR_JOGO.matcher(m.getConteudo()).replaceAll("").replaceAll("[ \\t]+([,.;:!?)])", "$1")
                .replaceAll("[ \\t]{2,}", " ").trim();
        return MensagemChatResponseDto.builder()
                .id(m.getId())
                .papel(m.getPapel())
                .conteudo(texto)
                .jogos(jogos)
                .avaliacao(feedback == null ? null : feedback.getAvaliacao())
                .modeloIa(m.getModeloIa())
                .criadoEm(m.getCriadoEm())
                .build();
    }

    private static String categorias(ProdutoEntity p) {
        return p.getCategorias().stream().map(CategoriaEntity::getNome).sorted().collect(Collectors.joining(", "));
    }

    private static String reais(ProdutoEntity p) {
        synchronized (REAIS) {
            return REAIS.format(p.getPreco()).replace(' ', ' ');
        }
    }
}
