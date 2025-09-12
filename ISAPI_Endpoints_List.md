# Lista Completa de Endpoints ISAPI - Hikvision DS-K1T671TMW

## Informações do Equipamento
- **Modelo**: DS-K1T671TMW
- **Tipo**: Terminal de Reconhecimento Facial Ultra Series
- **Protocolos Suportados**: ISAPI, ISUP5.0
- **Porta Padrão**: 80 (HTTP), 443 (HTTPS)

## Endpoints de Sistema

### Informações do Dispositivo
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/System/deviceInfo` | Informações básicas do dispositivo |
| GET | `/ISAPI/System/capabilities` | Capacidades e recursos do dispositivo |
| GET | `/ISAPI/System/status` | Status atual do sistema |
| GET | `/ISAPI/System/time` | Configuração de data/hora |
| PUT | `/ISAPI/System/time` | Configurar data/hora |
| GET | `/ISAPI/System/version` | Versão do firmware |
| GET | `/ISAPI/System/reboot` | Reiniciar dispositivo |
| POST | `/ISAPI/System/reboot` | Executar reinicialização |

### Configurações de Rede
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/System/Network/interfaces` | Interfaces de rede |
| PUT | `/ISAPI/System/Network/interfaces` | Configurar interfaces |
| GET | `/ISAPI/System/Network/ipFilter` | Filtros de IP |
| PUT | `/ISAPI/System/Network/ipFilter` | Configurar filtros de IP |

## Endpoints de Controle de Acesso

### Usuários
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/AccessControl/UserInfo` | Listar usuários |
| POST | `/ISAPI/AccessControl/UserInfo` | Criar usuário |
| PUT | `/ISAPI/AccessControl/UserInfo` | Atualizar usuário |
| DELETE | `/ISAPI/AccessControl/UserInfo` | Deletar usuário |
| GET | `/ISAPI/AccessControl/UserInfo/{userId}` | Obter usuário específico |
| PUT | `/ISAPI/AccessControl/UserInfo/{userId}` | Atualizar usuário específico |
| DELETE | `/ISAPI/AccessControl/UserInfo/{userId}` | Deletar usuário específico |

### Grupos de Usuários
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/AccessControl/UserGroup` | Listar grupos |
| POST | `/ISAPI/AccessControl/UserGroup` | Criar grupo |
| PUT | `/ISAPI/AccessControl/UserGroup` | Atualizar grupo |
| DELETE | `/ISAPI/AccessControl/UserGroup` | Deletar grupo |

### Cartões
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/AccessControl/CardInfo` | Listar cartões |
| POST | `/ISAPI/AccessControl/CardInfo` | Criar cartão |
| PUT | `/ISAPI/AccessControl/CardInfo` | Atualizar cartão |
| DELETE | `/ISAPI/AccessControl/CardInfo` | Deletar cartão |

### Reconhecimento Facial
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/AccessControl/FaceDataRecord` | Listar dados faciais |
| POST | `/ISAPI/AccessControl/FaceDataRecord` | Adicionar dados faciais |
| PUT | `/ISAPI/AccessControl/FaceDataRecord` | Atualizar dados faciais |
| DELETE | `/ISAPI/AccessControl/FaceDataRecord` | Deletar dados faciais |
| GET | `/ISAPI/AccessControl/FaceDataRecord/{userId}` | Obter dados faciais do usuário |

