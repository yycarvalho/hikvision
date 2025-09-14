package com.controleacesso.controller;

import com.controleacesso.dto.PessoaDTO;
import com.controleacesso.enums.TipoPessoa;
import com.controleacesso.model.Pessoa;
import com.controleacesso.service.PessoaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pessoas")
@Tag(name = "Pessoas", description = "APIs para gestão de pessoas")
public class PessoaController {
    
    @Autowired
    private PessoaService pessoaService;
    
    @GetMapping
    @Operation(summary = "Listar pessoas", description = "Lista todas as pessoas com filtros e paginação")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'ADMIN_UNIDADE', 'PORTEIRO')")
    public ResponseEntity<Page<PessoaDTO>> listarPessoas(
            @Parameter(description = "Nome para filtro") @RequestParam(required = false) String nome,
            @Parameter(description = "CPF para filtro") @RequestParam(required = false) String cpf,
            @Parameter(description = "Tipo de pessoa") @RequestParam(required = false) TipoPessoa tipoPessoa,
            @Parameter(description = "Status ativo") @RequestParam(required = false) Boolean ativo,
            Pageable pageable) {
        
        Page<PessoaDTO> pessoas = pessoaService.listarPessoas(nome, cpf, tipoPessoa, ativo, pageable);
        return ResponseEntity.ok(pessoas);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Buscar pessoa por ID", description = "Retorna uma pessoa específica pelo ID")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'ADMIN_UNIDADE', 'PORTEIRO')")
    public ResponseEntity<PessoaDTO> buscarPessoa(@PathVariable UUID id) {
        PessoaDTO pessoa = pessoaService.buscarPessoaPorId(id);
        return ResponseEntity.ok(pessoa);
    }
    
    @PostMapping
    @Operation(summary = "Criar pessoa", description = "Cria uma nova pessoa no sistema")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'ADMIN_UNIDADE')")
    public ResponseEntity<PessoaDTO> criarPessoa(@Valid @RequestBody PessoaDTO pessoaDTO) {
        PessoaDTO novaPessoa = pessoaService.criarPessoa(pessoaDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(novaPessoa);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar pessoa", description = "Atualiza os dados de uma pessoa existente")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'ADMIN_UNIDADE')")
    public ResponseEntity<PessoaDTO> atualizarPessoa(@PathVariable UUID id, @Valid @RequestBody PessoaDTO pessoaDTO) {
        PessoaDTO pessoaAtualizada = pessoaService.atualizarPessoa(id, pessoaDTO);
        return ResponseEntity.ok(pessoaAtualizada);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir pessoa", description = "Exclui uma pessoa do sistema")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO')")
    public ResponseEntity<?> excluirPessoa(@PathVariable UUID id) {
        pessoaService.excluirPessoa(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/buscar")
    @Operation(summary = "Buscar pessoas", description = "Busca pessoas por termo (nome, CPF, email)")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'ADMIN_UNIDADE', 'PORTEIRO')")
    public ResponseEntity<List<PessoaDTO>> buscarPessoas(@RequestParam String termo) {
        List<PessoaDTO> pessoas = pessoaService.buscarPessoasPorTermo(termo);
        return ResponseEntity.ok(pessoas);
    }
    
    @GetMapping("/com-template-facial")
    @Operation(summary = "Listar pessoas com template facial", description = "Lista pessoas que possuem template facial cadastrado")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'ADMIN_UNIDADE', 'PORTEIRO')")
    public ResponseEntity<List<PessoaDTO>> listarPessoasComTemplateFacial() {
        List<PessoaDTO> pessoas = pessoaService.listarPessoasComTemplateFacial();
        return ResponseEntity.ok(pessoas);
    }
    
    @PostMapping("/{id}/upload-foto")
    @Operation(summary = "Upload de foto", description = "Faz upload da foto da pessoa")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_CONDOMINIO', 'ADMIN_UNIDADE')")
    public ResponseEntity<PessoaDTO> uploadFoto(@PathVariable UUID id, @RequestParam("file") String base64Image) {
        PessoaDTO pessoa = pessoaService.uploadFoto(id, base64Image);
        return ResponseEntity.ok(pessoa);
    }
}