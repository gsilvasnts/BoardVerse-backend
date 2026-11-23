package br.com.boardverse.boardverse_backend.database.enums;

import java.util.Set;

public enum StatusPedidoEnum {
    EM_PROCESSAMENTO,
    APROVADA,
    REPROVADA,
    EM_TRANSPORTE,
    ENTREGUE,
    EM_TROCA,
    TROCA_AUTORIZADA,
    TROCADO;

    public static final Set<StatusPedidoEnum> STATUS_VENDA_VALIDA = Set.of(ENTREGUE);

    public static final Set<StatusPedidoEnum> STATUS_TROCA_ATIVA = Set.of(EM_TROCA, TROCA_AUTORIZADA);

    public boolean podeTransitarPara(StatusPedidoEnum destino) {
        return switch (this) {
            case EM_PROCESSAMENTO -> destino == APROVADA || destino == REPROVADA;
            case APROVADA -> destino == EM_TRANSPORTE;
            case EM_TRANSPORTE -> destino == ENTREGUE;
            case ENTREGUE -> destino == EM_TROCA;
            case EM_TROCA -> destino == TROCA_AUTORIZADA;
            case TROCA_AUTORIZADA -> destino == TROCADO;
            case REPROVADA, TROCADO -> false;
        };
    }
}
