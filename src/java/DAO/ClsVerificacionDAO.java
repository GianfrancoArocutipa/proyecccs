package DAO;

import Util.ClsConexion;
import Modelo.ClsVerificacion;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClsVerificacionDAO {
    
    public boolean crearVerificacion(ClsVerificacion verificacion) throws SQLException {
        String sql = "INSERT INTO verificaciones_asistencia " +
                     "(id_verificacion, id_inscripcion, fecha_verificacion, codigo_verificacion, verificador_id) " +
                     "VALUES (?, ?, NOW(), ?, ?)";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // ✅ CORREGIDO: Obtener próximo ID
            int idVerificacion = obtenerProximoIdVerificacion();

            stmt.setInt(1, idVerificacion);
            stmt.setInt(2, verificacion.getIdInscripcion());
            stmt.setString(3, verificacion.getCodigoVerificacion());
            stmt.setInt(4, verificacion.getVerificadorId());

            boolean resultado = stmt.executeUpdate() > 0;
            if (resultado) {
                System.out.println("✅ Verificación creada con ID: " + idVerificacion);
            }
            return resultado;
        }
    }
    
    private int obtenerProximoIdVerificacion() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_verificacion), 0) + 1 FROM verificaciones_asistencia";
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
     * ✅ CORREGIDO: Método con parámetros correctos
     */
    public boolean guardarCodigoVerificacion(int idInscripcion, String codigoVerificacion, int idUsuario, int idEvento) {
        String sql = "INSERT INTO verificaciones_asistencia (id_verificacion, id_inscripcion, codigo_verificacion, verificador_id, evento_id, activo, fecha_verificacion) " +
                    "VALUES (?, ?, ?, ?, ?, 0, NOW())";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Obtener próximo ID
            int nextId = obtenerProximoIdVerificacion();
            
            stmt.setInt(1, nextId);
            stmt.setInt(2, idInscripcion);
            stmt.setString(3, codigoVerificacion);
            stmt.setInt(4, idUsuario);
            stmt.setInt(5, idEvento);
            
            boolean exito = stmt.executeUpdate() > 0;
            System.out.println("💾 Verificación guardada - ID: " + nextId + 
                              ", Inscripción: " + idInscripcion + 
                              ", Evento: " + idEvento + 
                              ", Activo: 0");
            return exito;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al guardar código de verificación: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean verificarCodigoAsistencia(String codigoVerificacion, int verificadorId) throws SQLException {
        String sql = "SELECT va.*, i.id_usuario, i.id_evento " +
                     "FROM verificaciones_asistencia va " +
                     "INNER JOIN inscripciones i ON va.id_inscripcion = i.id_inscripcion " +
                     "WHERE va.codigo_verificacion = ? AND va.fecha_verificacion IS NULL";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoVerificacion);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Código válido, marcar como verificado
                    return marcarComoVerificado(rs.getInt("id_verificacion"), verificadorId);
                }
            }
        }
        return false;
    }

    private boolean marcarComoVerificado(int idVerificacion, int verificadorId) throws SQLException {
        String sql = "UPDATE verificaciones_asistencia SET fecha_verificacion = NOW(), verificador_id = ? WHERE id_verificacion = ?";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, verificadorId);
            stmt.setInt(2, idVerificacion);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * ✅ CORREGIDO: Método eliminarVerificacionSiExiste sin duplicados
     */
    public boolean eliminarVerificacionSiExiste(int idInscripcion) {
        String sql = "DELETE FROM verificaciones_asistencia WHERE id_inscripcion = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idInscripcion);

            int filasEliminadas = stmt.executeUpdate();
            System.out.println("🗑️ Verificaciones eliminadas para inscripción " + idInscripcion + ": " + filasEliminadas);
            return filasEliminadas > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar verificación: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public int obtenerIdInscripcion(int idUsuario, int idEvento) throws SQLException {
        String sql = "SELECT id_inscripcion FROM inscripciones " +
                     "WHERE id_usuario = ? AND id_evento = ? " +
                     "ORDER BY fecha_inscripcion DESC LIMIT 1";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int idInscripcion = rs.getInt("id_inscripcion");
                    System.out.println("📋 ID Inscripción encontrado: " + idInscripcion + " para usuario: " + idUsuario + ", evento: " + idEvento);
                    return idInscripcion;
                }
            }
        }
        System.out.println("❌ No se encontró ID de inscripción para usuario: " + idUsuario + ", evento: " + idEvento);
        return 0;
    }

    /**
     * ✅ CORREGIDO: Método existeCodigoVerificacion completo
     */
    public boolean existeCodigoVerificacion(String codigoVerificacion) {
        String sql = "SELECT COUNT(*) FROM verificaciones_asistencia WHERE codigo_verificacion = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigoVerificacion);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar código: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public ClsVerificacion obtenerVerificacionPorCodigo(String codigoVerificacion) throws SQLException {
        String sql = "SELECT * FROM verificaciones_asistencia WHERE codigo_verificacion = ?";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoVerificacion);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ClsVerificacion verificacion = mapearVerificacion(rs);
                    System.out.println("📄 Verificación encontrada: " + verificacion);
                    return verificacion;
                }
            }
        }
        System.out.println("❌ No se encontró verificación para código: " + codigoVerificacion);
        return null;
    }

    // NUEVO MÉTODO: Obtener verificación por inscripción
    public ClsVerificacion obtenerVerificacionPorInscripcion(int idInscripcion) throws SQLException {
        String sql = "SELECT * FROM verificaciones_asistencia WHERE id_inscripcion = ?";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idInscripcion);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ClsVerificacion verificacion = mapearVerificacion(rs);
                    System.out.println("📄 Verificación encontrada para inscripción: " + idInscripcion);
                    return verificacion;
                }
            }
        }
        System.out.println("❌ No se encontró verificación para inscripción: " + idInscripcion);
        return null;
    }

    public boolean existeVerificacionParaInscripcion(int idInscripcion) throws SQLException {
        String sql = "SELECT COUNT(*) FROM verificaciones_asistencia WHERE id_inscripcion = ?";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idInscripcion);

            try (ResultSet rs = stmt.executeQuery()) {
                boolean existe = rs.next() && rs.getInt(1) > 0;
                System.out.println("🔍 Verificación existe para inscripción " + idInscripcion + ": " + existe);
                return existe;
            }
        }
    }

    // NUEVO MÉTODO: Obtener todas las verificaciones de un usuario
    public List<ClsVerificacion> obtenerVerificacionesPorUsuario(int idUsuario) throws SQLException {
        List<ClsVerificacion> verificaciones = new ArrayList<>();
        String sql = "SELECT va.* FROM verificaciones_asistencia va " +
                     "INNER JOIN inscripciones i ON va.id_inscripcion = i.id_inscripcion " +
                     "WHERE i.id_usuario = ? " +
                     "ORDER BY va.fecha_verificacion DESC";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    verificaciones.add(mapearVerificacion(rs));
                }
            }
        }
        System.out.println("📋 Verificaciones encontradas para usuario " + idUsuario + ": " + verificaciones.size());
        return verificaciones;
    }

    // NUEVO MÉTODO: Verificar si un código ya fue usado (fecha_verificacion no es NULL)
    public boolean codigoYaFueVerificado(String codigoVerificacion) throws SQLException {
        String sql = "SELECT COUNT(*) FROM verificaciones_asistencia WHERE codigo_verificacion = ? AND fecha_verificacion IS NOT NULL";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoVerificacion);

            try (ResultSet rs = stmt.executeQuery()) {
                boolean yaVerificado = rs.next() && rs.getInt(1) > 0;
                System.out.println("🔍 Código " + codigoVerificacion + " ya verificado: " + yaVerificado);
                return yaVerificado;
            }
        }
    }

    // NUEVO MÉTODO: Obtener estadísticas de verificaciones
    public int obtenerTotalVerificaciones() throws SQLException {
        String sql = "SELECT COUNT(*) FROM verificaciones_asistencia WHERE fecha_verificacion IS NOT NULL";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
    
    public String obtenerCodigoVerificacion(int idInscripcion) {
        String sql = "SELECT codigo_verificacion FROM verificaciones_asistencia WHERE id_inscripcion = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idInscripcion);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("codigo_verificacion");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener código de verificación: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    // =========================================================================
    // MÉTODOS NUEVOS PARA LA FUNCIONALIDAD WEB
    // =========================================================================

    /**
     * Obtener verificaciones por evento (para el reporte)
     */
    public List<Object[]> obtenerVerificacionesPorEvento(int idEvento) throws SQLException {
        List<Object[]> verificaciones = new ArrayList<>();
        String sql = "SELECT v.*, u.usuario, u.id_usuario " +
                     "FROM verificaciones_asistencia v " +
                     "INNER JOIN inscripciones i ON v.id_inscripcion = i.id_inscripcion " +
                     "INNER JOIN usuarios u ON i.id_usuario = u.id_usuario " +
                     "WHERE i.id_evento = ? AND v.fecha_verificacion IS NOT NULL " +
                     "ORDER BY v.fecha_verificacion DESC";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idEvento);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] fila = {
                        rs.getInt("id_verificacion"),
                        rs.getInt("id_usuario"),
                        rs.getString("usuario"),
                        rs.getInt("id_inscripcion"),
                        rs.getString("codigo_verificacion"),
                        rs.getTimestamp("fecha_verificacion"),
                        rs.getInt("verificador_id")
                    };
                    verificaciones.add(fila);
                }
            }
        }
        System.out.println("📊 Verificaciones encontradas para evento " + idEvento + ": " + verificaciones.size());
        return verificaciones;
    }

    /**
     * Contar verificaciones por evento (para estadísticas)
     */
    public int contarVerificacionesPorEvento(int idEvento) throws SQLException {
        String sql = "SELECT COUNT(*) FROM verificaciones_asistencia v " +
                     "INNER JOIN inscripciones i ON v.id_inscripcion = i.id_inscripcion " +
                     "WHERE i.id_evento = ? AND v.fecha_verificacion IS NOT NULL";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idEvento);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    System.out.println("📈 Total verificaciones para evento " + idEvento + ": " + count);
                    return count;
                }
            }
        }
        return 0;
    }

    /**
     * Obtener verificaciones por verificador (usuario que realizó la verificación)
     */
    public List<Object[]> obtenerVerificacionesPorVerificador(int idVerificador) throws SQLException {
        List<Object[]> verificaciones = new ArrayList<>();

        // CONSULTA MODIFICADA
        String sql = "SELECT v.*, " +
                     "COALESCE(du.nombres_apellidos, u.usuario) as nombre_completo, " + // ✅ CAMBIO AQUÍ
                     "e.nombre_evento, i.id_evento " +
                     "FROM verificaciones_asistencia v " +
                     "INNER JOIN inscripciones i ON v.id_inscripcion = i.id_inscripcion " +
                     "INNER JOIN usuarios u ON i.id_usuario = u.id_usuario " +
                     "LEFT JOIN detalles_usuario du ON u.id_usuario = du.id_usuario " + // ✅ JOIN AQUÍ
                     "INNER JOIN eventos e ON i.id_evento = e.id_evento " +
                     "WHERE v.verificador_id = ? AND v.fecha_verificacion IS NOT NULL " +
                     "ORDER BY v.fecha_verificacion DESC";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idVerificador);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] fila = {
                        rs.getInt("id_verificacion"),
                        rs.getString("nombre_completo"), // ✅ CAMBIO AQUÍ
                        rs.getString("nombre_evento"),
                        rs.getString("codigo_verificacion"),
                        rs.getTimestamp("fecha_verificacion"),
                        rs.getInt("id_evento")
                    };
                    verificaciones.add(fila);
                }
            }
        }
        System.out.println("👤 Verificaciones realizadas por usuario " + idVerificador + ": " + verificaciones.size());
        return verificaciones;
    }

    /**
     * Generar código de verificación único
     */
    public String generarCodigoVerificacionUnico() throws SQLException {
        String codigo;
        do {
            codigo = "VER" + System.currentTimeMillis() + (int)(Math.random() * 1000);
        } while (existeCodigoVerificacion(codigo));
        
        System.out.println("🔑 Código único generado: " + codigo);
        return codigo;
    }

    /**
     * ✅ CORREGIDO: Método con parámetros correctos
     */
    public boolean verificarAsistenciaCompleta(int idInscripcion, int idVerificador) throws SQLException {
        // Primero eliminar verificación existente si hay
        eliminarVerificacionSiExiste(idInscripcion);
        
        // Generar nuevo código único
        String codigoVerificacion = generarCodigoVerificacionUnico();
        
        // Obtener el idEvento de la inscripción
        int idEvento = obtenerIdEventoPorInscripcion(idInscripcion);
        
        // Guardar nueva verificación con todos los parámetros
        boolean resultado = guardarCodigoVerificacion(idInscripcion, codigoVerificacion, idVerificador, idEvento);
        
        if (resultado) {
            System.out.println("✅ Asistencia verificada completamente - Inscripción: " + idInscripcion);
        } else {
            System.out.println("❌ Error al verificar asistencia - Inscripción: " + idInscripcion);
        }
        
        return resultado;
    }
    
    /**
     * Método auxiliar para obtener idEvento por inscripción
     */
    private int obtenerIdEventoPorInscripcion(int idInscripcion) throws SQLException {
        String sql = "SELECT id_evento FROM inscripciones WHERE id_inscripcion = ?";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idInscripcion);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_evento");
                }
            }
        }
        return 0;
    }

    /**
     * Obtener asistentes verificados por evento (para reportes)
     */
    public List<Object[]> obtenerAsistentesVerificadosPorEvento(int idEvento) throws SQLException {
        List<Object[]> asistentes = new ArrayList<>();

        // CONSULTA MODIFICADA - Usar nombres_apellidos en lugar de usuario
        String sql = "SELECT u.id_usuario, " +
                     "COALESCE(du.nombres_apellidos, u.usuario) as nombre_completo, " + // ✅ CAMBIO AQUÍ
                     "u.correo, v.codigo_verificacion, v.fecha_verificacion " +
                     "FROM verificaciones_asistencia v " +
                     "INNER JOIN inscripciones i ON v.id_inscripcion = i.id_inscripcion " +
                     "INNER JOIN usuarios u ON i.id_usuario = u.id_usuario " +
                     "LEFT JOIN detalles_usuario du ON u.id_usuario = du.id_usuario " + // ✅ JOIN AQUÍ
                     "WHERE i.id_evento = ? AND v.fecha_verificacion IS NOT NULL " +
                     "ORDER BY v.fecha_verificacion DESC";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idEvento);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Object[] fila = {
                        rs.getInt("id_usuario"),
                        rs.getString("nombre_completo"), // ✅ CAMBIO AQUÍ
                        rs.getString("correo"),
                        rs.getString("codigo_verificacion"),
                        rs.getTimestamp("fecha_verificacion")
                    };
                    asistentes.add(fila);
                }
            }
        }
        System.out.println("👥 Asistentes verificados para evento " + idEvento + ": " + asistentes.size());
        return asistentes;
    }

    /**
     * Verificar código de asistencia (método simplificado para web)
     */
    public boolean verificarCodigoAsistencia(int idInscripcion, String codigoVerificacion) throws SQLException {
        String sql = "SELECT COUNT(*) FROM verificaciones_asistencia " +
                     "WHERE id_inscripcion = ? AND codigo_verificacion = ? AND fecha_verificacion IS NOT NULL";
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idInscripcion);
            stmt.setString(2, codigoVerificacion);

            try (ResultSet rs = stmt.executeQuery()) {
                boolean valido = rs.next() && rs.getInt(1) > 0;
                System.out.println("🔍 Código " + codigoVerificacion + " válido para inscripción " + idInscripcion + ": " + valido);
                return valido;
            }
        }
    }

    private ClsVerificacion mapearVerificacion(ResultSet rs) throws SQLException {
        ClsVerificacion verificacion = new ClsVerificacion();
        verificacion.setIdVerificacion(rs.getInt("id_verificacion"));
        verificacion.setIdInscripcion(rs.getInt("id_inscripcion"));
        
        // Manejar fecha_verificacion que puede ser NULL
        Timestamp fechaVerificacion = rs.getTimestamp("fecha_verificacion");
        if (fechaVerificacion != null) {
            verificacion.setFechaVerificacion(fechaVerificacion.toLocalDateTime());
        }
        
        verificacion.setCodigoVerificacion(rs.getString("codigo_verificacion"));
        verificacion.setVerificadorId(rs.getInt("verificador_id"));
        return verificacion;
    }
    
    public List<ClsVerificacion> obtenerVerificacionesPorUsuarioEventosFinalizados(int idUsuario) throws SQLException {
        List<ClsVerificacion> verificaciones = new ArrayList<>();

        System.out.println("🔍 DAO: Iniciando consulta para usuario: " + idUsuario);

        // ✅ CONSULTA SIMPLIFICADA Y SEGURA
        String sql = "SELECT va.id_verificacion, va.id_inscripcion, va.fecha_verificacion, " +
                     "va.codigo_verificacion, va.verificador_id " +
                     "FROM verificaciones_asistencia va " +
                     "INNER JOIN inscripciones i ON va.id_inscripcion = i.id_inscripcion " +
                     "INNER JOIN eventos e ON i.id_evento = e.id_evento " +
                     "WHERE i.id_usuario = ? " +
                     "AND e.id_estado = 2 " + // Estado 'Finalizado' (id 2 según tu tabla)
                     "AND (e.evento_pago IS NULL OR e.evento_pago = 0) " + // Solo eventos NO de pago
                     "AND va.activo = 1 " + // Solo verificaciones activas
                     "AND va.fecha_verificacion IS NOT NULL " +
                     "ORDER BY va.fecha_verificacion DESC " +
                     "LIMIT 50";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            System.out.println("🔍 DAO: Ejecutando consulta SQL...");

            try (ResultSet rs = stmt.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    ClsVerificacion verificacion = new ClsVerificacion();
                    verificacion.setIdVerificacion(rs.getInt("id_verificacion"));
                    verificacion.setIdInscripcion(rs.getInt("id_inscripcion"));

                    // Manejar fecha_verificacion
                    Timestamp fechaVerificacion = rs.getTimestamp("fecha_verificacion");
                    if (fechaVerificacion != null) {
                        verificacion.setFechaVerificacion(fechaVerificacion.toLocalDateTime());
                    }

                    verificacion.setCodigoVerificacion(rs.getString("codigo_verificacion"));
                    verificacion.setVerificadorId(rs.getInt("verificador_id"));

                    verificaciones.add(verificacion);
                    count++;
                }
                System.out.println("✅ DAO: Consulta completada. Verificaciones encontradas: " + count);
            }
        } catch (SQLException e) {
            System.err.println("❌ DAO: Error en consulta SQL: " + e.getMessage());
            System.err.println("🔍 DAO: SQL State: " + e.getSQLState());
            System.err.println("🔍 DAO: Error Code: " + e.getErrorCode());
            throw e;
        }

        return verificaciones;
    }
    
    public void diagnosticarVerificacionesUsuario(int idUsuario) throws SQLException {
        System.out.println("🔍 DIAGNÓSTICO: Iniciando diagnóstico para usuario: " + idUsuario);

        String sql = "SELECT " +
                     "COUNT(*) as total, " +
                     "SUM(CASE WHEN e.id_estado = 2 THEN 1 ELSE 0 END) as eventos_finalizados, " +
                     "SUM(CASE WHEN e.evento_pago = 0 THEN 1 ELSE 0 END) as eventos_gratuitos, " +
                     "SUM(CASE WHEN va.activo = 1 THEN 1 ELSE 0 END) as verificaciones_activas " +
                     "FROM verificaciones_asistencia va " +
                     "INNER JOIN inscripciones i ON va.id_inscripcion = i.id_inscripcion " +
                     "INNER JOIN eventos e ON i.id_evento = e.id_evento " +
                     "WHERE i.id_usuario = ?";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("📊 DIAGNÓSTICO para usuario " + idUsuario + ":");
                System.out.println("   Total verificaciones: " + rs.getInt("total"));
                System.out.println("   En eventos finalizados: " + rs.getInt("eventos_finalizados"));
                System.out.println("   En eventos gratuitos: " + rs.getInt("eventos_gratuitos"));
                System.out.println("   Verificaciones activas: " + rs.getInt("verificaciones_activas"));
            } else {
                System.out.println("❌ DIAGNÓSTICO: No se encontraron datos para usuario: " + idUsuario);
            }
        } catch (SQLException e) {
            System.err.println("❌ DIAGNÓSTICO: Error en diagnóstico: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Obtener información completa del evento para una verificación
     */
    public Map<String, Object> obtenerInformacionEventoPorVerificacion(int idVerificacion) throws SQLException {
        String sql = "SELECT e.*, es.nombre_estado " +
                     "FROM verificaciones_asistencia va " +
                     "INNER JOIN inscripciones i ON va.id_inscripcion = i.id_inscripcion " +
                     "INNER JOIN eventos e ON i.id_evento = e.id_evento " +
                     "INNER JOIN estado es ON e.id_estado = es.id_estado " +
                     "WHERE va.id_verificacion = ?";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idVerificacion);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> eventoInfo = new HashMap<>();
                    eventoInfo.put("id_evento", rs.getInt("id_evento"));
                    eventoInfo.put("tipo_evento", rs.getString("tipo_evento"));
                    eventoInfo.put("nombre_evento", rs.getString("nombre_evento"));
                    eventoInfo.put("fecha_inicio", rs.getDate("fecha_inicio"));
                    eventoInfo.put("fecha_fin", rs.getDate("fecha_fin"));
                    eventoInfo.put("hora_inicio", rs.getTime("hora_inicio"));
                    eventoInfo.put("hora_fin", rs.getTime("hora_fin"));
                    eventoInfo.put("fecha_limite_inscripcion", rs.getTimestamp("fecha_limite_inscripcion"));
                    eventoInfo.put("aforo_maximo", rs.getInt("aforo_maximo"));
                    eventoInfo.put("aforo_actual", rs.getInt("aforo_actual"));
                    eventoInfo.put("nombre_estado", rs.getString("nombre_estado"));
                    eventoInfo.put("ponente", rs.getString("ponente"));
                    eventoInfo.put("fecha_creacion", rs.getTimestamp("fecha_creacion"));

                    return eventoInfo;
                }
            }
        }
        return null;
    }
    
    public Map<String, Object> obtenerInformacionCompletaCertificado(int idVerificacion) {
        Map<String, Object> info = new HashMap<>();

        System.out.println("🔍 DEBUG DAO: Buscando información para idVerificacion: " + idVerificacion);

        // CONSULTA MODIFICADA - Obtener nombres y apellidos en lugar del usuario
        String sql = "SELECT " +
                     "COALESCE(du.nombres_apellidos, u.usuario) as nombre_participante, " + // ✅ PRIORIDAD: nombres_apellidos
                     "e.nombre_evento, " +
                     "DATE_FORMAT(e.fecha_inicio, '%d/%m/%Y') as fecha_evento, " +
                     "TIMESTAMPDIFF(MINUTE, CONCAT(e.fecha_inicio, ' ', e.hora_inicio), CONCAT(e.fecha_fin, ' ', e.hora_fin)) as duracion_minutos, " +
                     "e.tipo_evento, " +
                     "v.codigo_verificacion, " +
                     "v.fecha_verificacion " +
                     "FROM verificaciones_asistencia v " +
                     "INNER JOIN inscripciones i ON v.id_inscripcion = i.id_inscripcion " +
                     "INNER JOIN usuarios u ON i.id_usuario = u.id_usuario " +
                     "LEFT JOIN detalles_usuario du ON u.id_usuario = du.id_usuario " + // ✅ JOIN con detalles_usuario
                     "INNER JOIN eventos e ON i.id_evento = e.id_evento " +
                     "WHERE v.id_verificacion = ? AND v.activo = 1";

        System.out.println("🔍 DEBUG DAO: SQL: " + sql);

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idVerificacion);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Obtener datos básicos
                info.put("nombre_participante", rs.getString("nombre_participante"));
                info.put("nombre_evento", rs.getString("nombre_evento"));
                info.put("fecha_evento", rs.getString("fecha_evento"));
                info.put("duracion", rs.getInt("duracion_minutos"));
                info.put("tipo_evento", rs.getString("tipo_evento"));
                info.put("codigo_verificacion", rs.getString("codigo_verificacion"));
                info.put("fecha_verificacion", rs.getTimestamp("fecha_verificacion"));
                info.put("tipo_participacion", "PARTICIPANTE");

                System.out.println("✅ DEBUG DAO - Datos encontrados:");
                System.out.println("  - Nombre: " + info.get("nombre_participante"));
                System.out.println("  - Evento: " + info.get("nombre_evento"));
                System.out.println("  - Fecha: " + info.get("fecha_evento"));
                System.out.println("  - Duración (min): " + info.get("duracion"));
                System.out.println("  - Tipo Evento: " + info.get("tipo_evento"));

            } else {
                System.out.println("❌ DEBUG DAO: No se encontraron resultados para la consulta principal");
                return obtenerInformacionRespaldo(idVerificacion, conn);
            }

        } catch (SQLException e) {
            System.err.println("❌ ERROR DAO SQL: " + e.getMessage());
            e.printStackTrace();
        }

        return info;
    }

    // Método de respaldo en caso de que falle la consulta principal
    private Map<String, Object> obtenerInformacionRespaldo(int idVerificacion, Connection conn) {
        Map<String, Object> info = new HashMap<>();

        try {
            System.out.println("🔍 DEBUG: Ejecutando consulta de respaldo...");

            // Consulta paso a paso como respaldo - MODIFICADA
            String sqlVerificacion = "SELECT v.id_inscripcion, v.codigo_verificacion FROM verificaciones_asistencia v WHERE v.id_verificacion = ?";
            PreparedStatement stmt1 = conn.prepareStatement(sqlVerificacion);
            stmt1.setInt(1, idVerificacion);
            ResultSet rs1 = stmt1.executeQuery();

            if (rs1.next()) {
                int idInscripcion = rs1.getInt("id_inscripcion");
                System.out.println("✅ Encontrada verificación - Inscripción ID: " + idInscripcion);

                // Obtener usuario y evento
                String sqlInscripcion = "SELECT i.id_usuario, i.id_evento FROM inscripciones i WHERE i.id_inscripcion = ?";
                PreparedStatement stmt2 = conn.prepareStatement(sqlInscripcion);
                stmt2.setInt(1, idInscripcion);
                ResultSet rs2 = stmt2.executeQuery();

                if (rs2.next()) {
                    int idUsuario = rs2.getInt("id_usuario");
                    int idEvento = rs2.getInt("id_evento");

                    // Obtener nombres y apellidos del usuario - MODIFICADO
                    String sqlUsuario = "SELECT COALESCE(du.nombres_apellidos, u.usuario) as nombre_completo " +
                                      "FROM usuarios u " +
                                      "LEFT JOIN detalles_usuario du ON u.id_usuario = du.id_usuario " +
                                      "WHERE u.id_usuario = ?";
                    PreparedStatement stmt3 = conn.prepareStatement(sqlUsuario);
                    stmt3.setInt(1, idUsuario);
                    ResultSet rs3 = stmt3.executeQuery();

                    if (rs3.next()) {
                        info.put("nombre_participante", rs3.getString("nombre_completo"));
                    }

                    // Obtener evento
                    String sqlEvento = "SELECT e.nombre_evento, e.fecha_inicio, e.hora_inicio, e.hora_fin, e.tipo_evento " +
                                      "FROM eventos e WHERE e.id_evento = ?";
                    PreparedStatement stmt4 = conn.prepareStatement(sqlEvento);
                    stmt4.setInt(1, idEvento);
                    ResultSet rs4 = stmt4.executeQuery();

                    if (rs4.next()) {
                        info.put("nombre_evento", rs4.getString("nombre_evento"));
                        info.put("fecha_evento", new java.text.SimpleDateFormat("dd/MM/yyyy").format(rs4.getDate("fecha_inicio")));
                        info.put("tipo_evento", rs4.getString("tipo_evento"));
                        info.put("tipo_participacion", "PARTICIPANTE");

                        // Calcular duración aproximada
                        java.sql.Time horaInicio = rs4.getTime("hora_inicio");
                        java.sql.Time horaFin = rs4.getTime("hora_fin");
                        if (horaInicio != null && horaFin != null) {
                            long diff = horaFin.getTime() - horaInicio.getTime();
                            int minutos = (int) (diff / (60 * 1000));
                            info.put("duracion", minutos);
                        } else {
                            info.put("duracion", 60); // Valor por defecto
                        }
                    }

                    System.out.println("✅ DEBUG RESPALDO - Datos encontrados:");
                    System.out.println("  - Nombre: " + info.get("nombre_participante"));
                    System.out.println("  - Evento: " + info.get("nombre_evento"));
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ ERROR en consulta de respaldo: " + e.getMessage());
        }

        return info;
    }

    // Método para verificar las tablas y datos
    private void verificarTablas(Connection conn, int idVerificacion) {
        try {
            // Verificar si existe la verificación
            String sqlVerificacion = "SELECT * FROM verificaciones WHERE id_verificacion = ?";
            PreparedStatement stmt = conn.prepareStatement(sqlVerificacion);
            stmt.setInt(1, idVerificacion);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("✅ Verificación encontrada:");
                System.out.println("   - ID: " + rs.getInt("id_verificacion"));
                System.out.println("   - Inscripción ID: " + rs.getInt("id_inscripcion"));
                System.out.println("   - Código: " + rs.getString("codigo_verificacion"));
            } else {
                System.out.println("❌ No se encontró la verificación con ID: " + idVerificacion);
            }

        } catch (SQLException e) {
            System.err.println("❌ ERROR verificando tablas: " + e.getMessage());
        }
    }
    
    /**
 * Actualizar el estado activo de múltiples verificaciones
 */
    public boolean actualizarEstadoActivoVerificaciones(List<Integer> idInscripciones, boolean activo, int idVerificador) throws SQLException {
        if (idInscripciones == null || idInscripciones.isEmpty()) {
            System.out.println("⚠️ No hay inscripciones para actualizar");
            return false;
        }

        // Crear placeholders para la consulta IN
        String placeholders = String.join(",", Collections.nCopies(idInscripciones.size(), "?"));

        String sql = "UPDATE verificaciones_asistencia SET " +
                     "activo = ?, " +
                     "fecha_verificacion = NOW(), " +
                     "verificador_id = ? " +
                     "WHERE id_inscripcion IN (" + placeholders + ")";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, activo);
            stmt.setInt(2, idVerificador);

            // Establecer los valores para los placeholders
            for (int i = 0; i < idInscripciones.size(); i++) {
                stmt.setInt(i + 3, idInscripciones.get(i));
            }

            int filasAfectadas = stmt.executeUpdate();
            System.out.println("✅ Estado activo actualizado para " + filasAfectadas + " verificaciones. Activo=" + activo);

            return filasAfectadas > 0;
        }
    }

    /**
     * ✅ CORREGIDO: Método con parámetros correctos
     */
    public boolean crearVerificacionesParaInscripciones(List<Integer> idInscripciones, int idVerificador) throws SQLException {
        if (idInscripciones == null || idInscripciones.isEmpty()) {
            return false;
        }

        int verificacionesCreadas = 0;

        for (int idInscripcion : idInscripciones) {
            // Verificar si ya existe una verificación
            if (!existeVerificacionParaInscripcion(idInscripcion)) {
                // Obtener el idEvento de la inscripción
                int idEvento = obtenerIdEventoPorInscripcion(idInscripcion);
                
                // Generar nuevo código único
                String codigoVerificacion = generarCodigoVerificacionUnico();
                
                // Guardar nueva verificación con todos los parámetros
                if (guardarCodigoVerificacion(idInscripcion, codigoVerificacion, idVerificador, idEvento)) {
                    verificacionesCreadas++;
                }
            }
        }

        System.out.println("✅ " + verificacionesCreadas + " nuevas verificaciones creadas");
        return verificacionesCreadas > 0;
    }
    
    public boolean actualizarEstadoActivo(int idInscripcion, boolean activo) {
        String sql = "UPDATE verificaciones_asistencia SET activo = ? WHERE id_inscripcion = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBoolean(1, activo);
            stmt.setInt(2, idInscripcion);
            
            int resultado = stmt.executeUpdate();
            System.out.println("🔄 Estado activo actualizado - Inscripción: " + idInscripcion + ", Activo: " + activo);
            return resultado > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado activo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean verificarAsistenciaPorCodigo(String codigoVerificacion, int verificadorId) {
        String sql = "UPDATE verificaciones_asistencia SET activo = 1, fecha_verificacion = NOW(), verificador_id = ? " +
                    "WHERE codigo_verificacion = ? AND activo = 0";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, verificadorId);
            stmt.setString(2, codigoVerificacion);
            
            int resultado = stmt.executeUpdate();
            System.out.println("✅ Asistencia verificada - Código: " + codigoVerificacion + ", Verificador: " + verificadorId);
            return resultado > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al verificar asistencia: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public void verificarDatosUsuarioParaCertificado(int idUsuario) throws SQLException {
        String sql = "SELECT u.usuario, du.nombres_apellidos, du.dni " +
                     "FROM usuarios u " +
                     "LEFT JOIN detalles_usuario du ON u.id_usuario = du.id_usuario " +
                     "WHERE u.id_usuario = ?";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("🔍 DIAGNÓSTICO USUARIO " + idUsuario + ":");
                System.out.println("   - Usuario: " + rs.getString("usuario"));
                System.out.println("   - Nombres/Apellidos: " + rs.getString("nombres_apellidos"));
                System.out.println("   - DNI: " + rs.getInt("dni"));
            }
        }
    }
}