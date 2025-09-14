package com.controleacesso.repository;

import com.controleacesso.enums.TipoEquipamento;
import com.controleacesso.model.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EquipamentoRepository extends JpaRepository<Equipamento, UUID> {
    
    Optional<Equipamento> findByIpAndPorta(String ip, Integer porta);
    
    List<Equipamento> findByTipoAndAtivoTrue(TipoEquipamento tipo);
    
    List<Equipamento> findByAtivoTrue();
    
    List<Equipamento> findByOnlineTrue();
    
    @Query("SELECT e FROM Equipamento e WHERE e.ultimaComunicacao < :dataLimite AND e.ativo = true")
    List<Equipamento> findEquipamentosOffline(@Param("dataLimite") LocalDateTime dataLimite);
    
    @Query("SELECT e FROM Equipamento e WHERE " +
           "(:nome IS NULL OR LOWER(e.nome) LIKE LOWER(CONCAT('%', :nome, '%'))) AND " +
           "(:ip IS NULL OR e.ip = :ip) AND " +
           "(:tipo IS NULL OR e.tipo = :tipo) AND " +
           "(:ativo IS NULL OR e.ativo = :ativo) AND " +
           "(:online IS NULL OR e.online = :online)")
    List<Equipamento> findWithFilters(@Param("nome") String nome, 
                                     @Param("ip") String ip, 
                                     @Param("tipo") TipoEquipamento tipo, 
                                     @Param("ativo") Boolean ativo, 
                                     @Param("online") Boolean online);
    
    @Query("SELECT e FROM Equipamento e WHERE e.tipo IN :tipos AND e.ativo = true")
    List<Equipamento> findByTiposAndAtivoTrue(@Param("tipos") List<TipoEquipamento> tipos);
    
    @Query("SELECT COUNT(e) FROM Equipamento e WHERE e.tipo = :tipo AND e.ativo = true")
    long countByTipoAndAtivoTrue(@Param("tipo") TipoEquipamento tipo);
    
    @Query("SELECT COUNT(e) FROM Equipamento e WHERE e.online = true AND e.ativo = true")
    long countEquipamentosOnline();
    
    @Query("SELECT e FROM Equipamento e WHERE e.ultimaComunicacao IS NULL OR e.ultimaComunicacao < :dataLimite")
    List<Equipamento> findEquipamentosSemComunicacao(@Param("dataLimite") LocalDateTime dataLimite);
    
    boolean existsByIpAndPorta(String ip, Integer porta);
}