package com.controleacesso.consumer;

import com.controleacesso.model.Pessoa;
import com.controleacesso.repository.PessoaRepository;
import com.controleacesso.service.image.ImageQualityService;
import com.controleacesso.service.image.ImageQualityResult;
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
import java.util.Map;
import java.util.UUID;

@Service
public class ImageProcessingConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(ImageProcessingConsumer.class);
    
    @Autowired
    private ImageQualityService imageQualityService;
    
    @Autowired
    private PessoaRepository pessoaRepository;
    
    @KafkaListener(topics = "image.uploaded", groupId = "image-processing-group")
    public void processImageUpload(@Payload Map<String, Object> message,
                                 @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                 @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                 @Header(KafkaHeaders.OFFSET) long offset,
                                 Acknowledgment acknowledgment) {
        
        try {
            logger.info("Processando upload de imagem - Topic: {}, Partition: {}, Offset: {}", 
                       topic, partition, offset);
            
            String pessoaId = (String) message.get("pessoaId");
            String base64Image = (String) message.get("base64Image");
            String imageUrl = (String) message.get("imageUrl");
            
            if (pessoaId == null || base64Image == null) {
                logger.error("Dados inválidos no message: {}", message);
                acknowledgment.acknowledge();
                return;
            }
            
            UUID pessoaUuid = UUID.fromString(pessoaId);
            Pessoa pessoa = pessoaRepository.findById(pessoaUuid)
                    .orElseThrow(() -> new RuntimeException("Pessoa não encontrada: " + pessoaId));
            
            // Avaliar qualidade da imagem
            ImageQualityResult qualityResult = imageQualityService.assessImageQuality(base64Image);
            
            // Atualizar pessoa com resultados
            pessoa.setQualidadeTemplate(qualityResult.getScore());
            pessoa.setAtualizadoEm(LocalDateTime.now());
            
            if (qualityResult.isValid()) {
                // Gerar hash do template facial (simulado)
                String templateHash = generateTemplateHash(base64Image);
                pessoa.setTemplateFacialHash(templateHash);
                
                // Publicar evento para envio aos equipamentos
                publishTemplateReadyEvent(pessoa, templateHash, base64Image);
                
                logger.info("Imagem aprovada para pessoa {} - Score: {}", pessoa.getNome(), qualityResult.getScore());
            } else {
                logger.warn("Imagem rejeitada para pessoa {} - Score: {} - Motivo: {}", 
                           pessoa.getNome(), qualityResult.getScore(), qualityResult.getMessage());
            }
            
            pessoaRepository.save(pessoa);
            acknowledgment.acknowledge();
            
        } catch (Exception e) {
            logger.error("Erro ao processar upload de imagem: {}", e.getMessage(), e);
            // Em caso de erro, não fazer acknowledge para reprocessar
        }
    }
    
    private String generateTemplateHash(String base64Image) {
        // Simular geração de hash do template facial
        return "template_" + base64Image.hashCode() + "_" + System.currentTimeMillis();
    }
    
    private void publishTemplateReadyEvent(Pessoa pessoa, String templateHash, String base64Image) {
        // Aqui seria implementado o envio do evento para a fila de templates prontos
        logger.info("Template facial pronto para envio - Pessoa: {}, Hash: {}", 
                   pessoa.getNome(), templateHash);
    }
}