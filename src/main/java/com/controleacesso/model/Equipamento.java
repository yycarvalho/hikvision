package com.controleacesso.model;

import com.controleacesso.enums.TipoEquipamento;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "equipamentos", indexes = {
    @Index(name = "idx_equipamento_ip", columnList = "ip"),
    @Index(name = "idx_equipamento_tipo", columnList = "tipo"),
    @Index(name = "idx_equipamento_ativo", columnList = "ativo")
})
public class Equipamento {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @NotBlank(message = "Nome é obrigatório")
    @Column(name = "nome", nullable = false, length = 255)
    private String nome;
    
    @NotBlank(message = "IP é obrigatório")
    @Pattern(regexp = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$", 
             message = "IP deve ser válido")
    @Column(name = "ip", nullable = false, length = 15)
    private String ip;
    
    @Column(name = "porta")
    private Integer porta = 80;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoEquipamento tipo;
    
    @Column(name = "usuario", length = 100)
    private String usuario;
    
    @Column(name = "senha", length = 255)
    private String senha;
    
    @Column(name = "localizacao", length = 500)
    private String localizacao;
    
    @Column(name = "descricao", length = 1000)
    private String descricao;
    
    @Column(name = "timeout")
    private Integer timeout = 30000;
    
    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;
    
    @Column(name = "online", nullable = false)
    private Boolean online = false;
    
    @Column(name = "ultima_comunicacao")
    private LocalDateTime ultimaComunicacao;
    
    @Column(name = "versao_firmware", length = 50)
    private String versaoFirmware;
    
    @Column(name = "serial_number", length = 100)
    private String serialNumber;
    
    @Column(name = "modelo", length = 100)
    private String modelo;
    
    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;
    
    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;
    
    @Column(name = "criado_por", length = 255)
    private String criadoPor;
    
    @Column(name = "atualizado_por", length = 255)
    private String atualizadoPor;
    
    // Relacionamentos
    @OneToMany(mappedBy = "equipamento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RegraAcesso> regrasAcesso = new ArrayList<>();
    
    @OneToMany(mappedBy = "equipamento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EventoAcesso> eventos = new ArrayList<>();
    
    // Construtores
    public Equipamento() {}
    
    public Equipamento(String nome, String ip, Integer porta, TipoEquipamento tipo) {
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
    
    public List<RegraAcesso> getRegrasAcesso() { return regrasAcesso; }
    public void setRegrasAcesso(List<RegraAcesso> regrasAcesso) { this.regrasAcesso = regrasAcesso; }
    
    public List<EventoAcesso> getEventos() { return eventos; }
    public void setEventos(List<EventoAcesso> eventos) { this.eventos = eventos; }
}