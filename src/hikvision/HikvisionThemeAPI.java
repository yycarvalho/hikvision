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

/**
 * API para gerenciamento de temas e configurações de interface do terminal Hikvision DS-K1T671TMW
 * 
 * Esta classe fornece métodos para:
 * - Configurar background/wallpaper do terminal
 * - Gerenciar temas de interface
 * - Configurar overlays e elementos visuais
 * - Obter informações do dispositivo
 */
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

    // ==================== MÉTODOS PRINCIPAIS PARA TEMA ====================

    /**
     * Configura o background/wallpaper do terminal
     * @param imagePath Caminho para o arquivo de imagem
     * @return Resposta do dispositivo
     */
    public String setTerminalBackground(String imagePath) throws Exception {
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            throw new FileNotFoundException("Arquivo de imagem não encontrado: " + imagePath);
        }

        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
        String fileName = Paths.get(imagePath).getFileName().toString();
        String contentType = determineContentType(fileName);

        // Endpoint específico para terminais de reconhecimento facial
        String endpoint = "/ISAPI/AccessControl/UserInterface/Background";
        
        return uploadImageToEndpoint(endpoint, imageBytes, fileName, contentType);
    }

    /**
     * Configura o tema de interface do terminal
     * @param themeConfig Configuração do tema em XML
     * @return Resposta do dispositivo
     */
    public String setTerminalTheme(String themeConfig) throws Exception {
        String endpoint = "/ISAPI/AccessControl/UserInterface/Theme";
        return executePutRequest(endpoint, themeConfig, "application/xml");
    }

    /**
     * Configura overlay de imagem no display
     * @param imagePath Caminho para o arquivo de imagem
     * @param channelId ID do canal (geralmente 1)
     * @return Resposta do dispositivo
     */
    public String setDisplayOverlay(String imagePath, String channelId) throws Exception {
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            throw new FileNotFoundException("Arquivo de imagem não encontrado: " + imagePath);
        }

        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
        String fileName = Paths.get(imagePath).getFileName().toString();
        String contentType = determineContentType(fileName);

        // Primeiro fazer upload da imagem
        String uploadEndpoint = "/ISAPI/ContentMgmt/upload";
        String uploadResult = uploadImageToEndpoint(uploadEndpoint, imageBytes, fileName, contentType);
        
        // Depois configurar o overlay
        String overlayEndpoint = "/ISAPI/System/Video/inputs/channels/" + channelId + "/overlays";
        String xmlConfig = buildOverlayConfig(channelId, fileName);
        
        return executePutRequest(overlayEndpoint, xmlConfig, "application/xml");
    }

    /**
     * Configura wallpaper específico para interface de usuário
     * @param imagePath Caminho para o arquivo de imagem
     * @return Resposta do dispositivo
     */
    public String setUserInterfaceWallpaper(String imagePath) throws Exception {
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            throw new FileNotFoundException("Arquivo de imagem não encontrado: " + imagePath);
        }

        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
        String fileName = Paths.get(imagePath).getFileName().toString();
        String contentType = determineContentType(fileName);

        String endpoint = "/ISAPI/AccessControl/UserInterface/Wallpaper";
        return uploadImageToEndpoint(endpoint, imageBytes, fileName, contentType);
    }

    // ==================== MÉTODOS DE INFORMAÇÃO ====================

    /**
     * Obtém informações do dispositivo
     * @return Informações do dispositivo em XML
     */
    public String getDeviceInfo() throws Exception {
        String endpoint = "/ISAPI/System/deviceInfo";
        return executeGetRequest(endpoint);
    }

    /**
     * Obtém capacidades do dispositivo
     * @return Capacidades do dispositivo em XML
     */
    public String getDeviceCapabilities() throws Exception {
        String endpoint = "/ISAPI/System/capabilities";
        return executeGetRequest(endpoint);
    }

    /**
     * Obtém configuração atual do tema
     * @return Configuração atual do tema
     */
    public String getCurrentThemeConfig() throws Exception {
        String endpoint = "/ISAPI/AccessControl/UserInterface/Theme";
        return executeGetRequest(endpoint);
    }

    /**
     * Obtém configuração atual do background
     * @return Configuração atual do background
     */
    public String getCurrentBackgroundConfig() throws Exception {
        String endpoint = "/ISAPI/AccessControl/UserInterface/Background";
        return executeGetRequest(endpoint);
    }

    /**
     * Lista todos os canais de vídeo disponíveis
     * @return Lista de canais em XML
     */
    public String getVideoChannels() throws Exception {
        String endpoint = "/ISAPI/System/Video/inputs/channels";
        return executeGetRequest(endpoint);
    }

    /**
     * Obtém configuração de overlay de um canal específico
     * @param channelId ID do canal
     * @return Configuração do overlay
     */
    public String getChannelOverlay(String channelId) throws Exception {
        String endpoint = "/ISAPI/System/Video/inputs/channels/" + channelId + "/overlays";
        return executeGetRequest(endpoint);
    }

    // ==================== MÉTODOS AUXILIARES ====================

    /**
     * Faz upload de imagem para um endpoint específico
     */
    private String uploadImageToEndpoint(String endpoint, byte[] imageBytes, String fileName, String contentType) throws Exception {
        String boundary = "----HikvisionBoundary" + System.currentTimeMillis();
        String CRLF = "\r\n";
        
        StringBuilder bodyPrefix = new StringBuilder();
        bodyPrefix.append("--").append(boundary).append(CRLF);
        bodyPrefix.append("Content-Disposition: form-data; name=\"file\"; filename=\"")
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

    /**
     * Constrói configuração XML para overlay
     */
    private String buildOverlayConfig(String channelId, String fileName) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<VideoOverlay version=\"2.0\" xmlns=\"http://www.hikvision.com/ver20/XMLSchema\">\n" +
                "    <id>" + channelId + "</id>\n" +
                "    <enabled>true</enabled>\n" +
                "    <ImageOverlay>\n" +
                "        <enabled>true</enabled>\n" +
                "        <imagePath>" + fileName + "</imagePath>\n" +
                "        <displayText></displayText>\n" +
                "    </ImageOverlay>\n" +
                "</VideoOverlay>";
    }

    /**
     * Determina o tipo de conteúdo baseado na extensão do arquivo
     */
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

    /**
     * Verifica se a resposta indica sucesso
     */
    private boolean isSuccessResponse(String response) {
        if (response == null) return false;
        
        boolean hasError = response.contains("notSupport") || 
                          response.contains("Invalid Operation") ||
                          response.contains("invalidID") ||
                          response.contains("<statusCode>4</statusCode>") ||
                          response.contains("errorCode");
        
        return !hasError;
    }

    // ==================== MÉTODOS HTTP ====================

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

    // ==================== MÉTODOS DE AUTENTICAÇÃO ====================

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

    // ==================== MÉTODO DE EXEMPLO ====================

    public static void main(String[] args) {
        try {
            // Configurar conexão com o dispositivo
            HikvisionThemeAPI themeApi = new HikvisionThemeAPI("192.168.1.100", "admin", "password123");
            
            // Exemplo 1: Configurar background do terminal
            String imagePath = "/path/to/your/image.jpg";
            String result = themeApi.setTerminalBackground(imagePath);
            System.out.println("Resultado do background: " + result);
            
            // Exemplo 2: Obter informações do dispositivo
            String deviceInfo = themeApi.getDeviceInfo();
            System.out.println("Informações do dispositivo: " + deviceInfo);
            
            // Exemplo 3: Configurar overlay no display
            String overlayResult = themeApi.setDisplayOverlay(imagePath, "1");
            System.out.println("Resultado do overlay: " + overlayResult);
            
        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
            e.printStackTrace();
        }
    }
}