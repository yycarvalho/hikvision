package hikvision;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class HikvisionThemeAPI {

    private final String ip;
    private final String username;
    private final String password;
    private final String baseUrl;
    private final DocumentBuilderFactory docBuilderFactory;

    public HikvisionThemeAPI(String ip, String username, String password) {
        this.ip = ip;
        this.username = username;
        this.password = password;
        this.baseUrl = "http://" + ip;
        this.docBuilderFactory = DocumentBuilderFactory.newInstance();
    }

    /**
     * Primeiro, vamos descobrir as capacidades do dispositivo
     */
    public String getDeviceCapabilities() throws Exception {
        String uri = "/ISAPI/System/capabilities";
        return executeGetRequest(uri);
    }

    /**
     * Obter informações sobre canais de display disponíveis
     */
    public String getDisplayChannels() throws Exception {
        String uri = "/ISAPI/System/Video/inputs/channels";
        return executeGetRequest(uri);
    }

    /**
     * Configurar tema/wallpaper do display
     * Baseado na documentação ISAPI para terminais de reconhecimento facial
     */
    public String setDisplayTheme(String imagePath, String displayChannel) throws Exception {
        // Primeiro, fazer upload da imagem
        String uploadResult = uploadImageToDevice(imagePath);
        System.out.println("Upload result: " + uploadResult);

        // Depois configurar o tema
        return configureDisplayTheme(displayChannel, imagePath);
    }

    /**
     * Upload de imagem para o dispositivo
     */
    private String uploadImageToDevice(String imagePath) throws Exception {
        // Para terminais Hikvision, geralmente usamos este endpoint
        String uri = "/ISAPI/ContentMgmt/upload";
        
        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
        String fileName = Paths.get(imagePath).getFileName().toString();
        
        // Criar multipart form data
        String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();
        String CRLF = "\r\n";
        
        StringBuilder body = new StringBuilder();
        body.append("--").append(boundary).append(CRLF);
        body.append("Content-Disposition: form-data; name=\"file\"; filename=\"").append(fileName).append("\"").append(CRLF);
        body.append("Content-Type: image/jpeg").append(CRLF);
        body.append(CRLF);
        
        // Converter para bytes
        byte[] prefixBytes = body.toString().getBytes(StandardCharsets.UTF_8);
        String suffix = CRLF + "--" + boundary + "--" + CRLF;
        byte[] suffixBytes = suffix.getBytes(StandardCharsets.UTF_8);
        
        byte[] requestBody = new byte[prefixBytes.length + imageBytes.length + suffixBytes.length];
        System.arraycopy(prefixBytes, 0, requestBody, 0, prefixBytes.length);
        System.arraycopy(imageBytes, 0, requestBody, prefixBytes.length, imageBytes.length);
        System.arraycopy(suffixBytes, 0, requestBody, prefixBytes.length + imageBytes.length, suffixBytes.length);
        
        return executePostRequestWithBytes(uri, requestBody, "multipart/form-data; boundary=" + boundary);
    }
    
    public String setTerminalBackground(String imagePath) throws Exception {
        // PRIMEIRO: Descobrir os IDs/canais válidos do dispositivo
        Map<String, String> validEndpoints = discoverValidEndpoints();
        
        if (validEndpoints.isEmpty()) {
            throw new Exception("Nenhum endpoint válido encontrado no dispositivo");
        }
        
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            throw new FileNotFoundException("Arquivo de imagem não encontrado: " + imagePath);
        }
        
        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
        String fileName = Paths.get(imagePath).getFileName().toString();
        String contentType = determineContentType(fileName);
        
        // Tentar upload em cada endpoint válido descoberto
        for (Map.Entry<String, String> entry : validEndpoints.entrySet()) {
            String endpoint = entry.getKey();
            String description = entry.getValue();
            
            try {
                // Construir endpoint de background baseado no endpoint válido
                String backgroundEndpoint = buildBackgroundEndpoint(endpoint);
                String result = uploadBackgroundToEndpoint(backgroundEndpoint, imageBytes, fileName, contentType);
                
                if (isSuccessResponse(result)) {
                    return "Sucesso usando: " + backgroundEndpoint + " (" + description + ")\nResposta: " + result;
                }
            } catch (Exception e) {
                System.out.println("Falha em " + endpoint + ": " + e.getMessage());
            }
        }
        
        throw new Exception("Falha em todos os endpoints válidos descobertos");
    }

    // MÉTODO PRINCIPAL: Descobrir endpoints válidos do dispositivo
    public Map<String, String> discoverValidEndpoints() throws Exception {
        Map<String, String> validEndpoints = new HashMap<>();
        
        // Testar endpoints básicos para descobrir estrutura do dispositivo
        String[] discoveryEndpoints = {
            "/ISAPI/System/deviceInfo",
            "/ISAPI/System/capabilities", 
            "/ISAPI/AccessControl/capabilities",
            "/ISAPI/Streaming/capabilities",
            "/ISAPI/ContentMgmt/capabilities"
        };
        
        System.out.println("Descobrindo estrutura do dispositivo...");
        
        for (String endpoint : discoveryEndpoints) {
            try {
                String response = executeGetRequest(endpoint);
                if (isSuccessResponse(response)) {
                    validEndpoints.put(endpoint, "Capability endpoint");
                    System.out.println("✓ " + endpoint + " - DISPONÍVEL");
                    
                    // Analisar resposta para encontrar canais/IDs válidos
                    extractValidChannelsFromResponse(response, validEndpoints);
                }
            } catch (Exception e) {
                System.out.println("✗ " + endpoint + " - " + e.getMessage());
            }
        }
        
        // Testar canais específicos se nenhum foi encontrado nas capabilities
        if (validEndpoints.size() <= 5) { // Apenas endpoints básicos
            discoverChannelsByTesting(validEndpoints);
        }
        
        return validEndpoints;
    }

    // MÉTODO: Descobrir canais testando diretamente
    private void discoverChannelsByTesting(Map<String, String> validEndpoints) {
        System.out.println("Testando canais diretamente...");
        
        // Testar diferentes padrões de numeração de canais
        String[][] channelPatterns = {
            // Padrão 1: Numeração simples
            {"1", "2", "3", "4"},
            // Padrão 2: Numeração Hikvision tradicional  
            {"101", "201", "301", "401"},
            // Padrão 3: Numeração alternativa
            {"001", "002", "003", "004"},
            // Padrão 4: Para terminais de controle de acesso
            {"0", "1", "2", "3"}
        };
        
        String[] baseEndpoints = {
            "/ISAPI/Streaming/channels/",
            "/ISAPI/ContentMgmt/StreamingProxy/channels/",
            "/ISAPI/AccessControl/channels/",
            "/Streaming/channels/"
        };
        
        for (String[] channels : channelPatterns) {
            for (String channel : channels) {
                for (String baseEndpoint : baseEndpoints) {
                    String testEndpoint = baseEndpoint + channel + "/picture";
                    try {
                        String response = executeGetRequest(testEndpoint);
                        if (isSuccessResponse(response)) {
                            String channelEndpoint = baseEndpoint + channel;
                            validEndpoints.put(channelEndpoint, "Canal " + channel + " válido");
                            System.out.println("✓ Canal encontrado: " + channelEndpoint);
                        }
                    } catch (Exception e) {
                        // Continuar testando
                    }
                }
            }
        }
    }

    // MÉTODO: Extrair canais válidos da resposta XML
    private void extractValidChannelsFromResponse(String xmlResponse, Map<String, String> validEndpoints) {
        try {
            // Procurar por padrões de canal na resposta XML
            String[] channelPatterns = {
                "<channelID>(.*?)</channelID>",
                "<id>(.*?)</id>",
                "<Channel>(.*?)</Channel>",
                "<StreamingChannel>(.*?)</StreamingChannel>"
            };
            
            for (String pattern : channelPatterns) {
                java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
                java.util.regex.Matcher m = p.matcher(xmlResponse);
                while (m.find()) {
                    String channelId = m.group(1);
                    String channelEndpoint = "/ISAPI/Streaming/channels/" + channelId;
                    validEndpoints.put(channelEndpoint, "Canal " + channelId + " (extraído do XML)");
                    System.out.println("✓ Canal extraído do XML: " + channelId);
                }
            }
        } catch (Exception e) {
            // Se falhar na extração, não é crítico
            System.out.println("Não foi possível extrair canais do XML: " + e.getMessage());
        }
    }

    // MÉTODO: Construir endpoint de background baseado em endpoint válido
    private String buildBackgroundEndpoint(String validEndpoint) {
        // Se já é um endpoint de canal, adicionar /background
        if (validEndpoint.contains("/channels/")) {
            return validEndpoint + "/background";
        }
        
        // Se é endpoint de capabilities, construir endpoint de canal baseado nele
        if (validEndpoint.contains("Streaming")) {
            return validEndpoint.replace("/capabilities", "/channels/1/background");
        }
        
        if (validEndpoint.contains("AccessControl")) {
            return validEndpoint.replace("/capabilities", "/channels/1/background");
        }
        
        // Fallback: tentar endpoint genérico
        return "/ISAPI/AccessControl/UserInfo/background";
    }

    // MÉTODO: Verificar se a resposta indica sucesso
    private boolean isSuccessResponse(String response) {
        if (response == null) return false;
        
        // Verificar se não contém códigos de erro
        boolean hasError = response.contains("notSupport") || 
                          response.contains("Invalid Operation") ||
                          response.contains("invalidID") ||
                          response.contains("<statusCode>4</statusCode>") ||
                          response.contains("errorCode");
        
        return !hasError;
    }

    // MÉTODO DE DEBUG: Listar todos os endpoints descobertos
    public String listDiscoveredEndpoints() throws Exception {
        Map<String, String> endpoints = discoverValidEndpoints();
        
        StringBuilder result = new StringBuilder();
        result.append("=== ENDPOINTS DESCOBERTOS NO DISPOSITIVO ===\n\n");
        
        if (endpoints.isEmpty()) {
            result.append("❌ Nenhum endpoint válido encontrado!\n");
            result.append("Possíveis causas:\n");
            result.append("- Credenciais incorretas\n");
            result.append("- Dispositivo não suporta ISAPI\n");
            result.append("- Firewall bloqueando conexão\n");
        } else {
            result.append("📋 Total de endpoints encontrados: ").append(endpoints.size()).append("\n\n");
            
            for (Map.Entry<String, String> entry : endpoints.entrySet()) {
                result.append("✅ ").append(entry.getKey()).append("\n");
                result.append("   └─ ").append(entry.getValue()).append("\n\n");
            }
        }
        
        return result.toString();
    }

    // MÉTODO SIMPLIFICADO: Uso direto com descoberta automática
    public String setBackgroundAuto(String imagePath) throws Exception {
        System.out.println("🔍 Iniciando descoberta automática de endpoints...");
        
        // Primeiro, listar o que foi descoberto
        String discoveryReport = listDiscoveredEndpoints();
        System.out.println(discoveryReport);
        
        // Depois tentar fazer upload
        try {
            return setTerminalBackground(imagePath);
        } catch (Exception e) {
            // Se falhar, tentar métodos alternativos
            return tryAlternativeBackgroundMethods(imagePath);
        }
    }

    // MÉTODO: Tentar métodos alternativos se descoberta automática falhar
    private String tryAlternativeBackgroundMethods(String imagePath) throws Exception {
        System.out.println("🔄 Tentando métodos alternativos...");
        
        // Método 1: Tentar endpoints diretos sem descoberta
        String[] directEndpoints = {
            "/ISAPI/AccessControl/UserInfo/background",
            "/ISAPI/System/Display/background", 
            "/ISAPI/AccessControl/Configuration/background"
        };
        
        File imageFile = new File(imagePath);
        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
        String fileName = Paths.get(imagePath).getFileName().toString();
        String contentType = determineContentType(fileName);
        
        for (String endpoint : directEndpoints) {
            try {
                String result = uploadBackgroundToEndpoint(endpoint, imageBytes, fileName, contentType);
                if (isSuccessResponse(result)) {
                    return "✅ Sucesso com método direto: " + endpoint + "\n" + result;
                }
            } catch (Exception e) {
                System.out.println("❌ Falha em " + endpoint + ": " + e.getMessage());
            }
        }
        
        throw new Exception("❌ Todos os métodos falharam. Dispositivo pode não suportar background customizado.");
    }

    // Método auxiliar para upload (mesmo código anterior)
    private String uploadBackgroundToEndpoint(String endpoint, byte[] imageBytes, String fileName, String contentType) throws Exception {
        String boundary = "----HikvisionBackground" + System.currentTimeMillis();
        String CRLF = "\r\n";
        
        StringBuilder bodyPrefix = new StringBuilder();
        bodyPrefix.append("--").append(boundary).append(CRLF);
        bodyPrefix.append("Content-Disposition: form-data; name=\"background\"; filename=\"")
                  .append(fileName).append("\"").append(CRLF);
        bodyPrefix.append("Content-Type: ").append(contentType).append(CRLF);
        bodyPrefix.append(CRLF);
        
        String bodySuffix = CRLF + "--" + boundary + "--" + CRLF;
        
        byte[] prefixBytes = bodyPrefix.toString().getBytes(StandardCharsets.UTF_8);
        byte[] suffixBytes = bodySuffix.getBytes(StandardCharsets.UTF_8);
        
        byte[] requestBody = new byte[prefixBytes.length + imageBytes.length + suffixBytes.length];
        System.arraycopy(prefixBytes, 0, requestBody, 0, prefixBytes.length);
        System.arraycopy(imageBytes, 0, requestBody, prefixBytes.length, imageBytes.length);
        System.arraycopy(suffixBytes, 0, requestBody, prefixBytes.length + imageBytes.length, suffixBytes.length);
        
        String contentTypeHeader = "multipart/form-data; boundary=" + boundary;
        
        return executePostRequestWithBytes(endpoint, requestBody, contentTypeHeader);
    }

    private String determineContentType(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "png": return "image/png";
            case "jpg":
            case "jpeg": return "image/jpeg";
            case "bmp": return "image/bmp";
            case "gif": return "image/gif";
            default: return "image/jpeg";
        }
    }
    
    
