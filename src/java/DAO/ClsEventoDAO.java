package DAO;

import Modelo.ClsEventos;
import Util.ClsConexion;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 *
 * @author USUARIO
 */
public class ClsEventoDAO {
    
    /**
     * Verificar si existe un evento por nombre (método usado por la lógica de escritorio)
     */
    public boolean existeEvento(String nombre) {
        return existeEventoPorNombre(nombre);
    }
    
    public boolean crearEvento(ClsEventos evento) {
        String sql = "INSERT INTO eventos (tipo_evento, nombre_evento, fecha_inicio, fecha_fin, " +
                    "hora_inicio, hora_fin, fecha_limite_inscripcion, aforo_maximo, aforo_actual, " +
                    "id_estado, fecha_creacion, notificacion_enviada, evento_pago, ponente) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }
            
            pstmt.setString(1, evento.getTipoEvento());
            pstmt.setString(2, evento.getNombre());
            pstmt.setDate(3, Date.valueOf(evento.getFechaInicio()));
            
            if (evento.getFechaFin() != null) {
                pstmt.setDate(4, Date.valueOf(evento.getFechaFin()));
            } else {
                pstmt.setDate(4, Date.valueOf(evento.getFechaInicio()));
            }
            
            if (evento.getHoraInicio() != null) {
                pstmt.setTime(5, Time.valueOf(evento.getHoraInicio()));
            } else {
                pstmt.setNull(5, Types.TIME);
            }
            
            if (evento.getHoraFin() != null) {
                pstmt.setTime(6, Time.valueOf(evento.getHoraFin()));
            } else {
                pstmt.setNull(6, Types.TIME);
            }
            
            if (evento.getFechaLimiteInscripcion() != null) {
                pstmt.setTimestamp(7, Timestamp.valueOf(evento.getFechaLimiteInscripcion()));
            } else {
                pstmt.setNull(7, Types.TIMESTAMP);
            }
            
            pstmt.setInt(8, evento.getAforoMaximo());
            pstmt.setInt(9, evento.getAforoActual());
            pstmt.setInt(10, evento.getIdEstado());
            pstmt.setTimestamp(11, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setBoolean(12, evento.isNotificacionEnviada());
            pstmt.setBoolean(13, evento.isEventoPago());
            pstmt.setString(14, evento.getPonente());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        evento.setIdEvento(generatedKeys.getInt(1));
                        System.out.println("✅ Evento creado con ID: " + evento.getIdEvento());
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error SQL al crear evento: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Error inesperado al crear evento: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    public List<ClsEventos> listarEventos() {
        List<ClsEventos> eventos = new ArrayList<>();
        String sql = "SELECT * FROM eventos ORDER BY fecha_inicio DESC";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return eventos;
            }
            
            while (rs.next()) {
                eventos.add(mapearEvento(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error al listar eventos: " + e.getMessage());
            e.printStackTrace();
        }
        return eventos;
    }
    
    private ClsEventos mapearEvento(ResultSet rs) throws SQLException {
        ClsEventos evento = new ClsEventos();
        evento.setIdEvento(rs.getInt("id_evento"));
        evento.setTipoEvento(rs.getString("tipo_evento"));
        evento.setNombre(rs.getString("nombre_evento"));
        evento.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
        
        Date fechaFin = rs.getDate("fecha_fin");
        if (fechaFin != null) {
            evento.setFechaFin(fechaFin.toLocalDate());
        }
        
        Time horaInicio = rs.getTime("hora_inicio");
        if (horaInicio != null) {
            evento.setHoraInicio(horaInicio.toLocalTime());
        }
        
        Time horaFin = rs.getTime("hora_fin");
        if (horaFin != null) {
            evento.setHoraFin(horaFin.toLocalTime());
        }
        
        Timestamp fechaLimite = rs.getTimestamp("fecha_limite_inscripcion");
        if (fechaLimite != null) {
            evento.setFechaLimiteInscripcion(fechaLimite.toLocalDateTime());
        }
        
        evento.setAforoMaximo(rs.getInt("aforo_maximo"));
        evento.setAforoActual(rs.getInt("aforo_actual"));
        evento.setIdEstado(rs.getInt("id_estado"));
        
        int idEventoPadre = rs.getInt("id_evento_padre");
        if (!rs.wasNull()) {
            evento.setIdEventoPadre(idEventoPadre);
        }
        
        evento.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        evento.setNotificacionEnviada(rs.getBoolean("notificacion_enviada"));
        evento.setEventoPago(rs.getBoolean("evento_pago"));
        evento.setPonente(rs.getString("ponente"));
        
        return evento;
    }
    
    public boolean actualizarEvento(ClsEventos evento) {
        String sql = "UPDATE eventos SET tipo_evento = ?, nombre_evento = ?, fecha_inicio = ?, " +
                    "fecha_fin = ?, hora_inicio = ?, hora_fin = ?, fecha_limite_inscripcion = ?, " +
                    "aforo_maximo = ?, aforo_actual = ?, id_estado = ?, evento_pago = ?, ponente = ? " +
                    "WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }
            
            pstmt.setString(1, evento.getTipoEvento());
            pstmt.setString(2, evento.getNombre());
            pstmt.setDate(3, Date.valueOf(evento.getFechaInicio()));
            
            if (evento.getFechaFin() != null) {
                pstmt.setDate(4, Date.valueOf(evento.getFechaFin()));
            } else {
                pstmt.setDate(4, Date.valueOf(evento.getFechaInicio()));
            }
            
            if (evento.getHoraInicio() != null) {
                pstmt.setTime(5, Time.valueOf(evento.getHoraInicio()));
            } else {
                pstmt.setNull(5, Types.TIME);
            }
            
            if (evento.getHoraFin() != null) {
                pstmt.setTime(6, Time.valueOf(evento.getHoraFin()));
            } else {
                pstmt.setNull(6, Types.TIME);
            }
            
            if (evento.getFechaLimiteInscripcion() != null) {
                pstmt.setTimestamp(7, Timestamp.valueOf(evento.getFechaLimiteInscripcion()));
            } else {
                pstmt.setNull(7, Types.TIMESTAMP);
            }
            
            pstmt.setInt(8, evento.getAforoMaximo());
            pstmt.setInt(9, evento.getAforoActual());
            pstmt.setInt(10, evento.getIdEstado());
            pstmt.setBoolean(11, evento.isEventoPago());
            pstmt.setString(12, evento.getPonente());
            pstmt.setInt(13, evento.getIdEvento());
            
            int result = pstmt.executeUpdate();
            System.out.println("✅ Filas actualizadas: " + result);
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar evento: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean eliminarEvento(int idEvento) {
        String sql = "DELETE FROM eventos WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }
            
            pstmt.setInt(1, idEvento);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al eliminar evento: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean existeEventoPorNombre(String nombre) {
        String sql = "SELECT COUNT(*) FROM eventos WHERE nombre_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }
            
            pstmt.setString(1, nombre);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia de evento: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    public ClsEventos obtenerEventoPorId(int idEvento) throws SQLException {
        String sql = "SELECT e.*, es.nombre_estado " +
                    "FROM eventos e " +
                    "LEFT JOIN estado es ON e.id_estado = es.id_estado " +
                    "WHERE e.id_evento = ?";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idEvento);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearEventoCompleto(rs);
                }
            }
        }
        return null;
    }
        
    public boolean actualizarAforoActual(int idEvento, int aforoActual) {
        String sql = "UPDATE eventos SET aforo_actual = ? WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }
            
            pstmt.setInt(1, aforoActual);
            pstmt.setInt(2, idEvento);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar aforo actual: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

public List<Object[]> obtenerEventosFinalizados() {
    List<Object[]> eventos = new ArrayList<>();
    
    System.out.println("🔍 Iniciando búsqueda de eventos finalizados...");
    
    // ✅ CONSULTA CORREGIDA: Busca eventos con estado 2 (Finalizado) O fechas pasadas
    String sql = "SELECT id_evento, nombre_evento, DATE_FORMAT(fecha_inicio, '%d/%m/%Y') as fecha " +
                 "FROM eventos " +
                 "WHERE (id_estado = 2 OR fecha_fin < CURDATE()) " + // Finalizados por estado O fecha
                 "AND id_estado != 3 " + // Excluir eventos eliminados
                 "ORDER BY fecha_inicio DESC";

    try (Connection conn = ClsConexion.MtdgetConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql);
         ResultSet rs = pstmt.executeQuery()) {

        if (conn == null) {
            System.err.println("❌ Error: No se pudo establecer conexión con la base de datos");
            return eventos;
        }

        int count = 0;
        while (rs.next()) {
            Object[] evento = {
                rs.getInt("id_evento"),
                rs.getString("nombre_evento"),
                rs.getString("fecha")
            };
            eventos.add(evento);
            count++;
            
            System.out.println("✅ Evento finalizado encontrado: " +
                             "ID=" + evento[0] + 
                             ", Nombre=" + evento[1] + 
                             ", Fecha=" + evento[2]);
        }

        System.out.println("🎯 Total de eventos finalizados encontrados: " + count);

    } catch (SQLException e) {
        System.err.println("❌ Error al obtener eventos finalizados: " + e.getMessage());
        System.err.println("🔍 SQL State: " + e.getSQLState());
        System.err.println("🔍 Error Code: " + e.getErrorCode());
        e.printStackTrace();
    }
    return eventos;
}

   /**
    * Verificar si un evento está finalizado (id_estado = 2)
    */
   public boolean esEventoFinalizado(int idEvento) {
       String sql = "SELECT COUNT(*) FROM eventos WHERE id_evento = ? AND id_estado = 2";

       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return false;
           }

           pstmt.setInt(1, idEvento);
           try (ResultSet rs = pstmt.executeQuery()) {
               boolean esFinalizado = rs.next() && rs.getInt(1) > 0;
               System.out.println("🔍 Evento " + idEvento + " está finalizado: " + esFinalizado);
               return esFinalizado;
           }
       } catch (SQLException e) {
           System.err.println("Error al verificar evento finalizado: " + e.getMessage());
           e.printStackTrace();
       }
       return false;
   }

