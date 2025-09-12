# Changelog - Hikvision DS-K1T671TMW API

## [2.0.0] - 2024-01-XX

### ✨ Novidades
- **Reestruturação completa da HikvisionThemeAPI**
  - Removida abordagem complexa de descoberta automática de endpoints
  - Implementados endpoints específicos para terminais de reconhecimento facial
  - Melhorada a organização e legibilidade do código

### 🔧 Melhorias
- **Endpoints específicos para tema e interface**
  - `/ISAPI/AccessControl/UserInterface/Background` - Configuração de background
  - `/ISAPI/AccessControl/UserInterface/Theme` - Configuração de tema
  - `/ISAPI/AccessControl/UserInterface/Wallpaper` - Configuração de wallpaper
  - `/ISAPI/System/Video/inputs/channels/{id}/overlays` - Configuração de overlay

- **Métodos simplificados e diretos**
  - `setTerminalBackground()` - Configurar background do terminal
  - `setTerminalTheme()` - Configurar tema da interface
  - `setDisplayOverlay()` - Configurar overlay no display
  - `setUserInterfaceWallpaper()` - Configurar wallpaper da interface

### 📚 Documentação
- **README.md completo** com exemplos de uso
- **Lista completa de endpoints ISAPI** (ISAPI_Endpoints_List.md)
- **Exemplo de uso prático** (ExampleUsage.java)
- **Arquivo de configuração de exemplo** (config.properties.example)

### 🐛 Correções
- Corrigida autenticação Digest para terminais Hikvision
- Melhorado tratamento de erros e respostas
- Corrigido upload de imagens com multipart/form-data

### 🔄 Mudanças Breaking
- **ATENÇÃO**: A estrutura da classe foi completamente reescrita
- Métodos antigos foram removidos ou renomeados
- Novos endpoints específicos para terminais de reconhecimento facial

## [1.0.0] - 2024-01-XX (Versão Anterior)

### ✨ Funcionalidades Iniciais
- Descoberta automática de endpoints
- Upload de imagens para background
- Configuração básica de tema
- Autenticação Digest

### ⚠️ Problemas Conhecidos
- Abordagem muito complexa para descoberta de endpoints
- Endpoints genéricos não específicos para terminais de reconhecimento facial
- Falta de documentação adequada
- Código difícil de manter e entender

---

## Como Migrar da Versão 1.0 para 2.0

### Antes (v1.0):
```java
HikvisionThemeAPI api = new HikvisionThemeAPI("192.168.1.100", "admin", "password");
String result = api.setTerminalBackground("/path/to/image.jpg");
```

### Depois (v2.0):
```java
HikvisionThemeAPI api = new HikvisionThemeAPI("192.168.1.100", "admin", "password");
String result = api.setTerminalBackground("/path/to/image.jpg");
// Método mantido, mas implementação completamente reescrita
```

### Novos Métodos Disponíveis:
```java
// Configurar tema da interface
String themeConfig = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><Theme>...</Theme>";
api.setTerminalTheme(themeConfig);

// Configurar overlay no display
api.setDisplayOverlay("/path/to/overlay.png", "1");

// Configurar wallpaper da interface
api.setUserInterfaceWallpaper("/path/to/wallpaper.jpg");

// Obter informações do dispositivo
String deviceInfo = api.getDeviceInfo();
String capabilities = api.getDeviceCapabilities();
```

## Próximas Versões

### [2.1.0] - Planejado
- Suporte a HTTPS
- Configuração de múltiplos canais
- Cache de configurações
- Validação de imagens

### [2.2.0] - Planejado
- Interface gráfica para configuração
- Suporte a temas personalizados
- Backup e restore de configurações
- Monitoramento em tempo real