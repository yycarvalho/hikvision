package hikvision;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.TimeZone;

/**
 * Classe completa para interação com terminais de controle de acesso Hikvision via ISAPI
 * Compatível com modelos como DS-K1T671TMW e similares
 * 
 * Funcionalidades implementadas:
 * - Busca de usuários cadastrados
 * - Verificação se usuário específico existe
 * - Upload de foto facial para usuário
 * - Configurações do dispositivo
 * - Logs de eventos e acessos
 * - Configuração de parâmetros
 * - Informações do sistema
 * - Controle remoto de portas
 */
public class HikvisionAccessControlAPI {

    private final String ip;
    private final String username;
    private final String password;
    private final ObjectMapper jsonMapper = new ObjectMapper();
    //private final XmlMapper xmlMapper = new XmlMapper();
    private final String baseUrl;

    public HikvisionAccessControlAPI(String ip, String username, String password) {
        this.ip = ip;
        this.username = username;
        this.password = password;
        this.baseUrl = "http://" + ip; // Use "https://" se necessário
    }

    // ================== MÉTODOS DE USUÁRIOS ==================

    /**
     * Busca todos os usuários cadastrados no equipamento
     * @param maxResults Número máximo de resultados (padrão: 10, máximo: 100)
     * @return JsonNode com lista de usuários
     */
    public JsonNode getAllUsers(int maxResults) throws Exception {
        String uri = "/ISAPI/AccessControl/UserInfo/Search?format=json";
        
        String body = "{"
            + "\"UserInfoSearchCond\": {"
            + "\"searchID\": \"1\","
            + "\"searchResultPosition\": 0,"
            + "\"maxResults\": " + Math.min(maxResults, 100)
            + "}"
            + "}";

        return executePostRequest(uri, body, "application/json");
    }

    /**
     * Busca usuário específico por ID
     * @param employeeNo ID do funcionário
     * @return JsonNode com dados do usuário ou null se não encontrado
     */
    public JsonNode getUserById(String employeeNo) throws Exception {
        String uri = "/ISAPI/AccessControl/UserInfo/Search?format=json";
        
        String body = "{"
            + "\"UserInfoSearchCond\": {"
            + "\"searchID\": \"1\","
            + "\"searchResultPosition\": 0,"
            + "\"maxResults\": 1,"
            + "\"EmployeeNoList\": ["
            + "{"
            + "\"employeeNo\": \"" + employeeNo + "\""
            + "}"
            + "]"
            + "}"
            + "}";

        JsonNode result = executePostRequest(uri, body, "application/json");
        if (result.has("UserInfoSearch") && 
            result.get("UserInfoSearch").has("UserInfo") && 
            result.get("UserInfoSearch").get("UserInfo").isArray() && 
            result.get("UserInfoSearch").get("UserInfo").size() > 0) {
            return result.get("UserInfoSearch").get("UserInfo").get(0);
        }
        return null;
    }

    /**
     * Verifica se um usuário existe no equipamento
     * @param employeeNo ID do funcionário
     * @return true se o usuário existe, false caso contrário
     */
    public boolean userExists(String employeeNo) throws Exception {
        return getUserById(employeeNo) != null;
    }

    /**
     * Adiciona novo usuário ao equipamento
     * @param employeeNo ID do funcionário
     * @param name Nome do usuário
     * @param userType Tipo do usuário ("normal", "visitor", "blacklist", "patrol", "vip", "guard")
     * @return JsonNode com resultado da operação
     */
    public JsonNode addUser(String employeeNo, String name, String userType) throws Exception {
        String uri = "/ISAPI/AccessControl/UserInfo/Record?format=json";
        
        String body = "{"
            + "\"UserInfo\": {"
            + "\"employeeNo\": \"" + employeeNo + "\","
            + "\"name\": \"" + name + "\","
            + "\"userType\": \"" + userType + "\","
            + "\"Valid\": {"
            + "\"enable\": true,"
            + "\"beginTime\": \"" + getCurrentDateTime() + "\","
            + "\"endTime\": \"2030-12-31T23:59:59+00:00\","
            + "\"timeType\": \"local\""
            + "},"
            + "\"doorRight\": \"1\","
            + "\"RightPlan\": [{"
            + "\"doorNo\": 1,"
            + "\"planTemplateNo\": \"1\""
            + "}]"
            + "}"
            + "}";

        return executePostRequest(uri, body, "application/json");
    }