### Portas e Relés
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/AccessControl/AcsEvent` | Eventos de controle de acesso |
| GET | `/ISAPI/AccessControl/RemoteControl/door/{doorId}` | Controlar porta |
| POST | `/ISAPI/AccessControl/RemoteControl/door/{doorId}` | Abrir/fechar porta |
| GET | `/ISAPI/AccessControl/RemoteControl/relay/{relayId}` | Controlar relé |
| POST | `/ISAPI/AccessControl/RemoteControl/relay/{relayId}` | Ativar/desativar relé |

## Endpoints de Interface do Usuário

### Tema e Background
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/AccessControl/UserInterface/Theme` | Obter configuração do tema |
| PUT | `/ISAPI/AccessControl/UserInterface/Theme` | Configurar tema |
| GET | `/ISAPI/AccessControl/UserInterface/Background` | Obter configuração do background |
| PUT | `/ISAPI/AccessControl/UserInterface/Background` | Configurar background |
| POST | `/ISAPI/AccessControl/UserInterface/Background` | Upload de imagem de background |
| GET | `/ISAPI/AccessControl/UserInterface/Wallpaper` | Obter configuração do wallpaper |
| PUT | `/ISAPI/AccessControl/UserInterface/Wallpaper` | Configurar wallpaper |
| POST | `/ISAPI/AccessControl/UserInterface/Wallpaper` | Upload de wallpaper |

### Configurações de Display
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/AccessControl/UserInterface/Display` | Configurações de display |
| PUT | `/ISAPI/AccessControl/UserInterface/Display` | Configurar display |
| GET | `/ISAPI/AccessControl/UserInterface/Language` | Idioma da interface |
| PUT | `/ISAPI/AccessControl/UserInterface/Language` | Configurar idioma |
| GET | `/ISAPI/AccessControl/UserInterface/Logo` | Configuração do logo |
| PUT | `/ISAPI/AccessControl/UserInterface/Logo` | Configurar logo |
| POST | `/ISAPI/AccessControl/UserInterface/Logo` | Upload de logo |

## Endpoints de Vídeo

### Canais de Vídeo
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/System/Video/inputs/channels` | Listar canais de vídeo |
| GET | `/ISAPI/System/Video/inputs/channels/{channelId}` | Obter canal específico |
| PUT | `/ISAPI/System/Video/inputs/channels/{channelId}` | Configurar canal |
| GET | `/ISAPI/System/Video/inputs/channels/{channelId}/overlays` | Obter overlays do canal |
| PUT | `/ISAPI/System/Video/inputs/channels/{channelId}/overlays` | Configurar overlays |

### Streaming
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/Streaming/channels` | Canais de streaming |
| GET | `/ISAPI/Streaming/channels/{channelId}` | Canal de streaming específico |
| GET | `/ISAPI/Streaming/channels/{channelId}/picture` | Captura de imagem |
| GET | `/ISAPI/Streaming/channels/{channelId}/status` | Status do streaming |

## Endpoints de Eventos

### Eventos de Sistema
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/Event/notification/alertStream` | Stream de alertas |
| GET | `/ISAPI/Event/notification/alertStream/{alertType}` | Alertas específicos |
| GET | `/ISAPI/Event/triggers` | Triggers de eventos |
| PUT | `/ISAPI/Event/triggers` | Configurar triggers |

### Eventos de Controle de Acesso
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/AccessControl/AcsEvent` | Eventos de controle de acesso |
| GET | `/ISAPI/AccessControl/AcsEvent/{eventId}` | Evento específico |
| POST | `/ISAPI/AccessControl/AcsEvent` | Criar evento |

## Endpoints de Configuração

### Configurações Gerais
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/AccessControl/Configuration` | Configurações gerais |
| PUT | `/ISAPI/AccessControl/Configuration` | Atualizar configurações |
| GET | `/ISAPI/AccessControl/Configuration/capabilities` | Capacidades de configuração |

### Configurações de Segurança
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/System/Security` | Configurações de segurança |
| PUT | `/ISAPI/System/Security` | Atualizar segurança |
| GET | `/ISAPI/System/Security/userCheck` | Verificação de usuário |
| PUT | `/ISAPI/System/Security/userCheck` | Configurar verificação |

## Endpoints de Gerenciamento de Conteúdo

### Upload de Arquivos
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/ISAPI/ContentMgmt/upload` | Upload de arquivos |
| GET | `/ISAPI/ContentMgmt/download` | Download de arquivos |
| DELETE | `/ISAPI/ContentMgmt/delete` | Deletar arquivos |

