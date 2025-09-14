# Documentação Técnica - Sistema de Controle de Acesso

## 📋 Visão Geral

Este documento apresenta a especificação técnica detalhada do Sistema de Controle de Acesso integrado com equipamentos Hikvision, desenvolvido em Java Spring Boot com arquitetura de microserviços.

## 🏗️ Arquitetura do Sistema

### Diagrama de Arquitetura

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   API Gateway   │    │   Backend       │
│   (HTML/JS)     │◄──►│   (Nginx)       │◄──►│   (Spring Boot) │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                                       │
                       ┌───────────────────────────────┼───────────────────────────────┐
                       │                               │                               │
                ┌──────▼──────┐                ┌──────▼──────┐                ┌──────▼──────┐
                │ PostgreSQL  │                │    Redis    │                │    Kafka    │
                │ (Principal) │                │   (Cache)   │                │ (Messaging) │
                └─────────────┘                └─────────────┘                └─────────────┘
                                                       │
                       ┌───────────────────────────────┼───────────────────────────────┐
                       │                               │                               │
                ┌──────▼──────┐                ┌──────▼──────┐                ┌──────▼──────┐
                │   MinIO     │                │  Hikvision  │                │  OpenCV     │
                │ (Storage)   │                │ Equipments  │                │ (Image AI)  │
                └─────────────┘                └─────────────┘                └─────────────┘
