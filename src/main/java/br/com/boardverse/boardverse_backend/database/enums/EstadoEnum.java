package br.com.boardverse.boardverse_backend.database.enums;

public enum EstadoEnum {
    AC(RegiaoEnum.NORTE),
    AL(RegiaoEnum.NORDESTE),
    AP(RegiaoEnum.NORTE),
    AM(RegiaoEnum.NORTE),
    BA(RegiaoEnum.NORDESTE),
    CE(RegiaoEnum.NORDESTE),
    DF(RegiaoEnum.CENTRO_OESTE),
    ES(RegiaoEnum.SUDESTE),
    GO(RegiaoEnum.CENTRO_OESTE),
    MA(RegiaoEnum.NORDESTE),
    MT(RegiaoEnum.CENTRO_OESTE),
    MS(RegiaoEnum.CENTRO_OESTE),
    MG(RegiaoEnum.SUDESTE),
    PA(RegiaoEnum.NORTE),
    PB(RegiaoEnum.NORDESTE),
    PR(RegiaoEnum.SUL),
    PE(RegiaoEnum.NORDESTE),
    PI(RegiaoEnum.NORDESTE),
    RJ(RegiaoEnum.SUDESTE),
    RN(RegiaoEnum.NORDESTE),
    RS(RegiaoEnum.SUL),
    RO(RegiaoEnum.NORTE),
    RR(RegiaoEnum.NORTE),
    SC(RegiaoEnum.SUL),
    SP(RegiaoEnum.SUDESTE),
    SE(RegiaoEnum.NORDESTE),
    TO(RegiaoEnum.NORTE);

    private final RegiaoEnum regiao;

    EstadoEnum(RegiaoEnum regiao) {
        this.regiao = regiao;
    }

    public RegiaoEnum getRegiao() {
        return regiao;
    }
}
