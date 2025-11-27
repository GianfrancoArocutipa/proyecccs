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
import javax.servlet.http.HttpSession;

@WebServlet(name = "srvUsuario", urlPatterns = {"/srvUsuario"})
public class srvUsuario extends HttpServlet {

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
            out.println("<title>Servlet srvUsuario</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet srvUsuario at " + request.getContextPath() + "</h1>");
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
            if ("actualizarPerfil".equals(action)) {
                MtdActualizarPerfil(request, response);
            } else if ("actualizarPerfilCompleto".equals(action)) {
                MtdActualizarPerfilCompleto(request, response);
            } else if ("cambiarPassword".equals(action)) {
                MtdCambiarPassword(request, response);
            } else {
                session.setAttribute("error", "Acción no válida");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
            }
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Error en el servidor: " + e.getMessage());
            response.sendRedirect("ASISTENTE/MiPerfil.jsp");
        }
    }

    /**
     * Método para actualizar perfil completo (usuarios + detalles_usuario)
     */
    private void MtdActualizarPerfilCompleto(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        ClsUsuario usuarioSesion = (ClsUsuario) session.getAttribute("usuario");
        
        try {
            int idUsuario = Integer.parseInt(request.getParameter("idUsuario"));
            String usuario = request.getParameter("usuario");
            String correo = request.getParameter("correo");
            int dni = Integer.parseInt(request.getParameter("dni"));
            String nombresApellidos = request.getParameter("nombresApellidos");
            String cicloAcademico = request.getParameter("cicloAcademico");
            String facultad = request.getParameter("facultad");
            String escuelaProfesional = request.getParameter("escuelaProfesional");
            
            System.out.println("Actualizando perfil COMPLETO:");
            System.out.println("   - ID: " + idUsuario);
            System.out.println("   - Nuevo usuario: " + usuario);
            System.out.println("   - Nuevo correo: " + correo);
            System.out.println("   - DNI: " + dni);
            System.out.println("   - Nombres: " + nombresApellidos);
            System.out.println("   - Ciclo: " + cicloAcademico);
            System.out.println("   - Facultad: " + facultad);
            System.out.println("   - Escuela: " + escuelaProfesional);
            
            // Validaciones básicas
            if (usuario == null || usuario.trim().isEmpty()) {
                session.setAttribute("error", "El nombre de usuario es requerido");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            if (dni <= 0) {
                session.setAttribute("error", "El DNI es requerido y debe ser válido");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            // El correo puede ser null o vacío - lo convertimos a null si está vacío
            if (correo != null && correo.trim().isEmpty()) {
                correo = null;
            }
            
            // Verificar que el usuario solo pueda modificar su propio perfil
            if (usuarioSesion == null || usuarioSesion.getIdUsuario() != idUsuario) {
                session.setAttribute("error", "No tiene permisos para modificar este perfil");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            // Verificar si el nuevo nombre de usuario ya existe (excluyendo el propio)
            if (!usuario.equals(usuarioSesion.getUsuario()) && 
                ClsUsuarioDAO.MtdExisteUsuario(usuario)) {
                session.setAttribute("error", "El nombre de usuario '" + usuario + "' ya está en uso");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            // Determinar si se cambió el nombre de usuario
            boolean cambioUsuario = !usuario.equals(usuarioSesion.getUsuario());
            
            // Actualizar en la base de datos usando el nuevo método completo
            boolean exito = ClsUsuarioDAO.MtdActualizarPerfilCompleto(
                idUsuario, usuario, correo, dni, nombresApellidos, 
                cicloAcademico, facultad, escuelaProfesional
            );
            
            if (exito) {
                if (cambioUsuario) {
                    // 🔐 INVALIDAR SESIÓN si se cambió el nombre de usuario
                    session.invalidate();
                    
                    // Crear nueva sesión para el mensaje
                    HttpSession nuevaSession = request.getSession(true);
                    nuevaSession.setAttribute("mensaje", "Perfil completo actualizado correctamente. Por seguridad, debe iniciar sesión nuevamente.");
                    
                    System.out.println("Perfil COMPLETO actualizado exitosamente para usuario ID: " + idUsuario);
                    System.out.println("Sesión cerrada por cambio de nombre de usuario");
                    
                    // Redirigir al login
                    response.sendRedirect("Login.jsp");
                    return;
                    
                } else {
                    // Actualizar el objeto en sesión con los nuevos datos
                    ClsUsuario usuarioActualizado = ClsUsuarioDAO.MtdObtenerUsuarioConDetalles(idUsuario);
                    if (usuarioActualizado != null) {
                        session.setAttribute("usuario", usuarioActualizado);
                        session.setAttribute("mensaje", "Perfil completo actualizado correctamente");
                        System.out.println("Perfil COMPLETO actualizado exitosamente para usuario ID: " + idUsuario);
                    } else {
                        session.setAttribute("error", "Error al actualizar la sesión con los nuevos datos");
                    }
                    response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                }
            } else {
                session.setAttribute("error", "Error al actualizar el perfil en la base de datos");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "DNI o ID de usuario inválido");
            response.sendRedirect("ASISTENTE/MiPerfil.jsp");
        } catch (Exception e) {
            session.setAttribute("error", "Error al actualizar perfil completo: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect("ASISTENTE/MiPerfil.jsp");
        }
    }

    /**
     * Método para actualizar solo información básica (mantener compatibilidad)
     */
    private void MtdActualizarPerfil(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        ClsUsuario usuarioSesion = (ClsUsuario) session.getAttribute("usuario");
        
        try {
            int idUsuario = Integer.parseInt(request.getParameter("idUsuario"));
            String usuario = request.getParameter("usuario");
            String correo = request.getParameter("correo");
            
            System.out.println("Actualizando perfil BÁSICO:");
            System.out.println("   - ID: " + idUsuario);
            System.out.println("   - Nuevo usuario: " + usuario);
            System.out.println("   - Nuevo correo: " + correo);
            
            // Validaciones - SOLO el usuario es obligatorio
            if (usuario == null || usuario.trim().isEmpty()) {
                session.setAttribute("error", "El nombre de usuario es requerido");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            // El correo puede ser null o vacío - lo convertimos a null si está vacío
            if (correo != null && correo.trim().isEmpty()) {
                correo = null;
            }
            
            // Verificar que el usuario solo pueda modificar su propio perfil
            if (usuarioSesion == null || usuarioSesion.getIdUsuario() != idUsuario) {
                session.setAttribute("error", "No tiene permisos para modificar este perfil");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            // Verificar si el nuevo nombre de usuario ya existe (excluyendo el propio)
            if (!usuario.equals(usuarioSesion.getUsuario()) && 
                ClsUsuarioDAO.MtdExisteUsuario(usuario)) {
                session.setAttribute("error", "El nombre de usuario '" + usuario + "' ya está en uso");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            // Determinar si se cambió el nombre de usuario
            boolean cambioUsuario = !usuario.equals(usuarioSesion.getUsuario());
            
            // Actualizar en la base de datos (método básico)
            boolean exito = ClsUsuarioDAO.MtdActualizarPerfil(idUsuario, usuario, correo);
            
            if (exito) {
                if (cambioUsuario) {
                    // 🔐 INVALIDAR SESIÓN si se cambió el nombre de usuario
                    session.invalidate();
                    
                    // Crear nueva sesión para el mensaje
                    HttpSession nuevaSession = request.getSession(true);
                    nuevaSession.setAttribute("mensaje", "Nombre de usuario actualizado correctamente. Por seguridad, debe iniciar sesión nuevamente.");
                    
                    System.out.println("Perfil BÁSICO actualizado exitosamente para usuario ID: " + idUsuario);
                    System.out.println("Sesión cerrada por cambio de nombre de usuario");
                    
                    // Redirigir al login
                    response.sendRedirect("Login.jsp");
                    return;
                    
                } else {
                    // Solo actualizar el objeto en sesión si no cambió el usuario
                    ClsUsuario usuarioActualizado = ClsUsuarioDAO.MtdObtenerUsuarioConDetalles(idUsuario);
                    if (usuarioActualizado != null) {
                        session.setAttribute("usuario", usuarioActualizado);
                        session.setAttribute("mensaje", "Perfil actualizado correctamente");
                        System.out.println("Perfil BÁSICO actualizado exitosamente para usuario ID: " + idUsuario);
                    } else {
                        session.setAttribute("error", "Error al actualizar la sesión");
                    }
                    response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                }
            } else {
                session.setAttribute("error", "Error al actualizar el perfil en la base de datos");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "ID de usuario inválido");
            response.sendRedirect("ASISTENTE/MiPerfil.jsp");
        } catch (Exception e) {
            session.setAttribute("error", "Error al actualizar perfil: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect("ASISTENTE/MiPerfil.jsp");
        }
    }

    /**
     * Método para cambiar contraseña (se mantiene igual)
     */
    private void MtdCambiarPassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        
        try {
            int idUsuario = Integer.parseInt(request.getParameter("idUsuario"));
            String claveActual = request.getParameter("claveActual");
            String nuevaClave = request.getParameter("nuevaClave");
            String confirmarClave = request.getParameter("confirmarClave");
            
            System.out.println("Cambiando contraseña para usuario ID: " + idUsuario);
            
            // Validaciones
            if (claveActual == null || claveActual.trim().isEmpty()) {
                session.setAttribute("error", "La contraseña actual es requerida");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            if (nuevaClave == null || nuevaClave.trim().isEmpty()) {
                session.setAttribute("error", "La nueva contraseña es requerida");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            if (confirmarClave == null || confirmarClave.trim().isEmpty()) {
                session.setAttribute("error", "La confirmación de contraseña es requerida");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            if (!nuevaClave.equals(confirmarClave)) {
                session.setAttribute("error", "Las contraseñas no coinciden");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            if (nuevaClave.length() < 6) {
                session.setAttribute("error", "La contraseña debe tener al menos 6 caracteres");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            // Verificar que el usuario solo pueda cambiar su propia contraseña
            ClsUsuario usuarioSesion = (ClsUsuario) session.getAttribute("usuario");
            if (usuarioSesion == null || usuarioSesion.getIdUsuario() != idUsuario) {
                session.setAttribute("error", "No tiene permisos para cambiar esta contraseña");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            // Verificar contraseña actual
            boolean passwordCorrecto = ClsUsuarioDAO.MtdVerificarPassword(idUsuario, claveActual);
            if (!passwordCorrecto) {
                session.setAttribute("error", "La contraseña actual es incorrecta");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
                return;
            }
            
            // Cambiar contraseña en la base de datos (esto incrementará token_version)
            boolean exito = ClsUsuarioDAO.MtdCambiarPassword(idUsuario, nuevaClave);
            
            if (exito) {
                // INVALIDAR LA SESIÓN para forzar nuevo login
                session.invalidate();
                
                // Crear nueva sesión para el mensaje
                HttpSession nuevaSession = request.getSession(true);
                nuevaSession.setAttribute("mensaje", "Contraseña cambiada correctamente. Por seguridad, debe iniciar sesión nuevamente con su nueva contraseña.");
                
                System.out.println("Contraseña cambiada exitosamente para usuario ID: " + idUsuario);
                System.out.println("Sesión cerrada por cambio de contraseña - Token version incrementado");
                
                // Redirigir al login
                response.sendRedirect("Login.jsp");
                return; // Importante: return para evitar ejecución adicional
                
            } else {
                session.setAttribute("error", "Error al cambiar la contraseña en la base de datos");
                response.sendRedirect("ASISTENTE/MiPerfil.jsp");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "ID de usuario inválido");
            response.sendRedirect("ASISTENTE/MiPerfil.jsp");
        } catch (Exception e) {
            session.setAttribute("error", "Error al cambiar contraseña: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect("ASISTENTE/MiPerfil.jsp");
        }
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Servlet para gestión de usuarios - perfil y contraseñas";
    }// </editor-fold>
}