   /**
    * Obtener nombre del evento por ID
    */
   public String obtenerNombreEvento(int idEvento) {
       String sql = "SELECT nombre_evento FROM eventos WHERE id_evento = ?";

       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return "Error de conexión";
           }

           pstmt.setInt(1, idEvento);
           try (ResultSet rs = pstmt.executeQuery()) {
               if (rs.next()) {
                   String nombre = rs.getString("nombre_evento");
                   System.out.println("📝 Nombre del evento " + idEvento + ": " + nombre);
                   return nombre;
               }
           }
       } catch (SQLException e) {
           System.err.println("Error al obtener nombre del evento: " + e.getMessage());
           e.printStackTrace();
       }
       return "Evento no encontrado";
   }

   /**
    * Obtener fecha formateada del evento
    */
   public String obtenerFechaEvento(int idEvento) {
       String sql = "SELECT DATE_FORMAT(fecha_inicio, '%d/%m/%Y') as fecha FROM eventos WHERE id_evento = ?";

       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return "Error de conexión";
           }

           pstmt.setInt(1, idEvento);
           try (ResultSet rs = pstmt.executeQuery()) {
               if (rs.next()) {
                   String fecha = rs.getString("fecha");
                   System.out.println("📅 Fecha del evento " + idEvento + ": " + fecha);
                   return fecha;
               }
           }
       } catch (SQLException e) {
           System.err.println("Error al obtener fecha del evento: " + e.getMessage());
           e.printStackTrace();
       }
       return "Fecha no disponible";
   }

   /**
    * Obtener eventos por estado
    */
   public List<ClsEventos> obtenerEventosPorEstado(int idEstado) {
       List<ClsEventos> eventos = new ArrayList<>();
       String sql = "SELECT * FROM eventos WHERE id_estado = ? ORDER BY fecha_inicio DESC";

       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return eventos;
           }

           pstmt.setInt(1, idEstado);
           try (ResultSet rs = pstmt.executeQuery()) {
               while (rs.next()) {
                   eventos.add(mapearEvento(rs));
               }
           }

           System.out.println("✅ Eventos con estado " + idEstado + " encontrados: " + eventos.size());

       } catch (SQLException e) {
           System.err.println("Error al obtener eventos por estado: " + e.getMessage());
           e.printStackTrace();
       }
       return eventos;
   }

   /**
    * Actualizar estado de un evento
    */
   public boolean actualizarEstadoEvento(int idEvento, int nuevoEstado) {
       String sql = "UPDATE eventos SET id_estado = ? WHERE id_evento = ?";

       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return false;
           }

           pstmt.setInt(1, nuevoEstado);
           pstmt.setInt(2, idEvento);

           boolean resultado = pstmt.executeUpdate() > 0;
           System.out.println("🔄 Estado del evento " + idEvento + " actualizado a " + nuevoEstado + ": " + resultado);

           return resultado;

       } catch (SQLException e) {
           System.err.println("Error al actualizar estado del evento: " + e.getMessage());
           e.printStackTrace();
           return false;
       }
   }

   /**
    * Obtener ID de evento finalizado por nombre
    */
   public Integer obtenerIdEventoFinalizadoPorNombre(String nombreEvento) {
       String sql = "SELECT id_evento FROM eventos WHERE nombre_evento LIKE ? AND id_estado = 2";

       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return null;
           }

           pstmt.setString(1, "%" + nombreEvento + "%");
           try (ResultSet rs = pstmt.executeQuery()) {
               if (rs.next()) {
                   int idEvento = rs.getInt("id_evento");
                   System.out.println("🔍 Evento finalizado encontrado: " + nombreEvento + " -> ID: " + idEvento);
                   return idEvento;
               }
           }
       } catch (SQLException e) {
           System.err.println("Error al buscar evento finalizado por nombre: " + e.getMessage());
           e.printStackTrace();
       }

       System.out.println("❌ No se encontró evento finalizado con nombre: " + nombreEvento);
       return null;
   }

   /**
    * Contar eventos que ocurren hoy
    */
   public int contarEventosHoy() {
       String sql = "SELECT COUNT(*) FROM eventos WHERE DATE(fecha_inicio) = CURDATE() AND id_estado IN (1, 4)";
       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return 0;
           }

           return rs.next() ? rs.getInt(1) : 0;
       } catch (SQLException e) {
           System.err.println("Error al contar eventos de hoy: " + e.getMessage());
           e.printStackTrace();
           return 0;
       }
   }

   /**
    * Contar inscripciones de un usuario
    */
   public int contarInscripcionesUsuario(int idUsuario) {
       String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_usuario = ?";
       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return 0;
           }

           pstmt.setInt(1, idUsuario);
           ResultSet rs = pstmt.executeQuery();
           return rs.next() ? rs.getInt(1) : 0;
       } catch (SQLException e) {
           System.err.println("Error al contar inscripciones: " + e.getMessage());
           e.printStackTrace();
           return 0;
       }
   }

   /**
    * Contar asistencias confirmadas de un usuario
    */
   public int contarAsistenciasConfirmadas(int idUsuario) {
       String sql = "SELECT COUNT(*) FROM asistencias WHERE id_usuario = ? AND confirmada = 1";
       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return 0;
           }

           pstmt.setInt(1, idUsuario);
           ResultSet rs = pstmt.executeQuery();
           return rs.next() ? rs.getInt(1) : 0;
       } catch (SQLException e) {
           System.err.println("Error al contar asistencias: " + e.getMessage());
           e.printStackTrace();
           return 0;
       }
   }

   /**
    * Contar eventos próximos para un usuario
    */
   public int contarEventosProximosUsuario(int idUsuario) {
       String sql = "SELECT COUNT(DISTINCT e.id_evento) FROM eventos e " +
                   "INNER JOIN inscripciones i ON e.id_evento = i.id_evento " +
                   "WHERE i.id_usuario = ? AND e.fecha_inicio >= CURDATE() AND e.id_estado IN (1, 4)";
       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return 0;
           }

           pstmt.setInt(1, idUsuario);
           ResultSet rs = pstmt.executeQuery();
           return rs.next() ? rs.getInt(1) : 0;
       } catch (SQLException e) {
           System.err.println("Error al contar eventos próximos: " + e.getMessage());
           e.printStackTrace();
           return 0;
       }
   }

   /**
    * Obtener eventos próximos para un usuario
    */
   public List<ClsEventos> obtenerEventosProximosUsuario(int idUsuario) {
       List<ClsEventos> eventos = new ArrayList<>();
       String sql = "SELECT e.* FROM eventos e " +
                   "INNER JOIN inscripciones i ON e.id_evento = i.id_evento " +
                   "WHERE i.id_usuario = ? AND e.fecha_inicio >= CURDATE() AND e.id_estado IN (1, 4) " +
                   "ORDER BY e.fecha_inicio ASC LIMIT 6";

       try (Connection conn = ClsConexion.MtdgetConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

           if (conn == null) {
               System.err.println("Error: No se pudo establecer conexión con la base de datos");
               return eventos;
           }

           pstmt.setInt(1, idUsuario);
           ResultSet rs = pstmt.executeQuery();

           while (rs.next()) {
               eventos.add(mapearEvento(rs));
           }

           System.out.println("✅ Eventos próximos encontrados para usuario " + idUsuario + ": " + eventos.size());

       } catch (SQLException e) {
           System.err.println("Error al obtener eventos próximos: " + e.getMessage());
           e.printStackTrace();
       }
       return eventos;
   }

    public List<ClsEventos> obtenerEventosDisponibles() {
        List<ClsEventos> eventos = new ArrayList<>();

        // ✅ CONSULTA MODIFICADA: Incluye eventos publicados (1) y pendientes (4)
        // Excluye eventos hijos individualmente (se mostrarán solo como parte de eventos compuestos)
        String sql = "SELECT * FROM eventos " +
                    "WHERE fecha_inicio >= CURDATE() " +
                    "AND id_estado IN (1, 4) " + // Publicados y Pendientes
                    "AND (fecha_limite_inscripcion IS NULL OR fecha_limite_inscripcion >= NOW()) " +
                    "AND (id_evento_padre IS NULL OR id_evento_padre = 0) " + // Solo eventos principales
                    "ORDER BY fecha_inicio ASC, hora_inicio ASC";

        try (Connection conn = ClsConexion.MtdgetConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return eventos;
            }

            while (rs.next()) {
                eventos.add(mapearEvento(rs));
            }

            System.out.println("✅ Eventos disponibles encontrados: " + eventos.size());

        } catch (SQLException e) {
            System.err.println("Error al obtener eventos disponibles: " + e.getMessage());
            e.printStackTrace();
        }
        return eventos;
    }

    /**
     * Crear evento compuesto con sub-eventos
     */
    public boolean crearEventoCompuesto(ClsEventos eventoPrincipal, List<ClsEventos> subEventos) {
        Connection conn = null;
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }

            conn.setAutoCommit(false);

            // 1. Crear evento principal
            String sqlPrincipal = "INSERT INTO eventos (tipo_evento, nombre_evento, fecha_inicio, fecha_fin, " +
                                "hora_inicio, hora_fin, fecha_limite_inscripcion, aforo_maximo, aforo_actual, " +
                                "id_estado, fecha_creacion, notificacion_enviada, evento_pago, ponente) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            int idEventoPrincipal;
            try (PreparedStatement pstmt = conn.prepareStatement(sqlPrincipal, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, eventoPrincipal.getTipoEvento());
                pstmt.setString(2, eventoPrincipal.getNombre());
                pstmt.setDate(3, Date.valueOf(eventoPrincipal.getFechaInicio()));

                if (eventoPrincipal.getFechaFin() != null) {
                    pstmt.setDate(4, Date.valueOf(eventoPrincipal.getFechaFin()));
                } else {
                    pstmt.setDate(4, Date.valueOf(eventoPrincipal.getFechaInicio()));
                }

                if (eventoPrincipal.getHoraInicio() != null) {
                    pstmt.setTime(5, Time.valueOf(eventoPrincipal.getHoraInicio()));
                } else {
                    pstmt.setNull(5, Types.TIME);
                }

                if (eventoPrincipal.getHoraFin() != null) {
                    pstmt.setTime(6, Time.valueOf(eventoPrincipal.getHoraFin()));
                } else {
                    pstmt.setNull(6, Types.TIME);
                }

                if (eventoPrincipal.getFechaLimiteInscripcion() != null) {
                    pstmt.setTimestamp(7, Timestamp.valueOf(eventoPrincipal.getFechaLimiteInscripcion()));
                } else {
                    pstmt.setNull(7, Types.TIMESTAMP);
                }

                pstmt.setInt(8, eventoPrincipal.getAforoMaximo());
                pstmt.setInt(9, eventoPrincipal.getAforoActual());
                pstmt.setInt(10, eventoPrincipal.getIdEstado());
                pstmt.setTimestamp(11, Timestamp.valueOf(LocalDateTime.now()));
                pstmt.setBoolean(12, eventoPrincipal.isNotificacionEnviada());
                pstmt.setBoolean(13, eventoPrincipal.isEventoPago());
                pstmt.setString(14, eventoPrincipal.getPonente());

                int affectedRows = pstmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Error al crear evento principal, ninguna fila afectada.");
                }

                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        idEventoPrincipal = generatedKeys.getInt(1);
                        eventoPrincipal.setIdEvento(idEventoPrincipal);
                        System.out.println("✅ Evento principal creado con ID: " + idEventoPrincipal);
                    } else {
                        throw new SQLException("Error al obtener ID del evento principal.");
                    }
                }
            }

            // 2. Crear sub-eventos
            String sqlSubEvento = "INSERT INTO eventos (tipo_evento, nombre_evento, fecha_inicio, fecha_fin, " +
                                 "hora_inicio, hora_fin, fecha_limite_inscripcion, aforo_maximo, aforo_actual, " +
                                 "id_estado, id_evento_padre, fecha_creacion, notificacion_enviada, evento_pago, ponente) " +
                                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            for (ClsEventos subEvento : subEventos) {
                try (PreparedStatement pstmt = conn.prepareStatement(sqlSubEvento, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, subEvento.getTipoEvento());
                    pstmt.setString(2, subEvento.getNombre());
                    pstmt.setDate(3, Date.valueOf(subEvento.getFechaInicio()));
                    pstmt.setDate(4, Date.valueOf(subEvento.getFechaInicio())); // Misma fecha para sub-eventos

                    if (subEvento.getHoraInicio() != null) {
                        pstmt.setTime(5, Time.valueOf(subEvento.getHoraInicio()));
                    } else {
                        pstmt.setNull(5, Types.TIME);
                    }

                    if (subEvento.getHoraFin() != null) {
                        pstmt.setTime(6, Time.valueOf(subEvento.getHoraFin()));
                    } else {
                        pstmt.setNull(6, Types.TIME);
                    }

                    if (subEvento.getFechaLimiteInscripcion() != null) {
                        pstmt.setTimestamp(7, Timestamp.valueOf(subEvento.getFechaLimiteInscripcion()));
                    } else {
                        pstmt.setNull(7, Types.TIMESTAMP);
                    }

                    pstmt.setInt(8, subEvento.getAforoMaximo());
                    pstmt.setInt(9, subEvento.getAforoActual());
                    pstmt.setInt(10, subEvento.getIdEstado());
                    pstmt.setInt(11, idEventoPrincipal);
                    pstmt.setTimestamp(12, Timestamp.valueOf(LocalDateTime.now()));
                    pstmt.setBoolean(13, subEvento.isNotificacionEnviada());
                    pstmt.setBoolean(14, subEvento.isEventoPago());
                    pstmt.setString(15, subEvento.getPonente());

                    int affectedRows = pstmt.executeUpdate();
                    if (affectedRows == 0) {
                        throw new SQLException("Error al crear sub-evento, ninguna fila afectada.");
                    }

                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            int idSubEvento = generatedKeys.getInt(1);
                            subEvento.setIdEvento(idSubEvento);
                            System.out.println("✅ Sub-evento creado con ID: " + idSubEvento);
                        } else {
                            throw new SQLException("Error al obtener ID del sub-evento.");
                        }
                    }
                }
            }

            conn.commit();
            System.out.println("✅ Evento compuesto creado exitosamente con ID principal: " + idEventoPrincipal + " y " + subEventos.size() + " sub-eventos");
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("❌ Rollback realizado debido a error");
                } catch (SQLException ex) {
                    System.err.println("Error al hacer rollback: " + ex.getMessage());
                }
            }
            System.err.println("❌ Error al crear evento compuesto: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar conexión: " + e.getMessage());
                }
            }
        }
    }
    
    /**
 * Diagnóstico completo de eventos
 */
