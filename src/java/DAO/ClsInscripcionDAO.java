package DAO;

import Modelo.ClsEvento1;
import Modelo.ClsEventos;
import Util.ClsConexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ClsInscripcionDAO {
    
    public boolean verificarInscripcion(int idUsuario, int idEvento) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_usuario = ? AND id_evento = ?";
        
        try (Connection conn =  ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    
    public boolean crearInscripcion(int idUsuario, int idEvento) throws SQLException {
        String sql = "INSERT INTO inscripciones (id_inscripcion, id_usuario, id_evento, fecha_inscripcion) " +
                   "VALUES (?, ?, ?, NOW())";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Obtener próximo ID
            int nextId = obtenerProximoId();
            
            stmt.setInt(1, nextId);
            stmt.setInt(2, idUsuario);
            stmt.setInt(3, idEvento);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<ClsEvento1> obtenerEventosInscritosPorUsuario(int idUsuario) throws SQLException {
        List<ClsEvento1> eventos = new ArrayList<>();

        // CONSULTA MODIFICADA: Excluir eventos que son padres de otros eventos
        String sql = "SELECT e.*, es.nombre_estado " +
                    "FROM eventos e " +
                    "INNER JOIN estado es ON e.id_estado = es.id_estado " +
                    "INNER JOIN inscripciones i ON e.id_evento = i.id_evento " +
                    "WHERE i.id_usuario = ? " +
                    "AND e.id_evento NOT IN ( " +
                    "    SELECT DISTINCT id_evento_padre " +
                    "    FROM eventos " +
                    "    WHERE id_evento_padre IS NOT NULL " +
                    ") " + // ✅ EXCLUIR eventos que son padres
                    "ORDER BY e.fecha_inicio DESC, e.hora_inicio";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    eventos.add(mapearEvento(rs));
                }
            }
        }

        System.out.println("✅ Eventos inscritos encontrados (excluyendo padres): " + eventos.size());
        return eventos;
    }
    
    public int obtenerTotalInscripcionesPorEvento(int idEvento) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
    
    public boolean eliminarInscripcion(int idUsuario, int idEvento) throws SQLException {
        String sql = "DELETE FROM inscripciones WHERE id_usuario = ? AND id_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    private ClsEvento1 mapearEvento(ResultSet rs) throws SQLException {
        ClsEvento1 evento = new ClsEvento1();
        evento.setIdEvento(rs.getInt("id_evento"));
        evento.setTipoEvento(rs.getString("tipo_evento"));
        evento.setNombreEvento(rs.getString("nombre_evento"));

        // Manejo de fechas...
        Date fechaInicio = rs.getDate("fecha_inicio");
        evento.setFechaInicio(fechaInicio != null ? fechaInicio.toLocalDate() : null);

        Date fechaFin = rs.getDate("fecha_fin");
        evento.setFechaFin(fechaFin != null ? fechaFin.toLocalDate() : null);

        Time horaInicio = rs.getTime("hora_inicio");
        evento.setHoraInicio(horaInicio != null ? horaInicio.toLocalTime() : null);

        Time horaFin = rs.getTime("hora_fin");
        evento.setHoraFin(horaFin != null ? horaFin.toLocalTime() : null);

        Timestamp fechaLimite = rs.getTimestamp("fecha_limite_inscripcion");
        evento.setFechaLimiteInscripcion(fechaLimite != null ? fechaLimite.toLocalDateTime() : null);

        evento.setAforoMaximo(rs.getInt("aforo_maximo"));
        evento.setAforoActual(rs.getInt("aforo_actual"));
        evento.setNombreEstado(rs.getString("nombre_estado"));

        // Información de subeventos pre-calculada en la misma consulta
        int idEventoPadre = rs.getInt("id_evento_padre");
        if (!rs.wasNull()) {
            evento.setIdEventoPadre(idEventoPadre);
        } else {
            evento.setIdEventoPadre(null);
        }

        Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
        evento.setFechaCreacion(fechaCreacion != null ? fechaCreacion.toLocalDateTime() : null);
        evento.setNotificacionEnviada(rs.getBoolean("notificacion_enviada"));
        evento.setPonente(rs.getString("ponente"));

        return evento;
    }
    
    private int obtenerProximoId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_inscripcion), 0) + 1 FROM inscripciones";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 1;
    }
    
    /**
     * Sincroniza todos los aforos de eventos con el conteo real de inscripciones
     */
    public boolean sincronizarTodosLosAforos() {
        String sql = "UPDATE eventos e " +
                    "SET e.aforo_actual = (" +
                    "    SELECT COUNT(*) FROM inscripciones i WHERE i.id_evento = e.id_evento" +
                    ")";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            int filasActualizadas = pstmt.executeUpdate();
            System.out.println("🔄 Aforos sincronizados - Eventos actualizados: " + filasActualizadas);
            return filasActualizadas > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al sincronizar aforos: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Obtiene el ID de la inscripción más reciente de un usuario en un evento
     */
    public int obtenerIdInscripcionReciente(int idUsuario, int idEvento) {
        String sql = "SELECT id_inscripcion FROM inscripciones WHERE id_usuario = ? AND id_evento = ? ORDER BY fecha_inscripcion DESC LIMIT 1";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int idInscripcion = rs.getInt("id_inscripcion");
                    System.out.println("📋 ID Inscripción encontrado: " + idInscripcion);
                    return idInscripcion;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener ID de inscripción: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("❌ No se encontró ID de inscripción para usuario: " + idUsuario + ", evento: " + idEvento);
        return 0;
    }
    
    /**
     * Actualiza el aforo actual de un evento específico
     */
    public boolean actualizarAforoActual(int idEvento, int nuevoAforo) {
        String sql = "UPDATE eventos SET aforo_actual = ? WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, nuevoAforo);
            stmt.setInt(2, idEvento);
            
            int resultado = stmt.executeUpdate();
            System.out.println("📊 Aforo actualizado - Evento: " + idEvento + ", Nuevo aforo: " + nuevoAforo);
            return resultado > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar aforo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Obtener asistentes con información de verificación para un evento
     */
    public List<Object[]> obtenerAsistentesConVerificacion(int idEvento) {
        List<Object[]> asistentes = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.usuario, i.id_inscripcion, v.codigo_verificacion " +
                     "FROM inscripciones i " +
                     "JOIN usuarios u ON i.id_usuario = u.id_usuario " +
                     "LEFT JOIN verificaciones_asistencia v ON i.id_inscripcion = v.id_inscripcion " +
                     "WHERE i.id_evento = ? ORDER BY u.usuario";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] asistente = {
                        rs.getInt("id_usuario"),
                        rs.getString("usuario"),
                        rs.getInt("id_inscripcion"),
                        rs.getString("codigo_verificacion")
                    };
                    asistentes.add(asistente);
                }
            }
            
            System.out.println("✅ Asistentes con verificación encontrados: " + asistentes.size() + " para evento: " + idEvento);
            
        } catch (SQLException e) {
            System.err.println("Error al obtener asistentes con verificación: " + e.getMessage());
            e.printStackTrace();
        }
        return asistentes;
    }

    /**
     * Buscar asistentes por nombre dentro de un evento
     */
    public List<Object[]> buscarAsistentesPorNombre(int idEvento, String busqueda) {
        List<Object[]> asistentes = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.usuario, i.id_inscripcion, v.codigo_verificacion " +
                     "FROM inscripciones i " +
                     "JOIN usuarios u ON i.id_usuario = u.id_usuario " +
                     "LEFT JOIN verificaciones_asistencia v ON i.id_inscripcion = v.id_inscripcion " +
                     "WHERE i.id_evento = ? AND u.usuario LIKE ? ORDER BY u.usuario";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            stmt.setString(2, "%" + busqueda + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] asistente = {
                        rs.getInt("id_usuario"),
                        rs.getString("usuario"),
                        rs.getInt("id_inscripcion"),
                        rs.getString("codigo_verificacion")
                    };
                    asistentes.add(asistente);
                }
            }
            
            System.out.println("🔍 Asistentes encontrados con búsqueda '" + busqueda + "': " + asistentes.size());
            
        } catch (SQLException e) {
            System.err.println("Error al buscar asistentes por nombre: " + e.getMessage());
            e.printStackTrace();
        }
        return asistentes;
    }

    /**
     * Contar inscritos por evento
     */
    public int contarInscritosPorEvento(int idEvento) {
        String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    System.out.println("📊 Total inscritos en evento " + idEvento + ": " + count);
                    return count;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al contar inscritos por evento: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Verificar si un usuario está inscrito en un evento
     */
    public boolean estaInscrito(int idUsuario, int idEvento) {
        String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_usuario = ? AND id_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                boolean inscrito = rs.next() && rs.getInt(1) > 0;
                System.out.println("🔍 Usuario " + idUsuario + " inscrito en evento " + idEvento + ": " + inscrito);
                return inscrito;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar inscripción: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Obtener todas las inscripciones de un evento
     */
    public List<Object[]> obtenerInscripcionesPorEvento(int idEvento) {
        List<Object[]> inscripciones = new ArrayList<>();
        String sql = "SELECT i.id_inscripcion, u.id_usuario, u.usuario, u.correo, i.fecha_inscripcion " +
                     "FROM inscripciones i " +
                     "JOIN usuarios u ON i.id_usuario = u.id_usuario " +
                     "WHERE i.id_evento = ? ORDER BY i.fecha_inscripcion DESC";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] inscripcion = {
                        rs.getInt("id_inscripcion"),
                        rs.getInt("id_usuario"),
                        rs.getString("usuario"),
                        rs.getString("correo"),
                        rs.getTimestamp("fecha_inscripcion")
                    };
                    inscripciones.add(inscripcion);
                }
            }
            
            System.out.println("📋 Inscripciones encontradas para evento " + idEvento + ": " + inscripciones.size());
            
        } catch (SQLException e) {
            System.err.println("Error al obtener inscripciones por evento: " + e.getMessage());
            e.printStackTrace();
        }
        return inscripciones;
    }

    /**
     * Eliminar todas las inscripciones de un evento
     */
    public boolean eliminarInscripcionesPorEvento(int idEvento) {
        String sql = "DELETE FROM inscripciones WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            
            int filasEliminadas = stmt.executeUpdate();
            System.out.println("🗑️ Inscripciones eliminadas del evento " + idEvento + ": " + filasEliminadas);
            
            return filasEliminadas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al eliminar inscripciones por evento: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Obtener estadísticas de inscripciones por evento
     */
    public Object[] obtenerEstadisticasInscripciones(int idEvento) {
        String sql = "SELECT " +
                     "COUNT(*) as total_inscritos, " +
                     "COUNT(DISTINCT i.id_usuario) as usuarios_unicos, " +
                     "MIN(i.fecha_inscripcion) as primera_inscripcion, " +
                     "MAX(i.fecha_inscripcion) as ultima_inscripcion " +
                     "FROM inscripciones i " +
                     "WHERE i.id_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Object[] estadisticas = {
                        rs.getInt("total_inscritos"),
                        rs.getInt("usuarios_unicos"),
                        rs.getTimestamp("primera_inscripcion"),
                        rs.getTimestamp("ultima_inscripcion")
                    };
                    return estadisticas;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener estadísticas de inscripciones: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Object[]> obtenerAsistentesConVerificacionCompleta(int idEvento) throws SQLException {
        List<Object[]> asistentes = new ArrayList<>();
        
        String sql = "SELECT " +
                     "u.id_usuario, " +
                     "u.usuario, " +
                     "i.id_inscripcion, " +
                     "va.codigo_verificacion, " +
                     "COALESCE(va.activo, 1) as activo, " +
                     "va.fecha_verificacion " +
                     "FROM inscripciones i " +
                     "INNER JOIN usuarios u ON i.id_usuario = u.id_usuario " +
                     "LEFT JOIN verificaciones_asistencia va ON i.id_inscripcion = va.id_inscripcion " +
                     "WHERE i.id_evento = ? " +
                     "ORDER BY u.usuario";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] fila = new Object[6];
                    fila[0] = rs.getInt("id_usuario");
                    fila[1] = rs.getString("usuario");
                    fila[2] = rs.getInt("id_inscripcion");
                    fila[3] = rs.getString("codigo_verificacion");
                    fila[4] = rs.getBoolean("activo");
                    fila[5] = rs.getTimestamp("fecha_verificacion");
                    
                    asistentes.add(fila);
                }
            }
        }
        
        System.out.println("📋 Asistentes con verificación completa para evento " + idEvento + ": " + asistentes.size());
        return asistentes;
    }

    public List<ClsEventos> obtenerSubeventosPorEventoPadreComoClsEventos(int idEventoPadre) throws SQLException {
        List<ClsEventos> subeventos = new ArrayList<>();
        
        String sql = "SELECT e.* FROM eventos e " +
                    "WHERE e.id_evento_padre = ? " +
                    "AND e.fecha_inicio >= CURDATE() " +
                    "AND e.id_estado IN (1, 4) " +
                    "ORDER BY e.fecha_inicio, e.hora_inicio";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEventoPadre);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subeventos.add(mapearEventoCompleto(rs));
                }
            }
        }
        
        System.out.println("🔍 Subeventos encontrados para evento padre " + idEventoPadre + ": " + subeventos.size());
        return subeventos;
    }

    /**
     * Método auxiliar para mapear ResultSet a ClsEventos
     */
    private ClsEventos mapearEventoCompleto(ResultSet rs) throws SQLException {
        ClsEventos evento = new ClsEventos();
        evento.setIdEvento(rs.getInt("id_evento"));
        evento.setTipoEvento(rs.getString("tipo_evento"));
        evento.setNombre(rs.getString("nombre_evento"));
        
        Date fechaInicio = rs.getDate("fecha_inicio");
        evento.setFechaInicio(fechaInicio != null ? fechaInicio.toLocalDate() : null);
        
        Date fechaFin = rs.getDate("fecha_fin");
        evento.setFechaFin(fechaFin != null ? fechaFin.toLocalDate() : null);
        
        Time horaInicio = rs.getTime("hora_inicio");
        evento.setHoraInicio(horaInicio != null ? horaInicio.toLocalTime() : null);
        
        Time horaFin = rs.getTime("hora_fin");
        evento.setHoraFin(horaFin != null ? horaFin.toLocalTime() : null);
        
        Timestamp fechaLimite = rs.getTimestamp("fecha_limite_inscripcion");
        evento.setFechaLimiteInscripcion(fechaLimite != null ? fechaLimite.toLocalDateTime() : null);
        
        evento.setAforoMaximo(rs.getInt("aforo_maximo"));
        evento.setAforoActual(rs.getInt("aforo_actual"));
        evento.setIdEstado(rs.getInt("id_estado"));
        
        int idEventoPadre = rs.getInt("id_evento_padre");
        if (!rs.wasNull()) {
            evento.setIdEventoPadre(idEventoPadre);
        }
        
        evento.setEventoPago(rs.getBoolean("evento_pago"));
        evento.setPonente(rs.getString("ponente"));
        
        return evento;
    }

    public boolean puedeInscribirse(int idUsuario, int idEvento) throws SQLException {
        System.out.println("🔍 Verificando inscripción - Usuario: " + idUsuario + ", Evento: " + idEvento);

        // 1. Obtener información del evento a inscribir
        String sqlEvento = "SELECT fecha_inicio, hora_inicio, hora_fin, id_evento_padre FROM eventos WHERE id_evento = ?";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlEvento)) {

            stmt.setInt(1, idEvento);
            ResultSet rsEvento = stmt.executeQuery();

            if (!rsEvento.next()) {
                System.out.println("❌ Evento no existe: " + idEvento);
                return false; // Evento no existe
            }

            Date fechaEvento = rsEvento.getDate("fecha_inicio");
            Time horaInicioEvento = rsEvento.getTime("hora_inicio");
            Time horaFinEvento = rsEvento.getTime("hora_fin");
            Integer idEventoPadre = rsEvento.getObject("id_evento_padre") != null ? 
                                   rsEvento.getInt("id_evento_padre") : null;

            System.out.println("📅 Evento a inscribir - Fecha: " + fechaEvento + 
                             ", Horario: " + horaInicioEvento + " - " + horaFinEvento +
                             ", Evento Padre: " + idEventoPadre);

            // 2. Obtener todos los eventos en los que el usuario está inscrito para la misma fecha
            String sqlInscritos = "SELECT e.id_evento, e.nombre_evento, e.fecha_inicio, e.hora_inicio, e.hora_fin, " +
                                 "e.id_evento_padre, ep.id_evento_padre as padre_evento_padre " +
                                 "FROM inscripciones i " +
                                 "INNER JOIN eventos e ON i.id_evento = e.id_evento " +
                                 "LEFT JOIN eventos ep ON e.id_evento_padre = ep.id_evento " +
                                 "WHERE i.id_usuario = ? AND e.fecha_inicio = ? AND e.id_estado IN (4,5)"; // Estados Pendiente y Publicado

            try (PreparedStatement stmtInscritos = conn.prepareStatement(sqlInscritos)) {
                stmtInscritos.setInt(1, idUsuario);
                stmtInscritos.setDate(2, fechaEvento);

                ResultSet rsInscritos = stmtInscritos.executeQuery();

                while (rsInscritos.next()) {
                    int idEventoInscrito = rsInscritos.getInt("id_evento");
                    String nombreEventoInscrito = rsInscritos.getString("nombre_evento");
                    Time horaInicioInscrito = rsInscritos.getTime("hora_inicio");
                    Time horaFinInscrito = rsInscritos.getTime("hora_fin");
                    Integer idEventoPadreInscrito = rsInscritos.getObject("id_evento_padre") != null ? 
                                                   rsInscritos.getInt("id_evento_padre") : null;
                    Integer padreEventoPadreInscrito = rsInscritos.getObject("padre_evento_padre") != null ? 
                                                      rsInscritos.getInt("padre_evento_padre") : null;

                    System.out.println("🔍 Comparando con evento inscrito: " + nombreEventoInscrito + 
                                     " (ID: " + idEventoInscrito + ")" +
                                     ", Horario: " + horaInicioInscrito + " - " + horaFinInscrito +
                                     ", Evento Padre: " + idEventoPadreInscrito);

                    // 3. VERIFICAR SI ES EL MISMO EVENTO COMPUESTO
                    boolean mismoEventoCompuesto = false;

                    // Caso 1: Ambos son subeventos del mismo evento padre
                    if (idEventoPadre != null && idEventoPadreInscrito != null && 
                        idEventoPadre.equals(idEventoPadreInscrito)) {
                        mismoEventoCompuesto = true;
                        System.out.println("🚫 MISMO EVENTO COMPUESTO: Ambos son subeventos del mismo padre (ID: " + idEventoPadre + ")");
                    }
                    // Caso 2: Uno es subevento y el otro es el evento padre
                    else if (idEventoPadre != null && idEventoPadre.equals(idEventoInscrito)) {
                        mismoEventoCompuesto = true;
                        System.out.println("🚫 MISMO EVENTO COMPUESTO: Evento actual es subevento del evento inscrito");
                    }
                    else if (idEventoPadreInscrito != null && idEventoPadreInscrito.equals(idEvento)) {
                        mismoEventoCompuesto = true;
                        System.out.println("🚫 MISMO EVENTO COMPUESTO: Evento inscrito es subevento del evento actual");
                    }
                    // Caso 3: Ambos comparten el mismo abuelo (evento padre del evento padre)
                    else if (padreEventoPadreInscrito != null && idEventoPadre != null && 
                             padreEventoPadreInscrito.equals(idEventoPadre)) {
                        mismoEventoCompuesto = true;
                        System.out.println("🚫 MISMO EVENTO COMPUESTO: Ambos comparten el mismo evento 'abuelo'");
                    }

                    if (mismoEventoCompuesto) {
                        System.out.println("❌ No puede inscribirse - Mismo evento compuesto: " + nombreEventoInscrito);
                        return false;
                    }

                    // 4. VERIFICAR CONFLICTO DE HORARIOS (solo si no es el mismo evento compuesto)
                    if (hayConflictoHorario(horaInicioEvento, horaFinEvento, 
                                          horaInicioInscrito, horaFinInscrito, 
                                          idEvento, idEventoInscrito)) {
                        System.out.println("❌ Conflicto horario con evento: " + nombreEventoInscrito);
                        return false;
                    }
                }
            }

            System.out.println("✅ Puede inscribirse - No hay conflictos");
            return true; // No hay conflictos

        } catch (SQLException e) {
            System.err.println("❌ Error en puedeInscribirse: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // Método auxiliar para detectar conflictos de horario
    private boolean hayConflictoHorario(Time inicio1, Time fin1, Time inicio2, Time fin2, int idEvento1, int idEvento2) {
        if (inicio1 == null || fin1 == null || inicio2 == null || fin2 == null) {
            System.out.println("⚠️  Horarios nulos - sin conflicto");
            return false;
        }

        if (idEvento1 == idEvento2) {
            System.out.println("✅ Mismo evento - sin conflicto");
            return false;
        }

        LocalTime start1 = inicio1.toLocalTime();
        LocalTime end1 = fin1.toLocalTime();
        LocalTime start2 = inicio2.toLocalTime();
        LocalTime end2 = fin2.toLocalTime();

        System.out.println("🔍 COMPARANDO: Evento " + idEvento1 + " (" + start1 + "-" + end1 + ") " +
                          "vs Evento " + idEvento2 + " (" + start2 + "-" + end2 + ")");

        boolean conflicto = false;

        // Caso 1: Superposición total o parcial
        if ((start1.isBefore(end2) && end1.isAfter(start2))) {
            // Verificar casos límite que NO son conflicto
            if (end1.equals(start2)) {
                System.out.println("✅ Evento " + idEvento1 + " termina CUANDO " + idEvento2 + " empieza - SIN CONFLICTO");
                conflicto = false;
            } else if (end2.equals(start1)) {
                System.out.println("✅ Evento " + idEvento2 + " termina CUANDO " + idEvento1 + " empieza - SIN CONFLICTO");
                conflicto = false;
            } else {
                System.out.println("❌ CONFLICTO REAL DETECTADO entre " + idEvento1 + " y " + idEvento2);
                conflicto = true;
            }
        } else {
            System.out.println("✅ SIN CONFLICTO - Horarios no se superponen");
            conflicto = false;
        }

        return conflicto;
    }

    /**
     * Obtener eventos disponibles para un usuario (incluyendo subeventos de eventos compuestos)
     */
    public List<ClsEvento1> obtenerEventosDisponiblesParaUsuario(int idUsuario) throws SQLException {
        List<ClsEvento1> eventosDisponibles = new ArrayList<>();
        ClsEventoDAO eventoDAO = new ClsEventoDAO();
        
        // Obtener eventos principales disponibles
        List<ClsEventos> eventosPrincipales = eventoDAO.obtenerEventosDisponibles();
        
        for (ClsEventos eventoPrincipal : eventosPrincipales) {
            // Verificar si es evento compuesto
            List<ClsEventos> subeventos = eventoDAO.obtenerSubeventosPorEventoPadre(eventoPrincipal.getIdEvento());
            
            if (subeventos.isEmpty()) {
                // Evento simple - verificar si puede inscribirse
                if (puedeInscribirse(idUsuario, eventoPrincipal.getIdEvento())) {
                    ClsEvento1 eventoSimple = convertirAClsEvento1(eventoPrincipal);
                    eventoSimple.setEsEventoCompuesto(false);
                    eventoSimple.setSubeventosDisponibles(0);
                    eventosDisponibles.add(eventoSimple);
                }
            } else {
                // Evento compuesto - agregar información de subeventos disponibles
                ClsEvento1 eventoCompuesto = convertirAClsEvento1(eventoPrincipal);
                eventoCompuesto.setEsEventoCompuesto(true);
                eventoCompuesto.setSubeventosDisponibles(subeventos.size());
                
                eventosDisponibles.add(eventoCompuesto);
            }
        }
        
        return eventosDisponibles;
    }
    
    public List<ClsEvento1> obtenerSubeventosPorEventoPadre(int idEventoPadre) throws SQLException {
        List<ClsEvento1> subeventos = new ArrayList<>();

        String sql = "SELECT e.*, es.nombre_estado " +
                    "FROM eventos e " +
                    "INNER JOIN estado es ON e.id_estado = es.id_estado " +
                    "WHERE e.id_evento_padre = ? " +
                    "ORDER BY e.fecha_inicio, e.hora_inicio";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idEventoPadre);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subeventos.add(mapearEvento(rs));
                }
            }
        }

        System.out.println("🔍 Subeventos encontrados para evento padre " + idEventoPadre + ": " + subeventos.size());
        return subeventos;
    }
    
    private ClsEvento1 convertirAClsEvento1(ClsEventos evento) {
        ClsEvento1 evento1 = new ClsEvento1();
        evento1.setIdEvento(evento.getIdEvento());
        evento1.setTipoEvento(evento.getTipoEvento());
        evento1.setNombreEvento(evento.getNombre());
        evento1.setFechaInicio(evento.getFechaInicio());
        evento1.setFechaFin(evento.getFechaFin());
        evento1.setHoraInicio(evento.getHoraInicio());
        evento1.setHoraFin(evento.getHoraFin());
        evento1.setFechaLimiteInscripcion(evento.getFechaLimiteInscripcion());
        evento1.setAforoMaximo(evento.getAforoMaximo());
        evento1.setAforoActual(evento.getAforoActual());
        evento1.setIdEventoPadre(evento.getIdEventoPadre());
        evento1.setPonente(evento.getPonente());
        
        // Inicializar los nuevos campos
        evento1.setEsEventoCompuesto(false);
        evento1.setSubeventosDisponibles(0);
        
        return evento1;
    }
}