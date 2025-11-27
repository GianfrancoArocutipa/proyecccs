package DAO;

import Modelo.ClsRespuestaReniec;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;
import java.io.IOException;

public class ClsReniecDAO {
    
    private static final String API_FACTILIZA_URL = "https://api.factiliza.com/v1/dni/info/";
    private static final String API_FACTILIZA_TOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIzOTk0MiIsImh0dHA6Ly9zY2hlbWFzLm1pY3Jvc29mdC5jb20vd3MvMjAwOC8wNi9pZGVudGl0eS9jbGFpbXMvcm9sZSI6ImNvbnN1bHRvciJ9.-ip9QM_OpGwNz7gaM9HhRfdfJhJ2LQFGUtOAphEro30";
    
    public static ClsRespuestaReniec MtdConsultarDNI(String dni) {
        ClsRespuestaReniec respuesta = new ClsRespuestaReniec();
        
        System.out.println("🚀 INICIANDO CONSULTA DNI: " + dni);
        
        try {
            if (dni == null || dni.length() != 8 || !dni.matches("\\d+")) {
                respuesta.setSuccess(false);
                respuesta.setMensaje("DNI debe tener exactamente 8 dígitos numéricos");
                return respuesta;
            }
            
            respuesta = consultarFactiliza(dni);
            
        } catch (Exception e) {
            respuesta.setSuccess(false);
            respuesta.setMensaje("Error en la consulta: " + e.getMessage());
            System.err.println("❌ ERROR GENERAL: " + e.getMessage());
            e.printStackTrace();
        }
        
        return respuesta;
    }
    
    private static ClsRespuestaReniec consultarFactiliza(String dni) {
        ClsRespuestaReniec respuesta = new ClsRespuestaReniec();
        respuesta.setDni(dni);
        respuesta.setTipoDocumento("DNI");
        
        try {
            // URL CORRECTA según documentación: /v1/dni/info/{dni}
            String url = API_FACTILIZA_URL + dni;
            
            System.out.println("🔗 URL completa: " + url);
            
            HttpClient httpClient = HttpClients.createDefault();
            HttpGet request = new HttpGet(url);
            
            // Headers CORRECTOS según documentación
            request.setHeader("Accept", "application/json");
            request.setHeader("Content-Type", "application/json");
            request.setHeader("Authorization", "Bearer " + API_FACTILIZA_TOKEN);
            
            System.out.println("📤 Enviando request a Factiliza...");
            
            HttpResponse httpResponse = httpClient.execute(request);
            int statusCode = httpResponse.getStatusLine().getStatusCode();
            
            System.out.println("📊 Status Code: " + statusCode);
            
            HttpEntity entity = httpResponse.getEntity();
            if (entity != null) {
                String result = EntityUtils.toString(entity);
                System.out.println("📄 Respuesta CRUDA: " + result);
                
                // Procesar la respuesta
                return procesarRespuestaFactiliza(result, dni, statusCode);
            } else {
                respuesta.setSuccess(false);
                respuesta.setMensaje("No se recibió respuesta del servidor");
            }
            
        } catch (IOException e) {
            System.err.println("❌ Error de conexión: " + e.getMessage());
            respuesta.setSuccess(false);
            respuesta.setMensaje("Error de conexión: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Error inesperado: " + e.getMessage());
            respuesta.setSuccess(false);
            respuesta.setMensaje("Error inesperado: " + e.getMessage());
        }
        
        return respuesta;
    }
    
    private static ClsRespuestaReniec procesarRespuestaFactiliza(String jsonResponse, String dni, int statusCode) {
        ClsRespuestaReniec respuesta = new ClsRespuestaReniec();
        respuesta.setDni(dni);
        respuesta.setTipoDocumento("DNI");
        
        try {
            JSONObject json = new JSONObject(jsonResponse);
            
            System.out.println("🔍 Analizando JSON response...");
            
            // Verificar estructura de respuesta
            boolean success = json.optBoolean("success", false);
            String message = json.optString("message", "");
            
            System.out.println("📋 success: " + success + ", message: " + message);
            
            if (statusCode != 200 || !success) {
                respuesta.setSuccess(false);
                respuesta.setMensaje("Error: " + message + " (Código: " + statusCode + ")");
                return respuesta;
            }
            
            // Obtener objeto data
            JSONObject data = json.optJSONObject("data");
            if (data == null) {
                System.out.println("⚠️ No se encontró objeto 'data' en la respuesta");
                respuesta.setSuccess(false);
                respuesta.setMensaje("Estructura de respuesta inválida");
                return respuesta;
            }
            
            // Extraer datos específicos
            String numero = data.optString("numero", "").trim();
            String nombres = data.optString("nombres", "").trim();
            String apellidoPaterno = data.optString("apellido_paterno", "").trim();
            String apellidoMaterno = data.optString("apellido_materno", "").trim();
            String nombreCompleto = data.optString("nombre_completo", "").trim();
            
            System.out.println("👤 Datos extraídos:");
            System.out.println("   - Nombres: " + nombres);
            System.out.println("   - Apellido Paterno: " + apellidoPaterno);
            System.out.println("   - Apellido Materno: " + apellidoMaterno);
            System.out.println("   - Nombre Completo: " + nombreCompleto);
            
            // Verificar que tenemos datos válidos
            if (nombres.isEmpty() && apellidoPaterno.isEmpty() && apellidoMaterno.isEmpty()) {
                respuesta.setSuccess(false);
                respuesta.setMensaje("No se encontraron datos para el DNI proporcionado");
                return respuesta;
            }
            
            // Construir respuesta exitosa
            respuesta.setSuccess(true);
            respuesta.setNombres(nombres);
            respuesta.setApellidoPaterno(apellidoPaterno);
            respuesta.setApellidoMaterno(apellidoMaterno);
            
            // Usar nombre_completo si está disponible, de lo contrario construirlo
            if (!nombreCompleto.isEmpty()) {
                respuesta.setNombresCompletos(nombreCompleto);
            } else {
                String nombresCompletos = construirNombresCompletos(nombres, apellidoPaterno, apellidoMaterno);
                respuesta.setNombresCompletos(nombresCompletos);
            }
            
            respuesta.setMensaje("Consulta exitosa");
            
            System.out.println("✅ CONSULTA EXITOSA: " + respuesta.getNombresCompletos());
            
        } catch (Exception e) {
            System.err.println("❌ Error procesando JSON: " + e.getMessage());
            respuesta.setSuccess(false);
            respuesta.setMensaje("Error procesando la respuesta del servidor");
        }
        
        return respuesta;
    }
    
    private static String construirNombresCompletos(String nombres, String apellidoPaterno, String apellidoMaterno) {
        StringBuilder sb = new StringBuilder();
        
        if (nombres != null && !nombres.isEmpty()) {
            sb.append(nombres);
        }
        
        if (apellidoPaterno != null && !apellidoPaterno.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(apellidoPaterno);
        }
        
        if (apellidoMaterno != null && !apellidoMaterno.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(apellidoMaterno);
        }
        
        return sb.toString().trim();
    }
    
    public static ClsRespuestaReniec MtdConsultarReniec(String documento) {
        return MtdConsultarDNI(documento);
    }
}