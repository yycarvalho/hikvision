package com.controleacesso.integration;

import com.controleacesso.model.Equipamento;
import com.controleacesso.model.Pessoa;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class HikvisionIntegrationService {
    
    private static final Logger logger = LoggerFactory.getLogger(HikvisionIntegrationService.class);
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${hikvision.default-timeout:30000}")
    private int defaultTimeout;
    
    @Value("${hikvision.max-retries:3}")
    private int maxRetries;
    
    @Value("${hikvision.retry-delay:1000}")
    private int retryDelay;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public boolean testConnection(Equipamento equipamento) {
        try {
            String url = buildUrl(equipamento, "/ISAPI/System/deviceInfo");
            HttpHeaders headers = createAuthHeaders(equipamento);
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                equipamento.setOnline(true);
                equipamento.setUltimaComunicacao(LocalDateTime.now());
                return true;
            }
            
            return false;
        } catch (Exception e) {
            logger.error("Erro ao testar conexão com equipamento {}: {}", equipamento.getNome(), e.getMessage());
            equipamento.setOnline(false);
            return false;
        }
    }
    
    public boolean sendFaceTemplate(Equipamento equipamento, Pessoa pessoa, String templateData) {
        try {
            String url = buildUrl(equipamento, "/ISAPI/AccessControl/UserInfo/Record");
            
            // Criar payload para envio do template facial
            Map<String, Object> payload = createFaceTemplatePayload(pessoa, templateData);
            String jsonPayload = objectMapper.writeValueAsString(payload);
            
            HttpHeaders headers = createAuthHeaders(equipamento);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> entity = new HttpEntity<>(jsonPayload, headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                logger.info("Template facial enviado com sucesso para {} - Pessoa: {}", 
                           equipamento.getNome(), pessoa.getNome());
                return true;
            }
            
            logger.warn("Falha ao enviar template facial para {} - Status: {}", 
                       equipamento.getNome(), response.getStatusCode());
            return false;
            
        } catch (Exception e) {
            logger.error("Erro ao enviar template facial para equipamento {}: {}", 
                        equipamento.getNome(), e.getMessage());
            return false;
        }
    }
    
    public boolean deleteFaceTemplate(Equipamento equipamento, String pessoaId) {
        try {
            String url = buildUrl(equipamento, "/ISAPI/AccessControl/UserInfo/Record/" + pessoaId);
            
            HttpHeaders headers = createAuthHeaders(equipamento);
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.NO_CONTENT) {
                logger.info("Template facial removido com sucesso do equipamento {} - Pessoa: {}", 
                           equipamento.getNome(), pessoaId);
                return true;
            }
            
            return false;
        } catch (Exception e) {
            logger.error("Erro ao remover template facial do equipamento {}: {}", 
                        equipamento.getNome(), e.getMessage());
            return false;
        }
    }
    
    public boolean sendAccessRule(Equipamento equipamento, Pessoa pessoa, String accessRule) {
        try {
            String url = buildUrl(equipamento, "/ISAPI/AccessControl/UserInfo/Record");
            
            Map<String, Object> payload = createAccessRulePayload(pessoa, accessRule);
            String jsonPayload = objectMapper.writeValueAsString(payload);
            
            HttpHeaders headers = createAuthHeaders(equipamento);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> entity = new HttpEntity<>(jsonPayload, headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            
            return response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED;
            
        } catch (Exception e) {
            logger.error("Erro ao enviar regra de acesso para equipamento {}: {}", 
                        equipamento.getNome(), e.getMessage());
            return false;
        }
    }
    
    public JsonNode getDeviceInfo(Equipamento equipamento) {
        try {
            String url = buildUrl(equipamento, "/ISAPI/System/deviceInfo");
            HttpHeaders headers = createAuthHeaders(equipamento);
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return objectMapper.readTree(response.getBody());
            }
            
            return null;
        } catch (Exception e) {
            logger.error("Erro ao obter informações do dispositivo {}: {}", 
                        equipamento.getNome(), e.getMessage());
            return null;
        }
    }
    
    public JsonNode getAccessEvents(Equipamento equipamento, LocalDateTime startTime, LocalDateTime endTime) {
        try {
            String url = buildUrl(equipamento, "/ISAPI/AccessControl/AcsEvent");
            
            // Adicionar parâmetros de filtro de tempo
            Map<String, String> params = new HashMap<>();
            params.put("startTime", startTime.toString());
            params.put("endTime", endTime.toString());
            
            HttpHeaders headers = createAuthHeaders(equipamento);
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return objectMapper.readTree(response.getBody());
            }
            
            return null;
        } catch (Exception e) {
            logger.error("Erro ao obter eventos de acesso do equipamento {}: {}", 
                        equipamento.getNome(), e.getMessage());
            return null;
        }
    }
    
    private String buildUrl(Equipamento equipamento, String endpoint) {
        return String.format("http://%s:%d%s", equipamento.getIp(), equipamento.getPorta(), endpoint);
    }
    
    private HttpHeaders createAuthHeaders(Equipamento equipamento) {
        HttpHeaders headers = new HttpHeaders();
        
        if (equipamento.getUsuario() != null && equipamento.getSenha() != null) {
            String auth = equipamento.getUsuario() + ":" + equipamento.getSenha();
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);
        }
        
        headers.set("Accept", "application/json");
        return headers;
    }
    
    private Map<String, Object> createFaceTemplatePayload(Pessoa pessoa, String templateData) {
        Map<String, Object> payload = new HashMap<>();
        
        // Estrutura básica do payload para Hikvision
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("employeeNo", pessoa.getId().toString());
        userInfo.put("name", pessoa.getNome());
        userInfo.put("userType", "normal");
        userInfo.put("gender", "unknown");
        userInfo.put("phoneNo", pessoa.getTelefone());
        userInfo.put("email", pessoa.getEmail());
        userInfo.put("valid", true);
        
        // Template facial
        Map<String, Object> faceInfo = new HashMap<>();
        faceInfo.put("faceLibType", "blackFD");
        faceInfo.put("faceData", templateData);
        faceInfo.put("faceID", pessoa.getId().toString());
        
        userInfo.put("faceInfo", faceInfo);
        payload.put("UserInfo", userInfo);
        
        return payload;
    }
    
    private Map<String, Object> createAccessRulePayload(Pessoa pessoa, String accessRule) {
        Map<String, Object> payload = new HashMap<>();
        
        Map<String, Object> accessControl = new HashMap<>();
        accessControl.put("employeeNo", pessoa.getId().toString());
        accessControl.put("doorRight", "1");
        accessControl.put("rightPlan", accessRule);
        
        payload.put("AccessControl", accessControl);
        
        return payload;
    }
}