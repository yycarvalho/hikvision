package com.controleacesso.dto;

import com.controleacesso.enums.TipoEquipamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;
import java.util.UUID;

public class EquipamentoDTO {
    
    private UUID id;
    
    @NotBlank(message = "Nome é obrigatório")
    private String nome;
    
    @NotBlank(message = "IP é obrigatório")
    @Pattern(regexp = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$", 
             message = "IP deve ser válido")
    private String ip;
    
    private Integer porta;
    
    private TipoEquipamento tipo;
    
    private String usuario;
    
    private String senha;
    
    private String localizacao;
    
    private String descricao;
    
    private Integer timeout;
    
    private Boolean ativo;
    
    private Boolean online;
    
    private LocalDateTime ultimaComunicacao;
    
    private String versaoFirmware;
    
    private String serialNumber;
    
    private String modelo;
    
    private LocalDateTime criadoEm;
    
    private LocalDateTime atualizadoEm;
    
    private String criadoPor;
    
    private String atualizadoPor;
    
    // Construtores
    public EquipamentoDTO() {}
    
    public EquipamentoDTO(String nome, String ip, Integer porta, TipoEquipamento tipo) {
        this.nome = nome;
        this.ip = ip;
        this.porta = porta;
        this.tipo = tipo;
    }
    
    // Getters e Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    
    public Integer getPorta() { return porta; }
    public void setPorta(Integer porta) { this.porta = porta; }
    
    public TipoEquipamento getTipo() { return tipo; }
    public void setTipo(TipoEquipamento tipo) { this.tipo = tipo; }
    
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    
    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public Integer getTimeout() { return timeout; }
    public void setTimeout(Integer timeout) { this.timeout = timeout; }
    
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    
    public Boolean getOnline() { return online; }
    public void setOnline(Boolean online) { this.online = online; }
    
    public LocalDateTime getUltimaComunicacao() { return ultimaComunicacao; }
    public void setUltimaComunicacao(LocalDateTime ultimaComunicacao) { this.ultimaComunicacao = ultimaComunicacao; }
    
    public String getVersaoFirmware() { return versaoFirmware; }
    public void setVersaoFirmware(String versaoFirmware) { this.versaoFirmware = versaoFirmware; }
    
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    
    public String getCriadoPor() { return criadoPor; }
    public void setCriadoPor(String criadoPor) { this.criadoPor = criadoPor; }
    
    public String getAtualizadoPor() { return atualizadoPor; }
    public void setAtualizadoPor(String atualizadoPor) { this.atualizadoPor = atualizadoPor; }
}