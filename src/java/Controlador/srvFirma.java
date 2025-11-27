package Controlador;

import DAO.ClsCertificadoDAO;
import DAO.ClsEventoDAO;
import DAO.ClsUsuarioDAO;
import Modelo.ClsEventos;
import Modelo.ClsUsuario;
import Util.ClsGeneradorPDF;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.json.JSONObject;

@WebServlet(name = "srvFirma", urlPatterns = {"/srvFirma"})
public class srvFirma extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String action = request.getParameter("action");
        JSONObject jsonResponse = new JSONObject();
        
        try {
            if ("firmar".equals(action)) {
                int idEvento = Integer.parseInt(request.getParameter("idEvento"));
                String tipoFirma = request.getParameter("tipo");
                
                boolean resultado = ClsEventoDAO.MtdMarcarComoFirmado(idEvento, tipoFirma);
                
                if (resultado) {
                    jsonResponse.put("success", true);
                    jsonResponse.put("message", "Evento firmado correctamente");
                } else {
                    jsonResponse.put("success", false);
                    jsonResponse.put("message", "Error al firmar el evento");
                }
            } else {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Acción no válida");
            }
        } catch (Exception e) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Error: " + e.getMessage());
        }
        
        PrintWriter out = response.getWriter();
        out.print(jsonResponse.toString());
        out.flush();
    }
    
    private boolean generarCertificadosParaEvento(int idEvento, HttpServletRequest request) {
    try {
        // Obtener evento
        ClsEventos evento = ClsEventoDAO.MtdObtenerEventoPorId(idEvento);
        if (evento == null) return false;
        
        // Obtener organizadores del evento
        List<Integer> organizadores = ClsCertificadoDAO.MtdObtenerOrganizadoresEvento(idEvento);
        if (organizadores.isEmpty()) return false;
        
        // Obtener participantes del evento
        List<Integer> participantes = ClsCertificadoDAO.MtdObtenerParticipantesEvento(idEvento);
        if (participantes.isEmpty()) return false;
        
        // Ruta base para guardar PDFs
        String rutaBase = request.getServletContext().getRealPath("/");
        
        boolean todosExitosos = true;
        
        // Generar certificado para cada organizador con cada participante
        for (Integer idOrganizador : organizadores) {
            ClsUsuario organizador = ClsUsuarioDAO.MtdObtenerUsuarioConDetalles(idOrganizador);
            if (organizador != null) {
                for (Integer idParticipante : participantes) {
                    ClsUsuario participante = ClsUsuarioDAO.MtdObtenerUsuarioConDetalles(idParticipante);
                    if (participante != null) {
                        try {
                            // Generar PDF con información de ambas firmas
                            String rutaPdf = ClsGeneradorPDF.MtdGenerarCertificadoPDF(
                                evento, participante, rutaBase);
                            
                            // Registrar en base de datos
                            String nombreArchivo = new java.io.File(rutaPdf).getName();
                            
                            // Determinar tipo de firma para el registro
                            String tipoFirmaRegistro = "AMBAS";
                            if (evento.getFirmaDirector() != null && !evento.getFirmaDirector() && 
                                evento.getFirmaDecano() != null && evento.getFirmaDecano()) {
                                tipoFirmaRegistro = "DIRECTOR";
                            } else if (evento.getFirmaDecano() != null && !evento.getFirmaDecano() && 
                                     evento.getFirmaDirector() != null && evento.getFirmaDirector()) {
                                tipoFirmaRegistro = "DECANO";
                            }
                            
                            boolean registroExitoso = ClsCertificadoDAO.MtdRegistrarCertificadoPDF(
                                idEvento, idParticipante, idOrganizador, 
                                tipoFirmaRegistro, tipoFirmaRegistro, rutaPdf, nombreArchivo);
                            
                            if (!registroExitoso) {
                                todosExitosos = false;
                            }
                            
                        } catch (Exception e) {
                            System.err.println("Error generando PDF para participante " + 
                                             idParticipante + ": " + e.getMessage());
                            e.printStackTrace();
                            todosExitosos = false;
                        }
                    }
                }
            }
        }
        
        return todosExitosos;
        
    } catch (Exception e) {
        System.err.println("Error en generación de certificados: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}
}