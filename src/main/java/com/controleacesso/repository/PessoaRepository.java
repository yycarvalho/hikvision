package com.controleacesso.repository;

import com.controleacesso.enums.TipoPessoa;
import com.controleacesso.model.Pessoa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, UUID> {
    
    Optional<Pessoa> findByCpf(String cpf);
    
    Optional<Pessoa> findByEmail(String email);
    
    List<Pessoa> findByTipoPessoaAndAtivoTrue(TipoPessoa tipoPessoa);
    
    List<Pessoa> findByAtivoTrue();
    
    @Query("SELECT p FROM Pessoa p WHERE " +
           "(:nome IS NULL OR LOWER(p.nome) LIKE LOWER(CONCAT('%', :nome, '%'))) AND " +
           "(:cpf IS NULL OR p.cpf = :cpf) AND " +
           "(:tipoPessoa IS NULL OR p.tipoPessoa = :tipoPessoa) AND " +
           "(:ativo IS NULL OR p.ativo = :ativo)")
    Page<Pessoa> findWithFilters(@Param("nome") String nome, 
                                 @Param("cpf") String cpf, 
                                 @Param("tipoPessoa") TipoPessoa tipoPessoa, 
                                 @Param("ativo") Boolean ativo, 
                                 Pageable pageable);
    
    @Query("SELECT p FROM Pessoa p WHERE " +
           "LOWER(p.nome) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "p.cpf LIKE CONCAT('%', :termo, '%') OR " +
           "LOWER(p.email) LIKE LOWER(CONCAT('%', :termo, '%'))")
    List<Pessoa> findByTermoBusca(@Param("termo") String termo);
    
    @Query("SELECT p FROM Pessoa p WHERE p.templateFacialHash IS NOT NULL AND p.ativo = true")
    List<Pessoa> findPessoasComTemplateFacial();
    
    @Query("SELECT p FROM Pessoa p WHERE p.qualidadeTemplate >= :qualidadeMinima AND p.ativo = true")
    List<Pessoa> findPessoasComTemplateQualidade(@Param("qualidadeMinima") Double qualidadeMinima);
    
    @Query("SELECT COUNT(p) FROM Pessoa p WHERE p.tipoPessoa = :tipoPessoa AND p.ativo = true")
    long countByTipoPessoaAndAtivoTrue(@Param("tipoPessoa") TipoPessoa tipoPessoa);
    
    @Query("SELECT p FROM Pessoa p WHERE p.criadoEm >= :dataInicio AND p.criadoEm <= :dataFim")
    List<Pessoa> findPessoasCriadasEntre(@Param("dataInicio") LocalDateTime dataInicio, 
                                        @Param("dataFim") LocalDateTime dataFim);
    
    boolean existsByCpf(String cpf);
    
    boolean existsByEmail(String email);
}