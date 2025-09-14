package com.controleacesso.consumer;

import com.controleacesso.integration.HikvisionIntegrationService;
import com.controleacesso.model.Equipamento;
import com.controleacesso.model.Pessoa;
import com.controleacesso.repository.EquipamentoRepository;
import com.controleacesso.repository.PessoaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TemplateDistributionConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(TemplateDistributionConsumer.class);
    
    @Autowired
    private HikvisionIntegrationService hikvisionService;
    
    @Autowired
    private EquipamentoRepository equipamentoRepository;
    
    @Autowired
    private PessoaRepository pessoaRepository;
    
    @KafkaListener(topics = "template.ready", groupId = "template-distribution-group")
    public void distributeTemplate(@Payload Map<String, Object> message,
                                 @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                 @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                 @Header(KafkaHeaders.OFFSET) long offset,
                                 Acknowledgment acknowledgment) {
        
        try {
            logger.info("Distribuindo template facial - Topic: {}, Partition: {}, Offset: {}", 
                       topic, partition, offset);
            
            String pessoaId = (String) message.get("pessoaId");
            String templateHash = (String) message.get("templateHash");
            String templateData = (String) message.get("templateData");
            
            if (pessoaId == null || templateHash == null) {
                logger.error("Dados inválidos no message: {}", message);
                acknowledgment.acknowledge();
                return;
            }
            
            UUID pessoaUuid = UUID.fromString(pessoaId);
            Pessoa pessoa = pessoaRepository.findById(pessoaUuid)
                    .orElseThrow(() -> new RuntimeException("Pessoa não encontrada: " + pessoaId));
            
            // Buscar equipamentos ativos que suportam templates faciais
            List<Equipamento> equipamentos = equipamentoRepository.findByAtivoTrue();
            
            int sucessos = 0;
            int falhas = 0;
            
            for (Equipamento equipamento : equipamentos) {
                try {
                    // Verificar se o equipamento está online
                    if (!equipamento.getOnline()) {
                        logger.warn("Equipamento {} está offline, pulando envio", equipamento.getNome());
                        continue;
                    }
                    
                    // Enviar template para o equipamento
                    boolean sucesso = hikvisionService.sendFaceTemplate(equipamento, pessoa, templateData);
                    
                    if (sucesso) {
                        sucessos++;
                        logger.info("Template enviado com sucesso para equipamento: {}", equipamento.getNome());
                    } else {
                        falhas++;
                        logger.warn("Falha ao enviar template para equipamento: {}", equipamento.getNome());
                    }
                    
                } catch (Exception e) {
                    falhas++;
                    logger.error("Erro ao enviar template para equipamento {}: {}", 
                               equipamento.getNome(), e.getMessage());
                }
            }
            
            logger.info("Distribuição de template concluída - Sucessos: {}, Falhas: {}", sucessos, falhas);
            
            // Publicar evento de resultado da distribuição
            publishDistributionResultEvent(pessoa, sucessos, falhas);
            
            acknowledgment.acknowledge();
            
        } catch (Exception e) {
            logger.error("Erro ao distribuir template facial: {}", e.getMessage(), e);
            // Em caso de erro, não fazer acknowledge para reprocessar
        }
    }
    
    @KafkaListener(topics = "template.delete", groupId = "template-distribution-group")
    public void deleteTemplate(@Payload Map<String, Object> message,
                             @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                             @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                             @Header(KafkaHeaders.OFFSET) long offset,
                             Acknowledgment acknowledgment) {
        
        try {
            logger.info("Removendo template facial - Topic: {}, Partition: {}, Offset: {}", 
                       topic, partition, offset);
            
            String pessoaId = (String) message.get("pessoaId");
            
            if (pessoaId == null) {
                logger.error("Dados inválidos no message: {}", message);
                acknowledgment.acknowledge();
                return;
            }
            
            // Buscar equipamentos ativos
            List<Equipamento> equipamentos = equipamentoRepository.findByAtivoTrue();
            
            int sucessos = 0;
            int falhas = 0;
            
            for (Equipamento equipamento : equipamentos) {
                try {
                    if (!equipamento.getOnline()) {
                        continue;
                    }
                    
                    boolean sucesso = hikvisionService.deleteFaceTemplate(equipamento, pessoaId);
                    
                    if (sucesso) {
                        sucessos++;
                    } else {
                        falhas++;
                    }
                    
                } catch (Exception e) {
                    falhas++;
                    logger.error("Erro ao remover template do equipamento {}: {}", 
                               equipamento.getNome(), e.getMessage());
                }
            }
            
            logger.info("Remoção de template concluída - Sucessos: {}, Falhas: {}", sucessos, falhas);
            acknowledgment.acknowledge();
            
        } catch (Exception e) {
            logger.error("Erro ao remover template facial: {}", e.getMessage(), e);
        }
    }
    
    private void publishDistributionResultEvent(Pessoa pessoa, int sucessos, int falhas) {
        logger.info("Resultado da distribuição - Pessoa: {}, Sucessos: {}, Falhas: {}", 
                   pessoa.getNome(), sucessos, falhas);
    }
}