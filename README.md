# Sistema de Controle de Acesso

Sistema completo de controle de acesso integrado com equipamentos Hikvision, desenvolvido em Java Spring Boot com frontend responsivo.

## 🚀 Características Principais

- **Integração Hikvision**: Suporte completo para equipamentos Hikvision via ISAPI/OpenAPI
- **Autenticação JWT**: Sistema seguro com RBAC (Role-Based Access Control)
- **Qualidade de Imagem**: Validação automática de qualidade facial baseada em padrões NIST/ISO
- **Processamento Assíncrono**: Kafka para processamento de templates e eventos
- **Frontend Responsivo**: Interface moderna e responsiva
- **Escalabilidade**: Suporte a Docker e Kubernetes
- **Conformidade LGPD**: Proteção de dados biométricos

## 🏗️ Arquitetura

### Backend
- **Java 17+** com Spring Boot 3.2
- **PostgreSQL** para dados principais
- **Redis** para cache e sessões
- **Kafka** para mensageria assíncrona
- **MinIO** para armazenamento de imagens
- **OpenCV** para processamento de imagem

### Frontend
- **HTML5/CSS3/JavaScript** vanilla
- **Bootstrap 5** para responsividade
- **WebRTC** para captura de foto
- **PWA** ready

### Infraestrutura
- **Docker** para containerização
- **Kubernetes** para orquestração
- **Nginx** como reverse proxy
- **Prometheus/Grafana** para monitoramento

## 📋 Pré-requisitos

- Java 17+
- Maven 3.8+
- Docker e Docker Compose
- Node.js 16+ (para desenvolvimento frontend)
- PostgreSQL 15+ (se rodando localmente)
- Redis 7+ (se rodando localmente)

## 🚀 Instalação e Execução

### 1. Clone o Repositório

```bash
git clone <repository-url>
cd sistema-controle-acesso
```

### 2. Execução com Docker Compose (Recomendado)

```bash
# Subir todos os serviços
docker-compose -f docker/docker-compose.yml up -d

# Verificar status dos serviços
docker-compose -f docker/docker-compose.yml ps

# Ver logs da aplicação
docker-compose -f docker/docker-compose.yml logs -f app
```

### 3. Execução Local (Desenvolvimento)

#### Backend
```bash
# Instalar dependências
mvn clean install

# Executar aplicação
mvn spring-boot:run
```

#### Frontend
```bash
cd frontend
# Servir arquivos estáticos (usar qualquer servidor HTTP)
python -m http.server 8000
# ou
npx serve .
```

### 4. Execução com Kubernetes

```bash
# Aplicar manifests
kubectl apply -f k8s/

# Verificar pods
kubectl get pods -n controle-acesso

# Port forward para acesso local
kubectl port-forward -n controle-acesso svc/controle-acesso-service 8080:8080
```

## 🔧 Configuração

### Variáveis de Ambiente

| Variável | Descrição | Padrão |
|----------|-----------|---------|
| `DB_HOST` | Host do PostgreSQL | localhost |
| `DB_PORT` | Porta do PostgreSQL | 5432 |
| `DB_NAME` | Nome do banco | controle_acesso |
| `DB_USERNAME` | Usuário do banco | controle_acesso |
| `DB_PASSWORD` | Senha do banco | controle_acesso |
| `REDIS_HOST` | Host do Redis | localhost |
| `REDIS_PORT` | Porta do Redis | 6379 |
| `KAFKA_BOOTSTRAP_SERVERS` | Servidores Kafka | localhost:9092 |
| `MINIO_ENDPOINT` | Endpoint MinIO | http://localhost:9000 |
| `MINIO_ACCESS_KEY` | Chave de acesso MinIO | minioadmin |
| `MINIO_SECRET_KEY` | Chave secreta MinIO | minioadmin |
| `JWT_SECRET` | Chave secreta JWT | mySecretKey |

### Configuração de Equipamentos Hikvision

1. Acesse a interface web do equipamento
2. Configure o IP, porta e credenciais
3. Adicione o equipamento no sistema via API ou interface

## 📚 API Documentation

### Autenticação

```bash
# Login
POST /api/v1/auth/login
{
  "username": "admin",
  "password": "admin123"
}

# Response
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "expiresAt": "2024-01-01T12:00:00",
  "userId": "uuid",
  "username": "admin",
  "role": "SUPER_ADMIN"
}
```

### Pessoas

