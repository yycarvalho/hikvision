package com.controleacesso.model;

import com.controleacesso.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "usuarios", indexes = {
    @Index(name = "idx_usuario_username", columnList = "username"),
    @Index(name = "idx_usuario_email", columnList = "email"),
    @Index(name = "idx_usuario_ativo", columnList = "ativo")
})
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @NotBlank(message = "Username é obrigatório")
    @Column(name = "username", nullable = false, unique = true, length = 100)
    private String username;
    
    @NotBlank(message = "Senha é obrigatória")
    @Column(name = "senha", nullable = false, length = 255)
    private String senha;
    
    @Email(message = "Email deve ser válido")
    @Column(name = "email", unique = true, length = 255)
    private String email;
    
    @NotBlank(message = "Nome é obrigatório")
    @Column(name = "nome", nullable = false, length = 255)
    private String nome;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;
    
    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;
    
    @Column(name = "mfa_habilitado", nullable = false)
    private Boolean mfaHabilitado = false;
    
    @Column(name = "mfa_secret", length = 255)
    private String mfaSecret;
    
    @Column(name = "ultimo_login")
    private LocalDateTime ultimoLogin;
    
    @Column(name = "tentativas_login_falhadas")
    private Integer tentativasLoginFalhadas = 0;
    
    @Column(name = "conta_bloqueada_ate")
    private LocalDateTime contaBloqueadaAte;
    
    @Column(name = "senha_alterada_em")
    private LocalDateTime senhaAlteradaEm;
    
    @Column(name = "token_reset_senha", length = 255)
    private String tokenResetSenha;
    
    @Column(name = "token_reset_expira_em")
    private LocalDateTime tokenResetExpiraEm;
    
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
    
    // Relacionamento opcional com Pessoa
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pessoa_id")
    private Pessoa pessoa;
    
    // Construtores
    public Usuario() {}
    
    public Usuario(String username, String senha, String email, String nome, Role role) {
        this.username = username;
        this.senha = senha;
        this.email = email;
        this.nome = nome;
        this.role = role;
    }
    
    // Getters e Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    
    public Boolean getMfaHabilitado() { return mfaHabilitado; }
    public void setMfaHabilitado(Boolean mfaHabilitado) { this.mfaHabilitado = mfaHabilitado; }
    
    public String getMfaSecret() { return mfaSecret; }
    public void setMfaSecret(String mfaSecret) { this.mfaSecret = mfaSecret; }
    
    public LocalDateTime getUltimoLogin() { return ultimoLogin; }
    public void setUltimoLogin(LocalDateTime ultimoLogin) { this.ultimoLogin = ultimoLogin; }
    
    public Integer getTentativasLoginFalhadas() { return tentativasLoginFalhadas; }
    public void setTentativasLoginFalhadas(Integer tentativasLoginFalhadas) { this.tentativasLoginFalhadas = tentativasLoginFalhadas; }
    
    public LocalDateTime getContaBloqueadaAte() { return contaBloqueadaAte; }
    public void setContaBloqueadaAte(LocalDateTime contaBloqueadaAte) { this.contaBloqueadaAte = contaBloqueadaAte; }
    
    public LocalDateTime getSenhaAlteradaEm() { return senhaAlteradaEm; }
    public void setSenhaAlteradaEm(LocalDateTime senhaAlteradaEm) { this.senhaAlteradaEm = senhaAlteradaEm; }
    
    public String getTokenResetSenha() { return tokenResetSenha; }
    public void setTokenResetSenha(String tokenResetSenha) { this.tokenResetSenha = tokenResetSenha; }
    
    public LocalDateTime getTokenResetExpiraEm() { return tokenResetExpiraEm; }
    public void setTokenResetExpiraEm(LocalDateTime tokenResetExpiraEm) { this.tokenResetExpiraEm = tokenResetExpiraEm; }
    
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
    
    public String getCriadoPor() { return criadoPor; }
    public void setCriadoPor(String criadoPor) { this.criadoPor = criadoPor; }
    
    public String getAtualizadoPor() { return atualizadoPor; }
    public void setAtualizadoPor(String atualizadoPor) { this.atualizadoPor = atualizadoPor; }
    
    public Pessoa getPessoa() { return pessoa; }
    public void setPessoa(Pessoa pessoa) { this.pessoa = pessoa; }
}