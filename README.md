# Hikvision DS-K1T671TMW - API de Gerenciamento

## 📋 Visão Geral

Este projeto fornece uma API Java para gerenciar o terminal de reconhecimento facial Hikvision **DS-K1T671TMW** através do protocolo ISAPI. A API permite configurar temas, backgrounds, gerenciar usuários, controlar acesso e muito mais.

### 🎯 Características do Equipamento
- **Modelo**: DS-K1T671TMW
- **Tipo**: Terminal de Reconhecimento Facial Ultra Series
- **Protocolos**: ISAPI, ISUP5.0
- **Porta HTTP**: 80
- **Porta HTTPS**: 443
- **Autenticação**: Digest Authentication

## 🚀 Instalação e Configuração

### Pré-requisitos
- Java 8 ou superior
- Terminal Hikvision DS-K1T671TMW configurado na rede
- Credenciais de administrador do dispositivo

### Configuração Básica
```java
// Configurar conexão com o dispositivo
HikvisionThemeAPI api = new HikvisionThemeAPI("192.168.1.100", "admin", "password123");
```

## 📚 Classes Disponíveis

### 1. HikvisionThemeAPI
Classe principal para gerenciamento de temas e interface do usuário.

**Métodos Principais:**
- `setTerminalBackground(String imagePath)` - Configurar background do terminal
- `setTerminalTheme(String themeConfig)` - Configurar tema da interface
- `setDisplayOverlay(String imagePath, String channelId)` - Configurar overlay no display
- `setUserInterfaceWallpaper(String imagePath)` - Configurar wallpaper da interface

### 2. HikvisionAccessControlAPI
Classe para gerenciamento de controle de acesso.

### 3. HikvisionCameraAPI
Classe para gerenciamento de câmeras e streaming.

## 🎨 Gerenciamento de Temas e Interface

### Configurar Background do Terminal
```java
HikvisionThemeAPI themeApi = new HikvisionThemeAPI("192.168.1.100", "admin", "password123");

try {
    // Configurar background
    String result = themeApi.setTerminalBackground("/path/to/background.jpg");
    System.out.println("Background configurado: " + result);
} catch (Exception e) {
    System.err.println("Erro ao configurar background: " + e.getMessage());
}
```

### Configurar Overlay no Display
```java
try {
    // Configurar overlay no canal 1
    String result = themeApi.setDisplayOverlay("/path/to/overlay.png", "1");
    System.out.println("Overlay configurado: " + result);
} catch (Exception e) {
    System.err.println("Erro ao configurar overlay: " + e.getMessage());
}
```

### Configurar Tema da Interface
```java
String themeConfig = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
    "<Theme version=\"2.0\" xmlns=\"http://www.hikvision.com/ver20/XMLSchema\">\n" +
    "    <colorScheme>dark</colorScheme>\n" +
    "    <fontSize>medium</fontSize>\n" +
    "    <language>pt-BR</language>\n" +
    "</Theme>";

try {
    String result = themeApi.setTerminalTheme(themeConfig);
    System.out.println("Tema configurado: " + result);
} catch (Exception e) {
    System.err.println("Erro ao configurar tema: " + e.getMessage());
}
```

## 📡 Endpoints ISAPI Principais

### Sistema
| Endpoint | Método | Descrição |
|----------|--------|-----------|
| `/ISAPI/System/deviceInfo` | GET | Informações do dispositivo |
| `/ISAPI/System/capabilities` | GET | Capacidades do dispositivo |
| `/ISAPI/System/status` | GET | Status do sistema |
| `/ISAPI/System/time` | GET/PUT | Data/hora do sistema |

### Controle de Acesso
| Endpoint | Método | Descrição |
|----------|--------|-----------|
| `/ISAPI/AccessControl/UserInfo` | GET/POST/PUT/DELETE | Gerenciar usuários |
| `/ISAPI/AccessControl/FaceDataRecord` | GET/POST/PUT/DELETE | Dados faciais |
| `/ISAPI/AccessControl/CardInfo` | GET/POST/PUT/DELETE | Cartões de acesso |
| `/ISAPI/AccessControl/AcsEvent` | GET | Eventos de acesso |

### Interface do Usuário
| Endpoint | Método | Descrição |
|----------|--------|-----------|
| `/ISAPI/AccessControl/UserInterface/Theme` | GET/PUT | Configurar tema |
| `/ISAPI/AccessControl/UserInterface/Background` | GET/PUT/POST | Configurar background |
| `/ISAPI/AccessControl/UserInterface/Wallpaper` | GET/PUT/POST | Configurar wallpaper |
| `/ISAPI/AccessControl/UserInterface/Display` | GET/PUT | Configurações de display |

### Vídeo
| Endpoint | Método | Descrição |
|----------|--------|-----------|
| `/ISAPI/System/Video/inputs/channels` | GET | Canais de vídeo |
| `/ISAPI/System/Video/inputs/channels/{id}/overlays` | GET/PUT | Overlays de vídeo |
| `/ISAPI/Streaming/channels/{id}/picture` | GET | Captura de imagem |

## 🔧 Exemplos de Uso Completos