public void diagnosticarTodosLosEventos() {
    String sql = "SELECT id_evento, nombre_evento, id_estado, fecha_inicio, fecha_fin, " +
                 "id_evento_padre, tipo_evento " +
                 "FROM eventos " +
                 "ORDER BY fecha_inicio DESC";

    try (Connection conn = ClsConexion.MtdgetConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql);
         ResultSet rs = pstmt.executeQuery()) {

        System.out.println("🔍 DIAGNÓSTICO COMPLETO DE EVENTOS:");
        System.out.println("===================================");
        
        while (rs.next()) {
            String tipo = rs.getString("tipo_evento");
            String nombre = rs.getString("nombre_evento");
            int id = rs.getInt("id_evento");
            int estado = rs.getInt("id_estado");
            Date fechaInicio = rs.getDate("fecha_inicio");
            Date fechaFin = rs.getDate("fecha_fin");
            int idPadre = rs.getInt("id_evento_padre");
            
            String esPrincipal = (idPadre == 0) ? "PRINCIPAL" : "SUB-EVENTO (Padre: " + idPadre + ")";
            
            System.out.println("📅 " + tipo + " - " + nombre);
            System.out.println("   ID: " + id + " | Estado: " + estado + 
                             " | Inicio: " + fechaInicio + " | Fin: " + fechaFin);
            System.out.println("   Tipo: " + esPrincipal);
            System.out.println("   ---");
        }

    } catch (SQLException e) {
        System.err.println("❌ Error en diagnóstico completo: " + e.getMessage());
    }
}
/**
 * Diagnóstico completo de eventos para debug
 */
