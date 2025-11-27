
package Controlador;

import DAO.ClsUsuarioDAO;
import Modelo.ClsUsuario;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author USUARIO
 */
@WebServlet(name = "srvLogin", urlPatterns = {"/srvLogin"})
public class SrvLogin extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet srvLogin</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet srvLogin at " + request.getContextPath() + "</h1>");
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
        
    }



    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        MtdProcesarLogin(request, response);
    }

    private void MtdProcesarLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        HttpSession session = request.getSession();
        
        try {
            // Debug: imprimir parámetros recibidos
            System.out.println("Intentando login - Usuario: " + username + ", Password: " + password);

            // Validar campos vacíos
            if (username == null || username.trim().isEmpty() || 
                password == null || password.trim().isEmpty()) {
                
                request.setAttribute("error", "Usuario y contraseña son obligatorios");
                request.getRequestDispatcher("Login.jsp").forward(request, response);
                return;
            }

            // Autenticar usuario
            ClsUsuario user = ClsUsuarioDAO.MtdLogin(username, password);

            if (user != null) {
                // Login exitoso
                System.out.println("Login exitoso: " + user.toString());
                
                session.removeAttribute("error");
                session.setAttribute("usuario", user);
                session.setAttribute("nombreUsuario", user.getUsuario());
                session.setAttribute("rolUsuario", user.getRol());
                session.setAttribute("idUsuario", user.getIdUsuario());
                
                // Configurar tiempo de sesión
                session.setMaxInactiveInterval(30 * 60); // 30 minutos

                // Redirigir según el rol
                String rol = user.getRol();
                System.out.println("Redirigiendo según rol: " + rol);
                
                if ("ADMIN".equalsIgnoreCase(rol)) {
                    response.sendRedirect("ADMIN/AdminEventos.jsp");
                } else if ("ASISTENTE".equalsIgnoreCase(rol)) {
                    response.sendRedirect("ASISTENTE/AsistEventos.jsp");
                } else if ("PARTICIPANTE".equalsIgnoreCase(rol)) {
                    response.sendRedirect("ASISTENTE/AsistEventos.jsp"); // Participantes van a asistente
                } // En el método MtdProcesarLogin, modifica las redirecciones:
                else if ("DECANO".equalsIgnoreCase(rol)) {
                    response.sendRedirect("DECANO/DecanoFirmaSello.jsp");
                } else if ("DIRECTOR(A)".equalsIgnoreCase(rol)) {
                    response.sendRedirect("DIRECTOR/DirectorFirmaSello.jsp");
                } else {
                    request.setAttribute("error", "Rol no configurado: " + rol);
                    request.getRequestDispatcher("Login.jsp").forward(request, response);
                }
                
            } else {
                // Login fallido
                System.out.println("Login fallido para usuario: " + username);
                request.setAttribute("error", "Usuario o contraseña incorrectos");
                request.getRequestDispatcher("Login.jsp").forward(request, response);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error en login: " + e.getMessage());
            request.setAttribute("error", "Error en el servidor. Contacte al administrador.");
            request.getRequestDispatcher("Login.jsp").forward(request, response);
        }
    }

    @Override
    public String getServletInfo() {
        return "Controlador de Login para usuarios con roles ADMIN / ASISTENTE / PARTICIPANTE / DECANO";
    }
}