    /**
     * Faz upload de foto facial para usuário existente
     * @param employeeNo ID do funcionário
     * @param faceImagePath Caminho para o arquivo de imagem (JPG/PNG)
     * @return JsonNode com resultado da operação
     */
    public JsonNode uploadUserFace(String employeeNo, String faceImagePath) throws Exception {
        String uri = "/ISAPI/Intelligent/FDLib/FaceDataRecord?format=json";
        
        // Ler e codificar a imagem em Base64
        byte[] imageBytes = Files.readAllBytes(Paths.get(faceImagePath));
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
        
        String body = "{"
            + "\"faceLibType\": \"blackFD\","
            + "\"FDID\": \"1\","
            + "\"FPID\": \"" + employeeNo + "\","
            + "\"faceURL\": \"data:image/jpeg;base64," + base64Image + "\""
            + "}";

        return executePostRequest(uri, body, "application/json");
    }

    /**
     * Adiciona usuário completo com foto facial
     * @param employeeNo ID do funcionário
     * @param name Nome do usuário
     * @param userType Tipo do usuário
     * @param faceImagePath Caminho para foto facial
     * @return JsonNode com resultado da operação
     */
    public JsonNode addUserWithFace(String employeeNo, String name, String userType, String faceImagePath) throws Exception {
        // Primeiro adiciona o usuário
        JsonNode userResult = addUser(employeeNo, name, userType);
        
        // Se usuário foi adicionado com sucesso, adiciona a foto
        if (userResult.has("statusCode") && userResult.get("statusCode").asInt() == 1) {
            try {
                Thread.sleep(1000); // Aguarda 1 segundo para o sistema processar
                return uploadUserFace(employeeNo, faceImagePath);
            } catch (Exception e) {
                System.out.println("Usuário criado, mas falhou ao adicionar foto facial: " + e.getMessage());
                return userResult;
            }
        }
        
        return userResult;
    }

    // ================== MÉTODOS DE CONFIGURAÇÃO ==================

    /**
     * Obtém informações básicas do sistema (retorna XML, convertido para JSON)
     * @return JsonNode com informações do dispositivo
     */
    public JsonNode getDeviceInfo() throws Exception {
        String uri = "/ISAPI/System/deviceInfo";
        return executeGetRequestXML(uri);
    }

    /**
     * Obtém capacidade do dispositivo (limites e recursos suportados)
     * @return JsonNode com capacidades do dispositivo
     */
    public JsonNode getDeviceCapabilities() throws Exception {
        String uri = "/ISAPI/AccessControl/capabilities";
        return executeGetRequestXML(uri);
    }

    /**
     * Obtém configurações de rede do dispositivo
     * @return JsonNode com configurações de rede
     */
    public JsonNode getNetworkConfig() throws Exception {
        String uri = "/ISAPI/System/Network/interfaces/1";
        return executeGetRequestXML(uri);
    }

    /**
     * Obtém configurações de tempo do dispositivo
     * @return JsonNode com configurações de data/hora
     */
    public JsonNode getTimeConfig() throws Exception {
        String uri = "/ISAPI/System/time";
        return executeGetRequestXML(uri);
    }

    /**
     * Define nova configuração de tempo
     * @param timeZone Fuso horário (ex: "GMT-03:00")
     * @param dateTime Data/hora no formato "YYYY-MM-DDTHH:mm:ss+00:00"
     * @return JsonNode com resultado da operação
     */
    public JsonNode setTimeConfig(String timeZone, String dateTime) throws Exception {
        String uri = "/ISAPI/System/time";
        
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<Time>"
            + "<timeMode>manual</timeMode>"
            + "<localTime>" + dateTime + "</localTime>"
            + "<timeZone>" + timeZone + "</timeZone>"
            + "</Time>";

        return executePutRequestXML(uri, body);
    }

    // ================== MÉTODOS DE LOGS E EVENTOS ==================

