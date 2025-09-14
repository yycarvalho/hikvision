package com.controleacesso.controller;

import com.controleacesso.dto.EquipamentoDTO;
import com.controleacesso.enums.TipoEquipamento;
import com.controleacesso.model.Equipamento;
import com.controleacesso.service.EquipamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/equipamentos")
@Tag(name = "Equipamentos", description = "APIs para gestão de equipamentos Hikvision")
public class EquipamentoController {
    
    @Autowired
    private EquipamentoService equipamentoService;
    
    @GetMapping
    @Operation(summary = "Listar equipamentos", description = "Lista todos os equipamentos com filtros")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'PORTEIRO')")
    public ResponseEntity<List<EquipamentoDTO>> listarEquipamentos(
            @Parameter(description = "Nome para filtro") @RequestParam(required = false) String nome,
            @Parameter(description = "IP para filtro") @RequestParam(required = false) String ip,
            @Parameter(description = "Tipo de equipamento") @RequestParam(required = false) TipoEquipamento tipo,
            @Parameter(description = "Status ativo") @RequestParam(required = false) Boolean ativo,
            @Parameter(description = "Status online") @RequestParam(required = false) Boolean online) {
        
        List<EquipamentoDTO> equipamentos = equipamentoService.listarEquipamentos(nome, ip, tipo, ativo, online);
        return ResponseEntity.ok(equipamentos);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Buscar equipamento por ID", description = "Retorna um equipamento específico pelo ID")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'PORTEIRO')")
    public ResponseEntity<EquipamentoDTO> buscarEquipamento(@PathVariable UUID id) {
        EquipamentoDTO equipamento = equipamentoService.buscarEquipamentoPorId(id);
        return ResponseEntity.ok(equipamento);
    }
    
    @PostMapping
    @Operation(summary = "Criar equipamento", description = "Cria um novo equipamento no sistema")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO')")
    public ResponseEntity<EquipamentoDTO> criarEquipamento(@Valid @RequestBody EquipamentoDTO equipamentoDTO) {
        EquipamentoDTO novoEquipamento = equipamentoService.criarEquipamento(equipamentoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoEquipamento);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar equipamento", description = "Atualiza os dados de um equipamento existente")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO')")
    public ResponseEntity<EquipamentoDTO> atualizarEquipamento(@PathVariable UUID id, @Valid @RequestBody EquipamentoDTO equipamentoDTO) {
        EquipamentoDTO equipamentoAtualizado = equipamentoService.atualizarEquipamento(id, equipamentoDTO);
        return ResponseEntity.ok(equipamentoAtualizado);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir equipamento", description = "Exclui um equipamento do sistema")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO')")
    public ResponseEntity<?> excluirEquipamento(@PathVariable UUID id) {
        equipamentoService.excluirEquipamento(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{id}/test")
    @Operation(summary = "Testar conexão", description = "Testa a conexão com o equipamento")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'PORTEIRO')")
    public ResponseEntity<?> testarConexao(@PathVariable UUID id) {
        boolean conectado = equipamentoService.testarConexao(id);
        if (conectado) {
            return ResponseEntity.ok().body("Conexão estabelecida com sucesso");
        } else {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Falha na conexão com o equipamento");
        }
    }
    
    @PostMapping("/{id}/sync")
    @Operation(summary = "Sincronizar equipamento", description = "Sincroniza dados do equipamento com o sistema")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO')")
    public ResponseEntity<?> sincronizarEquipamento(@PathVariable UUID id) {
        equipamentoService.sincronizarEquipamento(id);
        return ResponseEntity.ok().body("Sincronização iniciada");
    }
    
    @GetMapping("/{id}/info")
    @Operation(summary = "Informações do equipamento", description = "Obtém informações detalhadas do equipamento")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'PORTEIRO')")
    public ResponseEntity<?> obterInformacoesEquipamento(@PathVariable UUID id) {
        Object info = equipamentoService.obterInformacoesEquipamento(id);
        return ResponseEntity.ok(info);
    }
    
    @GetMapping("/{id}/events")
    @Operation(summary = "Eventos do equipamento", description = "Lista eventos recentes do equipamento")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'PORTEIRO')")
    public ResponseEntity<?> listarEventosEquipamento(@PathVariable UUID id) {
        Object eventos = equipamentoService.listarEventosEquipamento(id);
        return ResponseEntity.ok(eventos);
    }
}