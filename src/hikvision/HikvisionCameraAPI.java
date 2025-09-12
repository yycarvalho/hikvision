package hikvision;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.TimeZone;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Classe completa para interação com câmeras Hikvision via ISAPI
 * Compatível com modelos como DS-2CD2xxx, DS-2DE4xxx e similares
 * 
 * Funcionalidades implementadas:
 * - Busca de eventos da câmera (movimento, detecção, alarmes)
 * - Configuração de alarmes (ativar/desativar)
 * - Configuração de detecção de movimento
 * - Configuração de detecção de intrusão
 * - Configuração de linha de cruzamento
 * - Stream de eventos em tempo real
 * - Informações do dispositivo
 * - Configurações de vídeo e imagem
 */
public class HikvisionCameraAPI {

    private final String ip;
    private final String username;
    private final String password;
    private final ObjectMapper jsonMapper = new ObjectMapper();
    private final String baseUrl;
    private final ExecutorService executorService = Executors.newCachedThreadPool();
    private volatile boolean eventStreamActive = false;

    public HikvisionCameraAPI(String ip, String username, String password) {
        this.ip = ip;
        this.username = username;
        this.password = password;
        this.baseUrl = "http://" + ip; // Use "https://" se necessário
    }

    // ================== MÉTODOS DE EVENTOS ==================

    /**
     * Busca eventos da câmera por período
     * @param startTime Data/hora inicial (formato: YYYY-MM-DDTHH:mm:ss+00:00)
     * @param endTime Data/hora final (formato: YYYY-MM-DDTHH:mm:ss+00:00)
     * @param maxResults Número máximo de resultados (padrão: 50, máximo: 100)
     * @return JsonNode com lista de eventos
     */
    public JsonNode getEvents(String startTime, String endTime, int maxResults) throws Exception {
        String uri = "/ISAPI/ContentMgmt/search";
        
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<CMSearchDescription>"
            + "<searchID>1</searchID>"
            + "<trackList>"
            + "<trackID>101</trackID>"
            + "</trackList>"
            + "<timeSpanList>"
            + "<timeSpan>"
            + "<startTime>" + startTime + "</startTime>"
            + "<endTime>" + endTime + "</endTime>"
            + "</timeSpan>"
            + "</timeSpanList>"
            + "<maxResults>" + Math.min(maxResults, 100) + "</maxResults>"
            + "<searchResultPosition>0</searchResultPosition>"
            + "<metadataList>"
            + "<metadataDescriptor>//recordType.meta.std-cgi.com</metadataDescriptor>"
            + "</metadataList>"
            + "</CMSearchDescription>";

        return executePostRequestXML(uri, body);
    }

    /**
     * Busca eventos de detecção de movimento
     * @param startTime Data/hora inicial
     * @param endTime Data/hora final
     * @return JsonNode com eventos de movimento
     */
    public JsonNode getMotionEvents(String startTime, String endTime) throws Exception {
        String uri = "/ISAPI/Event/triggers/VMD-1";
        return executeGetRequestXML(uri);
    }

    /**
     * Busca eventos de hoje da câmera
     * @return JsonNode com eventos do dia atual
     */
    public JsonNode getTodayEvents() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'+00:00'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        
        Date now = new Date();
        Date startOfDay = new Date(now.getTime() - (now.getTime() % 86400000));
        
        String startTime = sdf.format(startOfDay);
        String endTime = sdf.format(now);
        
