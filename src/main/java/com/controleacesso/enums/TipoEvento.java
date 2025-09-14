package com.controleacesso.enums;

public enum TipoEvento {
    ENTRADA("Entrada"),
    SAIDA("Saída"),
    FALHA_BIOMETRICA("Falha Biométrica"),
    FALHA_RFID("Falha RFID"),
    ALARME("Alarme"),
    ACESSO_NEGADO("Acesso Negado"),
    DISPOSITIVO_OFFLINE("Dispositivo Offline"),
    TEMPLATE_ENVIADO("Template Enviado"),
    TEMPLATE_FALHA("Falha ao Enviar Template");

    private final String descricao;

    TipoEvento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}