/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package Controlador;

import DAO.ClsInscripcionDAO;
import DAO.ClsEventoDAO;
import DAO.ClsVerificacionDAO;
import Modelo.ClsEvento1;
import Modelo.ClsEventos;
import Modelo.ClsUsuario;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.Random;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import Util.ClsConexion;

/**
 *
 * @author USUARIO
 */
@WebServlet(name = "SrvInscripcion", urlPatterns = {"/SrvInscripcion"})
public class SrvInscripcion extends HttpServlet {
    private ClsInscripcionDAO inscripcionDAO;
    private ClsEventoDAO eventoDAO;

    @Override
    public void init() throws ServletException {
        this.inscripcionDAO = new ClsInscripcionDAO();
        this.eventoDAO = new ClsEventoDAO();
    }

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet SrvInscripcion</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet SrvInscripcion at " + request.getContextPath() + "</h1>");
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
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        
        try {
            if ("misEventos".equals(action)) {
                obtenerMisEventos(request, response);
            } else if ("sincronizar".equals(action)) {
                sincronizarAforos(request, response);
            } else {
                // Redirigir según el rol del usuario
                redirigirSegunRol(request, response, "Eventos.jsp");
            }
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Error: " + e.getMessage());
            redirigirSegunRol(request, response, "Eventos.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        
        if ("inscribir".equals(action)) {
            inscribirUsuario(request, response);
        } else if ("cancelarInscripcion".equals(action)) {
            cancelarInscripcion(request, response);
        }
    }

    private void inscribirUsuario(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");

        try {
            int idEvento = Integer.parseInt(request.getParameter("idEvento"));
            int idUsuario = Integer.parseInt(request.getParameter("idUsuario"));

            System.out.println("=== INICIANDO INSCRIPCIÓN ===");
            System.out.println("🔍 Usuario: " + idUsuario + ", Evento: " + idEvento);

            ClsInscripcionDAO inscripcionDAO = new ClsInscripcionDAO();
            ClsEventoDAO eventoDAO = new ClsEventoDAO();
            ClsVerificacionDAO verificacionDAO = new ClsVerificacionDAO();

            // 1. Verificar si puede inscribirse (incluye todas las validaciones: mismo evento compuesto + conflictos horarios)
            if (!inscripcionDAO.puedeInscribirse(idUsuario, idEvento)) {
                // El método puedeInscribirse ya incluye validación de mismo evento compuesto y conflictos horarios
                session.setAttribute("error", "No puedes inscribirte en este evento. Verifica disponibilidad, cruces horarios o si es un evento compuesto.");
                redirigirSegunRol(request, response, "Eventos.jsp");
                return;
            }

            // 2. Obtener información del evento
            ClsEventos evento = eventoDAO.obtenerEventoPorId(idEvento);
            if (evento == null) {
                session.setAttribute("error", "El evento no existe.");
                redirigirSegunRol(request, response, "Eventos.jsp");
                return;
            }

            // ✅ ELIMINADO: La verificación duplicada de subeventos 
            // (ya está incluida en el método puedeInscribirse)

            // 3. Crear inscripción
            boolean exitoInscripcion = inscripcionDAO.crearInscripcion(idUsuario, idEvento);
            System.out.println("✍️ Inscripción creada: " + exitoInscripcion);

            if (!exitoInscripcion) {
                session.setAttribute("error", "Error al crear la inscripción.");
                redirigirSegunRol(request, response, "Eventos.jsp");
                return;
            }

            // ✅ CORRECCIÓN: Obtener ID de inscripción después de crearla
            int idInscripcion = inscripcionDAO.obtenerIdInscripcionReciente(idUsuario, idEvento);
            System.out.println("🆔 ID Inscripción obtenido: " + idInscripcion);

            if (idInscripcion == 0) {
                session.setAttribute("error", "Error al obtener ID de inscripción.");
                redirigirSegunRol(request, response, "Eventos.jsp");
                return;
            }

            // 4. Generar código de verificación
            String codigoVerificacion;
            do {
                codigoVerificacion = generarCodigoVerificacion();
            } while (verificacionDAO.existeCodigoVerificacion(codigoVerificacion));

            System.out.println("🔐 Código generado: " + codigoVerificacion);

            // 5. Guardar código de verificación
            boolean exitoVerificacion = verificacionDAO.guardarCodigoVerificacion(
                idInscripcion, codigoVerificacion, idUsuario, idEvento // ✅ AGREGADO: idEvento
            );

            System.out.println("💾 Verificación guardada en verificaciones_asistencia: " + exitoVerificacion);

            if (!exitoVerificacion) {
                // Si falla la verificación, hacemos rollback
                inscripcionDAO.eliminarInscripcion(idUsuario, idEvento);
                session.setAttribute("error", "Error al generar código de verificación.");
                redirigirSegunRol(request, response, "Eventos.jsp");
                return;
            }

            // 6. Actualizar aforo del evento
            int nuevoAforo = evento.getAforoActual() + 1;
            boolean aforoActualizado = eventoDAO.actualizarAforoActual(idEvento, nuevoAforo);
            System.out.println("🔄 Aforo actualizado: " + aforoActualizado);

            System.out.println("🎉 INSCRIPCIÓN EXITOSA - Código: " + codigoVerificacion);

            // Redirigir a confirmación según el rol
            request.setAttribute("evento", evento);
            request.setAttribute("codigoVerificacion", codigoVerificacion);
            redirigirAConfirmacionSegunRol(request, response, "ConfirmarInscripcion.jsp");

        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Error interno: " + e.getMessage());
            redirigirSegunRol(request, response, "Eventos.jsp");
        }
    }

    private void cancelarInscripcion(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        
        try {
            int idEvento = Integer.parseInt(request.getParameter("idEvento"));
            int idUsuario = Integer.parseInt(request.getParameter("idUsuario"));
            
            ClsInscripcionDAO inscripcionDAO = new ClsInscripcionDAO();
            ClsVerificacionDAO verificacionDAO = new ClsVerificacionDAO();
            
            // 1. Obtener ID de inscripción
            int idInscripcion = inscripcionDAO.obtenerIdInscripcionReciente(idUsuario, idEvento);
            
            // 2. Eliminar verificación si existe
            if (idInscripcion > 0) {
                verificacionDAO.eliminarVerificacionSiExiste(idInscripcion);
            }
            
            // 3. Eliminar inscripción
            boolean exito = inscripcionDAO.eliminarInscripcion(idUsuario, idEvento);
            
            if (exito) {
                session.setAttribute("mensaje", "Inscripción cancelada exitosamente.");
            } else {
                session.setAttribute("error", "Error al cancelar la inscripción.");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Error al cancelar: " + e.getMessage());
        }
        
        redirigirSegunRol(request, response, "MisEventos.jsp");
    }

    private void obtenerMisEventos(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario != null) {
            try {
                ClsInscripcionDAO inscripcionDAO = new ClsInscripcionDAO();
                List<ClsEvento1> misEventos = inscripcionDAO.obtenerEventosInscritosPorUsuario(usuario.getIdUsuario());
                
                request.setAttribute("misEventos", misEventos);
                redirigirSegunRol(request, response, "MisEventos.jsp");
                
            } catch (Exception e) {
                e.printStackTrace();
                session.setAttribute("error", "Error al obtener eventos: " + e.getMessage());
                redirigirSegunRol(request, response, "Eventos.jsp");
            }
        } else {
            response.sendRedirect(request.getContextPath() + "/Login.jsp");
        }
    }
    
    private void sincronizarAforos(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        
        try {
            ClsInscripcionDAO inscripcionDAO = new ClsInscripcionDAO();
            boolean exito = inscripcionDAO.sincronizarTodosLosAforos();
            
            if (exito) {
                session.setAttribute("mensaje", "Aforos sincronizados correctamente");
            } else {
                session.setAttribute("error", "Error al sincronizar aforos");
            }
        } catch (Exception e) {
            session.setAttribute("error", "Error: " + e.getMessage());
        }
        
        redirigirSegunRol(request, response, "Eventos.jsp");
    }
    
    private String generarCodigoVerificacion() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }
    
    /**
     * Método auxiliar para redirigir según el rol del usuario
     */
    private void redirigirSegunRol(HttpServletRequest request, HttpServletResponse response, String pagina) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        String rutaBase = determinarRutaBase(usuario);
        
        response.sendRedirect(request.getContextPath() + rutaBase + pagina);
    }
    
    /**
     * Método auxiliar para forward según el rol del usuario
     */
    private void redirigirAConfirmacionSegunRol(HttpServletRequest request, HttpServletResponse response, String pagina) 
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        String rutaBase = determinarRutaBase(usuario);
        
        request.getRequestDispatcher(rutaBase + pagina).forward(request, response);
    }
    
    /**
     * Determina la ruta base según el rol del usuario
     */
    private String determinarRutaBase(ClsUsuario usuario) {
        if (usuario == null) {
            return "/ASISTENTE/";
        }
        
        // Todos los roles excepto Admin usan ASISTENTE
        if (usuario.getIdRol() == 1) { // Administrador
            return "/ADMIN/";
        } else {
            return "/ASISTENTE/"; // Asistentes, Participantes y otros roles
        }
    }
}