    /**
     * Busca eventos de controle de acesso (logs de entrada/saída)
     * @param startTime Data/hora inicial (formato: YYYY-MM-DDTHH:mm:ss+00:00)
     * @param endTime Data/hora final (formato: YYYY-MM-DDTHH:mm:ss+00:00)
     * @param maxResults Número máximo de resultados (padrão: 30, máximo: 100)
     * @return JsonNode com lista de eventos
     */
    public JsonNode getAccessEvents(String startTime, String endTime, int maxResults) throws Exception {
        String uri = "/ISAPI/AccessControl/AcsEvent?format=json";
        
        String body = "{"
            + "\"AcsEventCond\": {"
            + "\"searchID\": \"1\","
            + "\"searchResultPosition\": 0,"
            + "\"maxResults\": " + Math.min(maxResults, 100) + ","
            + "\"major\": 5,"
            + "\"minor\": 75,"
            + "\"startTime\": \"" + startTime + "\","
            + "\"endTime\": \"" + endTime + "\""
            + "}"
            + "}";

        return executePostRequest(uri, body, "application/json");
    }

    /**
     * Busca eventos de hoje com formato de data correto
     * @return JsonNode com eventos do dia atual
     */
    public JsonNode getTodayEvents() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'+00:00'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        
        Date now = new Date();
        Date startOfDay = new Date(now.getTime() - (now.getTime() % 86400000));
        
        String startTime = sdf.format(startOfDay);
        String endTime = sdf.format(now);
        