### Gerenciamento de Mídia
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/ContentMgmt/Storage` | Informações de armazenamento |
| GET | `/ISAPI/ContentMgmt/Storage/volumes` | Volumes de armazenamento |
| PUT | `/ISAPI/ContentMgmt/Storage/volumes` | Configurar volumes |

## Endpoints de Monitoramento

### Status e Saúde
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/System/status` | Status do sistema |
| GET | `/ISAPI/System/status/capabilities` | Capacidades de status |
| GET | `/ISAPI/System/status/deviceStatus` | Status do dispositivo |
| GET | `/ISAPI/System/status/networkStatus` | Status da rede |

### Logs
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/ISAPI/System/log` | Logs do sistema |
| GET | `/ISAPI/System/log/capabilities` | Capacidades de log |
| DELETE | `/ISAPI/System/log` | Limpar logs |

## Códigos de Resposta HTTP

| Código | Descrição |
|--------|-----------|
| 200 | OK - Requisição bem-sucedida |
| 201 | Created - Recurso criado com sucesso |
| 400 | Bad Request - Requisição inválida |
| 401 | Unauthorized - Não autorizado |
| 403 | Forbidden - Acesso negado |
| 404 | Not Found - Recurso não encontrado |
| 405 | Method Not Allowed - Método não permitido |
| 500 | Internal Server Error - Erro interno do servidor |

## Autenticação

O dispositivo utiliza autenticação Digest. Exemplo de cabeçalho de autorização:

```
Authorization: Digest username="admin", realm="IP Camera", nonce="...", uri="/ISAPI/...", qop=auth, nc=00000001, cnonce="...", response="..."
```

## Formato de Resposta

As respostas são geralmente em XML com o seguinte formato:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<ResponseStatus version="2.0" xmlns="http://www.hikvision.com/ver20/XMLSchema">
    <requestURL>/ISAPI/...</requestURL>
    <statusCode>1</statusCode>
    <statusString>OK</statusString>
    <subStatusCode>ok</subStatusCode>
</ResponseStatus>
```

## Notas Importantes

1. **Autenticação**: Todos os endpoints requerem autenticação Digest
2. **Content-Type**: Use `application/xml` para requisições XML
3. **Multipart**: Use `multipart/form-data` para upload de arquivos
4. **Encoding**: Use UTF-8 para caracteres especiais
5. **Timeout**: Configure timeout adequado para requisições longas
6. **Rate Limiting**: Respeite limites de requisições por segundo

## Exemplos de Uso

### Obter Informações do Dispositivo
```http
GET /ISAPI/System/deviceInfo HTTP/1.1
Host: 192.168.1.100
Accept: application/xml
Authorization: Digest username="admin", realm="IP Camera", ...
```

### Configurar Background
```http
POST /ISAPI/AccessControl/UserInterface/Background HTTP/1.1
Host: 192.168.1.100
Content-Type: multipart/form-data; boundary=----WebKitFormBoundary...
Authorization: Digest username="admin", realm="IP Camera", ...

------WebKitFormBoundary...
Content-Disposition: form-data; name="file"; filename="background.jpg"
Content-Type: image/jpeg

[bytes da imagem]
------WebKitFormBoundary...--
```

### Criar Usuário
```http
POST /ISAPI/AccessControl/UserInfo HTTP/1.1
Host: 192.168.1.100
Content-Type: application/xml
Authorization: Digest username="admin", realm="IP Camera", ...

<?xml version="1.0" encoding="UTF-8"?>
<UserInfo version="2.0" xmlns="http://www.hikvision.com/ver20/XMLSchema">
    <id>1</id>
    <employeeNo>001</employeeNo>
    <name>João Silva</name>
    <userType>normal</userType>
    <localUIRight>true</localUIRight>
    <maxOpenDoorTime>0</maxOpenDoorTime>
    <valid>true</valid>
    <Valid>
        <enable>true</enable>
        <beginTime>2024-01-01T00:00:00</beginTime>
        <endTime>2025-12-31T23:59:59</endTime>
        <timeType>local</timeType>
    </Valid>
</UserInfo>
```