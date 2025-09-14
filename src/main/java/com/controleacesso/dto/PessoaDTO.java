package com.controleacesso.dto;

import com.controleacesso.enums.TipoPessoa;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class PessoaDTO {
    
    private UUID id;
    
    @NotBlank(message = "Nome é obrigatório")
    private String nome;
    
    @Pattern(regexp = "\\d{11}", message = "CPF deve ter 11 dígitos")
    private String cpf;
    
    @Pattern(regexp = "\\d{10,11}", message = "Telefone deve ter 10 ou 11 dígitos")
    private String telefone;
    
    @Email(message = "Email deve ser válido")
    private String email;
    
    private TipoPessoa tipoPessoa;
    
    private Boolean ativo;
    
    private String fotoUrl;
    
    private String templateFacialHash;
    
    private Double qualidadeTemplate;
    
    private LocalDateTime dataNascimento;
    
    private String observacoes;
    
    private LocalDateTime criadoEm;
    
    private LocalDateTime atualizadoEm;
    
    private String criadoPor;
    
    private String atualizadoPor;
    
    private List<VeiculoDTO> veiculos;
    
    private List<TagDTO> tags;
    
    // Construtores
    public PessoaDTO() {}
    
    public PessoaDTO(String nome, String cpf, String telefone, String email, TipoPessoa tipoPessoa) {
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
    
    public List<VeiculoDTO> getVeiculos() { return veiculos; }
    public void setVeiculos(List<VeiculoDTO> veiculos) { this.veiculos = veiculos; }
    
    public List<TagDTO> getTags() { return tags; }
    public void setTags(List<TagDTO> tags) { this.tags = tags; }
}