package com.controleacesso.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "excecoes_regra", indexes = {
    @Index(name = "idx_excecao_regra", columnList = "regra_acesso_id"),
    @Index(name = "idx_excecao_data", columnList = "data_excecao")
})
public class ExcecaoRegra {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @NotNull(message = "Regra de acesso é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "regra_acesso_id", nullable = false)
    private RegraAcesso regraAcesso;
    
    @Column(name = "data_excecao", nullable = false)
    private LocalDateTime dataExcecao;
    
    @Column(name = "hora_inicio")
    private LocalDateTime horaInicio;
    
    @Column(name = "hora_fim")
    private LocalDateTime horaFim;
    
    @Column(name = "motivo", length = 500)
    private String motivo;
    
    @Column(name = "permitir_acesso", nullable = false)
    private Boolean permitirAcesso = false;
    
    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;
    
    @Column(name = "criado_por", length = 255)
    private String criadoPor;
    
    // Construtores
    public ExcecaoRegra() {}
    
    public ExcecaoRegra(RegraAcesso regraAcesso, LocalDateTime dataExcecao, String motivo, Boolean permitirAcesso) {
        this.regraAcesso = regraAcesso;
        this.dataExcecao = dataExcecao;
        this.motivo = motivo;
        this.permitirAcesso = permitirAcesso;
    }
    
    // Getters e Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public RegraAcesso getRegraAcesso() { return regraAcesso; }
    public void setRegraAcesso(RegraAcesso regraAcesso) { this.regraAcesso = regraAcesso; }
    
    public LocalDateTime getDataExcecao() { return dataExcecao; }
    public void setDataExcecao(LocalDateTime dataExcecao) { this.dataExcecao = dataExcecao; }
    
    public LocalDateTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalDateTime horaInicio) { this.horaInicio = horaInicio; }
    
    public LocalDateTime getHoraFim() { return horaFim; }
    public void setHoraFim(LocalDateTime horaFim) { this.horaFim = horaFim; }
    
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    
    public Boolean getPermitirAcesso() { return permitirAcesso; }
    public void setPermitirAcesso(Boolean permitirAcesso) { this.permitirAcesso = permitirAcesso; }
    
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    
    public String getCriadoPor() { return criadoPor; }
    public void setCriadoPor(String criadoPor) { this.criadoPor = criadoPor; }
}