/**
 * Diagnóstico completo de eventos para debug
 */
public void diagnosticarEventosParaVerificacion() {
    String sql = "SELECT id_evento, nombre_evento, tipo_evento, id_estado, " +
                 "fecha_inicio, fecha_fin, id_evento_padre, " +
                 "CASE " +
                 "  WHEN id_estado = 2 THEN 'Finalizado por Estado' " +
                 "  WHEN fecha_fin < CURDATE() THEN 'Finalizado por Fecha Fin' " +
                 "  WHEN fecha_inicio < CURDATE() THEN 'Finalizado por Fecha Inicio' " +
                 "  ELSE 'No Finalizado' " +
                 "END as estado_finalizacion " +
                 "FROM eventos " +
                 "ORDER BY fecha_inicio DESC";

    try (Connection conn = ClsConexion.MtdgetConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql);
         ResultSet rs = pstmt.executeQuery()) {

        System.out.println("🔍 DIAGNÓSTICO COMPLETO - EVENTOS PARA VERIFICACIÓN:");
        System.out.println("====================================================");
        
        int total = 0;
        int finalizados = 0;
        
        while (rs.next()) {
            total++;
            int id = rs.getInt("id_evento");
            String nombre = rs.getString("nombre_evento");
            String tipo = rs.getString("tipo_evento");
            int estado = rs.getInt("id_estado");
            Date fechaInicio = rs.getDate("fecha_inicio");
            Date fechaFin = rs.getDate("fecha_fin");
            int idPadre = rs.getInt("id_evento_padre");
            String estadoFinalizacion = rs.getString("estado_finalizacion");
            
            boolean esFinalizado = !estadoFinalizacion.equals("No Finalizado");
            
            if (esFinalizado) {
                finalizados++;
                System.out.println("✅ FINALIZADO - " + tipo + ": " + nombre);
            } else {
                System.out.println("❌ NO FINALIZADO - " + tipo + ": " + nombre);
            }
            
            System.out.println("   ID: " + id + 
                             " | Estado: " + estado + 
                             " | Inicio: " + fechaInicio + 
                             " | Fin: " + fechaFin);
            System.out.println("   Padre: " + (idPadre == 0 ? "Principal" : "Sub-evento (" + idPadre + ")"));
            System.out.println("   Razón: " + estadoFinalizacion);
            System.out.println("   ---");
        }
        
        System.out.println("📊 RESUMEN: " + finalizados + " de " + total + " eventos están finalizados");

    } catch (SQLException e) {
        System.err.println("❌ Error en diagnóstico: " + e.getMessage());
    }
}
/**
 * Obtener eventos finalizados - VERSIÓN SIMPLIFICADA
 */
