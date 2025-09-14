package com.controleacesso.model;

import com.controleacesso.enums.TipoPessoa;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "pessoas", indexes = {
    @Index(name = "idx_pessoa_cpf", columnList = "cpf"),
    @Index(name = "idx_pessoa_email", columnList = "email"),
    @Index(name = "idx_pessoa_tipo", columnList = "tipo_pessoa")
})
public class Pessoa {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @NotBlank(message = "Nome é obrigatório")
    @Column(name = "nome", nullable = false, length = 255)
    private String nome;
    
    @Pattern(regexp = "\\d{11}", message = "CPF deve ter 11 dígitos")
    @Column(name = "cpf", unique = true, length = 11)
    private String cpf;
    
    @Pattern(regexp = "\\d{10,11}", message = "Telefone deve ter 10 ou 11 dígitos")
    @Column(name = "telefone", length = 11)
    private String telefone;
    
    @Email(message = "Email deve ser válido")
    @Column(name = "email", length = 255)
    private String email;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_pessoa", nullable = false)
    private TipoPessoa tipoPessoa;
    
    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;
    
    @Column(name = "foto_url", length = 500)
    private String fotoUrl;
    
    @Column(name = "template_facial_hash", length = 64)
    private String templateFacialHash;
    
    @Column(name = "qualidade_template")
    private Double qualidadeTemplate;
    
    @Column(name = "data_nascimento")
    private LocalDateTime dataNascimento;
    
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
    @OneToMany(mappedBy = "pessoa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Veiculo> veiculos = new ArrayList<>();
    
    @OneToMany(mappedBy = "pessoa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Tag> tags = new ArrayList<>();
    
    @OneToMany(mappedBy = "pessoa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RegraAcesso> regrasAcesso = new ArrayList<>();
    
    @OneToMany(mappedBy = "pessoa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EventoAcesso> eventos = new ArrayList<>();
    
    // Construtores
    public Pessoa() {}
    
    public Pessoa(String nome, String cpf, String telefone, String email, TipoPessoa tipoPessoa) {
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
        this.email = email;
        this.tipoPessoa = tipoPessoa;
    }
    
    // Getters e Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public TipoPessoa getTipoPessoa() { return tipoPessoa; }
    public void setTipoPessoa(TipoPessoa tipoPessoa) { this.tipoPessoa = tipoPessoa; }
    
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    
    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }
    
    public String getTemplateFacialHash() { return templateFacialHash; }
    public void setTemplateFacialHash(String templateFacialHash) { this.templateFacialHash = templateFacialHash; }
    
    public Double getQualidadeTemplate() { return qualidadeTemplate; }
    public void setQualidadeTemplate(Double qualidadeTemplate) { this.qualidadeTemplate = qualidadeTemplate; }
    
    public LocalDateTime getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDateTime dataNascimento) { this.dataNascimento = dataNascimento; }
    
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
    
    public List<Veiculo> getVeiculos() { return veiculos; }
    public void setVeiculos(List<Veiculo> veiculos) { this.veiculos = veiculos; }
    
    public List<Tag> getTags() { return tags; }
    public void setTags(List<Tag> tags) { this.tags = tags; }
    
    public List<RegraAcesso> getRegrasAcesso() { return regrasAcesso; }
    public void setRegrasAcesso(List<RegraAcesso> regrasAcesso) { this.regrasAcesso = regrasAcesso; }
    
    public List<EventoAcesso> getEventos() { return eventos; }
    public void setEventos(List<EventoAcesso> eventos) { this.eventos = eventos; }
}