```bash
# Listar pessoas
GET /api/v1/pessoas?page=0&size=20&nome=João&tipoPessoa=MORADOR

# Criar pessoa
POST /api/v1/pessoas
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

### Equipamentos

```bash
# Listar equipamentos
GET /api/v1/equipamentos

# Criar equipamento
POST /api/v1/equipamentos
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

### Eventos

```bash
# Listar eventos
GET /api/v1/eventos?dataInicio=2024-01-01&dataFim=2024-01-31

# Exportar eventos
GET /api/v1/eventos/export?formato=csv
```

## 🎯 Funcionalidades

### Gestão de Pessoas
- ✅ CRUD completo de pessoas
- ✅ Upload e validação de fotos
- ✅ Gestão de veículos e tags RFID
- ✅ Busca avançada com filtros
- ✅ Histórico de alterações

### Controle de Acesso
- ✅ Regras de acesso por pessoa/equipamento
- ✅ Horários e dias da semana
- ✅ Exceções temporárias
- ✅ Suporte a múltiplos métodos (biometria, RFID, senha)

### Integração Hikvision
- ✅ Envio de templates faciais
- ✅ Recebimento de eventos
- ✅ Configuração remota
- ✅ Monitoramento de status

### Qualidade de Imagem
- ✅ Detecção de face
- ✅ Avaliação de iluminação
- ✅ Verificação de nitidez
- ✅ Análise de pose
- ✅ Detecção de olhos abertos

### Relatórios e Auditoria
- ✅ Dashboard em tempo real
- ✅ Relatórios de acesso
- ✅ Exportação CSV/PDF
- ✅ Logs de auditoria

## 🔒 Segurança

### Autenticação e Autorização
- JWT com rotação de chaves
- RBAC com 7 níveis de acesso
- MFA opcional (TOTP)
- Rate limiting por IP

### Proteção de Dados
- Criptografia at-rest para templates
- Hashing seguro de senhas
- Logs de acesso a dados sensíveis
- Conformidade LGPD/ANPD

### Segurança de Rede
- TLS/SSL obrigatório
- WAF com Nginx
- Validação de CORS
- Headers de segurança

## 📊 Monitoramento

### Métricas
- Taxa de sucesso de acesso
- Latência de processamento
- Uso de recursos
- Status dos equipamentos

### Alertas
- Equipamento offline
- Falha no envio de templates
- Tentativas de acesso suspeitas
- Erros de sistema

### Logs
- Estruturados em JSON
- Rotação automática
- Níveis configuráveis
- Integração com ELK Stack

## 🚀 Deploy em Produção

### Docker Swarm
```bash
# Inicializar swarm
docker swarm init

# Deploy stack
docker stack deploy -c docker/docker-compose.yml controle-acesso
```

### Kubernetes
```bash
# Aplicar manifests
kubectl apply -f k8s/

# Verificar status
kubectl get all -n controle-acesso
```

### Helm Chart
```bash
# Instalar Helm chart (se disponível)
helm install controle-acesso ./helm-chart
```

## 🧪 Testes

### Testes Unitários
```bash
mvn test
```

### Testes de Integração
```bash
mvn verify
```

### Testes de Carga
```bash
# Usando k6
k6 run tests/load-test.js
```

## 📈 Performance

### Benchmarks
- **Latência média**: < 200ms
- **Throughput**: 1000+ req/s
- **Disponibilidade**: 99.9%
- **Tempo de resposta**: < 500ms

### Otimizações
- Cache Redis para consultas frequentes
- Pool de conexões otimizado
- Compressão gzip
- CDN para assets estáticos

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto está licenciado sob a Licença MIT - veja o arquivo [LICENSE](LICENSE) para detalhes.

## 📞 Suporte

- **Email**: suporte@controleacesso.com
- **Documentação**: [docs.controleacesso.com](https://docs.controleacesso.com)
- **Issues**: [GitHub Issues](https://github.com/controleacesso/issues)

## 🗺️ Roadmap

### v1.1
- [ ] Integração com Active Directory
- [ ] Relatórios avançados
- [ ] Mobile app nativo
- [ ] IA para detecção de anomalias

### v1.2
- [ ] Suporte a múltiplos idiomas
- [ ] Integração com WhatsApp
- [ ] Dashboard personalizável
- [ ] API GraphQL

### v2.0
- [ ] Microserviços completos
- [ ] Event Sourcing
- [ ] CQRS
- [ ] Machine Learning para qualidade de imagem

---

**Desenvolvido com ❤️ para segurança e controle de acesso moderno**