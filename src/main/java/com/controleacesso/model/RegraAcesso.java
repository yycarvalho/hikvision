package com.controleacesso.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "regras_acesso", indexes = {
    @Index(name = "idx_regra_pessoa", columnList = "pessoa_id"),
    @Index(name = "idx_regra_equipamento", columnList = "equipamento_id"),
    @Index(name = "idx_regra_ativo", columnList = "ativo")
})
public class RegraAcesso {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @NotNull(message = "Pessoa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;
    
    @NotNull(message = "Equipamento é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;
    
    @Column(name = "dias_semana", length = 7)
    private String diasSemana; // "1234567" = segunda a domingo
    
    @Column(name = "hora_inicio")
    private LocalTime horaInicio;
    
    @Column(name = "hora_fim")
    private LocalTime horaFim;
    
    @Column(name = "data_inicio")
    private LocalDateTime dataInicio;
    
    @Column(name = "data_fim")
    private LocalDateTime dataFim;
    
    @Column(name = "permitir_entrada", nullable = false)
    private Boolean permitirEntrada = true;
    
    @Column(name = "permitir_saida", nullable = false)
    private Boolean permitirSaida = true;
    
    @Column(name = "permitir_biometria", nullable = false)
    private Boolean permitirBiometria = true;
    
    @Column(name = "permitir_rfid", nullable = false)
    private Boolean permitirRfid = true;
    
    @Column(name = "permitir_senha", nullable = false)
    private Boolean permitirSenha = false;
    
    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;
    
    @Column(name = "observacoes", length = 1000)
    private String observacoes;
    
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
    @OneToMany(mappedBy = "regraAcesso", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExcecaoRegra> excecoes = new ArrayList<>();
    
    // Construtores
    public RegraAcesso() {}
    
    public RegraAcesso(Pessoa pessoa, Equipamento equipamento) {
        this.pessoa = pessoa;
        this.equipamento = equipamento;
    }
    
    // Getters e Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public Pessoa getPessoa() { return pessoa; }
    public void setPessoa(Pessoa pessoa) { this.pessoa = pessoa; }
    
    public Equipamento getEquipamento() { return equipamento; }
    public void setEquipamento(Equipamento equipamento) { this.equipamento = equipamento; }
    
    public String getDiasSemana() { return diasSemana; }
    public void setDiasSemana(String diasSemana) { this.diasSemana = diasSemana; }
    
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    
    public LocalTime getHoraFim() { return horaFim; }
    public void setHoraFim(LocalTime horaFim) { this.horaFim = horaFim; }
    
    public LocalDateTime getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDateTime dataInicio) { this.dataInicio = dataInicio; }
    
    public LocalDateTime getDataFim() { return dataFim; }
    public void setDataFim(LocalDateTime dataFim) { this.dataFim = dataFim; }
    
    public Boolean getPermitirEntrada() { return permitirEntrada; }
    public void setPermitirEntrada(Boolean permitirEntrada) { this.permitirEntrada = permitirEntrada; }
    
    public Boolean getPermitirSaida() { return permitirSaida; }
    public void setPermitirSaida(Boolean permitirSaida) { this.permitirSaida = permitirSaida; }
    
    public Boolean getPermitirBiometria() { return permitirBiometria; }
    public void setPermitirBiometria(Boolean permitirBiometria) { this.permitirBiometria = permitirBiometria; }
    
    public Boolean getPermitirRfid() { return permitirRfid; }
    public void setPermitirRfid(Boolean permitirRfid) { this.permitirRfid = permitirRfid; }
    
    public Boolean getPermitirSenha() { return permitirSenha; }
    public void setPermitirSenha(Boolean permitirSenha) { this.permitirSenha = permitirSenha; }
    
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    
    public String getCriadoPor() { return criadoPor; }
    public void setCriadoPor(String criadoPor) { this.criadoPor = criadoPor; }
    
    public String getAtualizadoPor() { return atualizadoPor; }
    public void setAtualizadoPor(String atualizadoPor) { this.atualizadoPor = atualizadoPor; }
    
    public List<ExcecaoRegra> getExcecoes() { return excecoes; }
    public void setExcecoes(List<ExcecaoRegra> excecoes) { this.excecoes = excecoes; }
}