//    public String setTerminalBackground(String imagePath) throws Exception {
//        String uri = "/ISAPI/AccessControl/TerminalTheme/BackgroundImage";
//        
//        // Verificar se o arquivo existe
//        File imageFile = new File(imagePath);
//        if (!imageFile.exists()) {
//            throw new FileNotFoundException("Arquivo de imagem não encontrado: " + imagePath);
//        }
//        
//        // Ler bytes da imagem
//        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
//        String fileName = Paths.get(imagePath).getFileName().toString();
//        
//        // Determinar tipo de conteúdo baseado na extensão do arquivo
//        String contentType = "image/jpeg"; // padrão
//        String fileExtension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
//        switch (fileExtension) {
//            case "png":
//                contentType = "image/png";
//                break;
//            case "jpg":
//            case "jpeg":
//                contentType = "image/jpeg";
//                break;
//            case "bmp":
//                contentType = "image/bmp";
//                break;
//            default:
//                contentType = "image/jpeg";
//        }
//        
//        // Criar boundary único para multipart
//        String boundary = "----HikvisionBoundary" + System.currentTimeMillis();
//        String CRLF = "\r\n";
//        
//        // Construir cabeçalho do multipart
//        StringBuilder bodyPrefix = new StringBuilder();
//        bodyPrefix.append("--").append(boundary).append(CRLF);
//        bodyPrefix.append("Content-Disposition: form-data; name=\"BackgroundImage\"; filename=\"")
//                  .append(fileName).append("\"").append(CRLF);
//        bodyPrefix.append("Content-Type: ").append(contentType).append(CRLF);
//        bodyPrefix.append(CRLF);
//        
//        // Construir sufixo do multipart
//        String bodySuffix = CRLF + "--" + boundary + "--" + CRLF;
//        
//        // Converter strings para bytes
//        byte[] prefixBytes = bodyPrefix.toString().getBytes(StandardCharsets.UTF_8);
//        byte[] suffixBytes = bodySuffix.getBytes(StandardCharsets.UTF_8);
//        
//        // Criar array final combinando todos os bytes
//        byte[] requestBody = new byte[prefixBytes.length + imageBytes.length + suffixBytes.length];
//        System.arraycopy(prefixBytes, 0, requestBody, 0, prefixBytes.length);
//        System.arraycopy(imageBytes, 0, requestBody, prefixBytes.length, imageBytes.length);
//        System.arraycopy(suffixBytes, 0, requestBody, prefixBytes.length + imageBytes.length, suffixBytes.length);
//        
//        // Definir Content-Type com boundary
//        String contentTypeHeader = "multipart/form-data; boundary=" + boundary;
//        
//        // Executar requisição POST
//        return executePostRequestWithBytes(uri, requestBody, contentTypeHeader);
//    }
//
//    // Método auxiliar para validar formato de imagem (opcional)
//    private boolean isValidImageFormat(String fileName) {
//        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
//        return extension.equals("jpg") || extension.equals("jpeg") || 
//               extension.equals("png") || extension.equals("bmp");
//    }

    /**
     * Configurar o tema do display usando XML
     */
    private String configureDisplayTheme(String displayChannel, String imagePath) throws Exception {
        String uri = "/ISAPI/System/Video/inputs/channels/" + displayChannel + "/overlays";
        String fileName = Paths.get(imagePath).getFileName().toString();
        
        String xmlBody = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<VideoOverlay version=\"2.0\" xmlns=\"http://www.hikvision.com/ver20/XMLSchema\">\n" +
                "    <id>" + displayChannel + "</id>\n" +
                "    <enabled>true</enabled>\n" +
                "    <ImageOverlay>\n" +
                "        <enabled>true</enabled>\n" +
                "        <imagePath>" + fileName + "</imagePath>\n" +
                "        <displayText></displayText>\n" +
                "    </ImageOverlay>\n" +
                "</VideoOverlay>";
        
        return executePutRequest(uri, xmlBody, "application/xml");
    }

    /**
     * Método alternativo para configurar wallpaper (se o dispositivo suportar)
     */
    public String setWallpaper(String imagePath) throws Exception {
        // Alguns terminais usam este endpoint específico
        String uri = "/ISAPI/AccessControl/UserInterface/Background";
        String fileName = Paths.get(imagePath).getFileName().toString();
        
        String xmlBody = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<Background version=\"2.0\" xmlns=\"http://www.hikvision.com/ver20/XMLSchema\">\n" +
                "    <enabled>true</enabled>\n" +
                "    <backgroundImage>" + fileName + "</backgroundImage>\n" +
                "</Background>";
        
        return executePutRequest(uri, xmlBody, "application/xml");
    }

    /**
     * Listar configurações atuais de display
     */
    public String getCurrentDisplayConfig(String displayChannel) throws Exception {
        String uri = "/ISAPI/System/Video/inputs/channels/" + displayChannel + "/overlays";
        return executeGetRequest(uri);
    }

    // --- Métodos HTTP ---

    private String executeGetRequest(String uri) throws Exception {
        return executeHttpRequest("GET", uri, null, "application/xml");
    }

    private String executePostRequest(String uri, String body) throws Exception {
        return executeHttpRequest("POST", uri, body, "application/xml");
    }

    private String executePostRequestWithBytes(String uri, byte[] body, String contentType) throws Exception {
        return executeHttpRequestWithBytes("POST", uri, body, contentType);
    }

    private String executePutRequest(String uri, String body, String contentType) throws Exception {
        return executeHttpRequest("PUT", uri, body, contentType);
    }

    private String executeHttpRequest(String method, String uri, String body, String contentType) throws Exception {
        if (body != null) {
            return executeHttpRequestWithBytes(method, uri, body.getBytes(StandardCharsets.UTF_8), contentType);
        } else {
            return executeHttpRequestWithBytes(method, uri, null, contentType);
        }
    }

    private String executeHttpRequestWithBytes(String method, String uri, byte[] body, String contentType) throws Exception {
        String url = baseUrl + uri;
        
        HttpURLConnection conn1 = (HttpURLConnection) new URL(url).openConnection();
        conn1.setRequestMethod(method);
        conn1.setRequestProperty("Accept", "application/xml, text/xml, */*");
        
        if (body != null && (method.equals("POST") || method.equals("PUT"))) {
            conn1.setRequestProperty("Content-Type", contentType);
            conn1.setDoOutput(true);
            try (OutputStream os = conn1.getOutputStream()) {
                os.write(body);
            }
        }
        
        int code1 = conn1.getResponseCode();
        String authHeader = conn1.getHeaderField("WWW-Authenticate");
        
        if (code1 == 401 && authHeader != null) {
            // Fazer segunda requisição com autenticação Digest
            Map<String, String> authParams = parseAuthHeader(authHeader);
            String authorization = buildDigestAuth(authParams, method, uri);
            
            HttpURLConnection conn2 = (HttpURLConnection) new URL(url).openConnection();
            conn2.setRequestMethod(method);
            conn2.setRequestProperty("Accept", "application/xml, text/xml, */*");
            conn2.setRequestProperty("Authorization", authorization);
            
            if (body != null && (method.equals("POST") || method.equals("PUT"))) {
                conn2.setRequestProperty("Content-Type", contentType);
                conn2.setDoOutput(true);
                try (OutputStream os = conn2.getOutputStream()) {
                    os.write(body);
                }
            }
            
            return readResponse(conn2);
        } else {
            // Se não precisar de auth ou já tiver sido autorizado
            return readResponse(conn1);
        }
    }

    private String readResponse(HttpURLConnection conn) throws Exception {
        int respCode = conn.getResponseCode();
        
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                (respCode >= 200 && respCode < 300 ? conn.getInputStream() : conn.getErrorStream()),
                StandardCharsets.UTF_8))) {
            
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
            
            String response = sb.toString();
            System.out.println("HTTP " + respCode + ": " + response);
            return response;
        }
    }

    // --- Métodos de autenticação (mantidos do código original) ---

    private static String md5(String data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static String generateCnonce() {
        byte[] bytes = new byte[8];
        new Random().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static Map<String, String> parseAuthHeader(String header) {
        Map<String, String> map = new HashMap<>();
        if (header == null) return map;
        
        String core = header;
        if (header.startsWith("Digest ")) {
            core = header.substring("Digest ".length());
        }
        
        String[] parts = core.split(", ");
        for (String part : parts) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2) {
                String key = kv[0].trim();
                String value = kv[1].trim();
                if (value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }
                map.put(key, value);
            }
        }
        return map;
    }

    private String buildDigestAuth(Map<String, String> params, String method, String uri) throws Exception {
        String realm = params.getOrDefault("realm", "");
        String nonce = params.getOrDefault("nonce", "");
        String qop = params.getOrDefault("qop", "auth");
        String nc = "00000001";
        String cnonce = generateCnonce();

        String ha1 = md5(username + ":" + realm + ":" + password);
        String ha2 = md5(method + ":" + uri);
        String response = md5(ha1 + ":" + nonce + ":" + nc + ":" + cnonce + ":" + qop + ":" + ha2);

        return String.format(
                "Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\", qop=%s, nc=%s, cnonce=\"%s\", response=\"%s\"",
                username, realm, nonce, uri, qop, nc, cnonce, response
        );
    }

    // --- Método de exemplo/teste ---

    public static void main(String[] args) {
        try {
            HikvisionThemeAPI themeApi = new HikvisionThemeAPI("", "", "");
            
            
            //System.out.println(themeApi.getCurrentDisplayConfig("1"));
            
            // 1. Primeiro, obter capacidades do dispositivo
            System.out.println("=== CAPACIDADES DO DISPOSITIVO ===");
            //String capabilities = themeApi.getDeviceCapabilities();
            
            // 2. Obter informações sobre canais de display
            System.out.println("\n=== CANAIS DE DISPLAY ===");
           // String channels = themeApi.getDisplayChannels();
            
            // 3. Configurar tema do equipamento
            System.out.println("\n=== CONFIGURANDO TEMA DO EQUIPAMENTO ===");
            // Por favor, substitua este caminho pela imagem real que você deseja usar no dispositivo.
            // Certifique-se de que a imagem esteja acessível pelo dispositivo ou que o caminho seja válido para upload.
            String imagePath = "C:/Users/victor.carvalho/Downloads/Leitor CBV/Dia Mundial da Limpeza.jpg"; // Exemplo: "C:/Users/SeuUsuario/Imagens/novo_tema.jpg"
           // String displayChannel = "1"; // Geralmente \'1\' para o primeiro canal de display
            
            String discovery = themeApi.listDiscoveredEndpoints();
            System.out.println(discovery);
            
//            try {
//            	String resultBackground = themeApi.setTerminalBackground(imagePath);
//            	System.out.println("Resultado setTerminalBackground: " + resultBackground);
//            } catch (Exception e) {
//            	System.err.println("Falha ao configurar background: " + e.getMessage());
//            }
            
//            try {
//                System.out.println("Tentando configurar o tema via setDisplayTheme...");
//                String resultDisplayTheme = themeApi.setDisplayTheme(imagePath, displayChannel);
//                System.out.println("Resultado setDisplayTheme: " + resultDisplayTheme);
//            } catch (Exception e) {
//                System.err.println("Falha ao configurar tema via setDisplayTheme: " + e.getMessage());
//            }
//
//            try {
//                System.out.println("Tentando configurar o tema via setWallpaper (abordagem alternativa)...");
//                String resultWallpaper = themeApi.setWallpaper(imagePath);
//                System.out.println("Resultado setWallpaper: " + resultWallpaper);
//            } catch (Exception e) {
//                System.err.println("Falha ao configurar tema via setWallpaper: " + e.getMessage());
//            }
            
        } catch (Exception e) {
            System.err.println("Erro geral: " + e.getMessage());
            e.printStackTrace();
        }
    }
}