```

### Componentes Principais

1. **Frontend**: Interface web responsiva com captura de foto
2. **API Gateway**: Nginx com rate limiting e segurança
3. **Backend**: Spring Boot com APIs REST
4. **Banco de Dados**: PostgreSQL para dados principais
5. **Cache**: Redis para sessões e cache
6. **Mensageria**: Kafka para processamento assíncrono
7. **Storage**: MinIO para armazenamento de imagens
8. **Integração**: Serviços para equipamentos Hikvision
9. **IA**: OpenCV para processamento de imagem

## 🗄️ Modelo de Dados

### Entidades Principais

#### Pessoa
```sql
CREATE TABLE pessoas (
    id UUID PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    cpf VARCHAR(11) UNIQUE,
    telefone VARCHAR(11),
    email VARCHAR(255),
    tipo_pessoa VARCHAR(50) NOT NULL,
    ativo BOOLEAN DEFAULT true,
    foto_url VARCHAR(500),
    template_facial_hash VARCHAR(64),
    qualidade_template DECIMAL(3,2),
    data_nascimento TIMESTAMP,
    observacoes VARCHAR(1000),
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    criado_por VARCHAR(255),
    atualizado_por VARCHAR(255)
);
```

#### Equipamento
```sql
CREATE TABLE equipamentos (
    id UUID PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    ip VARCHAR(15) NOT NULL,
    porta INTEGER DEFAULT 80,
    tipo VARCHAR(50) NOT NULL,
    usuario VARCHAR(100),
    senha VARCHAR(255),
    localizacao VARCHAR(500),
    descricao VARCHAR(1000),
    timeout INTEGER DEFAULT 30000,
    ativo BOOLEAN DEFAULT true,
    online BOOLEAN DEFAULT false,
    ultima_comunicacao TIMESTAMP,
    versao_firmware VARCHAR(50),
    serial_number VARCHAR(100),
    modelo VARCHAR(100),
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    criado_por VARCHAR(255),
    atualizado_por VARCHAR(255)
);
```

#### Evento de Acesso
```sql
CREATE TABLE eventos_acesso (
    id UUID PRIMARY KEY,
    pessoa_id UUID REFERENCES pessoas(id),
    equipamento_id UUID REFERENCES equipamentos(id),
    tipo_evento VARCHAR(50) NOT NULL,
    data_evento TIMESTAMP NOT NULL,
    sucesso BOOLEAN NOT NULL,
    metodo_acesso VARCHAR(50),
    codigo_tag VARCHAR(50),
    score_biometria DECIMAL(5,4),
    tempo_resposta_ms BIGINT,
    ip_origem VARCHAR(45),
    user_agent VARCHAR(500),
    detalhes VARCHAR(2000),
    imagem_url VARCHAR(500),
    processado BOOLEAN DEFAULT false,
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Relacionamentos

- **Pessoa** → **Veiculo** (1:N)
- **Pessoa** → **Tag** (1:N)
- **Pessoa** → **RegraAcesso** (1:N)
- **Equipamento** → **RegraAcesso** (1:N)
- **Pessoa** → **EventoAcesso** (1:N)
- **Equipamento** → **EventoAcesso** (1:N)

## 🔐 Sistema de Autenticação e Autorização

### JWT (JSON Web Token)

```yaml
# Configuração JWT
jwt:
  secret: ${JWT_SECRET:mySecretKey}
  expiration: 86400000 # 24 horas
  refresh-expiration: 604800000 # 7 dias
```

### RBAC (Role-Based Access Control)

#### Roles Disponíveis
1. **SUPER_ADMIN**: Acesso total ao sistema
2. **ADMIN_CONDOMINIO**: Administração do condomínio
3. **ADMIN_UNIDADE**: Administração da unidade
4. **PORTEIRO**: Operação de portaria
5. **MORADOR**: Acesso limitado
6. **CONVIDADO**: Acesso temporário
7. **MANUTENCAO**: Acesso para manutenção

#### Matriz de Permissões

| Recurso | SUPER_ADMIN | ADMIN_CONDOMINIO | ADMIN_UNIDADE | PORTEIRO | MORADOR | CONVIDADO | MANUTENCAO |
|---------|-------------|------------------|---------------|----------|---------|-----------|------------|
| Pessoas | CRUD | CRUD | R | R | R | R | R |
| Equipamentos | CRUD | CRUD | R | R | - | - | R |
| Eventos | CRUD | CRUD | R | R | R | R | R |
| Relatórios | CRUD | CRUD | R | R | R | - | R |
| Configurações | CRUD | R | - | - | - | - | - |

## 🔗 Integração Hikvision

### ISAPI Endpoints

#### Informações do Dispositivo
```http
GET /ISAPI/System/deviceInfo
Authorization: Basic <base64(username:password)>
```

#### Envio de Template Facial
```http
POST /ISAPI/AccessControl/UserInfo/Record
Content-Type: application/json
Authorization: Basic <base64(username:password)>

{
  "UserInfo": {
    "employeeNo": "uuid",
    "name": "Nome da Pessoa",
    "userType": "normal",
    "faceInfo": {
      "faceLibType": "blackFD",
      "faceData": "base64_template",
      "faceID": "uuid"
    }
  }
}
```

#### Recebimento de Eventos
```http
GET /ISAPI/AccessControl/AcsEvent
Authorization: Basic <base64(username:password)>
```

### Payload de Evento Hikvision

```json
{
  "AcsEvent": {
    "eventType": "accessControl",
    "eventTime": "2024-01-01T12:00:00Z",
    "employeeNo": "uuid",
    "cardNo": "123456",
    "doorNo": 1,
    "eventState": "normal",
    "eventDescription": "accessGranted"
  }
}
```

## 🖼️ Processamento de Imagem

### Algoritmo de Qualidade Facial

#### Métricas Avaliadas

1. **Tamanho da Face** (Peso: 20%)
   - Proporção da face na imagem
   - Mínimo: 10% da área total
   - Ideal: 15-25%

2. **Iluminação** (Peso: 15%)
   - Distribuição uniforme de luz
   - Evitar over/under exposure
   - Score baseado em histograma

3. **Nitidez** (Peso: 25%)
   - Detecção de blur usando Laplacian
   - Threshold: > 50 para boa qualidade
   - Análise de gradientes

4. **Pose** (Peso: 20%)
   - Simetria facial
   - Ângulo de rotação < 30°
   - Análise de keypoints

5. **Olhos Abertos** (Peso: 15%)
   - Detecção de regiões escuras
   - Proporção ideal: 5-15%
   - Análise de contornos

6. **Centralização** (Peso: 5%)
   - Posição da face no centro
   - Tolerância: 30% do centro
   - Cálculo de distância

#### Código de Avaliação

```java
public ImageQualityResult assessImageQuality(String base64Image) {
    // 1. Decodificar imagem
    Mat image = decodeBase64Image(base64Image);
    
    // 2. Detectar face
    Rect faceRect = detectFace(image);
    
    // 3. Calcular métricas
    Map<String, Double> metrics = new HashMap<>();
    metrics.put("faceSize", calculateFaceSizeScore(faceRect, image));
    metrics.put("lighting", calculateLightingScore(faceRect));
    metrics.put("sharpness", calculateSharpnessScore(faceRect));
    metrics.put("pose", calculatePoseScore(faceRect));
    metrics.put("eyeOpen", calculateEyeOpenScore(faceRect));
    metrics.put("centering", calculateCenteringScore(faceRect, image));
    
    // 4. Score geral
    double overallScore = calculateOverallScore(metrics);
    
    // 5. Validação
    boolean isValid = overallScore >= minScore && 
                     metrics.get("faceSize") >= faceSizeThreshold &&
                     metrics.get("sharpness") >= blurThreshold;
    
    return ImageQualityResult.builder()
        .valid(isValid)
        .score(overallScore)
        .metrics(metrics)
        .build();
}
```

## 📨 Processamento Assíncrono

### Fluxo de Upload de Imagem

```mermaid
sequenceDiagram
    participant F as Frontend
    participant A as API
    participant K as Kafka
    participant W as Worker
    participant H as Hikvision
    participant S as Storage

    F->>A: POST /pessoas/{id}/upload-foto
    A->>S: Store image (MinIO)
    A->>K: Publish "image.uploaded"
    A->>F: 200 OK

    K->>W: Consume "image.uploaded"
    W->>W: Assess image quality
    alt Quality OK
        W->>W: Generate template
        W->>K: Publish "template.ready"
        K->>W: Consume "template.ready"
        W->>H: Send template to devices
    else Quality Poor
        W->>W: Reject image
    end
```

### Tópicos Kafka

1. **image.uploaded**: Imagem carregada
2. **template.ready**: Template facial pronto
3. **template.delete**: Remoção de template
4. **event.received**: Evento de acesso recebido
5. **device.offline**: Equipamento offline

### Configuração Kafka

```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: controle-acesso-group
      auto-offset-reset: earliest
      key-deserializer: StringDeserializer
      value-deserializer: JsonDeserializer
    producer:
      key-serializer: StringSerializer
      value-serializer: JsonSerializer
      acks: all
      retries: 3
```

## 🚀 APIs REST

### Endpoints Principais

#### Autenticação
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123",
  "mfaCode": "123456"
}
```

#### Pessoas
```http
# Listar pessoas
GET /api/v1/pessoas?page=0&size=20&nome=João&tipoPessoa=MORADOR

