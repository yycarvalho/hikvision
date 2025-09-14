package com.controleacesso.repository;

import com.controleacesso.enums.TipoEvento;
import com.controleacesso.model.EventoAcesso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface EventoAcessoRepository extends JpaRepository<EventoAcesso, UUID> {
    
    List<EventoAcesso> findByPessoaIdAndDataEventoBetween(UUID pessoaId, LocalDateTime dataInicio, LocalDateTime dataFim);
    
    List<EventoAcesso> findByEquipamentoIdAndDataEventoBetween(UUID equipamentoId, LocalDateTime dataInicio, LocalDateTime dataFim);
    
    List<EventoAcesso> findByTipoEventoAndDataEventoBetween(TipoEvento tipoEvento, LocalDateTime dataInicio, LocalDateTime dataFim);
    
    List<EventoAcesso> findBySucessoAndDataEventoBetween(Boolean sucesso, LocalDateTime dataInicio, LocalDateTime dataFim);
    
    @Query("SELECT e FROM EventoAcesso e WHERE " +
           "(:pessoaId IS NULL OR e.pessoa.id = :pessoaId) AND " +
           "(:equipamentoId IS NULL OR e.equipamento.id = :equipamentoId) AND " +
           "(:tipoEvento IS NULL OR e.tipoEvento = :tipoEvento) AND " +
           "(:sucesso IS NULL OR e.sucesso = :sucesso) AND " +
           "(:dataInicio IS NULL OR e.dataEvento >= :dataInicio) AND " +
           "(:dataFim IS NULL OR e.dataEvento <= :dataFim)")
    Page<EventoAcesso> findWithFilters(@Param("pessoaId") UUID pessoaId,
                                      @Param("equipamentoId") UUID equipamentoId,
                                      @Param("tipoEvento") TipoEvento tipoEvento,
                                      @Param("sucesso") Boolean sucesso,
                                      @Param("dataInicio") LocalDateTime dataInicio,
                                      @Param("dataFim") LocalDateTime dataFim,
                                      Pageable pageable);
    
    @Query("SELECT e FROM EventoAcesso e WHERE e.processado = false ORDER BY e.criadoEm ASC")
    List<EventoAcesso> findEventosNaoProcessados();
    
    @Query("SELECT COUNT(e) FROM EventoAcesso e WHERE e.dataEvento >= :dataInicio AND e.dataEvento <= :dataFim")
    long countEventosPorPeriodo(@Param("dataInicio") LocalDateTime dataInicio, 
                               @Param("dataFim") LocalDateTime dataFim);
    
    @Query("SELECT COUNT(e) FROM EventoAcesso e WHERE e.tipoEvento = :tipoEvento AND e.dataEvento >= :dataInicio AND e.dataEvento <= :dataFim")
    long countEventosPorTipoEPeriodo(@Param("tipoEvento") TipoEvento tipoEvento,
                                    @Param("dataInicio") LocalDateTime dataInicio, 
                                    @Param("dataFim") LocalDateTime dataFim);
    
    @Query("SELECT COUNT(e) FROM EventoAcesso e WHERE e.sucesso = :sucesso AND e.dataEvento >= :dataInicio AND e.dataEvento <= :dataFim")
    long countEventosPorSucessoEPeriodo(@Param("sucesso") Boolean sucesso,
                                       @Param("dataInicio") LocalDateTime dataInicio, 
                                       @Param("dataFim") LocalDateTime dataFim);
    
    @Query("SELECT e FROM EventoAcesso e WHERE e.dataEvento >= :dataInicio AND e.dataEvento <= :dataFim ORDER BY e.dataEvento DESC")
    List<EventoAcesso> findEventosRecentes(@Param("dataInicio") LocalDateTime dataInicio, 
                                          @Param("dataFim") LocalDateTime dataFim);
    
    @Query("SELECT e FROM EventoAcesso e WHERE e.equipamento.id = :equipamentoId AND e.dataEvento >= :dataInicio ORDER BY e.dataEvento DESC")
    List<EventoAcesso> findEventosRecentesPorEquipamento(@Param("equipamentoId") UUID equipamentoId,
                                                        @Param("dataInicio") LocalDateTime dataInicio);
    
    @Query("SELECT e FROM EventoAcesso e WHERE e.pessoa.id = :pessoaId AND e.dataEvento >= :dataInicio ORDER BY e.dataEvento DESC")
    List<EventoAcesso> findEventosRecentesPorPessoa(@Param("pessoaId") UUID pessoaId,
                                                   @Param("dataInicio") LocalDateTime dataInicio);
    
    @Query("SELECT e FROM EventoAcesso e WHERE e.dataEvento < :dataLimite")
    List<EventoAcesso> findEventosAntigos(@Param("dataLimite") LocalDateTime dataLimite);
    
    @Query("SELECT e.tipoEvento, COUNT(e) FROM EventoAcesso e WHERE e.dataEvento >= :dataInicio AND e.dataEvento <= :dataFim GROUP BY e.tipoEvento")
    List<Object[]> countEventosPorTipo(@Param("dataInicio") LocalDateTime dataInicio, 
                                      @Param("dataFim") LocalDateTime dataFim);
}