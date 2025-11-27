package Controlador;

import DAO.ClsReniecDAO;
import Modelo.ClsRespuestaReniec;
import com.google.gson.Gson;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "srvReniec", urlPatterns = {"/srvReniec"})
public class SrvReniec extends HttpServlet {

    private final Gson gson = new Gson();
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String action = request.getParameter("action");
        
        try {
            if ("consultarDocumento".equals(action)) {
                MtdConsultarDocumento(request, response);
            } else {
                ClsRespuestaReniec errorRespuesta = new ClsRespuestaReniec(false, "Acción no válida");
                response.getWriter().write(gson.toJson(errorRespuesta));
            }
        } catch (Exception e) {
            ClsRespuestaReniec errorRespuesta = new ClsRespuestaReniec(false, "Error en el servidor: " + e.getMessage());
            response.getWriter().write(gson.toJson(errorRespuesta));
        }
    }
    
    private void MtdConsultarDocumento(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        String documento = request.getParameter("documento");
        
        if (documento == null || documento.trim().isEmpty()) {
            ClsRespuestaReniec errorRespuesta = new ClsRespuestaReniec(false, "DNI no proporcionado");
            response.getWriter().write(gson.toJson(errorRespuesta));
            return;
        }
        
        // Consultar DNI
        ClsRespuestaReniec respuesta = ClsReniecDAO.MtdConsultarDNI(documento);
        
        // Enviar respuesta JSON
        response.getWriter().write(gson.toJson(respuesta));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Servlet para consultas DNI";
    }
}