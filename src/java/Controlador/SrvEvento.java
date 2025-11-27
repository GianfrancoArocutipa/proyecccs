package Controlador;

import DAO.ClsEventoDAO;
import Modelo.ClsEventos;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "SrvEvento", urlPatterns = {"/SrvEvento"})
public class SrvEvento extends HttpServlet {
    private ClsEventoDAO eventoDAO = new ClsEventoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        
        System.out.println("🔍 Acción recibida en SrvEvento: " + action);
        
        try {
            if ("crear".equals(action)) {
                crearEvento(request, response, session);
            } else if ("actualizar".equals(action)) {
                actualizarEvento(request, response, session);
            } else if ("eliminar".equals(action)) {
                eliminarEvento(request, response, session);
            } else {
                session.setAttribute("error", "Acción no válida");
                response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
            }
        } catch (Exception e) {
            System.err.println("💥 Error en SrvEvento: " + e.getMessage());
            e.printStackTrace();
            session.setAttribute("error", "Error interno del sistema: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
        }
    }
    
    private void crearEvento(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws ServletException, IOException {

        try {
            System.out.println("🎯 Iniciando creación de evento...");

            // DEBUG: Mostrar todos los parámetros recibidos
            System.out.println("📋 Parámetros recibidos:");
            Enumeration<String> paramNames = request.getParameterNames();
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String[] paramValues = request.getParameterValues(paramName);
                System.out.println("   " + paramName + ": " + java.util.Arrays.toString(paramValues));
            }

            // Obtener parámetros adicionales
            boolean esCompuesto = "true".equals(request.getParameter("eventoCompuesto"));
            boolean eventoPago = "true".equals(request.getParameter("eventoPago"));

            System.out.println("📊 Configuración evento:");
            System.out.println("   Es compuesto: " + esCompuesto);
            System.out.println("   Es pago: " + eventoPago);

            // Crear evento principal
            ClsEventos eventoPrincipal = mapearEventoDesdeRequest(request);
            eventoPrincipal.setEventoPago(eventoPago);

            // ✅ **CORRECCIÓN CRÍTICA: Aplicar lógica de escritorio para eventos compuestos**
            if (esCompuesto) {
                // Para eventos compuestos, aplicar la misma lógica que en escritorio
                LocalDate fechaInicio = eventoPrincipal.getFechaInicio();
                LocalDate fechaFin = eventoPrincipal.getFechaFin();
                
                if (fechaInicio != null && fechaFin != null) {
                    long diasDiferencia = java.time.temporal.ChronoUnit.DAYS.between(fechaInicio, fechaFin);
                    
                    // ✅ SI ES EVENTO DE LARGA DURACIÓN (2+ DÍAS), LIMPIAR HORAS PRINCIPALES
                    if (diasDiferencia >= 1) {
                        eventoPrincipal.setHoraInicio(null);
                        eventoPrincipal.setHoraFin(null);
                        System.out.println("✅ Horas principales limpiadas para evento compuesto de larga duración (" + diasDiferencia + " días)");
                    }
                }
                
                // ✅ PARA EVENTOS COMPUESTOS, EL PONENTE PRINCIPAL PUEDE SER NULL
                // (los ponentes van en los sub-eventos)
                if (eventoPrincipal.getPonente() != null && eventoPrincipal.getPonente().trim().isEmpty()) {
                    eventoPrincipal.setPonente(null);
                }
            }

            System.out.println("📝 Datos del evento después de ajustes:");
            System.out.println("   Tipo: " + eventoPrincipal.getTipoEvento());
            System.out.println("   Nombre: " + eventoPrincipal.getNombre());
            System.out.println("   Fecha Inicio: " + eventoPrincipal.getFechaInicio());
            System.out.println("   Fecha Fin: " + eventoPrincipal.getFechaFin());
            System.out.println("   Hora Inicio: " + eventoPrincipal.getHoraInicio());
            System.out.println("   Hora Fin: " + eventoPrincipal.getHoraFin());
            System.out.println("   Ponente: " + eventoPrincipal.getPonente());
            System.out.println("   Aforo Máximo: " + eventoPrincipal.getAforoMaximo());
            System.out.println("   Evento Pago: " + eventoPrincipal.isEventoPago());
            System.out.println("   Es Compuesto: " + esCompuesto);

            // ✅ CORREGIDO: Pasar el parámetro esCompuesto a la validación
            String erroresValidacion = eventoPrincipal.validar(esCompuesto);
            if (erroresValidacion != null) {
                System.err.println("❌ Errores de validación: " + erroresValidacion);
                session.setAttribute("error", "Errores de validación:\n" + erroresValidacion);
                response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
                return;
            }

            // Verificar si ya existe un evento con el mismo nombre
            if (eventoDAO.existeEventoPorNombre(eventoPrincipal.getNombre())) {
                session.setAttribute("error", "❌ Ya existe un evento con el nombre: " + eventoPrincipal.getNombre());
                response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
                return;
            }

            boolean resultado;
            List<ClsEventos> subEventos = new ArrayList<>();

            if (esCompuesto) {
                // Crear evento compuesto con sub-eventos
                subEventos = mapearSubEventosDesdeRequest(request);
                System.out.println("🔍 Sub-eventos encontrados: " + subEventos.size());

                if (subEventos.isEmpty()) {
                    session.setAttribute("error", "❌ Los eventos compuestos deben tener al menos un sub-evento");
                    response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
                    return;
                }

                // VALIDAR SUB-EVENTOS USANDO EL MODELO
                StringBuilder erroresSubEventos = new StringBuilder();
                for (ClsEventos subEvento : subEventos) {
                    String errorSubEvento = subEvento.validarSubEvento(eventoPrincipal);
                    if (errorSubEvento != null) {
                        erroresSubEventos.append("Sub-evento '")
                                       .append(subEvento.getNombre() != null ? subEvento.getNombre() : "Sin nombre")
                                       .append("': ")
                                       .append(errorSubEvento)
                                       .append("\n");
                    }
                }

                if (erroresSubEventos.length() > 0) {
                    session.setAttribute("error", "Errores en sub-eventos:\n" + erroresSubEventos.toString());
                    response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
                    return;
                }

                resultado = eventoDAO.crearEventoCompuesto(eventoPrincipal, subEventos);

            } else {
                // ✅ Crear evento simple - asegurar que el ponente esté presente
                if (eventoPrincipal.getPonente() == null || eventoPrincipal.getPonente().trim().isEmpty()) {
                    session.setAttribute("error", "❌ El ponente es obligatorio para eventos simples");
                    response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
                    return;
                }
                
                resultado = eventoDAO.crearEvento(eventoPrincipal);
            }

            if (resultado) {
                String mensaje = esCompuesto ? 
                    "🎉 Evento compuesto '" + eventoPrincipal.getNombre() + "' creado exitosamente con " + 
                    subEventos.size() + " sub-eventos" :
                    "🎉 Evento '" + eventoPrincipal.getNombre() + "' creado exitosamente";

                session.setAttribute("success", mensaje);
                System.out.println("✅ " + mensaje);
                response.sendRedirect(request.getContextPath() + "/ADMIN/AdminEventos.jsp");
            } else {
                String errorMsg = "❌ Error al crear el evento en la base de datos. Verifique los logs para más detalles.";
                session.setAttribute("error", errorMsg);
                System.err.println(errorMsg);
                response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
            }

        } catch (DateTimeParseException e) {
            System.err.println("📅 Error de formato de fecha/hora: " + e.getMessage());
            session.setAttribute("error", "Error en el formato de fecha u hora: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
        } catch (NumberFormatException e) {
            System.err.println("🔢 Error de formato numérico: " + e.getMessage());
            session.setAttribute("error", "Error en el formato numérico (aforo): " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
        } catch (Exception e) {
            System.err.println("💥 Error inesperado al crear evento: " + e.getMessage());
            e.printStackTrace();
            session.setAttribute("error", "Error inesperado: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/ADMIN/CrearEventos.jsp");
        }
    }
    
    private List<ClsEventos> mapearSubEventosDesdeRequest(HttpServletRequest request) {
        List<ClsEventos> subEventos = new ArrayList<>();
        
        // Obtener parámetros de sub-eventos usando el formato correcto
        String[] nombres = request.getParameterValues("subeventos[][nombre]");
        if (nombres == null) {
            System.out.println("❌ No se encontraron sub-eventos en la request");
            return subEventos;
        }
        
        System.out.println("🔍 Encontrados " + nombres.length + " sub-eventos");
        
        for (int i = 0; i < nombres.length; i++) {
            String nombre = nombres[i];
            if (nombre != null && !nombre.trim().isEmpty()) {
                ClsEventos subEvento = new ClsEventos();
                
                // Usar el método auxiliar para obtener cada parámetro por índice
                subEvento.setTipoEvento(getParameterByIndex(request, "subeventos[][tipo]", i));
                subEvento.setNombre(nombre);
                subEvento.setPonente(getParameterByIndex(request, "subeventos[][ponente]", i));
                
                // Fecha
                String fechaStr = getParameterByIndex(request, "subeventos[][fecha]", i);
                if (fechaStr != null && !fechaStr.trim().isEmpty()) {
                    try {
                        subEvento.setFechaInicio(LocalDate.parse(fechaStr));
                        subEvento.setFechaFin(LocalDate.parse(fechaStr)); // Misma fecha para sub-eventos
                    } catch (DateTimeParseException e) {
                        System.err.println("❌ Error parseando fecha de sub-evento: " + fechaStr);
                    }
                }
                
                // Hora Inicio
                String horaInicioStr = getParameterByIndex(request, "subeventos[][horaInicio]", i);
                if (horaInicioStr != null && !horaInicioStr.trim().isEmpty()) {
                    try {
                        subEvento.setHoraInicio(LocalTime.parse(horaInicioStr));
                    } catch (DateTimeParseException e) {
                        System.err.println("❌ Error parseando hora inicio de sub-evento: " + horaInicioStr);
                    }
                }
                
                // Hora Fin
                String horaFinStr = getParameterByIndex(request, "subeventos[][horaFin]", i);
                if (horaFinStr != null && !horaFinStr.trim().isEmpty()) {
                    try {
                        subEvento.setHoraFin(LocalTime.parse(horaFinStr));
                    } catch (DateTimeParseException e) {
                        System.err.println("❌ Error parseando hora fin de sub-evento: " + horaFinStr);
                    }
                }
                
                // Aforo por defecto para sub-eventos
                subEvento.setAforoMaximo(50);
                subEvento.setAforoActual(0);
                subEvento.setIdEstado(4); // Pendiente
                subEvento.setEventoPago(false); // Los sub-eventos heredan el pago del principal
                
                subEventos.add(subEvento);
                
                System.out.println("📝 Sub-evento " + i + " mapeado:");
                System.out.println("   Nombre: " + subEvento.getNombre());
                System.out.println("   Tipo: " + subEvento.getTipoEvento());
                System.out.println("   Fecha: " + subEvento.getFechaInicio());
                System.out.println("   Hora Inicio: " + subEvento.getHoraInicio());
                System.out.println("   Hora Fin: " + subEvento.getHoraFin());
                System.out.println("   Ponente: " + subEvento.getPonente());
            }
        }
        
        System.out.println("✅ Total sub-eventos mapeados: " + subEventos.size());
        return subEventos;
    }
    
    // MÉTODO AUXILIAR para obtener parámetros por índice
    private String getParameterByIndex(HttpServletRequest request, String paramName, int index) {
        String[] values = request.getParameterValues(paramName);
        if (values != null && index < values.length) {
            return values[index];
        }
        return null;
    }
    
    private void actualizarEvento(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws ServletException, IOException {
        
        try {
            String idEventoStr = request.getParameter("idEvento");
            if (idEventoStr == null || idEventoStr.trim().isEmpty()) {
                session.setAttribute("error", "ID de evento no especificado");
                response.sendRedirect(request.getContextPath() + "/ADMIN/AdminEventos.jsp");
                return;
            }
            
            int idEvento = Integer.parseInt(idEventoStr);
            ClsEventos eventoExistente = eventoDAO.obtenerEventoPorId(idEvento);
            
            if (eventoExistente == null) {
                session.setAttribute("error", "Evento no encontrado");
                response.sendRedirect(request.getContextPath() + "/ADMIN/AdminEventos.jsp");
                return;
            }
            
            // Obtener parámetros adicionales para actualización
            boolean eventoPago = "true".equals(request.getParameter("eventoPago"));
            
            // Actualizar datos del evento
            ClsEventos eventoActualizado = mapearEventoDesdeRequest(request);
            eventoActualizado.setIdEvento(idEvento);
            eventoActualizado.setEventoPago(eventoPago);
            
            // USAR VALIDACIÓN DEL MODELO
            String erroresValidacion = eventoActualizado.validar();
            if (erroresValidacion != null) {
                session.setAttribute("error", ClsEventos.obtenerMensajeError(erroresValidacion));
                response.sendRedirect(request.getContextPath() + "/ADMIN/GestionEventos.jsp?id=" + idEvento);
                return;
            }
            
            boolean resultado = eventoDAO.actualizarEvento(eventoActualizado);
            
            if (resultado) {
                session.setAttribute("success", "Evento actualizado exitosamente");
                response.sendRedirect(request.getContextPath() + "/ADMIN/AdminEventos.jsp");
            } else {
                session.setAttribute("error", "Error al actualizar el evento");
                response.sendRedirect(request.getContextPath() + "/ADMIN/GestionEventos.jsp?id=" + idEvento);
            }
            
        } catch (Exception e) {
            System.err.println("💥 Error al actualizar evento: " + e.getMessage());
            session.setAttribute("error", "Error al actualizar evento: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/ADMIN/AdminEventos.jsp");
        }
    }
    
    private void eliminarEvento(HttpServletRequest request, HttpServletResponse response, HttpSession session) 
            throws ServletException, IOException {
        
        try {
            String idEventoStr = request.getParameter("idEvento");
            if (idEventoStr == null || idEventoStr.trim().isEmpty()) {
                session.setAttribute("error", "ID de evento no especificado");
                response.sendRedirect(request.getContextPath() + "/ADMIN/AdminEventos.jsp");
                return;
            }
            
            int idEvento = Integer.parseInt(idEventoStr);
            boolean resultado = eventoDAO.eliminarEvento(idEvento);
            
            if (resultado) {
                session.setAttribute("success", "Evento eliminado exitosamente");
            } else {
                session.setAttribute("error", "Error al eliminar el evento");
            }
            
            response.sendRedirect(request.getContextPath() + "/ADMIN/AdminEventos.jsp");
            
        } catch (Exception e) {
            System.err.println("💥 Error al eliminar evento: " + e.getMessage());
            session.setAttribute("error", "Error al eliminar evento: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/ADMIN/AdminEventos.jsp");
        }
    }
    
    private ClsEventos mapearEventoDesdeRequest(HttpServletRequest request) {
        ClsEventos evento = new ClsEventos();
        
        // Campos obligatorios
        evento.setTipoEvento(request.getParameter("tipoEvento"));
        evento.setNombre(request.getParameter("nombreEvento"));
        
        // Ponente (opcional para eventos compuestos, obligatorio para simples)
        String ponente = request.getParameter("ponente");
        if (ponente != null && !ponente.trim().isEmpty()) {
            evento.setPonente(ponente.trim());
        }
        
        // Fecha de inicio (obligatoria)
        String fechaInicioStr = request.getParameter("fechaInicio");
        if (fechaInicioStr != null && !fechaInicioStr.trim().isEmpty()) {
            try {
                evento.setFechaInicio(LocalDate.parse(fechaInicioStr));
            } catch (DateTimeParseException e) {
                System.err.println("❌ Error parseando fecha inicio: " + fechaInicioStr);
                throw e;
            }
        }
        
        // Fecha fin (opcional)
        String fechaFinStr = request.getParameter("fechaFin");
        if (fechaFinStr != null && !fechaFinStr.trim().isEmpty()) {
            try {
                evento.setFechaFin(LocalDate.parse(fechaFinStr));
            } catch (DateTimeParseException e) {
                System.err.println("❌ Error parseando fecha fin: " + fechaFinStr);
                // No lanzar excepción, es opcional
            }
        }
        
        // Hora inicio (opcional)
        String horaInicioStr = request.getParameter("horaInicio");
        if (horaInicioStr != null && !horaInicioStr.trim().isEmpty()) {
            try {
                evento.setHoraInicio(LocalTime.parse(horaInicioStr));
            } catch (DateTimeParseException e) {
                System.err.println("❌ Error parseando hora inicio: " + horaInicioStr);
                // No lanzar excepción, es opcional
            }
        }
        
        // Hora fin (opcional)
        String horaFinStr = request.getParameter("horaFin");
        if (horaFinStr != null && !horaFinStr.trim().isEmpty()) {
            try {
                evento.setHoraFin(LocalTime.parse(horaFinStr));
            } catch (DateTimeParseException e) {
                System.err.println("❌ Error parseando hora fin: " + horaFinStr);
                // No lanzar excepción, es opcional
            }
        }
        
        // Fecha límite inscripción (opcional)
        String fechaLimiteStr = request.getParameter("fechaLimiteInscripcion");
        if (fechaLimiteStr != null && !fechaLimiteStr.trim().isEmpty()) {
            try {
                // Convertir de formato HTML5 datetime-local a LocalDateTime
                LocalDateTime fechaLimite = LocalDateTime.parse(fechaLimiteStr.replace(" ", "T"));
                evento.setFechaLimiteInscripcion(fechaLimite);
            } catch (DateTimeParseException e) {
                System.err.println("❌ Error parseando fecha límite: " + fechaLimiteStr);
                // No lanzar excepción, es opcional
            }
        }
        
        // Aforo máximo (obligatorio)
        String aforoMaximoStr = request.getParameter("aforoMaximo");
        if (aforoMaximoStr != null && !aforoMaximoStr.trim().isEmpty()) {
            try {
                evento.setAforoMaximo(Integer.parseInt(aforoMaximoStr));
            } catch (NumberFormatException e) {
                System.err.println("❌ Error parseando aforo máximo: " + aforoMaximoStr);
                throw e;
            }
        } else {
            // Valor por defecto si no se especifica
            evento.setAforoMaximo(50);
        }
        
        // Estado (obligatorio)
        String idEstadoStr = request.getParameter("idEstado");
        if (idEstadoStr != null && !idEstadoStr.trim().isEmpty()) {
            try {
                evento.setIdEstado(Integer.parseInt(idEstadoStr));
            } catch (NumberFormatException e) {
                System.err.println("❌ Error parseando estado: " + idEstadoStr);
                // Usar valor por defecto (4 = Pendiente)
                evento.setIdEstado(4);
            }
        } else {
            evento.setIdEstado(4); // Pendiente por defecto
        }
        
        return evento;
    }
}