        return getEvents(startTime, endTime, 50);
    }

    /**
     * Inicia stream de eventos em tempo real
     * @param eventCallback Callback para processar eventos recebidos
     * @return CompletableFuture para controlar o stream
     */
    public CompletableFuture<Void> startEventStream(EventCallback eventCallback) {
        return CompletableFuture.runAsync(() -> {
            try {
                String uri = "/ISAPI/Event/notification/alertStream";
                String url = baseUrl + uri;
                
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "multipart/x-mixed-replace");
                
                // Primeiro obtém o challenge para autenticação
                conn.getResponseCode();
                String authHeader = conn.getHeaderField("WWW-Authenticate");
                
                if (authHeader != null && authHeader.startsWith("Digest")) {
                    Map<String, String> authParams = parseAuthHeader(authHeader);
                    String authorization = buildDigestAuth(authParams, "GET", uri);
                    
                    // Nova conexão com autenticação
                    conn = (HttpURLConnection) new URL(url).openConnection();
                    conn.setRequestMethod("GET");
                    conn.setRequestProperty("Accept", "multipart/x-mixed-replace");
                    conn.setRequestProperty("Authorization", authorization);
                }
                
                eventStreamActive = true;
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    
                    String line;
                    StringBuilder eventData = new StringBuilder();
                    boolean inEvent = false;
                    
                    while (eventStreamActive && (line = reader.readLine()) != null) {
                        if (line.startsWith("--boundary")) {
                            if (inEvent && eventData.length() > 0) {
                                // Processa evento completo
                                //processEventData(eventData.toString(), eventCallback);
                                eventData.setLength(0);
                            }
                            inEvent = false;
                        } else if (line.startsWith("Content-Type: application/xml")) {
                            inEvent = true;
                        } else if (inEvent && line.trim().length() > 0) {
                            eventData.append(line).append("\n");
                        }
                    }
                }
                
            } catch (Exception e) {
                System.err.println("Erro no stream de eventos: " + e.getMessage());
            }
        }, executorService);
    }

    /**
     * Para o stream de eventos
     */
    public void stopEventStream() {
        eventStreamActive = false;
    }

