package br.com.boardverse.boardverse_backend.config;

import java.math.BigDecimal;
import java.util.Map;

import br.com.boardverse.boardverse_backend.database.enums.RegiaoEnum;

public final class ParametrosSistema {

    public static final long TEMPO_RESERVA_CARRINHO_MINUTOS = 30;

    public static final long AVISO_EXPIRACAO_CARRINHO_MINUTOS = 5;

    public static final BigDecimal VALOR_MINIMO_POR_CARTAO = new BigDecimal("10.00");

    public static final Map<RegiaoEnum, BigDecimal> FRETE_BASE_POR_REGIAO = Map.of(
            RegiaoEnum.SUDESTE, new BigDecimal("15.00"),
            RegiaoEnum.SUL, new BigDecimal("18.00"),
            RegiaoEnum.CENTRO_OESTE, new BigDecimal("22.00"),
            RegiaoEnum.NORDESTE, new BigDecimal("25.00"),
            RegiaoEnum.NORTE, new BigDecimal("30.00"));

    public static final BigDecimal FRETE_POR_UNIDADE = new BigDecimal("4.00");

    public static final int CHATBOT_ULTIMAS_COMPRAS = 10;

    public static final int CHATBOT_MENSAGENS_HISTORICO = 20;

    public static final int CHATBOT_JANELA_HISTORICO_DIAS = 30;

    public static final int CHATBOT_TOP_RECOMENDACOES = 5;

    public static final int RECOMENDADOR_FATORES_LATENTES = 8;
    public static final int RECOMENDADOR_EPOCAS = 150;
    public static final double RECOMENDADOR_TAXA_APRENDIZADO = 0.05;
    public static final double RECOMENDADOR_REGULARIZACAO = 0.01;
    public static final long RECOMENDADOR_SEMENTE = 42L;

    public static final double PESO_COMPRA = 1.0;
    public static final double PESO_FEEDBACK_UTIL = 0.5;
    public static final double PESO_FEEDBACK_NAO_UTIL = -0.5;

    public static final long RETREINO_INTERVALO_MS = 20 * 60 * 1000L;

    public static final boolean SEED_DADOS_CHATBOT = false;

    private ParametrosSistema() {
    }
}
