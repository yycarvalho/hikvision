package com.controleacesso.controller;

import com.controleacesso.dto.JwtAuthenticationResponse;
import com.controleacesso.dto.LoginRequest;
import com.controleacesso.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticação", description = "APIs de autenticação e autorização")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    @Operation(summary = "Login do usuário", description = "Autentica um usuário e retorna o token JWT")
    public ResponseEntity<JwtAuthenticationResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        JwtAuthenticationResponse response = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "Renovar token", description = "Renova o token de acesso usando o refresh token")
    public ResponseEntity<JwtAuthenticationResponse> refreshToken(@RequestParam String refreshToken) {
        JwtAuthenticationResponse response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/logout")
    @Operation(summary = "Logout do usuário", description = "Invalida o token do usuário")
    public ResponseEntity<?> logout() {
        // Implementar invalidação do token se necessário
        return ResponseEntity.ok().body("Logout realizado com sucesso");
    }
}