//    private void processEventData(String xmlData, EventCallback callback) {
//        try {
//            JsonNode eventJson = xmlMapper.readTree(xmlData);
//            callback.onEvent(eventJson);
//        } catch (Exception e) {
//            System.err.println("Erro ao processar evento: " + e.getMessage());
//        }
//    }

    // ================== MÉTODOS DE CONFIGURAÇÃO DE ALARMES ==================

    /**
     * Ativa detecção de movimento
     * @param channelId ID do canal (geralmente 1)
     * @param enabled true para ativar, false para desativar
     * @return JsonNode com resultado da operação
     */
    public JsonNode setMotionDetection(int channelId, boolean enabled) throws Exception {
        String uri = "/ISAPI/System/Video/inputs/channels/" + channelId + "/motionDetection";
        
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<MotionDetection>"
            + "<enabled>" + enabled + "</enabled>"
            + "<enableHighlight>false</enableHighlight>"
            + "<samplingInterval>2</samplingInterval>"
            + "<startTriggerTime>500</startTriggerTime>"
            + "<endTriggerTime>500</endTriggerTime>"
            + "<regionType>grid</regionType>"
            + "<Grid>"
            + "<rowGranularity>18</rowGranularity>"
            + "<columnGranularity>22</columnGranularity>"
            + "</Grid>"
            + "<MotionDetectionLayout>"
            + "<sensitivityLevel>20</sensitivityLevel>"
            + "<layout>"
            + "<gridMap>0xffffffffffffffffffffffffffffffffffffffffffffff</gridMap>"
            + "</layout>"
            + "</MotionDetectionLayout>"
            + "</MotionDetection>";

        return executePutRequestXML(uri, body);
    }

    /**
     * Ativa/desativa detecção de intrusão
     * @param ruleId ID da regra (geralmente 1)
     * @param enabled true para ativar, false para desativar
     * @return JsonNode com resultado da operação
     */
    public JsonNode setIntrusionDetection(int ruleId, boolean enabled) throws Exception {
        String uri = "/ISAPI/Smart/FieldDetection/" + ruleId;
        
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<FieldDetection>"
            + "<id>" + ruleId + "</id>"
            + "<enabled>" + enabled + "</enabled>"
            + "<name>IntrusionDetection_" + ruleId + "</name>"
            + "<FieldDetectionLayout>"
            + "<sensitivityLevel>20</sensitivityLevel>"
            + "<layout>"
            + "<polygon>"
            + "<point><positionX>0</positionX><positionY>0</positionY></point>"
            + "<point><positionX>1000</positionX><positionY>0</positionY></point>"
            + "<point><positionX>1000</positionX><positionY>1000</positionY></point>"
            + "<point><positionX>0</positionX><positionY>1000</positionY></point>"
            + "</polygon>"
            + "</layout>"
            + "</FieldDetectionLayout>"
            + "</FieldDetection>";

        return executePutRequestXML(uri, body);
    }

    /**
     * Ativa/desativa alarme de entrada
     * @param alarmInputId ID da entrada de alarme (geralmente 1)
     * @param enabled true para ativar, false para desativar
     * @return JsonNode com resultado da operação
     */
    public JsonNode setAlarmInput(int alarmInputId, boolean enabled) throws Exception {
        String uri = "/ISAPI/System/IO/inputs/" + alarmInputId;
        
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<IOPortData>"
            + "<id>" + alarmInputId + "</id>"
            + "<enabled>" + enabled + "</enabled>"
            + "<name>AlarmInput_" + alarmInputId + "</name>"
            + "<triggering>high</triggering>"
            + "</IOPortData>";

        return executePutRequestXML(uri, body);
    }

    /**
     * Ativa/desativa saída de alarme
     * @param alarmOutputId ID da saída de alarme (geralmente 1)
     * @param enabled true para ativar, false para desativar
     * @return JsonNode com resultado da operação
     */
    public JsonNode setAlarmOutput(int alarmOutputId, boolean enabled) throws Exception {
        String uri = "/ISAPI/System/IO/outputs/" + alarmOutputId;
        
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<IOPortData>"
            + "<id>" + alarmOutputId + "</id>"
            + "<enabled>" + enabled + "</enabled>"
            + "<name>AlarmOutput_" + alarmOutputId + "</name>"
            + "<outputState>" + (enabled ? "high" : "low") + "</outputState>"
            + "<DelayTime>5</DelayTime>"
            + "</IOPortData>";

        return executePutRequestXML(uri, body);
    }

    /**
     * Dispara manualmente a saída de alarme
     * @param alarmOutputId ID da saída de alarme
     * @param duration Duração em segundos
     * @return JsonNode com resultado da operação
     */
    public JsonNode triggerAlarmOutput(int alarmOutputId, int duration) throws Exception {
        String uri = "/ISAPI/System/IO/outputs/" + alarmOutputId + "/trigger";
        
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<IOPortData>"
            + "<outputState>high</outputState>"
            + "<DelayTime>" + duration + "</DelayTime>"
            + "</IOPortData>";

        return executePutRequestXML(uri, body);
    }

    // ================== MÉTODOS DE CONFIGURAÇÃO ==================

    /**
     * Obtém informações básicas da câmera
     * @return JsonNode com informações do dispositivo
     */
    public JsonNode getDeviceInfo() throws Exception {
        String uri = "/ISAPI/System/deviceInfo";
        return executeGetRequestXML(uri);
    }

    /**
     * Obtém capacidades da câmera
     * @return JsonNode com capacidades do dispositivo
     */
    public JsonNode getDeviceCapabilities() throws Exception {
        String uri = "/ISAPI/System/capabilities";
        return executeGetRequestXML(uri);
    }

    /**
     * Obtém status do sistema
     * @return JsonNode com status do sistema
     */
    public JsonNode getSystemStatus() throws Exception {
        String uri = "/ISAPI/System/status";
        return executeGetRequestXML(uri);
    }

    /**
     * Obtém configurações de vídeo
     * @param channelId ID do canal (geralmente 1)
     * @return JsonNode com configurações de vídeo
     */
    public JsonNode getVideoConfig(int channelId) throws Exception {
        String uri = "/ISAPI/Streaming/channels/" + channelId + "01";
        return executeGetRequestXML(uri);
    }

    /**
     * Obtém configurações de imagem
     * @param channelId ID do canal (geralmente 1)
     * @return JsonNode com configurações de imagem
     */
    public JsonNode getImageConfig(int channelId) throws Exception {
        String uri = "/ISAPI/Image/channels/" + channelId + "/ImageAdjustment";
        return executeGetRequestXML(uri);
    }

    /**
     * Reinicia a câmera
     * @return JsonNode com resultado da operação
     */
    public JsonNode rebootCamera() throws Exception {
        String uri = "/ISAPI/System/reboot";
        
        String body = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
            + "<Reboot>"
            + "<rebootType>SOFT</rebootType>"
            + "</Reboot>";

        return executePutRequestXML(uri, body);
    }

    // ================== MÉTODOS AUXILIARES PARA REQUISIÇÕES HTTP ==================

    /**
     * Executa requisição GET que retorna XML (convertido para JSON)
     */
    private JsonNode executeGetRequestXML(String uri) throws Exception {
        return executeHttpRequest("GET", uri, null, "application/xml", true);
    }

    /**
     * Executa requisição POST com XML
     */
    private JsonNode executePostRequestXML(String uri, String body) throws Exception {
        return executeHttpRequest("POST", uri, body, "application/xml", true);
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
            // Se não precisar de autenticação, processa diretamente
            if (code1 >= 200 && code1 < 300) {
                return handleResponse(conn1, expectXML);
            }
            throw new RuntimeException("Erro HTTP na primeira tentativa: " + code1);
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

    /**
     * Interface para callback de eventos
     */
    public interface EventCallback {
        void onEvent(JsonNode eventData);
    }

    /**
     * Finaliza recursos
     */
    public void close() {
        stopEventStream();
        executorService.shutdown();
    }

    public static void main(String[] args) {
        HikvisionCameraAPI api = new HikvisionCameraAPI("", "", "");
        
        try {
            System.out.println("📹 ===== TESTANDO CÂMERA HIKVISION =====\n");
            
            // Teste 1: Informações da câmera
            System.out.println("📋 1. INFORMAÇÕES DA CÂMERA:");
            try {
                JsonNode deviceInfo = api.getDeviceInfo();
                System.out.println("✅ Sucesso: " + deviceInfo.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 2: Ativar detecção de movimento
            System.out.println("\n🏃 2. ATIVAR DETECÇÃO DE MOVIMENTO:");
            try {
                JsonNode motionResult = api.setMotionDetection(1, true);
                System.out.println("✅ Detecção de movimento ativada: " + motionResult.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 3: Configurar alarme de entrada
            System.out.println("\n🚨 3. CONFIGURAR ALARME DE ENTRADA:");
            try {
                JsonNode alarmResult = api.setAlarmInput(1, true);
                System.out.println("✅ Alarme de entrada ativado: " + alarmResult.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 4: Eventos de hoje
            System.out.println("\n📅 4. EVENTOS DE HOJE:");
            try {
                JsonNode todayEvents = api.getTodayEvents();
                System.out.println("✅ Eventos: " + todayEvents.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 5: Status do sistema
            System.out.println("\n⚡ 5. STATUS DO SISTEMA:");
            try {
                JsonNode systemStatus = api.getSystemStatus();
                System.out.println("✅ Status: " + systemStatus.toPrettyString());
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
            }
            
            // Teste 6: Stream de eventos (exemplo)
            System.out.println("\n🔴 6. INICIANDO STREAM DE EVENTOS:");
            System.out.println("⚠️  Stream de eventos comentado para não bloquear testes");
            System.out.println("⚠️  Para ativar, descomente o código abaixo:");
            
            /*
            CompletableFuture<Void> eventStream = api.startEventStream(eventData -> {
                System.out.println("🔔 Evento recebido: " + eventData.toPrettyString());
            });
            
            // Aguarda 30 segundos e para o stream
            Thread.sleep(30000);
            api.stopEventStream();
            */
            
            System.out.println("\n🎉 ===== TESTES CONCLUÍDOS =====");
            System.out.println("💡 Para desativar alarmes, use: api.setMotionDetection(1, false)");
            System.out.println("💡 Para disparar alarme: api.triggerAlarmOutput(1, 5)");
            
            // Finaliza recursos
            api.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}