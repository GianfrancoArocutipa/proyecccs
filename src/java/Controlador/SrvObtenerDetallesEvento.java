package Controlador;

import DAO.ClsInscripcionDAO;
import Modelo.ClsEvento1;
import com.google.gson.Gson;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/SrvObtenerDetallesEvento")
public class SrvObtenerDetallesEvento extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        System.out.println("=== SrvObtenerDetallesEvento INICIADO ===");
        
        String idEventoStr = request.getParameter("idEvento");
        String idUsuarioStr = request.getParameter("idUsuario");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // ✅ Validaciones
            if (idEventoStr == null || idUsuarioStr == null) {
                System.out.println("❌ Parámetros faltantes - idEvento: " + idEventoStr + ", idUsuario: " + idUsuarioStr);
                result.put("success", false);
                result.put("message", "Parámetros requeridos faltantes");
                enviarRespuesta(response, result);
                return;
            }
            
            Integer idEvento = Integer.parseInt(idEventoStr);
            Integer idUsuario = Integer.parseInt(idUsuarioStr);
            
            System.out.println("🔍 Buscando evento ID: " + idEvento + " para usuario: " + idUsuario);
            
            ClsInscripcionDAO inscripcionDAO = new ClsInscripcionDAO();
            List<ClsEvento1> eventosInscritos = inscripcionDAO.obtenerEventosInscritosPorUsuario(idUsuario);
            
            System.out.println("📋 Total eventos inscritos encontrados: " + eventosInscritos.size());
            
            // ✅ Búsqueda optimizada
            ClsEvento1 eventoPrincipal = null;
            List<ClsEvento1> subeventos = new ArrayList<>();
            
            for (ClsEvento1 evento : eventosInscritos) {
                System.out.println("Evento ID: " + evento.getIdEvento() + ", Padre: " + evento.getIdEventoPadre() + ", Nombre: " + evento.getNombreEvento());
                
                if (evento.getIdEvento() == idEvento) {
                    eventoPrincipal = evento;
                    System.out.println("✅ Evento principal encontrado: " + evento.getNombreEvento());
                } else if (evento.getIdEventoPadre() != null && evento.getIdEventoPadre() == idEvento) {
                    subeventos.add(evento);
                    System.out.println("✅ Subevento encontrado: " + evento.getNombreEvento());
                }
            }
            
            if (eventoPrincipal != null) {
                result.put("success", true);
                result.put("esCompuesto", !subeventos.isEmpty());
                result.put("evento", convertirEventoAMapa(eventoPrincipal));
                result.put("subeventos", convertirListaEventosAMapa(subeventos));
                
                System.out.println("✅ Evento cargado exitosamente - Subeventos: " + subeventos.size());
            } else {
                System.out.println("❌ Evento no encontrado en los eventos inscritos del usuario");
                result.put("success", false);
                result.put("message", "Evento no encontrado o no tienes acceso");
            }
            
        } catch (NumberFormatException e) {
            System.err.println("❌ Error en formato de parámetros: " + e.getMessage());
            result.put("success", false);
            result.put("message", "Formato de ID inválido");
        } catch (SQLException e) {
            System.err.println("❌ Error de base de datos: " + e.getMessage());
            result.put("success", false);
            result.put("message", "Error de conexión a la base de datos");
        } catch (Exception e) {
            System.err.println("❌ Error inesperado: " + e.getMessage());
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "Error interno del servidor: " + e.getMessage());
        }
        
        enviarRespuesta(response, result);
    }
    
    private void enviarRespuesta(HttpServletResponse response, Map<String, Object> result) throws IOException {
        Gson gson = new Gson();
        String json = gson.toJson(result);
        System.out.println("📤 Enviando respuesta JSON: " + json);
        response.getWriter().write(json);
    }
    
    private Map<String, Object> convertirEventoAMapa(ClsEvento1 evento) {
        Map<String, Object> eventoMap = new HashMap<>();
        eventoMap.put("idEvento", evento.getIdEvento());
        eventoMap.put("nombreEvento", evento.getNombreEvento());
        eventoMap.put("tipoEvento", evento.getTipoEvento());
        eventoMap.put("fechaInicio", evento.getFechaInicio() != null ? evento.getFechaInicio().toString() : null);
        eventoMap.put("fechaFin", evento.getFechaFin() != null ? evento.getFechaFin().toString() : null);
        eventoMap.put("horaInicio", evento.getHoraInicio() != null ? evento.getHoraInicio().toString() : null);
        eventoMap.put("horaFin", evento.getHoraFin() != null ? evento.getHoraFin().toString() : null);
        eventoMap.put("fechaLimiteInscripcion", evento.getFechaLimiteInscripcion() != null ? evento.getFechaLimiteInscripcion().toString() : null);
        eventoMap.put("aforoMaximo", evento.getAforoMaximo());
        eventoMap.put("aforoActual", evento.getAforoActual());
        eventoMap.put("nombreEstado", evento.getNombreEstado());
        eventoMap.put("idEventoPadre", evento.getIdEventoPadre());
        
        return eventoMap;
    }
    
    private List<Map<String, Object>> convertirListaEventosAMapa(List<ClsEvento1> eventos) {
        List<Map<String, Object>> eventosList = new ArrayList<>();
        for (ClsEvento1 evento : eventos) {
            eventosList.add(convertirEventoAMapa(evento));
        }
        return eventosList;
    }
}