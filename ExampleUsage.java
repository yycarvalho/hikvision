import hikvision.HikvisionThemeAPI;

/**
 * Exemplo de uso da HikvisionThemeAPI para o terminal DS-K1T671TMW
 * 
 * Este exemplo demonstra como:
 * - Configurar background do terminal
 * - Configurar overlay no display
 * - Obter informações do dispositivo
 * - Gerenciar temas da interface
 */
public class ExampleUsage {
    
    public static void main(String[] args) {
        // Configuração do dispositivo
        String deviceIP = "192.168.1.100";  // Substitua pelo IP do seu dispositivo
        String username = "admin";           // Substitua pelo seu usuário
        String password = "password123";     // Substitua pela sua senha
        
        // Criar instância da API
        HikvisionThemeAPI themeApi = new HikvisionThemeAPI(deviceIP, username, password);
        
        System.out.println("=== EXEMPLO DE USO - HIKVISION DS-K1T671TMW ===\n");
        
        try {
            // 1. Obter informações do dispositivo
            System.out.println("1. OBTENDO INFORMAÇÕES DO DISPOSITIVO");
            System.out.println("=====================================");
            String deviceInfo = themeApi.getDeviceInfo();
            System.out.println("Informações do dispositivo:");
            System.out.println(deviceInfo);
            System.out.println();
            
            // 2. Obter capacidades do dispositivo
            System.out.println("2. OBTENDO CAPACIDADES DO DISPOSITIVO");
            System.out.println("====================================");
            String capabilities = themeApi.getDeviceCapabilities();
            System.out.println("Capacidades do dispositivo:");
            System.out.println(capabilities);
            System.out.println();
            
            // 3. Obter canais de vídeo disponíveis
            System.out.println("3. OBTENDO CANAIS DE VÍDEO");
            System.out.println("==========================");
            String videoChannels = themeApi.getVideoChannels();
            System.out.println("Canais de vídeo disponíveis:");
            System.out.println(videoChannels);
            System.out.println();
            
            // 4. Configurar background do terminal
            System.out.println("4. CONFIGURANDO BACKGROUND DO TERMINAL");
            System.out.println("=====================================");
            String imagePath = "/path/to/your/background.jpg";  // Substitua pelo caminho da sua imagem
            
            // Verificar se o arquivo existe (simulação)
            System.out.println("Tentando configurar background: " + imagePath);
            System.out.println("NOTA: Certifique-se de que o arquivo existe e é acessível");
            
            try {
                String backgroundResult = themeApi.setTerminalBackground(imagePath);
                System.out.println("✅ Background configurado com sucesso!");
                System.out.println("Resposta: " + backgroundResult);
            } catch (Exception e) {
                System.out.println("❌ Erro ao configurar background: " + e.getMessage());
                System.out.println("Dica: Verifique se o arquivo existe e o caminho está correto");
            }
            System.out.println();
            
            // 5. Configurar overlay no display
            System.out.println("5. CONFIGURANDO OVERLAY NO DISPLAY");
            System.out.println("=================================");
            String overlayPath = "/path/to/your/overlay.png";  // Substitua pelo caminho da sua imagem
            String channelId = "1";  // Canal padrão
            
            System.out.println("Tentando configurar overlay no canal " + channelId + ": " + overlayPath);
            
            try {
                String overlayResult = themeApi.setDisplayOverlay(overlayPath, channelId);
                System.out.println("✅ Overlay configurado com sucesso!");
                System.out.println("Resposta: " + overlayResult);
            } catch (Exception e) {
                System.out.println("❌ Erro ao configurar overlay: " + e.getMessage());
                System.out.println("Dica: Verifique se o arquivo existe e o canal está correto");
            }
            System.out.println();
            
            // 6. Configurar wallpaper da interface
            System.out.println("6. CONFIGURANDO WALLPAPER DA INTERFACE");
            System.out.println("=====================================");
            String wallpaperPath = "/path/to/your/wallpaper.jpg";  // Substitua pelo caminho da sua imagem
            
            System.out.println("Tentando configurar wallpaper: " + wallpaperPath);
            
            try {
                String wallpaperResult = themeApi.setUserInterfaceWallpaper(wallpaperPath);
                System.out.println("✅ Wallpaper configurado com sucesso!");
                System.out.println("Resposta: " + wallpaperResult);
            } catch (Exception e) {
                System.out.println("❌ Erro ao configurar wallpaper: " + e.getMessage());
                System.out.println("Dica: Verifique se o arquivo existe e o caminho está correto");
            }
            System.out.println();
            
            // 7. Obter configuração atual do tema
            System.out.println("7. OBTENDO CONFIGURAÇÃO ATUAL DO TEMA");
            System.out.println("====================================");
            try {
                String currentTheme = themeApi.getCurrentThemeConfig();
                System.out.println("Configuração atual do tema:");
                System.out.println(currentTheme);
            } catch (Exception e) {
                System.out.println("❌ Erro ao obter configuração do tema: " + e.getMessage());
            }
            System.out.println();
            
            // 8. Obter configuração atual do background
            System.out.println("8. OBTENDO CONFIGURAÇÃO ATUAL DO BACKGROUND");
            System.out.println("==========================================");
            try {
                String currentBackground = themeApi.getCurrentBackgroundConfig();
                System.out.println("Configuração atual do background:");
                System.out.println(currentBackground);
            } catch (Exception e) {
                System.out.println("❌ Erro ao obter configuração do background: " + e.getMessage());
            }
            System.out.println();
            
            // 9. Configurar tema da interface
            System.out.println("9. CONFIGURANDO TEMA DA INTERFACE");
            System.out.println("=================================");
            String themeConfig = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<Theme version=\"2.0\" xmlns=\"http://www.hikvision.com/ver20/XMLSchema\">\n" +
                "    <colorScheme>dark</colorScheme>\n" +
                "    <fontSize>medium</fontSize>\n" +
                "    <language>pt-BR</language>\n" +
                "    <displayMode>fullscreen</displayMode>\n" +
                "</Theme>";
            
            System.out.println("Tentando configurar tema da interface...");
            
            try {
                String themeResult = themeApi.setTerminalTheme(themeConfig);
                System.out.println("✅ Tema configurado com sucesso!");
                System.out.println("Resposta: " + themeResult);
            } catch (Exception e) {
                System.out.println("❌ Erro ao configurar tema: " + e.getMessage());
            }
            System.out.println();
            
        } catch (Exception e) {
            System.err.println("❌ ERRO GERAL: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("=== FIM DO EXEMPLO ===");
        System.out.println();
        System.out.println("DICAS IMPORTANTES:");
        System.out.println("1. Certifique-se de que o dispositivo está acessível na rede");
        System.out.println("2. Verifique se as credenciais estão corretas");
        System.out.println("3. Use imagens nos formatos suportados (JPEG, PNG, BMP)");
        System.out.println("4. Recomenda-se usar imagens com resolução 1920x1080 para background");
        System.out.println("5. Para overlay, use resolução 800x600 pixels");
        System.out.println();
        System.out.println("Para mais informações, consulte o README.md");
    }
}