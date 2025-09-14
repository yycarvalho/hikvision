package com.controleacesso.dto;

import com.controleacesso.model.Tag;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.UUID;

public class TagDTO {
    
    private UUID id;
    
    @NotBlank(message = "Código da tag é obrigatório")
    private String codigo;
    
    private Tag.TipoTag tipo;
    
    private String descricao;
    
    private Boolean ativo;
    
    private LocalDateTime dataExpiracao;
    
    private LocalDateTime criadoEm;
    
    private LocalDateTime atualizadoEm;
    
    private UUID pessoaId;
    
    // Construtores
    public TagDTO() {}
    
    public TagDTO(String codigo, Tag.TipoTag tipo) {
        this.codigo = codigo;
        this.tipo = tipo;
    }
    
    // Getters e Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    
    public Tag.TipoTag getTipo() { return tipo; }
    public void setTipo(Tag.TipoTag tipo) { this.tipo = tipo; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    
    public LocalDateTime getDataExpiracao() { return dataExpiracao; }
    public void setDataExpiracao(LocalDateTime dataExpiracao) { this.dataExpiracao = dataExpiracao; }
    
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    
    public UUID getPessoaId() { return pessoaId; }
    public void setPessoaId(UUID pessoaId) { this.pessoaId = pessoaId; }
}