/**
 * Obtener eventos finalizados - VERSIÓN SIMPLIFICADA
 */
public List<Object[]> obtenerEventosFinalizadosSimple() {
    List<Object[]> eventos = new ArrayList<>();
    
    // ✅ CONSULTA MUY SIMPLE: Solo eventos con estado 2 (Finalizado)
    String sql = "SELECT id_evento, nombre_evento, DATE_FORMAT(fecha_inicio, '%d/%m/%Y') as fecha " +
                 "FROM eventos " +
                 "WHERE id_estado = 2 " + // Solo eventos con estado "Finalizado"
                 "ORDER BY fecha_inicio DESC";

    try (Connection conn = ClsConexion.MtdgetConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql);
         ResultSet rs = pstmt.executeQuery()) {

        System.out.println("🔍 Buscando eventos con estado FINALIZADO (2)...");

        int count = 0;
        while (rs.next()) {
            Object[] evento = {
                rs.getInt("id_evento"),
                rs.getString("nombre_evento"),
                rs.getString("fecha")
            };
            eventos.add(evento);
            count++;
            
            System.out.println("✅ Evento finalizado: " + evento[1] + " (ID: " + evento[0] + ")");
        }

        System.out.println("🎯 Eventos con estado FINALIZADO encontrados: " + count);

    } catch (SQLException e) {
        System.err.println("❌ Error al obtener eventos finalizados: " + e.getMessage());
        e.printStackTrace();
    }
    return eventos;
}

public List<ClsEventos> obtenerSubeventosPorEventoPadre(int idEventoPadre) {
    List<ClsEventos> subeventos = new ArrayList<>();
    
    String sql = "SELECT * FROM eventos " +
                "WHERE id_evento_padre = ? " +
                "AND fecha_inicio >= CURDATE() " +
                "AND id_estado IN (1, 4) " + // Publicados y Pendientes
                "AND (fecha_limite_inscripcion IS NULL OR fecha_limite_inscripcion >= NOW()) " +
                "ORDER BY fecha_inicio ASC, hora_inicio ASC";

    try (Connection conn = ClsConexion.MtdgetConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, idEventoPadre);
        
        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                subeventos.add(mapearEvento(rs));
            }
        }

        System.out.println("✅ Subeventos encontrados para evento padre " + idEventoPadre + ": " + subeventos.size());

    } catch (SQLException e) {
        System.err.println("Error al obtener subeventos: " + e.getMessage());
        e.printStackTrace();
    }
    return subeventos;
}

