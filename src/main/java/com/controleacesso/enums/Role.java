package com.controleacesso.enums;

public enum Role {
    SUPER_ADMIN("Super Administrador"),
    ADMIN_CONDOMINIO("Administrador do Condomínio"),
    ADMIN_UNIDADE("Administrador da Unidade"),
    PORTEIRO("Porteiro/Operador"),
    MORADOR("Morador"),
    CONVIDADO("Convidado"),
    MANUTENCAO("Manutenção");

    private final String descricao;

    Role(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}