# Criar pessoa
POST /api/v1/pessoas
Content-Type: application/json

{
  "nome": "João Silva",
  "cpf": "12345678901",
  "telefone": "11999999999",
  "email": "joao@email.com",
  "tipoPessoa": "MORADOR"
}

# Upload de foto
POST /api/v1/pessoas/{id}/upload-foto
Content-Type: multipart/form-data
file: [base64_image]
```

#### Equipamentos
```http
# Listar equipamentos
GET /api/v1/equipamentos?online=true&tipo=LEITOR_FACIAL

# Criar equipamento
POST /api/v1/equipamentos
Content-Type: application/json

{
  "nome": "Leitor Principal",
  "ip": "192.168.1.100",
  "porta": 80,
  "tipo": "LEITOR_FACIAL",
  "usuario": "admin",
  "senha": "admin123"
}

# Testar conexão
POST /api/v1/equipamentos/{id}/test
```

#### Eventos
```http
# Listar eventos
GET /api/v1/eventos?dataInicio=2024-01-01&dataFim=2024-01-31&tipoEvento=ENTRADA

# Exportar eventos
GET /api/v1/eventos/export?formato=csv
```

### Códigos de Status HTTP

- **200 OK**: Sucesso
- **201 Created**: Recurso criado
- **204 No Content**: Sucesso sem conteúdo
- **400 Bad Request**: Dados inválidos
- **401 Unauthorized**: Não autenticado
- **403 Forbidden**: Sem permissão
- **404 Not Found**: Recurso não encontrado
- **409 Conflict**: Conflito (ex: CPF duplicado)
- **422 Unprocessable Entity**: Erro de validação
- **500 Internal Server Error**: Erro interno
- **503 Service Unavailable**: Serviço indisponível

## 🔒 Segurança

### Criptografia

#### Senhas
```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
}
```

#### Templates Faciais
```java
// Criptografia AES-256 para templates
public String encryptTemplate(String template) {
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
    return Base64.getEncoder().encodeToString(cipher.doFinal(template.getBytes()));
}
```

### Rate Limiting

```nginx
# Nginx configuration
limit_req_zone $binary_remote_addr zone=api:10m rate=10r/s;
limit_req_zone $binary_remote_addr zone=login:10m rate=5r/m;

