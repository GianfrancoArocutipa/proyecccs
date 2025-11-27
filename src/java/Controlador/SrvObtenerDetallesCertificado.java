package Controlador;

import DAO.ClsVerificacionDAO;
import com.google.gson.Gson;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/SrvObtenerDetallesCertificado")
public class SrvObtenerDetallesCertificado extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String idVerificacionStr = request.getParameter("idVerificacion");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Integer idVerificacion = Integer.parseInt(idVerificacionStr);
            
            ClsVerificacionDAO verificacionDAO = new ClsVerificacionDAO();
            Map<String, Object> eventoInfo = verificacionDAO.obtenerInformacionEventoPorVerificacion(idVerificacion);
            
            if (eventoInfo != null) {
                // Convertir tipos de fecha a String para Gson
                convertirFechasAString(eventoInfo);
                result.put("success", true);
                result.put("evento", eventoInfo);
            } else {
                result.put("success", false);
                result.put("message", "No se encontró información del evento para esta verificación");
            }
            
        } catch (NumberFormatException | SQLException e) {
            result.put("success", false);
            result.put("message", "Error al obtener detalles del certificado: " + e.getMessage());
        }
        
        Gson gson = new Gson();
        String json = gson.toJson(result);
        
        response.getWriter().write(json);
    }
    
    private void convertirFechasAString(Map<String, Object> eventoInfo) {
        // Convertir objetos Date/Time a String para Gson
        for (Map.Entry<String, Object> entry : eventoInfo.entrySet()) {
            if (entry.getValue() != null) {
                eventoInfo.put(entry.getKey(), entry.getValue().toString());
            }
        }
    }
}