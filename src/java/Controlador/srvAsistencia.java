
package Controlador;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "srvAsistencia", urlPatterns = {"/srvAsistencia"})
public class srvAsistencia extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet srvAsistencia</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet srvAsistencia at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        
        try {
            if ("buscarEvento".equals(action)) {
                // Lógica para buscar evento
                String nombreEvento = request.getParameter("nombreEvento");
                // Implementar búsqueda en la base de datos
                
            } else if ("buscarUsuario".equals(action)) {
                // Lógica para buscar usuario
                String idUsuario = request.getParameter("idUsuario");
                // Implementar búsqueda en la base de datos
                
            } else if ("confirmar".equals(action)) {
                // Lógica para confirmar asistencias
                String[] asistencias = request.getParameterValues("asistio");
                // Implementar actualización en la base de datos
                
                session.setAttribute("success", "Asistencias confirmadas exitosamente");
            }
            
            // Redirigir de vuelta a la página
            response.sendRedirect("/ADMIN/VerificarAsistencia.jsp");
            
        } catch (Exception e) {
            session.setAttribute("error", "Error al procesar la solicitud: " + e.getMessage());
            response.sendRedirect("/ADMIN/VerificarAsistencia.jsp");
        }
    }
}
