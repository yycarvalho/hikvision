package com.controleacesso.service;

import com.controleacesso.dto.EquipamentoDTO;
import com.controleacesso.enums.TipoEquipamento;
import com.controleacesso.integration.HikvisionIntegrationService;
import com.controleacesso.model.Equipamento;
import com.controleacesso.repository.EquipamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class EquipamentoService {
    
    @Autowired
    private EquipamentoRepository equipamentoRepository;
    
    @Autowired
    private HikvisionIntegrationService hikvisionService;
    
    public List<EquipamentoDTO> listarEquipamentos(String nome, String ip, TipoEquipamento tipo, Boolean ativo, Boolean online) {
        List<Equipamento> equipamentos = equipamentoRepository.findWithFilters(nome, ip, tipo, ativo, online);
        return equipamentos.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    public EquipamentoDTO buscarEquipamentoPorId(UUID id) {
        Equipamento equipamento = equipamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipamento não encontrado com ID: " + id));
        return convertToDTO(equipamento);
    }
    
    public EquipamentoDTO criarEquipamento(EquipamentoDTO equipamentoDTO) {
        Equipamento equipamento = convertToEntity(equipamentoDTO);
        equipamento.setCriadoEm(LocalDateTime.now());
        equipamento.setAtualizadoEm(LocalDateTime.now());
        
        // Testar conexão ao criar
        boolean conectado = hikvisionService.testConnection(equipamento);
        equipamento.setOnline(conectado);
        
        if (conectado) {
            equipamento.setUltimaComunicacao(LocalDateTime.now());
        }
        
        Equipamento equipamentoSalvo = equipamentoRepository.save(equipamento);
        return convertToDTO(equipamentoSalvo);
    }
    
    public EquipamentoDTO atualizarEquipamento(UUID id, EquipamentoDTO equipamentoDTO) {
        Equipamento equipamento = equipamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipamento não encontrado com ID: " + id));
        
        updateEntityFromDTO(equipamento, equipamentoDTO);
        equipamento.setAtualizadoEm(LocalDateTime.now());
        
        Equipamento equipamentoAtualizado = equipamentoRepository.save(equipamento);
        return convertToDTO(equipamentoAtualizado);
    }
    
    public void excluirEquipamento(UUID id) {
        Equipamento equipamento = equipamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipamento não encontrado com ID: " + id));
        
        equipamentoRepository.delete(equipamento);
    }
    
    public boolean testarConexao(UUID id) {
        Equipamento equipamento = equipamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipamento não encontrado com ID: " + id));
        
        boolean conectado = hikvisionService.testConnection(equipamento);
        
        // Atualizar status
        equipamento.setOnline(conectado);
        if (conectado) {
            equipamento.setUltimaComunicacao(LocalDateTime.now());
        }
        equipamentoRepository.save(equipamento);
        
        return conectado;
    }
    
    public void sincronizarEquipamento(UUID id) {
        Equipamento equipamento = equipamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipamento não encontrado com ID: " + id));
        
        // Obter informações do equipamento
        var deviceInfo = hikvisionService.getDeviceInfo(equipamento);
        if (deviceInfo != null) {
            // Atualizar informações do equipamento
            if (deviceInfo.has("deviceName")) {
                equipamento.setNome(deviceInfo.get("deviceName").asText());
            }
            if (deviceInfo.has("firmwareVersion")) {
                equipamento.setVersaoFirmware(deviceInfo.get("firmwareVersion").asText());
            }
            if (deviceInfo.has("serialNumber")) {
                equipamento.setSerialNumber(deviceInfo.get("serialNumber").asText());
            }
            if (deviceInfo.has("model")) {
                equipamento.setModelo(deviceInfo.get("model").asText());
            }
            
            equipamento.setOnline(true);
            equipamento.setUltimaComunicacao(LocalDateTime.now());
            equipamentoRepository.save(equipamento);
        }
    }
    
    public Object obterInformacoesEquipamento(UUID id) {
        Equipamento equipamento = equipamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipamento não encontrado com ID: " + id));
        
        return hikvisionService.getDeviceInfo(equipamento);
    }
    
    public Object listarEventosEquipamento(UUID id) {
        Equipamento equipamento = equipamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipamento não encontrado com ID: " + id));
        
        LocalDateTime inicio = LocalDateTime.now().minusDays(1);
        LocalDateTime fim = LocalDateTime.now();
        
        return hikvisionService.getAccessEvents(equipamento, inicio, fim);
    }
    
    private EquipamentoDTO convertToDTO(Equipamento equipamento) {
        EquipamentoDTO dto = new EquipamentoDTO();
        dto.setId(equipamento.getId());
        dto.setNome(equipamento.getNome());
        dto.setIp(equipamento.getIp());
        dto.setPorta(equipamento.getPorta());
        dto.setTipo(equipamento.getTipo());
        dto.setUsuario(equipamento.getUsuario());
        dto.setSenha(equipamento.getSenha());
        dto.setLocalizacao(equipamento.getLocalizacao());
        dto.setDescricao(equipamento.getDescricao());
        dto.setTimeout(equipamento.getTimeout());
        dto.setAtivo(equipamento.getAtivo());
        dto.setOnline(equipamento.getOnline());
        dto.setUltimaComunicacao(equipamento.getUltimaComunicacao());
        dto.setVersaoFirmware(equipamento.getVersaoFirmware());
        dto.setSerialNumber(equipamento.getSerialNumber());
        dto.setModelo(equipamento.getModelo());
        dto.setCriadoEm(equipamento.getCriadoEm());
        dto.setAtualizadoEm(equipamento.getAtualizadoEm());
        dto.setCriadoPor(equipamento.getCriadoPor());
        dto.setAtualizadoPor(equipamento.getAtualizadoPor());
        return dto;
    }
    
    private Equipamento convertToEntity(EquipamentoDTO dto) {
        Equipamento equipamento = new Equipamento();
        equipamento.setNome(dto.getNome());
        equipamento.setIp(dto.getIp());
        equipamento.setPorta(dto.getPorta() != null ? dto.getPorta() : 80);
        equipamento.setTipo(dto.getTipo());
        equipamento.setUsuario(dto.getUsuario());
        equipamento.setSenha(dto.getSenha());
        equipamento.setLocalizacao(dto.getLocalizacao());
        equipamento.setDescricao(dto.getDescricao());
        equipamento.setTimeout(dto.getTimeout() != null ? dto.getTimeout() : 30000);
        equipamento.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);
        equipamento.setOnline(false);
        return equipamento;
    }
    
    private void updateEntityFromDTO(Equipamento equipamento, EquipamentoDTO dto) {
        if (dto.getNome() != null) equipamento.setNome(dto.getNome());
        if (dto.getIp() != null) equipamento.setIp(dto.getIp());
        if (dto.getPorta() != null) equipamento.setPorta(dto.getPorta());
        if (dto.getTipo() != null) equipamento.setTipo(dto.getTipo());
        if (dto.getUsuario() != null) equipamento.setUsuario(dto.getUsuario());
        if (dto.getSenha() != null) equipamento.setSenha(dto.getSenha());
        if (dto.getLocalizacao() != null) equipamento.setLocalizacao(dto.getLocalizacao());
        if (dto.getDescricao() != null) equipamento.setDescricao(dto.getDescricao());
        if (dto.getTimeout() != null) equipamento.setTimeout(dto.getTimeout());
        if (dto.getAtivo() != null) equipamento.setAtivo(dto.getAtivo());
    }
}