public boolean tieneCrucesHorarios(int idUsuario, int idEvento, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
    String sql = "SELECT COUNT(*) FROM inscripciones i " +
                "JOIN eventos e ON i.id_evento = e.id_evento " +
                "WHERE i.id_usuario = ? " +
                "AND e.fecha_inicio = ? " +
                "AND e.id_estado IN (1, 4) " +
                "AND ((e.hora_inicio BETWEEN ? AND ?) OR (e.hora_fin BETWEEN ? AND ?) " +
                "OR (? BETWEEN e.hora_inicio AND e.hora_fin) OR (? BETWEEN e.hora_inicio AND e.hora_fin)) " +
                "AND e.id_evento != ?";

    try (Connection conn = ClsConexion.MtdgetConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, idUsuario);
        pstmt.setDate(2, Date.valueOf(fecha));
        pstmt.setTime(3, Time.valueOf(horaInicio));
        pstmt.setTime(4, Time.valueOf(horaFin));
        pstmt.setTime(5, Time.valueOf(horaInicio));
        pstmt.setTime(6, Time.valueOf(horaFin));
        pstmt.setTime(7, Time.valueOf(horaInicio));
        pstmt.setTime(8, Time.valueOf(horaFin));
        pstmt.setInt(9, idEvento);

        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                boolean tieneCruces = rs.getInt(1) > 0;
                System.out.println("🔍 Usuario " + idUsuario + " tiene cruces horarios: " + tieneCruces);
                return tieneCruces;
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al verificar cruces horarios: " + e.getMessage());
        e.printStackTrace();
    }
    return false;
}

private ClsEventos mapearEventoCompleto(ResultSet rs) throws SQLException {
    ClsEventos evento = new ClsEventos();
    
    // Campos básicos
    evento.setIdEvento(rs.getInt("id_evento"));
    evento.setTipoEvento(rs.getString("tipo_evento"));
    evento.setNombre(rs.getString("nombre_evento"));
    
    // Fechas y horas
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
    
    // Aforo
    evento.setAforoMaximo(rs.getInt("aforo_maximo"));
    evento.setAforoActual(rs.getInt("aforo_actual"));
    
    // Estado
    evento.setIdEstado(rs.getInt("id_estado"));
    
    // Relaciones
    int idEventoPadre = rs.getInt("id_evento_padre");
    if (!rs.wasNull()) {
        evento.setIdEventoPadre(idEventoPadre);
    }
    
    // Campos adicionales de la tabla
    Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
    evento.setFechaCreacion(fechaCreacion != null ? fechaCreacion.toLocalDateTime() : null);
    
    evento.setNotificacionEnviada(rs.getBoolean("notificacion_enviada"));
    evento.setEventoPago(rs.getBoolean("evento_pago"));
    evento.setPonente(rs.getString("ponente"));
    evento.setLugar(rs.getString("lugar"));
    evento.setDireccion(rs.getString("direccion"));
    evento.setReferencia(rs.getString("referencia"));
    
    // Campos que pueden ser null
    int presupuesto = rs.getInt("presupuesto");
    if (!rs.wasNull()) {
        evento.setPresupuesto(presupuesto);
    }
    
    Boolean firmaDecano = rs.getBoolean("firma_decano");
    if (!rs.wasNull()) {
        evento.setFirmaDecano(firmaDecano);
    }
    
    Boolean firmaDirector = rs.getBoolean("firma_director");
    if (!rs.wasNull()) {
        evento.setFirmaDirector(firmaDirector);
    }
    
    return evento;
}

public boolean esUsuarioOrganizador(int idUsuario) {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    boolean esOrganizador = false;
    
    try {
        con = ClsConexion.MtdgetConnection();
        String sql = "SELECT COUNT(*) as count FROM rol_evento WHERE id_usuario = ? AND rol_evento = 2"; // Asumiendo que 2 es el ID del rol organizador
        ps = con.prepareStatement(sql);
        ps.setInt(1, idUsuario);
        rs = ps.executeQuery();
        
        if (rs.next()) {
            int count = rs.getInt("count");
            esOrganizador = count > 0;
        }
    } catch (SQLException e) {
        System.err.println("Error al verificar rol de organizador: " + e.getMessage());
        e.printStackTrace();
    } finally {
        ClsConexion.closeConnection(con, ps, rs);
    }
    
    return esOrganizador;
}

// Agregar estos métodos en tu ClsEventoDAO