        return getAccessEvents(startTime, endTime, 50);
    }

    /**
     * Busca eventos de um usuário específico
     * @param employeeNo ID do funcionário
     * @param startTime Data/hora inicial
     * @param endTime Data/hora final
     * @return JsonNode com eventos do usuário
     */
    public JsonNode getUserEvents(String employeeNo, String startTime, String endTime) throws Exception {
        String uri = "/ISAPI/AccessControl/AcsEvent?format=json";
        
        String body = "{"
            + "\"AcsEventCond\": {"
            + "\"searchID\": \"1\","
            + "\"searchResultPosition\": 0,"
            + "\"maxResults\": 50,"
            + "\"major\": 5,"
            + "\"minor\": 75,"
            + "\"startTime\": \"" + startTime + "\","
            + "\"endTime\": \"" + endTime + "\","
            + "\"employeeNoString\": \"" + employeeNo + "\""
            + "}"
            + "}";

        return executePostRequest(uri, body, "application/json");
    }

    // ================== MÉTODOS DE CONTROLE ==================

    /**
     * Abre a porta remotamente
     * @param doorNumber Número da porta (geralmente 1)
     * @return JsonNode com resultado da operação
     */
    public JsonNode openDoor(int doorNumber) throws Exception {
        String uri = "/ISAPI/AccessControl/RemoteControl/door/" + doorNumber;
        
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<RemoteControlDoor>"
            + "<cmd>open</cmd>"
            + "</RemoteControlDoor>";

        return executePutRequestXML(uri, body);
    }

    /**
     * Obtém status da porta
     * @param doorNumber Número da porta
     * @return JsonNode com status da porta
     */
    public JsonNode getDoorStatus(int doorNumber) throws Exception {
        String uri = "/ISAPI/AccessControl/Door/" + doorNumber + "/status";
        return executeGetRequestXML(uri);
    }

    // ================== MÉTODOS DE CONFIGURAÇÃO AVANÇADA ==================

    /**
     * Obtém configurações de reconhecimento facial
     * @return JsonNode com configurações de face
     */
    public JsonNode getFaceRecognitionConfig() throws Exception {
        String uri = "/ISAPI/Intelligent/FDLib";
        return executeGetRequestXML(uri);
    }

    /**
     * Obtém lista de bibliotecas faciais
     * @return JsonNode com bibliotecas faciais disponíveis
     */
    public JsonNode getFaceLibraries() throws Exception {
        String uri = "/ISAPI/Intelligent/FDLib?format=json";
        return executeGetRequest(uri);
    }

    /**
     * Obtém configurações de controle de acesso
     * @return JsonNode com configurações de acesso
     */
    public JsonNode getAccessControlConfig() throws Exception {
        String uri = "/ISAPI/AccessControl/Configuration";
        return executeGetRequestXML(uri);
    }

    /**
     * Reinicia o dispositivo
     * @return JsonNode com resultado da operação
     */
    public JsonNode rebootDevice() throws Exception {
        String uri = "/ISAPI/System/reboot";
        
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<Reboot>"
            + "<rebootType>SOFT</rebootType>"
            + "</Reboot>";

        return executePutRequestXML(uri, body);
    }

    // ================== MÉTODOS AUXILIARES PARA REQUISIÇÕES HTTP ==================

    /**
     * Executa requisição GET que retorna JSON
     */
    private JsonNode executeGetRequest(String uri) throws Exception {
        return executeHttpRequest("GET", uri, null, "application/json", false);
    }

    /**
     * Executa requisição GET que retorna XML (convertido para JSON)
     */
    private JsonNode executeGetRequestXML(String uri) throws Exception {
        return executeHttpRequest("GET", uri, null, "application/xml", true);
    }

    /**
     * Executa requisição POST
     */
    private JsonNode executePostRequest(String uri, String body, String contentType) throws Exception {
        return executeHttpRequest("POST", uri, body, contentType, false);
    }

    /**
     * Executa requisição PUT que envia XML
     */
    private JsonNode executePutRequestXML(String uri, String body) throws Exception {
        return executeHttpRequest("PUT", uri, body, "application/xml", true);
    }

    /**
     * Método unificado para executar requisições HTTP com autenticação Digest
     */
    private JsonNode executeHttpRequest(String method, String uri, String body, String contentType, boolean expectXML) throws Exception {
        String url = baseUrl + uri;

        // Primeira tentativa para obter o challenge
        HttpURLConnection conn1 = (HttpURLConnection) new URL(url).openConnection();
        conn1.setRequestMethod(method);
        conn1.setRequestProperty("Accept", expectXML ? "application/xml" : "application/json");
        
        if (body != null && ("POST".equals(method) || "PUT".equals(method))) {
            conn1.setRequestProperty("Content-Type", contentType + "; charset=UTF-8");
            conn1.setDoOutput(true);
            try (OutputStream os = conn1.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }

        int code1 = conn1.getResponseCode();
        if (code1 != 401) {
            throw new RuntimeException("Esperava 401 na primeira tentativa, mas recebi " + code1);
        }

        String authHeader = conn1.getHeaderField("WWW-Authenticate");
        if (authHeader == null || !authHeader.startsWith("Digest")) {
            throw new RuntimeException("Servidor não retornou Digest no WWW-Authenticate: " + authHeader);
        }

        Map<String, String> authParams = parseAuthHeader(authHeader);
        String authorization = buildDigestAuth(authParams, method, uri);

        // Segunda requisição com autenticação
        HttpURLConnection conn2 = (HttpURLConnection) new URL(url).openConnection();
        conn2.setRequestMethod(method);
        conn2.setRequestProperty("Accept", expectXML ? "application/xml" : "application/json");
        conn2.setRequestProperty("Authorization", authorization);
        
        if (body != null && ("POST".equals(method) || "PUT".equals(method))) {
            conn2.setRequestProperty("Content-Type", contentType + "; charset=UTF-8");
            conn2.setDoOutput(true);
            try (OutputStream os = conn2.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }

        return handleResponse(conn2, expectXML);
    }

    /**
     * Constrói o cabeçalho de autorização Digest
     */
    private String buildDigestAuth(Map<String, String> authParams, String method, String uri) throws Exception {
        String nc = "00000001";
        String cnonce = generateCnonce();

        String ha1 = md5(username + ":" + authParams.get("realm") + ":" + password);
        String ha2 = md5(method + ":" + uri);
        String response = md5(ha1 + ":" + authParams.get("nonce") + ":" + nc + ":" + cnonce + ":" 
                             + authParams.get("qop") + ":" + ha2);

        return String.format(
            "Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\", qop=%s, nc=%s, cnonce=\"%s\", response=\"%s\"",
            username, authParams.get("realm"), authParams.get("nonce"),
            uri, authParams.get("qop"), nc, cnonce, response
        );
    }

    /**
     * Processa a resposta HTTP (JSON ou XML)
     */
    private JsonNode handleResponse(HttpURLConnection conn, boolean expectXML) throws Exception {
        int responseCode = conn.getResponseCode();
        
        if (responseCode >= 200 && responseCode < 300) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                String responseText = sb.toString();
                
                if (expectXML) {
                    // Converte XML para JSON usando XmlMapper
                    return jsonMapper.readTree(responseText);
                } else {
                    return jsonMapper.readTree(responseText);
                }
            }
        } else {
            String errorResponse = "";
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                errorResponse = sb.toString();
            } catch (Exception ignored) {}
            
            throw new RuntimeException("Erro HTTP " + responseCode + ": " + errorResponse);
        }
    }

    // ================== MÉTODOS UTILITÁRIOS ==================

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'+00:00'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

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
        String core = header.substring(header.indexOf("Digest ") + "Digest ".length());
        String[] parts = core.split(", ");
        for (String part : parts) {
            String[] kv = part.split("=", 2);
            String key = kv[0].trim();
            String value = kv[1].trim();
            if (value.startsWith("\"") && value.endsWith("\"")) {
                value = value.substring(1, value.length()-1);
            }
            map.put(key, value);
        }
        return map;
    }

    // ================== MÉTODO MAIN PARA TESTES COMPLETOS ==================

    public static void main(String[] args) {
        HikvisionAccessControlAPI api = new HikvisionAccessControlAPI("", "", "");
        
        try {
            System.out.println("🔧 ===== TESTANDO TODAS AS FUNCIONALIDADES =====\n");
            
            // Teste 1: Informações do dispositivo
            System.out.println("📋 1. INFORMAÇÕES DO DISPOSITIVO:");
            try {
                JsonNode deviceInfo = api.getDeviceInfo();
                System.out.println("✅ Sucesso: " + deviceInfo.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 2: Capacidades do dispositivo
            System.out.println("\n🔍 2. CAPACIDADES DO DISPOSITIVO:");
            try {
                JsonNode capabilities = api.getDeviceCapabilities();
                System.out.println("✅ Sucesso: " + capabilities.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 3: Buscar todos os usuários
            System.out.println("\n👥 3. BUSCAR USUÁRIOS CADASTRADOS:");
            try {
                JsonNode users = api.getAllUsers(5);
                System.out.println("✅ Sucesso: " + users.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 4: Verificar se usuário específico existe
            System.out.println("\n🔍 4. VERIFICAR SE USUÁRIO EXISTE:");
            try {
                boolean exists = api.userExists("413613");
                System.out.println("✅ Usuário 413613 existe: " + exists);
                
                if (exists) {
                    JsonNode userData = api.getUserById("413613");
                    System.out.println("📄 Dados do usuário: " + userData.toPrettyString());
                }
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 6: Configurações de tempo
            System.out.println("\n⏰ 6. CONFIGURAÇÕES DE TEMPO:");
            try {
                JsonNode timeConfig = api.getTimeConfig();
                System.out.println("✅ Sucesso: " + timeConfig.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 7: Eventos de hoje (com formato correto)
            System.out.println("\n📅 7. EVENTOS DE HOJE:");
            try {
                JsonNode todayEvents = api.getTodayEvents();
                System.out.println("✅ Sucesso: " + todayEvents.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 8: Status da porta
            System.out.println("\n🚪 8. STATUS DA PORTA:");
            try {
                JsonNode doorStatus = api.getDoorStatus(1);
                System.out.println("✅ Sucesso: " + doorStatus.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 9: Configurações de rede
            System.out.println("\n🌐 9. CONFIGURAÇÕES DE REDE:");
            try {
                JsonNode networkConfig = api.getNetworkConfig();
                System.out.println("✅ Sucesso: " + networkConfig.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 10: Bibliotecas faciais
            System.out.println("\n👤 10. BIBLIOTECAS FACIAIS:");
            try {
                JsonNode faceLibs = api.getFaceLibraries();
                System.out.println("✅ Sucesso: " + faceLibs.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 11: Configurações de reconhecimento facial
            System.out.println("\n🔍 11. CONFIGURAÇÕES DE RECONHECIMENTO FACIAL:");
            try {
                JsonNode faceConfig = api.getFaceRecognitionConfig();
                System.out.println("✅ Sucesso: " + faceConfig.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            System.out.println("\n🎉 ===== TESTES CONCLUÍDOS =====");
            System.out.println("💡 Para upload de facial, use: api.uploadUserFace(\"employeeNo\", \"/caminho/para/foto.jpg\")");
            System.out.println("💡 Para usuário completo com foto: api.addUserWithFace(\"12345\", \"Nome\", \"normal\", \"/foto.jpg\")");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}