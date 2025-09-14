package com.controleacesso.service;

import com.controleacesso.dto.JwtAuthenticationResponse;
import com.controleacesso.dto.LoginRequest;
import com.controleacesso.model.Usuario;
import com.controleacesso.repository.UsuarioRepository;
import com.controleacesso.security.CustomUserDetails;
import com.controleacesso.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;

@Service
@Transactional
public class AuthService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOCKOUT_DURATION_MINUTES = 30;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public JwtAuthenticationResponse authenticateUser(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );
            
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            Usuario usuario = usuarioRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
            
            // Verificar MFA se habilitado
            if (usuario.getMfaHabilitado() && loginRequest.getMfaCode() == null) {
                return createMfaRequiredResponse(usuario);
            }
            
            if (usuario.getMfaHabilitado() && loginRequest.getMfaCode() != null) {
                if (!validateMfaCode(usuario, loginRequest.getMfaCode())) {
                    throw new BadCredentialsException("Código MFA inválido");
                }
            }
            
            // Resetar tentativas de login falhadas
            usuario.setTentativasLoginFalhadas(0);
            usuario.setContaBloqueadaAte(null);
            usuario.setUltimoLogin(LocalDateTime.now());
            usuarioRepository.save(usuario);
            
            String accessToken = tokenProvider.generateToken(authentication);
            String refreshToken = tokenProvider.generateRefreshToken(loginRequest.getUsername());
            LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(86400); // 24 horas
            
            JwtAuthenticationResponse response = new JwtAuthenticationResponse(accessToken, refreshToken, expiresAt);
            response.setUserId(usuario.getId());
            response.setUsername(usuario.getUsername());
            response.setNome(usuario.getNome());
            response.setEmail(usuario.getEmail());
            response.setRole(usuario.getRole());
            response.setMfaRequired(false);
            
            return response;
            
        } catch (DisabledException e) {
            logger.warn("Tentativa de login com conta desabilitada: {}", loginRequest.getUsername());
            throw new RuntimeException("Conta desabilitada");
        } catch (LockedException e) {
            logger.warn("Tentativa de login com conta bloqueada: {}", loginRequest.getUsername());
            throw new RuntimeException("Conta bloqueada temporariamente");
        } catch (BadCredentialsException e) {
            handleFailedLogin(loginRequest.getUsername());
            logger.warn("Tentativa de login com credenciais inválidas: {}", loginRequest.getUsername());
            throw new RuntimeException("Credenciais inválidas");
        } catch (AuthenticationException e) {
            logger.error("Erro na autenticação: {}", e.getMessage());
            throw new RuntimeException("Erro na autenticação");
        }
    }
    
    public JwtAuthenticationResponse refreshToken(String refreshToken) {
        if (!tokenProvider.validateToken(refreshToken) || !tokenProvider.isRefreshToken(refreshToken)) {
            throw new RuntimeException("Token de refresh inválido");
        }
        
        String username = tokenProvider.getUsernameFromToken(refreshToken);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        
        String newAccessToken = tokenProvider.generateTokenFromUsername(username);
        String newRefreshToken = tokenProvider.generateRefreshToken(username);
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(86400);
        
        return new JwtAuthenticationResponse(newAccessToken, newRefreshToken, expiresAt);
    }
    
    private JwtAuthenticationResponse createMfaRequiredResponse(Usuario usuario) {
        JwtAuthenticationResponse response = new JwtAuthenticationResponse();
        response.setUserId(usuario.getId());
        response.setUsername(usuario.getUsername());
        response.setNome(usuario.getNome());
        response.setEmail(usuario.getEmail());
        response.setRole(usuario.getRole());
        response.setMfaRequired(true);
        return response;
    }
    
    private boolean validateMfaCode(Usuario usuario, String mfaCode) {
        // Implementar validação MFA (TOTP)
        // Por enquanto, retorna true para simplificar
        return true;
    }
    
    private void handleFailedLogin(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
        if (usuario != null) {
            int tentativas = usuario.getTentativasLoginFalhadas() + 1;
            usuario.setTentativasLoginFalhadas(tentativas);
            
            if (tentativas >= MAX_LOGIN_ATTEMPTS) {
                usuario.setContaBloqueadaAte(LocalDateTime.now().plusMinutes(LOCKOUT_DURATION_MINUTES));
                logger.warn("Conta bloqueada por {} minutos devido a {} tentativas falhadas: {}", 
                           LOCKOUT_DURATION_MINUTES, tentativas, username);
            }
            
            usuarioRepository.save(usuario);
        }
    }
}