public List<ClsEventos> obtenerEventosOrganizados(int idUsuario) {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    List<ClsEventos> eventos = new ArrayList<>();
    
    try {
        con = ClsConexion.MtdgetConnection();
        String sql = "SELECT e.* FROM eventos e " +
                    "INNER JOIN rol_evento re ON e.id_evento = re.id_evento " +
                    "WHERE re.id_usuario = ? AND re.rol_evento = 2 " +
                    "ORDER BY e.fecha_inicio DESC";
        ps = con.prepareStatement(sql);
        ps.setInt(1, idUsuario);
        rs = ps.executeQuery();
        
        while (rs.next()) {
            ClsEventos evento = new ClsEventos();
            evento.setIdEvento(rs.getInt("id_evento"));
            evento.setTipoEvento(rs.getString("tipo_evento"));
            evento.setNombre(rs.getString("nombre_evento"));
            
            // Fechas
            evento.setFechaInicio(rs.getDate("fecha_inicio") != null ? 
                rs.getDate("fecha_inicio").toLocalDate() : null);
            evento.setFechaFin(rs.getDate("fecha_fin") != null ? 
                rs.getDate("fecha_fin").toLocalDate() : null);
            
            // Hora - forma segura
            java.sql.Time horaInicio = rs.getTime("hora_inicio");
            if (horaInicio != null) {
                evento.setHoraInicio(horaInicio.toLocalTime()); // Convertir a LocalTime
            } else {
                evento.setHoraInicio(null);
            }
            
            evento.setPresupuesto(rs.getInt("presupuesto"));
            eventos.add(evento);
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener eventos organizados: " + e.getMessage());
        e.printStackTrace();
    } finally {
        ClsConexion.closeConnection(con, ps, rs);
    }
    
    return eventos;
}

public boolean esOrganizadorDeEvento(int idUsuario, int idEvento) {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    boolean esOrganizador = false;
    
    try {
        con = ClsConexion.MtdgetConnection();
        String sql = "SELECT COUNT(*) as count FROM rol_evento WHERE id_usuario = ? AND id_evento = ? AND rol_evento = 2";
        ps = con.prepareStatement(sql);
        ps.setInt(1, idUsuario);
        ps.setInt(2, idEvento);
        rs = ps.executeQuery();
        
        if (rs.next()) {
            int count = rs.getInt("count");
            esOrganizador = count > 0;
        }
    } catch (SQLException e) {
        System.err.println("Error al verificar organizador del evento: " + e.getMessage());
        e.printStackTrace();
    } finally {
        ClsConexion.closeConnection(con, ps, rs);
    }
    
    return esOrganizador;
}

public boolean asignarComoOrganizador(int idUsuario, int idEvento) {
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null; // Declarar rs aquí para que esté en el scope del finally
    
    try {
        con = ClsConexion.MtdgetConnection();
        
        // Primero verificar si ya es organizador de este evento
        String sqlVerificar = "SELECT COUNT(*) FROM rol_evento WHERE id_usuario = ? AND id_evento = ? AND rol_evento = 2";
        ps = con.prepareStatement(sqlVerificar);
        ps.setInt(1, idUsuario);
        ps.setInt(2, idEvento);
        rs = ps.executeQuery(); // Ahora rs está declarado
        
        if (rs.next() && rs.getInt(1) > 0) {
            // Ya es organizador
            return true;
        }
        
        // Cerrar el ResultSet actual antes de reutilizar el PreparedStatement
        ClsConexion.closeResultSet(rs);
        rs = null;
        
        // Obtener el próximo ID para rol_evento
        String sqlMaxId = "SELECT COALESCE(MAX(id_re), 0) + 1 FROM rol_evento";
        ps = con.prepareStatement(sqlMaxId);
        rs = ps.executeQuery();
        int nuevoId = 1;
        if (rs.next()) {
            nuevoId = rs.getInt(1);
        }
        
        // Cerrar el ResultSet antes de la inserción
        ClsConexion.closeResultSet(rs);
        rs = null;
        
        // Insertar como organizador (rol_evento = 2)
        String sqlInsert = "INSERT INTO rol_evento (id_re, id_evento, rol_evento, id_usuario) VALUES (?, ?, 2, ?)";
        ps = con.prepareStatement(sqlInsert);
        ps.setInt(1, nuevoId);
        ps.setInt(2, idEvento);
        ps.setInt(3, idUsuario);
        
        return ps.executeUpdate() > 0;
        
    } catch (SQLException e) {
        System.err.println("Error al asignar organizador: " + e.getMessage());
        e.printStackTrace();
        return false;
    } finally {
        ClsConexion.closeConnection(con, ps, rs); // Ahora rs está en scope
    }
}

// Método para obtener eventos que requieren firma del Director
    public static List<ClsEventos> MtdObtenerEventosPendientesFirmaDirector() {
        List<ClsEventos> eventos = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            String sql = "SELECT id_evento, tipo_evento, nombre_evento, fecha_inicio, fecha_fin, " +
                        "hora_inicio, hora_fin, ponente, lugar, presupuesto, fecha_creacion, " +
                        "firma_director, firma_decano " +
                        "FROM eventos " +
                        "WHERE firma_director = 1 " +
                        "ORDER BY fecha_creacion DESC";
            
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ClsEventos evento = new ClsEventos();
                evento.setIdEvento(rs.getInt("id_evento"));
                evento.setTipoEvento(rs.getString("tipo_evento"));
                evento.setNombre(rs.getString("nombre_evento"));
                
                // Fechas
                Date fechaInicio = rs.getDate("fecha_inicio");
                if (fechaInicio != null) {
                    evento.setFechaInicio(fechaInicio.toLocalDate());
                }
                
                Date fechaFin = rs.getDate("fecha_fin");
                if (fechaFin != null) {
                    evento.setFechaFin(fechaFin.toLocalDate());
                }
                
                // Horas
                Time horaInicio = rs.getTime("hora_inicio");
                if (horaInicio != null) {
                    evento.setHoraInicio(horaInicio.toLocalTime());
                }
                
                Time horaFin = rs.getTime("hora_fin");
                if (horaFin != null) {
                    evento.setHoraFin(horaFin.toLocalTime());
                }
                
                evento.setPonente(rs.getString("ponente"));
                evento.setLugar(rs.getString("lugar"));
                
                Integer presupuesto = rs.getInt("presupuesto");
                if (!rs.wasNull()) {
                    evento.setPresupuesto(presupuesto);
                }
                
                Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
                if (fechaCreacion != null) {
                    evento.setFechaCreacion(fechaCreacion.toLocalDateTime());
                }
                
                // Firmas
                Boolean firmaDirector = rs.getBoolean("firma_director");
                if (!rs.wasNull()) {
                    evento.setFirmaDirector(firmaDirector);
                }
                
                Boolean firmaDecano = rs.getBoolean("firma_decano");
                if (!rs.wasNull()) {
                    evento.setFirmaDecano(firmaDecano);
                }
                
                eventos.add(evento);
            }
            
        } catch (Exception e) {
            System.err.println("Error obteniendo eventos para firma del director: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return eventos;
    }

    // Método para obtener eventos que requieren firma del Decano
    public static List<ClsEventos> MtdObtenerEventosPendientesFirmaDecano() {
        List<ClsEventos> eventos = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            String sql = "SELECT id_evento, tipo_evento, nombre_evento, fecha_inicio, fecha_fin, " +
                        "hora_inicio, hora_fin, ponente, lugar, presupuesto, fecha_creacion, " +
                        "firma_director, firma_decano " +
                        "FROM eventos " +
                        "WHERE firma_decano = 1 " +
                        "ORDER BY fecha_creacion DESC";
            
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ClsEventos evento = new ClsEventos();
                evento.setIdEvento(rs.getInt("id_evento"));
                evento.setTipoEvento(rs.getString("tipo_evento"));
                evento.setNombre(rs.getString("nombre_evento"));
                
                // Fechas
                Date fechaInicio = rs.getDate("fecha_inicio");
                if (fechaInicio != null) {
                    evento.setFechaInicio(fechaInicio.toLocalDate());
                }
                
                Date fechaFin = rs.getDate("fecha_fin");
                if (fechaFin != null) {
                    evento.setFechaFin(fechaFin.toLocalDate());
                }
                
                // Horas
                Time horaInicio = rs.getTime("hora_inicio");
                if (horaInicio != null) {
                    evento.setHoraInicio(horaInicio.toLocalTime());
                }
                
                Time horaFin = rs.getTime("hora_fin");
                if (horaFin != null) {
                    evento.setHoraFin(horaFin.toLocalTime());
                }
                
                evento.setPonente(rs.getString("ponente"));
                evento.setLugar(rs.getString("lugar"));
                
                Integer presupuesto = rs.getInt("presupuesto");
                if (!rs.wasNull()) {
                    evento.setPresupuesto(presupuesto);
                }
                
                Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
                if (fechaCreacion != null) {
                    evento.setFechaCreacion(fechaCreacion.toLocalDateTime());
                }
                
                // Firmas
                Boolean firmaDirector = rs.getBoolean("firma_director");
                if (!rs.wasNull()) {
                    evento.setFirmaDirector(firmaDirector);
                }
                
                Boolean firmaDecano = rs.getBoolean("firma_decano");
                if (!rs.wasNull()) {
                    evento.setFirmaDecano(firmaDecano);
                }
                
                eventos.add(evento);
            }
            
        } catch (Exception e) {
            System.err.println("Error obteniendo eventos para firma del decano: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return eventos;
    }

    // Método para actualizar el estado de firma (marcar como firmado)
    public static boolean MtdMarcarComoFirmado(int idEvento, String tipoFirma) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            String sql = "";
            
            if ("DIRECTOR".equalsIgnoreCase(tipoFirma)) {
                sql = "UPDATE eventos SET firma_director = 0 WHERE id_evento = ?";
            } else if ("DECANO".equalsIgnoreCase(tipoFirma)) {
                sql = "UPDATE eventos SET firma_decano = 0 WHERE id_evento = ?";
            } else {
                return false;
            }
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idEvento);
            
            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (Exception e) {
            System.err.println("Error marcando evento como firmado: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    // Método para obtener evento por ID con información de firmas
public static ClsEventos MtdObtenerEventoPorId(int idEvento) {
    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    ClsEventos evento = null;
    
    try {
        conn = ClsConexion.MtdgetConnection();
        String sql = "SELECT id_evento, tipo_evento, nombre_evento, fecha_inicio, fecha_fin, " +
                    "hora_inicio, hora_fin, ponente, lugar, presupuesto, fecha_creacion, " +
                    "firma_director, firma_decano " +
                    "FROM eventos " +
                    "WHERE id_evento = ?";
        
        pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, idEvento);
        rs = pstmt.executeQuery();
        
        if (rs.next()) {
            evento = new ClsEventos();
            evento.setIdEvento(rs.getInt("id_evento"));
            evento.setTipoEvento(rs.getString("tipo_evento"));
            evento.setNombre(rs.getString("nombre_evento"));
            
            // Fechas
            Date fechaInicio = rs.getDate("fecha_inicio");
            if (fechaInicio != null) {
                evento.setFechaInicio(fechaInicio.toLocalDate());
            }
            
            Date fechaFin = rs.getDate("fecha_fin");
            if (fechaFin != null) {
                evento.setFechaFin(fechaFin.toLocalDate());
            }
            
            // Horas
            Time horaInicio = rs.getTime("hora_inicio");
            if (horaInicio != null) {
                evento.setHoraInicio(horaInicio.toLocalTime());
            }
            
            Time horaFin = rs.getTime("hora_fin");
            if (horaFin != null) {
                evento.setHoraFin(horaFin.toLocalTime());
            }
            
            evento.setPonente(rs.getString("ponente"));
            evento.setLugar(rs.getString("lugar"));
            
            Integer presupuesto = rs.getInt("presupuesto");
            if (!rs.wasNull()) {
                evento.setPresupuesto(presupuesto);
            }
            
            Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
            if (fechaCreacion != null) {
                evento.setFechaCreacion(fechaCreacion.toLocalDateTime());
            }
            
            // Firmas
            Boolean firmaDirector = rs.getBoolean("firma_director");
            if (!rs.wasNull()) {
                evento.setFirmaDirector(firmaDirector);
            }
            
            Boolean firmaDecano = rs.getBoolean("firma_decano");
            if (!rs.wasNull()) {
                evento.setFirmaDecano(firmaDecano);
            }
        }
        
    } catch (Exception e) {
        System.err.println("Error obteniendo evento por ID: " + e.getMessage());
        e.printStackTrace();
    } finally {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    return evento;
}

// Método para obtener subeventos de un evento padre
public static List<ClsEventos> MtdObtenerSubEventos(int idEventoPadre) {
    List<ClsEventos> subEventos = new ArrayList<>();
    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    
    try {
        conn = ClsConexion.MtdgetConnection();
        String sql = "SELECT e.id_evento, e.tipo_evento, e.nombre_evento, e.fecha_inicio, " +
                    "e.fecha_fin, e.hora_inicio, e.hora_fin, e.ponente, e.lugar " +
                    "FROM eventos e " +
                    "WHERE e.id_evento_padre = ? " +
                    "ORDER BY e.fecha_inicio, e.hora_inicio";
        
        pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, idEventoPadre);
        rs = pstmt.executeQuery();
        
        while (rs.next()) {
            ClsEventos evento = new ClsEventos();
            evento.setIdEvento(rs.getInt("id_evento"));
            evento.setTipoEvento(rs.getString("tipo_evento"));
            evento.setNombre(rs.getString("nombre_evento"));
            
            // Fechas
            Date fechaInicio = rs.getDate("fecha_inicio");
            if (fechaInicio != null) {
                evento.setFechaInicio(fechaInicio.toLocalDate());
            }
            
            Date fechaFin = rs.getDate("fecha_fin");
            if (fechaFin != null) {
                evento.setFechaFin(fechaFin.toLocalDate());
            }
            
            // Horas
            Time horaInicio = rs.getTime("hora_inicio");
            if (horaInicio != null) {
                evento.setHoraInicio(horaInicio.toLocalTime());
            }
            
            Time horaFin = rs.getTime("hora_fin");
            if (horaFin != null) {
                evento.setHoraFin(horaFin.toLocalTime());
            }
            
            evento.setPonente(rs.getString("ponente"));
            evento.setLugar(rs.getString("lugar"));
            
            subEventos.add(evento);
        }
        
    } catch (Exception e) {
        System.err.println("Error obteniendo subeventos: " + e.getMessage());
        e.printStackTrace();
    } finally {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    return subEventos;
}
}