location /api/ {
    limit_req zone=api burst=20 nodelay;
}

location /api/v1/auth/login {
    limit_req zone=login burst=3 nodelay;
}
```

### Headers de Segurança

```nginx
add_header X-Frame-Options DENY;
add_header X-Content-Type-Options nosniff;
add_header X-XSS-Protection "1; mode=block";
add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
```

## 📊 Monitoramento

### Métricas Prometheus

```yaml
# application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

#### Métricas Customizadas

```java
@Component
public class AccessMetrics {
    
    private final Counter accessAttempts = Counter.builder("access_attempts_total")
        .description("Total access attempts")
        .register(Metrics.globalRegistry);
    
    private final Timer accessLatency = Timer.builder("access_latency_seconds")
        .description("Access processing time")
        .register(Metrics.globalRegistry);
    
    private final Gauge onlineDevices = Gauge.builder("online_devices")
        .description("Number of online devices")
        .register(Metrics.globalRegistry);
}
```

### Health Checks

```java
@Component
public class HikvisionHealthIndicator implements HealthIndicator {
    
    @Override
    public Health health() {
        try {
            // Verificar conectividade com equipamentos
            boolean allOnline = checkAllDevicesOnline();
            return allOnline ? Health.up().build() : Health.down().build();
        } catch (Exception e) {
            return Health.down().withException(e).build();
        }
    }
}
```

## 🚀 Deploy

### Docker Compose

```yaml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - DB_HOST=postgres
      - REDIS_HOST=redis
      - KAFKA_BOOTSTRAP_SERVERS=kafka:9092
    depends_on:
      - postgres
      - redis
      - kafka
```

### Kubernetes

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: controle-acesso-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: controle-acesso-app
  template:
    spec:
      containers:
      - name: app
        image: controle-acesso:latest
        ports:
        - containerPort: 8080
        env:
        - name: DB_HOST
          value: postgres-service
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
```

### HPA (Horizontal Pod Autoscaler)

```yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: controle-acesso-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: controle-acesso-app
  minReplicas: 3
  maxReplicas: 10
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
```

## 🧪 Testes

### Testes Unitários

```java
@ExtendWith(MockitoExtension.class)
class PessoaServiceTest {
    
    @Mock
    private PessoaRepository pessoaRepository;
    
    @InjectMocks
    private PessoaService pessoaService;
    
