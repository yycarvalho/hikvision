package com.controleacesso.model;

import com.controleacesso.enums.TipoEvento;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "eventos_acesso", indexes = {
    @Index(name = "idx_evento_pessoa", columnList = "pessoa_id"),
    @Index(name = "idx_evento_equipamento", columnList = "equipamento_id"),
    @Index(name = "idx_evento_tipo", columnList = "tipo_evento"),
    @Index(name = "idx_evento_data", columnList = "data_evento"),
    @Index(name = "idx_evento_sucesso", columnList = "sucesso")
})
public class EventoAcesso {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pessoa_id")
    private Pessoa pessoa;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipamento_id")
    private Equipamento equipamento;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento", nullable = false)
    private TipoEvento tipoEvento;
    
    @Column(name = "data_evento", nullable = false)
    private LocalDateTime dataEvento;
    
    @Column(name = "sucesso", nullable = false)
    private Boolean sucesso;
    
    @Column(name = "metodo_acesso", length = 50)
    private String metodoAcesso; // BIOMETRIA, RFID, SENHA, QR_CODE
    
    @Column(name = "codigo_tag", length = 50)
    private String codigoTag;
    
    @Column(name = "score_biometria")
    private Double scoreBiometria;
    
    @Column(name = "tempo_resposta_ms")
    private Long tempoRespostaMs;
    
    @Column(name = "ip_origem", length = 45)
    private String ipOrigem;
    
    @Column(name = "user_agent", length = 500)
    private String userAgent;
    
    @Column(name = "detalhes", length = 2000)
    private String detalhes;
    
    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;
    
    @Column(name = "processado", nullable = false)
    private Boolean processado = false;
    
    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;
    
    // Construtores
    public EventoAcesso() {}
    
    public EventoAcesso(Equipamento equipamento, TipoEvento tipoEvento, LocalDateTime dataEvento, Boolean sucesso) {
        this.equipamento = equipamento;
        this.tipoEvento = tipoEvento;
        this.dataEvento = dataEvento;
        this.sucesso = sucesso;
    }
    
    // Getters e Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public Pessoa getPessoa() { return pessoa; }
    public void setPessoa(Pessoa pessoa) { this.pessoa = pessoa; }
    
    public Equipamento getEquipamento() { return equipamento; }
    public void setEquipamento(Equipamento equipamento) { this.equipamento = equipamento; }
    
    public TipoEvento getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(TipoEvento tipoEvento) { this.tipoEvento = tipoEvento; }
    
    public LocalDateTime getDataEvento() { return dataEvento; }
    public void setDataEvento(LocalDateTime dataEvento) { this.dataEvento = dataEvento; }
    
    public Boolean getSucesso() { return sucesso; }
    public void setSucesso(Boolean sucesso) { this.sucesso = sucesso; }
    
    public String getMetodoAcesso() { return metodoAcesso; }
    public void setMetodoAcesso(String metodoAcesso) { this.metodoAcesso = metodoAcesso; }
    
    public String getCodigoTag() { return codigoTag; }
    public void setCodigoTag(String codigoTag) { this.codigoTag = codigoTag; }
    
    public Double getScoreBiometria() { return scoreBiometria; }
    public void setScoreBiometria(Double scoreBiometria) { this.scoreBiometria = scoreBiometria; }
    
    public Long getTempoRespostaMs() { return tempoRespostaMs; }
    public void setTempoRespostaMs(Long tempoRespostaMs) { this.tempoRespostaMs = tempoRespostaMs; }
    
    public String getIpOrigem() { return ipOrigem; }
    public void setIpOrigem(String ipOrigem) { this.ipOrigem = ipOrigem; }
    
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    
    public String getDetalhes() { return detalhes; }
    public void setDetalhes(String detalhes) { this.detalhes = detalhes; }
    
    public String getImagemUrl() { return imagemUrl; }
    public void setImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl; }
    
    public Boolean getProcessado() { return processado; }
    public void setProcessado(Boolean processado) { this.processado = processado; }
    
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}