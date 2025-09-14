package com.controleacesso.enums;

public enum TipoPessoa {
    MORADOR("Morador"),
    FUNCIONARIO("Funcionário"),
    VISITANTE("Visitante"),
    PRESTADOR("Prestador de Serviço"),
    CONVIDADO("Convidado"),
    MANUTENCAO("Manutenção");

    private final String descricao;

    TipoPessoa(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}