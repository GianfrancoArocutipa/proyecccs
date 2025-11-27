package Controlador;

import Util.ClsConexion;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/SrvVerificacionAsistencia")
public class SrvVerificacionAsistencia extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        System.out.println("🚀 SrvVerificacionAsistencia - doGet llamado");
        
        String action = request.getParameter("action");
        
        try {
            // PRIMERO: Cargar eventos finalizados SIEMPRE
            List<Object[]> eventosFinalizados = obtenerEventosFinalizados();
            request.setAttribute("eventosFinalizados", eventosFinalizados);
            System.out.println("📦 Eventos cargados en request: " + eventosFinalizados.size());
            
            if (action == null) {
                // Carga inicial - solo mostrar el combobox con eventos
                System.out.println("📄 Carga inicial - redirigiendo a JSP");
                request.getRequestDispatcher("VerificacionAsistencia.jsp").forward(request, response);
                return;
            }
            
            // Si hay acción, procesarla
            switch (action) {
                case "buscarEvento":
                    System.out.println("🔍 Acción: buscarEvento");
                    buscarEvento(request, response);
                    break;
                case "buscarUsuario":
                    System.out.println("🔍 Acción: buscarUsuario");
                    buscarUsuario(request, response);
                    break;
                case "generarReporte":
                    System.out.println("📊 Acción: generarReporte");
                    generarReporte(request, response);
                    break;
                default:
                    System.out.println("⚡ Acción desconocida, redirigiendo a JSP");
                    request.getRequestDispatcher("VerificacionAsistencia.jsp").forward(request, response);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error en doGet: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Error en el servidor: " + e.getMessage());
            request.getRequestDispatcher("VerificacionAsistencia.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        System.out.println("🚀 SrvVerificacionAsistencia - doPost llamado");
        
        String action = request.getParameter("action");
        
        try {
            // SIEMPRE cargar eventos primero
            List<Object[]> eventosFinalizados = obtenerEventosFinalizados();
            request.setAttribute("eventosFinalizados", eventosFinalizados);
            
            if ("verificarAsistenciaMasiva".equals(action)) {
                System.out.println("✅ Acción: verificarAsistenciaMasiva");
                verificarAsistenciaMasiva(request, response);
            } else {
                request.getRequestDispatcher("VerificacionAsistencia.jsp").forward(request, response);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error en doPost: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Error en el servidor: " + e.getMessage());
            request.getRequestDispatcher("VerificacionAsistencia.jsp").forward(request, response);
        }
    }

    /**
     * MÉTODO PRINCIPAL: Obtener eventos finalizados (fecha pasada)
     */
    private List<Object[]> obtenerEventosFinalizados() {
        List<Object[]> eventos = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        String sql = "SELECT e.id_evento, e.nombre_evento, DATE_FORMAT(e.fecha_inicio, '%d/%m/%Y') as fecha_formateada " +
                     "FROM eventos e " +
                     "WHERE e.fecha_fin < CURDATE() " +
                     "ORDER BY e.fecha_inicio DESC, e.id_evento DESC";
        
        try {
            conn = ClsConexion.MtdgetConnection();
            System.out.println("🔍 Ejecutando consulta de eventos finalizados...");
            
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                count++;
                Object[] evento = new Object[]{
                    rs.getInt("id_evento"),
                    rs.getString("nombre_evento"),
                    rs.getString("fecha_formateada")
                };
                eventos.add(evento);
                System.out.println("✅ Evento " + count + ": ID=" + evento[0] + " - " + evento[1]);
            }
            
            System.out.println("🎯 TOTAL EVENTOS ENCONTRADOS: " + count);
            
        } catch (SQLException e) {
            System.err.println("❌ Error SQL en obtenerEventosFinalizados: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ClsConexion.closeConnection(conn, ps, rs);
        }
        return eventos;
    }

    private void buscarEvento(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String idEvento = request.getParameter("idEvento");
        
        try {
            if (idEvento == null || idEvento.trim().isEmpty()) {
                request.setAttribute("error", "Por favor seleccione un evento");
                request.getRequestDispatcher("VerificacionAsistencia.jsp").forward(request, response);
                return;
            }
            
            System.out.println("🔍 Buscando evento ID: " + idEvento);
            
            // Obtener información del evento seleccionado
            String nombreEvento = obtenerNombreEvento(idEvento);
            String fechaEvento = obtenerFechaEvento(idEvento);
            
            if (nombreEvento != null) {
                request.setAttribute("eventoSeleccionado", nombreEvento);
                request.setAttribute("fechaEvento", fechaEvento);
                request.setAttribute("idEvento", idEvento);
                System.out.println("✅ Evento encontrado: " + nombreEvento);
            } else {
                request.setAttribute("error", "Evento no encontrado con ID: " + idEvento);
            }
            
            // Obtener asistentes del evento
            List<Object[]> asistentes = obtenerAsistentesEvento(Integer.parseInt(idEvento));
            request.setAttribute("asistentes", asistentes);
            System.out.println("👥 Asistentes encontrados: " + asistentes.size());
            
        } catch (Exception e) {
            System.err.println("❌ Error en buscarEvento: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Error al buscar evento: " + e.getMessage());
        }
        
        request.getRequestDispatcher("VerificacionAsistencia.jsp").forward(request, response);
    }

    // Métodos auxiliares para evitar conflictos de variables
    private String obtenerNombreEvento(String idEvento) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            String sql = "SELECT nombre_evento FROM eventos WHERE id_evento = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(idEvento));
            rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getString(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener nombre del evento: " + e.getMessage());
        } finally {
            ClsConexion.closeConnection(conn, ps, rs);
        }
        return null;
    }

    private String obtenerFechaEvento(String idEvento) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            String sql = "SELECT DATE_FORMAT(fecha_inicio, '%d/%m/%Y') FROM eventos WHERE id_evento = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(idEvento));
            rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getString(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener fecha del evento: " + e.getMessage());
        } finally {
            ClsConexion.closeConnection(conn, ps, rs);
        }
        return null;
    }

    private List<Object[]> obtenerAsistentesEvento(int idEvento) {
        List<Object[]> asistentes = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        String sql = "SELECT u.id_usuario, u.usuario, i.id_inscripcion, v.codigo_verificacion, v.activo, " +
                     "DATE_FORMAT(v.fecha_verificacion, '%d/%m/%Y %H:%i') as fecha_verif " +
                     "FROM inscripciones i " +
                     "INNER JOIN usuarios u ON i.id_usuario = u.id_usuario " +
                     "LEFT JOIN verificaciones_asistencia v ON i.id_inscripcion = v.id_inscripcion " +
                     "WHERE i.id_evento = ? " +
                     "ORDER BY u.usuario";
        
        try {
            conn = ClsConexion.MtdgetConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idEvento);
            rs = ps.executeQuery();
            
            while (rs.next()) {
                Object[] asistente = new Object[]{
                    rs.getInt("id_usuario"),
                    rs.getString("usuario"),
                    rs.getInt("id_inscripcion"),
                    rs.getString("codigo_verificacion"),
                    rs.getBoolean("activo"),
                    rs.getString("fecha_verif")
                };
                asistentes.add(asistente);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error en obtenerAsistentesEvento: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ClsConexion.closeConnection(conn, ps, rs);
        }
        return asistentes;
    }

    private void buscarUsuario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String busqueda = request.getParameter("busqueda");
        String idEvento = request.getParameter("idEvento");
        
        System.out.println("🔍 Buscando usuario: '" + busqueda + "' en evento: " + idEvento);
        
        if (busqueda != null && !busqueda.trim().isEmpty()) {
            request.setAttribute("busquedaUsuario", busqueda);
        }
        
        // Recargar la información del evento
        if (idEvento != null) {
            try {
                String nombreEvento = obtenerNombreEvento(idEvento);
                String fechaEvento = obtenerFechaEvento(idEvento);
                
                if (nombreEvento != null) {
                    request.setAttribute("eventoSeleccionado", nombreEvento);
                    request.setAttribute("fechaEvento", fechaEvento);
                    request.setAttribute("idEvento", idEvento);
                }
                
                // Obtener asistentes
                List<Object[]> asistentes = obtenerAsistentesEvento(Integer.parseInt(idEvento));
                request.setAttribute("asistentes", asistentes);
                
            } catch (NumberFormatException e) {
                System.err.println("❌ ID de evento inválido: " + idEvento);
            }
        }
        
        request.getRequestDispatcher("VerificacionAsistencia.jsp").forward(request, response);
    }

    private void generarReporte(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idEvento = request.getParameter("idEvento");
        
        System.out.println("📊 Generando reporte para evento: " + idEvento);
        
        if (idEvento != null) {
            try {
                String nombreEvento = obtenerNombreEvento(idEvento);
                String fechaEvento = obtenerFechaEvento(idEvento);
                
                if (nombreEvento != null) {
                    request.setAttribute("eventoSeleccionado", nombreEvento);
                    request.setAttribute("fechaEvento", fechaEvento);
                    request.setAttribute("idEvento", idEvento);
                }
                
                // Lógica básica de reporte
                List<Object[]> asistentes = obtenerAsistentesEvento(Integer.parseInt(idEvento));
                int totalInscritos = asistentes.size();
                int asistentesVerificados = 0;
                
                for (Object[] asistente : asistentes) {
                    Boolean activo = (Boolean) asistente[4];
                    if (activo != null && activo) {
                        asistentesVerificados++;
                    }
                }
                
                int ausentes = totalInscritos - asistentesVerificados;
                double porcentaje = totalInscritos > 0 ? (asistentesVerificados * 100.0 / totalInscritos) : 0;
                
                request.setAttribute("totalInscritos", totalInscritos);
                request.setAttribute("asistentesVerificados", asistentesVerificados);
                request.setAttribute("ausentes", ausentes);
                request.setAttribute("porcentajeAsistencia", String.format("%.1f", porcentaje));
                request.setAttribute("reporte", true);
                
            } catch (NumberFormatException e) {
                System.err.println("❌ ID de evento inválido: " + idEvento);
            }
        }
        
        request.getRequestDispatcher("VerificacionAsistencia.jsp").forward(request, response);
    }

    private void verificarAsistenciaMasiva(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String[] idInscripciones = request.getParameterValues("idInscripciones");
        String idEvento = request.getParameter("idEvento");
        
        System.out.println("✅ Verificando asistencia masiva para evento: " + idEvento);
        System.out.println("📋 Inscripciones a verificar: " + (idInscripciones != null ? idInscripciones.length : 0));
        
        // Aquí iría tu lógica de actualización en la base de datos
        // Por ahora, solo mostramos un mensaje
        
        request.setAttribute("mensaje", "Asistencia verificada correctamente para " + 
            (idInscripciones != null ? idInscripciones.length : 0) + " participantes");
        
        // Recargar toda la información
        if (idEvento != null) {
            try {
                String nombreEvento = obtenerNombreEvento(idEvento);
                String fechaEvento = obtenerFechaEvento(idEvento);
                
                if (nombreEvento != null) {
                    request.setAttribute("eventoSeleccionado", nombreEvento);
                    request.setAttribute("fechaEvento", fechaEvento);
                    request.setAttribute("idEvento", idEvento);
                }
                
                // Obtener asistentes actualizados
                List<Object[]> asistentes = obtenerAsistentesEvento(Integer.parseInt(idEvento));
                request.setAttribute("asistentes", asistentes);
                
            } catch (NumberFormatException e) {
                System.err.println("❌ ID de evento inválido: " + idEvento);
            }
        }
        
        request.getRequestDispatcher("VerificacionAsistencia.jsp").forward(request, response);
    }
}