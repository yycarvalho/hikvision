package hikvision;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.BufferedReader;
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

public class HikvisionWorkingThemeAPI {

    private final String ip;
    private final String username;
    private final String password;
    private final String baseUrl;
    private final DocumentBuilderFactory docBuilderFactory;

    public HikvisionWorkingThemeAPI(String ip, String username, String password) {
        this.ip = ip;
        this.username = username;
        this.password = password;
        this.baseUrl = "http://" + ip;
        this.docBuilderFactory = DocumentBuilderFactory.newInstance();
    }

    /**
     * 1. Obter e analisar capacidades do dispositivo
     */
    public String getAndAnalyzeCapabilities() throws Exception {
        String uri = "/ISAPI/System/capabilities";
        String response = executeGetRequest(uri);
        
        System.out.println("=== CAPACIDADES DO DISPOSITIVO ===");
        System.out.println(response);
        
        // Analisar XML para buscar recursos relacionados a display/tema
        try {
            DocumentBuilder db = docBuilderFactory.newDocumentBuilder();
            Document doc = db.parse(new InputSource(new StringReader(response)));
            
            // Procurar por elementos relacionados a display, overlay, theme
            NodeList allNodes = doc.getElementsByTagName("*");
            System.out.println("\n=== RECURSOS RELACIONADOS A DISPLAY/TEMA ===");
            
            for (int i = 0; i < allNodes.getLength(); i++) {
                Element element = (Element) allNodes.item(i);
                String nodeName = element.getNodeName().toLowerCase();
                
                if (nodeName.contains("display") || nodeName.contains("overlay") || 
                    nodeName.contains("theme") || nodeName.contains("image") ||
                    nodeName.contains("picture") || nodeName.contains("osd")) {
                    
                    System.out.println("- " + element.getNodeName() + ": " + element.getTextContent());
                }
            }
            
        } catch (Exception e) {
            System.out.println("Erro ao analisar XML: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 2. Obter informações detalhadas do dispositivo
     */
    public String getDeviceInfo() throws Exception {
        String uri = "/ISAPI/System/deviceInfo";
        String response = executeGetRequest(uri);
        
        System.out.println("=== INFORMAÇÕES DO DISPOSITIVO ===");
        
        try {
            DocumentBuilder db = docBuilderFactory.newDocumentBuilder();
            Document doc = db.parse(new InputSource(new StringReader(response)));
            
            // Extrair informações importantes
            String[] importantFields = {"deviceName", "model", "serialNumber", 
                                      "firmwareVersion", "deviceType"};
            
            for (String field : importantFields) {
                NodeList nodes = doc.getElementsByTagName(field);
                if (nodes.getLength() > 0) {
                    System.out.println(field + ": " + nodes.item(0).getTextContent());
                }
            }
            
        } catch (Exception e) {
            System.out.println("Erro ao analisar device info: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 3. Analisar capacidades de controle de acesso
     */
    public String getAccessControlCapabilities() throws Exception {
        String uri = "/ISAPI/AccessControl/capabilities";
        String response = executeGetRequest(uri);
        
        System.out.println("=== CAPACIDADES DE CONTROLE DE ACESSO ===");
        
        try {
            DocumentBuilder db = docBuilderFactory.newDocumentBuilder();
            Document doc = db.parse(new InputSource(new StringReader(response)));
            
            // Procurar por recursos de interface/display
            NodeList allNodes = doc.getElementsByTagName("*");
            
            for (int i = 0; i < allNodes.getLength(); i++) {
                Element element = (Element) allNodes.item(i);
                String nodeName = element.getNodeName().toLowerCase();
                String content = element.getTextContent().trim();
                
                if ((nodeName.contains("ui") || nodeName.contains("interface") || 
                     nodeName.contains("display") || nodeName.contains("screen") ||
                     nodeName.contains("theme") || nodeName.contains("background")) && 
                     !content.isEmpty()) {
                    
                    System.out.println("- " + element.getNodeName() + ": " + content);
                }
            }
            
        } catch (Exception e) {
            System.out.println("Erro ao analisar access control: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 4. Analisar configurações do canal de vídeo
     */
    public String getVideoChannelInfo() throws Exception {
        String uri = "/ISAPI/System/Video/inputs/channels/1";
        String response = executeGetRequest(uri);
        
        System.out.println("=== CONFIGURAÇÕES DO CANAL DE VÍDEO ===");
        System.out.println(response);
        
        return response;
    }

    /**
     * 5. Analisar configurações de imagem
     */
    public String getImageChannelInfo() throws Exception {
        String uri = "/ISAPI/Image/channels/1";
        String response = executeGetRequest(uri);
        
        System.out.println("=== CONFIGURAÇÕES DE IMAGEM ===");
        System.out.println(response);
        
        return response;
    }

    /**
     * 6. Tentar configurar overlay/texto no canal de vídeo (se suportado)
     */
    public String attemptVideoOverlay(String text) throws Exception {
        String uri = "/ISAPI/System/Video/inputs/channels/1";
        
        // Primeiro, obter configuração atual
        String currentConfig = executeGetRequest(uri);
        System.out.println("Configuração atual do canal:");
        System.out.println(currentConfig);
        
        // Tentar adicionar overlay de texto
        String xmlBody = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<VideoInputChannel version=\"2.0\" xmlns=\"http://www.isapi.org/ver20/XMLSchema\">\n" +
                "    <id>1</id>\n" +
                "    <inputPort>1</inputPort>\n" +
                "    <name>Camera 01</name>\n" +
                "    <videoFormat>PAL</videoFormat>\n" +
                "    <enabled>true</enabled>\n" +
                "    <OSDList>\n" +
                "        <OSD>\n" +
                "            <id>1</id>\n" +
                "            <enabled>true</enabled>\n" +
                "            <type>text</type>\n" +
                "            <displayText>" + text + "</displayText>\n" +
                "            <positionX>100</positionX>\n" +
                "            <positionY>100</positionY>\n" +
                "            <fontSize>32</fontSize>\n" +
                "            <fontColor>white</fontColor>\n" +
                "        </OSD>\n" +
                "    </OSDList>\n" +
                "</VideoInputChannel>";
        
        try {
            return executePutRequest(uri, xmlBody, "application/xml");
        } catch (Exception e) {
            System.out.println("Falha ao configurar overlay: " + e.getMessage());
            return "FAILED: " + e.getMessage();
        }
    }

    /**
     * 7. Tentar configurar imagem de fundo usando configurações de imagem
     */
    public String attemptImageBackground(String imagePath) throws Exception {
        String uri = "/ISAPI/Image/channels/1";
        
        // Primeiro, obter configuração atual
        String currentConfig = executeGetRequest(uri);
        System.out.println("Configuração atual de imagem:");
        System.out.println(currentConfig);
        
        // Ler imagem e converter para base64
        byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
        
        // Tentar configurar como background
        String xmlBody = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<ImageChannel>\n" +
                "    <id>1</id>\n" +
                "    <enabled>true</enabled>\n" +
                "    <backgroundImage>" + base64Image + "</backgroundImage>\n" +
                "</ImageChannel>";
        
        try {
            return executePutRequest(uri, xmlBody, "application/xml");
        } catch (Exception e) {
            System.out.println("Falha ao configurar background: " + e.getMessage());
            return "FAILED: " + e.getMessage();
        }
    }

    /**
     * 8. Buscar outros endpoints possíveis baseados nas capacidades
     */
    public void discoverAdditionalEndpoints() {
        System.out.println("=== BUSCANDO ENDPOINTS ADICIONAIS ===");
        
        // Endpoints adicionais baseados no que descobrimos
        String[] additionalEndpoints = {
            "/ISAPI/System/OSD/channels/1",
            "/ISAPI/System/OSD/channels/1/overlays",
            "/ISAPI/System/Network/interfaces",
            "/ISAPI/System/capabilities/OSD",
            "/ISAPI/System/capabilities/Display",
            "/ISAPI/AccessControl/AcsWorkStation",
            "/ISAPI/AccessControl/PersonInfo",
            "/ISAPI/AccessControl/PersonInfo/capabilities",
            "/ISAPI/Image/channels/1/overlays",
            "/ISAPI/Image/channels/1/OSD",
            "/ISAPI/ContentMgmt",
            "/ISAPI/Event/triggers",
            "/ISAPI/System/Video/inputs/channels/1/streamingChannels"
        };
        
        for (String endpoint : additionalEndpoints) {
            try {
                String response = executeGetRequest(endpoint);
                if (response != null && !response.contains("404") && !response.contains("Not Found")) {
                    System.out.println("✅ ENCONTRADO: " + endpoint);
                    System.out.println("   Resposta: " + truncateResponse(response, 100));
                }
            } catch (Exception e) {
                System.out.println("❌ " + endpoint + " - " + e.getMessage());
            }
        }
    }

    // --- Métodos HTTP auxiliares ---

    private String executeGetRequest(String uri) throws Exception {
        return executeHttpRequest("GET", uri, null, "application/xml");
    }

    private String executePutRequest(String uri, String body, String contentType) throws Exception {
        return executeHttpRequest("PUT", uri, body, contentType);
    }

    private String executeHttpRequest(String method, String uri, String body, String contentType) throws Exception {
        String url = baseUrl + uri;
        
        // Primeira tentativa para obter challenge de autenticação
        HttpURLConnection conn1 = (HttpURLConnection) new URL(url).openConnection();
        conn1.setRequestMethod(method);
        conn1.setRequestProperty("Accept", "application/xml, text/xml, */*");
        
        if (body != null && (method.equals("POST") || method.equals("PUT"))) {
            conn1.setRequestProperty("Content-Type", contentType);
            conn1.setDoOutput(true);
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
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }
            
            return readResponse(conn2);
        } else {
            // Se não precisar de auth ou já tiver sido autorizado
            if (body != null && (method.equals("POST") || method.equals("PUT"))) {
                try (OutputStream os = conn1.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }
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
            
            return sb.toString().trim();
        }
    }

    private String truncateResponse(String response, int maxLength) {
        if (response == null) return "null";
        if (response.length() <= maxLength) return response.replaceAll("\n", " ");
        return response.substring(0, maxLength).replaceAll("\n", " ") + "...";
    }

    // --- Métodos de autenticação (mantidos) ---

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

    // --- Método principal ---

    public static void main(String[] args) {
        try {
            HikvisionWorkingThemeAPI api = new HikvisionWorkingThemeAPI("", "", "");
            
            System.out.println("=== ANÁLISE COMPLETA DO DISPOSITIVO HIKVISION ===\n");
            
            // 1. Analisar capacidades
            api.getAndAnalyzeCapabilities();
            Thread.sleep(1000);
            
            // 2. Informações do dispositivo
            api.getDeviceInfo();
            Thread.sleep(1000);
            
            // 3. Capacidades de controle de acesso
            api.getAccessControlCapabilities();
            Thread.sleep(1000);
            
            // 4. Canal de vídeo
            api.getVideoChannelInfo();
            Thread.sleep(1000);
            
            // 5. Canal de imagem
            api.getImageChannelInfo();
            Thread.sleep(1000);
            
            // 6. Buscar endpoints adicionais
            api.discoverAdditionalEndpoints();
            
            // 7. Tentar configurar overlay de texto (teste)
            //System.out.println("\n=== TENTANDO CONFIGURAR OVERLAY DE TEXTO ===");
            //String overlayResult = api.attemptVideoOverlay("TESTE - CBV");
            //System.out.println("Resultado overlay: " + overlayResult);
            
            // 8. Tentar configurar imagem de fundo (descomente se quiser testar)
            
            System.out.println("\n=== TENTANDO CONFIGURAR IMAGEM DE FUNDO ===");
            String bgResult = api.attemptImageBackground("C:/Users/victor.carvalho/Downloads/Leitor CBV/Dia Mundial da Limpeza.jpg");
            System.out.println("Resultado background: " + bgResult);
            
            
        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
            e.printStackTrace();
        }
    }
}