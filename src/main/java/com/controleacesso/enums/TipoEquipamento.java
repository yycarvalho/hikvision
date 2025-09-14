package com.controleacesso.enums;

public enum TipoEquipamento {
    LEITOR_FACIAL("Leitor Facial"),
    LEITOR_RFID("Leitor RFID"),
    CONTROLADOR_ACESSO("Controlador de Acesso"),
    CAMERA_IP("Câmera IP"),
    INTERFONE("Interfone");

    private final String descricao;

    TipoEquipamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}