    @Test
    void shouldCreatePessoa() {
        // Given
        PessoaDTO dto = new PessoaDTO("João", "12345678901", "11999999999", "joao@email.com", TipoPessoa.MORADOR);
        Pessoa savedPessoa = new Pessoa();
        when(pessoaRepository.save(any())).thenReturn(savedPessoa);
        
        // When
        PessoaDTO result = pessoaService.criarPessoa(dto);
        
        // Then
        assertThat(result.getNome()).isEqualTo("João");
        verify(pessoaRepository).save(any());
    }
}
```

### Testes de Integração

```java
@SpringBootTest
@AutoConfigureTestDatabase
class PessoaControllerIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void shouldCreatePessoa() {
        // Given
        PessoaDTO dto = new PessoaDTO("João", "12345678901", "11999999999", "joao@email.com", TipoPessoa.MORADOR);
        
        // When
        ResponseEntity<PessoaDTO> response = restTemplate.postForEntity("/api/v1/pessoas", dto, PessoaDTO.class);
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getNome()).isEqualTo("João");
    }
}
```

### Testes de Carga

```javascript
// k6 load test
import http from 'k6/http';
import { check } from 'k6';

export let options = {
  stages: [
    { duration: '2m', target: 100 },
    { duration: '5m', target: 100 },
    { duration: '2m', target: 200 },
    { duration: '5m', target: 200 },
    { duration: '2m', target: 0 },
  ],
};

export default function() {
  let response = http.get('http://localhost:8080/api/v1/pessoas');
  check(response, {
    'status is 200': (r) => r.status === 200,
    'response time < 500ms': (r) => r.timings.duration < 500,
  });
}
```

## 📈 Performance

### Benchmarks

| Métrica | Valor | Observação |
|---------|-------|------------|
| Latência média | < 200ms | 95th percentile |
| Throughput | 1000+ req/s | Com 3 instâncias |
| Disponibilidade | 99.9% | SLA objetivo |
| Tempo de resposta | < 500ms | 99th percentile |
| Uso de CPU | < 70% | Sob carga normal |
| Uso de memória | < 80% | Sob carga normal |

### Otimizações

1. **Cache Redis**: Consultas frequentes
2. **Pool de conexões**: Otimizado para PostgreSQL
3. **Compressão**: Gzip para responses
4. **CDN**: Assets estáticos
5. **Batch processing**: Operações em lote
6. **Connection pooling**: Hikvision devices

## 🔧 Troubleshooting

### Problemas Comuns

#### 1. Equipamento Offline
```bash
# Verificar conectividade
curl -u admin:admin123 http://192.168.1.100/ISAPI/System/deviceInfo

# Verificar logs
docker-compose logs app | grep "Hikvision"
```

#### 2. Falha na Qualidade de Imagem
```bash
# Verificar logs de processamento
docker-compose logs app | grep "ImageQuality"

# Testar com imagem de exemplo
curl -X POST http://localhost:8080/api/v1/pessoas/{id}/upload-foto \
  -H "Content-Type: multipart/form-data" \
  -F "file=@test-image.jpg"
```

#### 3. Problemas de Performance
```bash
# Verificar métricas
curl http://localhost:8080/api/v1/actuator/metrics

# Verificar uso de recursos
docker stats
```

### Logs Importantes

```bash
# Aplicação
docker-compose logs -f app

# Banco de dados
docker-compose logs -f postgres

# Cache
docker-compose logs -f redis

# Mensageria
docker-compose logs -f kafka
```

## 📚 Referências

### Documentação Oficial
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Hikvision ISAPI](https://www.hikvision.com/en/support/download/sdk/)
- [OpenCV Java](https://opencv.org/java/)
- [Apache Kafka](https://kafka.apache.org/documentation/)
- [PostgreSQL](https://www.postgresql.org/docs/)

### Padrões e Especificações
- [NIST Face Image Quality](https://www.nist.gov/programs-projects/face-image-quality-assessment)
- [ISO/IEC 19794-5](https://www.iso.org/standard/38770.html)
- [LGPD - Lei Geral de Proteção de Dados](https://www.gov.br/cidadania/pt-br/acesso-a-informacao/lgpd)
- [ANPD - Autoridade Nacional de Proteção de Dados](https://www.gov.br/anpd/pt-br)

---

**Documentação técnica v1.0 - Sistema de Controle de Acesso**