package Util;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;

public class ClsDispositivoUtil {

    //Metodo generar id del dispositivo
    public static String MtdGenerarIdDispositivo(HttpServletRequest request) {
        // Generar un ID único basado en información del dispositivo
        String userAgent = request.getHeader("User-Agent");
        String ip = request.getRemoteAddr();
        
        String dispositivoInfo = (userAgent != null ? userAgent : "unknown") + "|" + ip;
        return UUID.nameUUIDFromBytes(dispositivoInfo.getBytes()).toString();
    }
    
    public static String MtdObtenerInformacionDispositivo(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        String ip = request.getRemoteAddr();
        
        // Extraer información del navegador
        String navegador = "Desconocido";
        if (userAgent != null) {
            if (userAgent.contains("Chrome")) navegador = "Chrome";
            else if (userAgent.contains("Firefox")) navegador = "Firefox";
            else if (userAgent.contains("Safari")) navegador = "Safari";
            else if (userAgent.contains("Edge")) navegador = "Edge";
        }
        
        return String.format("Navegador: %s | IP: %s", navegador, ip);
    }
}