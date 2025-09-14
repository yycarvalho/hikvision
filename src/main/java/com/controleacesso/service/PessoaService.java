package com.controleacesso.service;

import com.controleacesso.dto.PessoaDTO;
import com.controleacesso.dto.VeiculoDTO;
import com.controleacesso.dto.TagDTO;
import com.controleacesso.enums.TipoPessoa;
import com.controleacesso.model.Pessoa;
import com.controleacesso.model.Veiculo;
import com.controleacesso.model.Tag;
import com.controleacesso.repository.PessoaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class PessoaService {
    
    @Autowired
    private PessoaRepository pessoaRepository;
    
    public Page<PessoaDTO> listarPessoas(String nome, String cpf, TipoPessoa tipoPessoa, Boolean ativo, Pageable pageable) {
        Page<Pessoa> pessoas = pessoaRepository.findWithFilters(nome, cpf, tipoPessoa, ativo, pageable);
        return pessoas.map(this::convertToDTO);
    }
    
    public PessoaDTO buscarPessoaPorId(UUID id) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pessoa não encontrada com ID: " + id));
        return convertToDTO(pessoa);
    }
    
    public PessoaDTO criarPessoa(PessoaDTO pessoaDTO) {
        Pessoa pessoa = convertToEntity(pessoaDTO);
        pessoa.setCriadoEm(LocalDateTime.now());
        pessoa.setAtualizadoEm(LocalDateTime.now());
        
        Pessoa pessoaSalva = pessoaRepository.save(pessoa);
        return convertToDTO(pessoaSalva);
    }
    
    public PessoaDTO atualizarPessoa(UUID id, PessoaDTO pessoaDTO) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pessoa não encontrada com ID: " + id));
        
        updateEntityFromDTO(pessoa, pessoaDTO);
        pessoa.setAtualizadoEm(LocalDateTime.now());
        
        Pessoa pessoaAtualizada = pessoaRepository.save(pessoa);
        return convertToDTO(pessoaAtualizada);
    }
    
    public void excluirPessoa(UUID id) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pessoa não encontrada com ID: " + id));
        
        pessoaRepository.delete(pessoa);
    }
    
    public List<PessoaDTO> buscarPessoasPorTermo(String termo) {
        List<Pessoa> pessoas = pessoaRepository.findByTermoBusca(termo);
        return pessoas.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    public List<PessoaDTO> listarPessoasComTemplateFacial() {
        List<Pessoa> pessoas = pessoaRepository.findPessoasComTemplateFacial();
        return pessoas.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    public PessoaDTO uploadFoto(UUID id, String base64Image) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pessoa não encontrada com ID: " + id));
        
        // Aqui seria implementado o processamento da imagem e validação de qualidade
        // Por enquanto, apenas simular o upload
        String fotoUrl = "https://minio.example.com/fotos/" + id + ".jpg";
        pessoa.setFotoUrl(fotoUrl);
        pessoa.setAtualizadoEm(LocalDateTime.now());
        
        Pessoa pessoaAtualizada = pessoaRepository.save(pessoa);
        return convertToDTO(pessoaAtualizada);
    }
    
    private PessoaDTO convertToDTO(Pessoa pessoa) {
        PessoaDTO dto = new PessoaDTO();
        dto.setId(pessoa.getId());
        dto.setNome(pessoa.getNome());
        dto.setCpf(pessoa.getCpf());
        dto.setTelefone(pessoa.getTelefone());
        dto.setEmail(pessoa.getEmail());
        dto.setTipoPessoa(pessoa.getTipoPessoa());
        dto.setAtivo(pessoa.getAtivo());
        dto.setFotoUrl(pessoa.getFotoUrl());
        dto.setTemplateFacialHash(pessoa.getTemplateFacialHash());
        dto.setQualidadeTemplate(pessoa.getQualidadeTemplate());
        dto.setDataNascimento(pessoa.getDataNascimento());
        dto.setObservacoes(pessoa.getObservacoes());
        dto.setCriadoEm(pessoa.getCriadoEm());
        dto.setAtualizadoEm(pessoa.getAtualizadoEm());
        dto.setCriadoPor(pessoa.getCriadoPor());
        dto.setAtualizadoPor(pessoa.getAtualizadoPor());
        
        // Converter veículos
        if (pessoa.getVeiculos() != null) {
            dto.setVeiculos(pessoa.getVeiculos().stream()
                    .map(this::convertVeiculoToDTO)
                    .collect(Collectors.toList()));
        }
        
        // Converter tags
        if (pessoa.getTags() != null) {
            dto.setTags(pessoa.getTags().stream()
                    .map(this::convertTagToDTO)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    private Pessoa convertToEntity(PessoaDTO dto) {
        Pessoa pessoa = new Pessoa();
        pessoa.setNome(dto.getNome());
        pessoa.setCpf(dto.getCpf());
        pessoa.setTelefone(dto.getTelefone());
        pessoa.setEmail(dto.getEmail());
        pessoa.setTipoPessoa(dto.getTipoPessoa());
        pessoa.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);
        pessoa.setFotoUrl(dto.getFotoUrl());
        pessoa.setTemplateFacialHash(dto.getTemplateFacialHash());
        pessoa.setQualidadeTemplate(dto.getQualidadeTemplate());
        pessoa.setDataNascimento(dto.getDataNascimento());
        pessoa.setObservacoes(dto.getObservacoes());
        
        return pessoa;
    }
    
    private void updateEntityFromDTO(Pessoa pessoa, PessoaDTO dto) {
        if (dto.getNome() != null) pessoa.setNome(dto.getNome());
        if (dto.getCpf() != null) pessoa.setCpf(dto.getCpf());
        if (dto.getTelefone() != null) pessoa.setTelefone(dto.getTelefone());
        if (dto.getEmail() != null) pessoa.setEmail(dto.getEmail());
        if (dto.getTipoPessoa() != null) pessoa.setTipoPessoa(dto.getTipoPessoa());
        if (dto.getAtivo() != null) pessoa.setAtivo(dto.getAtivo());
        if (dto.getFotoUrl() != null) pessoa.setFotoUrl(dto.getFotoUrl());
        if (dto.getTemplateFacialHash() != null) pessoa.setTemplateFacialHash(dto.getTemplateFacialHash());
        if (dto.getQualidadeTemplate() != null) pessoa.setQualidadeTemplate(dto.getQualidadeTemplate());
        if (dto.getDataNascimento() != null) pessoa.setDataNascimento(dto.getDataNascimento());
        if (dto.getObservacoes() != null) pessoa.setObservacoes(dto.getObservacoes());
    }
    
    private VeiculoDTO convertVeiculoToDTO(Veiculo veiculo) {
        VeiculoDTO dto = new VeiculoDTO();
        dto.setId(veiculo.getId());
        dto.setPlaca(veiculo.getPlaca());
        dto.setModelo(veiculo.getModelo());
        dto.setCor(veiculo.getCor());
        dto.setAno(veiculo.getAno());
        dto.setObservacoes(veiculo.getObservacoes());
        dto.setAtivo(veiculo.getAtivo());
        dto.setCriadoEm(veiculo.getCriadoEm());
        dto.setAtualizadoEm(veiculo.getAtualizadoEm());
        dto.setPessoaId(veiculo.getPessoa().getId());
        return dto;
    }
    
    private TagDTO convertTagToDTO(Tag tag) {
        TagDTO dto = new TagDTO();
        dto.setId(tag.getId());
        dto.setCodigo(tag.getCodigo());
        dto.setTipo(tag.getTipo());
        dto.setDescricao(tag.getDescricao());
        dto.setAtivo(tag.getAtivo());
        dto.setDataExpiracao(tag.getDataExpiracao());
        dto.setCriadoEm(tag.getCriadoEm());
        dto.setAtualizadoEm(tag.getAtualizadoEm());
        dto.setPessoaId(tag.getPessoa().getId());
        return dto;
    }
}