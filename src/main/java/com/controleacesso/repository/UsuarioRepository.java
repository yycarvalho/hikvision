package com.controleacesso.repository;

import com.controleacesso.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    
    Optional<Usuario> findByUsername(String username);
    
    Optional<Usuario> findByEmail(String email);
    
    Optional<Usuario> findByUsernameOrEmail(String username, String email);
    
    List<Usuario> findByRoleAndAtivoTrue(String role);
    
    List<Usuario> findByAtivoTrue();
    
    @Query("SELECT u FROM Usuario u WHERE u.contaBloqueadaAte IS NOT NULL AND u.contaBloqueadaAte > :now")
    List<Usuario> findUsuariosBloqueados(@Param("now") LocalDateTime now);
    
    @Query("SELECT u FROM Usuario u WHERE u.ultimoLogin < :dataLimite AND u.ativo = true")
    List<Usuario> findUsuariosInativos(@Param("dataLimite") LocalDateTime dataLimite);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.role = :role AND u.ativo = true")
    long countByRoleAndAtivoTrue(@Param("role") String role);
}