### Exemplo 1: Configuração Completa de Tema
```java
public class ThemeConfigurationExample {
    public static void main(String[] args) {
        HikvisionThemeAPI api = new HikvisionThemeAPI("192.168.1.100", "admin", "password123");
        
        try {
            // 1. Obter informações do dispositivo
            System.out.println("=== INFORMAÇÕES DO DISPOSITIVO ===");
            String deviceInfo = api.getDeviceInfo();
            System.out.println(deviceInfo);
            
            // 2. Configurar background
            System.out.println("\n=== CONFIGURANDO BACKGROUND ===");
            String backgroundResult = api.setTerminalBackground("/path/to/background.jpg");
            System.out.println("Background: " + backgroundResult);
            
            // 3. Configurar overlay
            System.out.println("\n=== CONFIGURANDO OVERLAY ===");
            String overlayResult = api.setDisplayOverlay("/path/to/overlay.png", "1");
            System.out.println("Overlay: " + overlayResult);
            
            // 4. Verificar configuração atual
            System.out.println("\n=== CONFIGURAÇÃO ATUAL ===");
            String currentTheme = api.getCurrentThemeConfig();
            System.out.println("Tema atual: " + currentTheme);
            
        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
```

### Exemplo 2: Gerenciamento de Usuários
```java
public class UserManagementExample {
    public static void main(String[] args) {
        HikvisionAccessControlAPI api = new HikvisionAccessControlAPI("192.168.1.100", "admin", "password123");
        
        try {
            // Criar usuário
            String userXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<UserInfo version=\"2.0\" xmlns=\"http://www.hikvision.com/ver20/XMLSchema\">\n" +
                "    <id>1</id>\n" +
                "    <employeeNo>001</employeeNo>\n" +
                "    <name>João Silva</name>\n" +
                "    <userType>normal</userType>\n" +
                "    <valid>true</valid>\n" +
                "</UserInfo>";
            
            String result = api.createUser(userXml);
            System.out.println("Usuário criado: " + result);
            
        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
        }
    }
}
```

### Exemplo 3: Monitoramento de Eventos
```java
public class EventMonitoringExample {
    public static void main(String[] args) {
        HikvisionAccessControlAPI api = new HikvisionAccessControlAPI("192.168.1.100", "admin", "password123");
        
        try {
            // Obter eventos de acesso
            String events = api.getAccessEvents();
            System.out.println("Eventos de acesso: " + events);
            
            // Obter eventos do sistema
            String systemEvents = api.getSystemEvents();
            System.out.println("Eventos do sistema: " + systemEvents);
            
        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
        }
    }
}
```

## 🔐 Autenticação

O dispositivo utiliza autenticação Digest. A API gerencia automaticamente a autenticação, mas você pode verificar o processo:

```java
// A autenticação é feita automaticamente, mas você pode verificar:
try {
    String deviceInfo = api.getDeviceInfo();
    // Se não houver erro, a autenticação foi bem-sucedida
    System.out.println("Autenticação OK");
} catch (Exception e) {
    if (e.getMessage().contains("401")) {
        System.err.println("Erro de autenticação - verifique credenciais");
    }
}
```

## 📁 Formatos de Arquivo Suportados

### Imagens para Background/Wallpaper
- **JPEG** (.jpg, .jpeg) - Recomendado
- **PNG** (.png) - Suporte completo
- **BMP** (.bmp) - Suporte básico
- **GIF** (.gif) - Suporte limitado

### Tamanhos Recomendados
- **Background**: 1920x1080 pixels
- **Overlay**: 800x600 pixels
- **Logo**: 200x100 pixels

## ⚠️ Códigos de Erro Comuns

| Código | Descrição | Solução |
|--------|-----------|---------|
| 401 | Não autorizado | Verificar credenciais |
| 404 | Endpoint não encontrado | Verificar URL do endpoint |
| 405 | Método não permitido | Verificar método HTTP |
| 500 | Erro interno | Verificar logs do dispositivo |

## 🛠️ Solução de Problemas

### Problema: Erro de Conexão
```java
// Verificar conectividade
try {
    String deviceInfo = api.getDeviceInfo();
} catch (Exception e) {
    if (e.getMessage().contains("Connection refused")) {
        System.err.println("Dispositivo não está acessível na rede");
    }
}
```

### Problema: Erro de Autenticação
```java
// Verificar credenciais
try {
    String deviceInfo = api.getDeviceInfo();
} catch (Exception e) {
    if (e.getMessage().contains("401")) {
        System.err.println("Credenciais incorretas");
    }
}
```

### Problema: Arquivo de Imagem Não Encontrado
```java
// Verificar se o arquivo existe
File imageFile = new File("/path/to/image.jpg");
if (!imageFile.exists()) {
    System.err.println("Arquivo de imagem não encontrado");
}
```

## 📖 Documentação Adicional

### Arquivos de Referência
- `ISAPI_Endpoints_List.md` - Lista completa de endpoints
- `HikvisionThemeAPI.java` - Implementação da API de temas
- `HikvisionAccessControlAPI.java` - API de controle de acesso
- `HikvisionCameraAPI.java` - API de câmeras

### Recursos Externos
- [Documentação Oficial Hikvision](https://www.hikvision.com)
- [Manual ISAPI](https://www.hikvision.com/content/dam/hikvision/en/support/download/technical-materials/ISAPI_2.0_Reference_Manual.pdf)
- [Suporte Técnico Hikvision](https://www.hikvision.com/en/support/)

## 🤝 Contribuição

Para contribuir com este projeto:

1. Fork o repositório
2. Crie uma branch para sua feature (`git checkout -b feature/nova-feature`)
3. Commit suas mudanças (`git commit -am 'Adiciona nova feature'`)
4. Push para a branch (`git push origin feature/nova-feature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.

## 📞 Suporte

Para suporte técnico:

- **Email**: suporte@exemplo.com
- **Documentação**: [Wiki do Projeto](https://github.com/exemplo/hikvision-api/wiki)
- **Issues**: [GitHub Issues](https://github.com/exemplo/hikvision-api/issues)

---

**Desenvolvido para Hikvision DS-K1T671TMW** 🚀