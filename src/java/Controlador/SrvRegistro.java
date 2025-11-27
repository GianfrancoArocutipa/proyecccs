/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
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
import java.util.regex.Pattern;
import javax.servlet.http.HttpSession;


/**
 *
 * @author USUARIO
 */
@WebServlet(name = "SrvRegistro", urlPatterns = {"/SrvRegistro"})
public class SrvRegistro extends HttpServlet {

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
            out.println("<title>Servlet SrvRegistro</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet SrvRegistro at " + request.getContextPath() + "</h1>");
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
        MtdValidarYRegistrar(request, response);
    }
    
    private void MtdValidarYRegistrar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String usuario = request.getParameter("username") != null ? request.getParameter("username").trim() : "";
        String correo = request.getParameter("email") != null ? request.getParameter("email").trim() : "";
        String contraseña = request.getParameter("password") != null ? request.getParameter("password") : "";
        String confirmarContraseña = request.getParameter("confirmPassword") != null ? request.getParameter("confirmPassword") : "";
        String rol = request.getParameter("rol") != null ? request.getParameter("rol").trim() : "";
        
        System.out.println("=== INICIANDO REGISTRO ===");
        System.out.println("Usuario: " + usuario);
        System.out.println("Correo: " + correo);
        System.out.println("Rol: " + rol);
        
        HttpSession session = request.getSession();
        
        try {
            // Primero verificar conexión a BD
            System.out.println("🔧 Probando conexión a BD...");
            boolean conexionOK = ClsUsuarioDAO.MtdProbarConexion();
            if (!conexionOK) {
                session.setAttribute("error", "❌ Error de conexión a la base de datos. Contacte al administrador.");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
                return;
            }
            
            // Validaciones
            if (usuario.isEmpty()) {
                session.setAttribute("error", "⚠ El nombre de usuario es obligatorio");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
                return;
            }

            if (contraseña.isEmpty()) {
                session.setAttribute("error", "⚠ La contraseña es obligatoria");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
                return;
            }

            if (contraseña.length() < 6) {
                session.setAttribute("error", "⚠ La contraseña debe tener al menos 6 caracteres");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
                return;
            }

            if (!contraseña.equals(confirmarContraseña)) {
                session.setAttribute("error", "⚠ Las contraseñas no coinciden");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
                return;
            }

            if (!Pattern.matches("^[a-zA-Z0-9_]+$", usuario)) {
                session.setAttribute("error", "⚠ El usuario solo puede contener letras, números y guiones bajos");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
                return;
            }

            if (!correo.isEmpty() && !Pattern.matches("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", correo)) {
                session.setAttribute("error", "⚠ El formato del correo electrónico no es válido");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
                return;
            }
            
            // Validar rol
            if (rol.isEmpty()) {
                session.setAttribute("error", "⚠ Debe seleccionar un tipo de cuenta");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
                return;
            }
            
            if (!"ASISTENTE".equals(rol) && !"PARTICIPANTE".equals(rol)) {
                session.setAttribute("error", "⚠ Tipo de cuenta no válido");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
                return;
            }

            // Verificar si el usuario ya existe
            if (ClsUsuarioDAO.MtdExisteUsuario(usuario)) {
                session.setAttribute("error", "❌ El nombre de usuario '" + usuario + "' ya está registrado");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
                return;
            }

            // Crear y registrar usuario
            ClsUsuario nuevoUsuario = new ClsUsuario();
            nuevoUsuario.setUsuario(usuario);
            nuevoUsuario.setClave(contraseña);
            nuevoUsuario.setCorreo(correo.isEmpty() ? null : correo);
            nuevoUsuario.setRol(rol); // Asignar el rol seleccionado
            
            System.out.println("🎯 Intentando registrar usuario con rol: " + rol);
            
            boolean registroExitoso = ClsUsuarioDAO.MtdRegistrarUsuario(nuevoUsuario);
            
            if (registroExitoso) {
                System.out.println("✅ REGISTRO EXITOSO para usuario: " + usuario + " con rol: " + rol);
                
                // Limpiar la sesión antes de mostrar mensaje de éxito
                session.removeAttribute("error");
                session.removeAttribute("username");
                session.removeAttribute("email");
                session.removeAttribute("rol");
                
                // Guardar mensaje de éxito en sesión
                session.setAttribute("mensaje", "¡Usuario registrado correctamente como " + rol + "!");
                session.setAttribute("tipo", "success");
                
                // REDIRECT (no forward) para evitar reenvío del formulario
                response.sendRedirect("Registro.jsp");
            } else {
                System.out.println("❌ REGISTRO FALLIDO para usuario: " + usuario);
                session.setAttribute("error", "No se pudo registrar el usuario. Intente nuevamente.");
                guardarDatosSesion(session, usuario, correo, rol);
                response.sendRedirect("Registro.jsp");
            }
            
        } catch (Exception e) {
            System.err.println("💀 ERROR en registro: " + e.getMessage());
            e.printStackTrace();
            session.setAttribute("error", "❌ Error del sistema: " + e.getMessage());
            guardarDatosSesion(session, usuario, correo, rol);
            response.sendRedirect("Registro.jsp");
        }
    }
    
    // Método auxiliar para guardar datos en sesión (incluyendo el rol)
    private void guardarDatosSesion(HttpSession session, String username, String email, String rol) {
        if (username != null) session.setAttribute("username", username);
        if (email != null) session.setAttribute("email", email);
        if (rol != null) session.setAttribute("rol", rol);
    }
}