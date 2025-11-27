package DAO;

import Modelo.ClsUsuario;
import Util.ClsConexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClsUsuarioDAO {

    // Método para obtener el próximo ID disponible
    private static int MtdObtenerProximoId() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn == null) {
                System.err.println("No se pudo obtener conexión para generar ID");
                return -1;
            }
            
            String sql = "SELECT COALESCE(MAX(id_usuario), 0) + 1 as proximo_id FROM usuarios";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int proximoId = rs.getInt("proximo_id");
                System.out.println("Próximo ID disponible: " + proximoId);
                return proximoId;
            }
            
        } catch (SQLException e) {
            System.err.println("Error obteniendo próximo ID: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return -1;
    }

    // Método para verificar si usuario ya existe
    public static boolean MtdExisteUsuario(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        System.out.println("Verificando existencia de usuario: " + username);
        
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn == null) {
                System.err.println("No se pudo obtener conexión para verificar usuario");
                return true; // Por seguridad, asumir que existe
            }
            
            String sql = "SELECT id_usuario FROM usuarios WHERE usuario = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            boolean existe = rs.next();
            System.out.println("Usuario existe: " + existe);
            
            return existe;
            
        } catch (Exception e) {
            System.err.println("Error verificando usuario: " + e.getMessage());
            return true; // Por seguridad, asumir que existe si hay error
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    // Método para convertir rol de texto a ID numérico
    private static int MtdConvertirRolAId(String rol) {
        switch (rol.toUpperCase()) {
            case "ADMIN": return 1;
            case "ASISTENTE": return 2;
            case "PARTICIPANTE": return 3;
            case "ORGANIZADOR": return 4;
            case "DECANO": return 5;
            case "DIRECTOR": return 6;
            default: return 3; // Por defecto participante
        }
    }
    
    // Método para registrar nuevo usuario CON SOPORTE PARA ROL
    public static boolean MtdRegistrarUsuario(ClsUsuario usuario) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        System.out.println("Iniciando registro de usuario: " + usuario.getUsuario());
        System.out.println("Rol seleccionado: " + usuario.getRol());
        
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn == null) {
                System.err.println("No se pudo obtener conexión para registrar usuario");
                return false;
            }
            
            // Obtener próximo ID
            int proximoId = MtdObtenerProximoId();
            if (proximoId == -1) {
                System.err.println("No se pudo generar ID para el usuario");
                return false;
            }
            
            // Convertir rol de texto a ID numérico
            int idRol = MtdConvertirRolAId(usuario.getRol());
            System.out.println("Rol convertido: " + usuario.getRol() + " -> " + idRol);
            
            // SQL con ID explícito y rol dinámico
            String sql = "INSERT INTO usuarios (id_usuario, usuario, clave, id_rol, correo, fecha_registro) VALUES (?, ?, ?, ?, ?, NOW())";
            System.out.println("SQL: " + sql);
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, proximoId);
            pstmt.setString(2, usuario.getUsuario());
            pstmt.setString(3, usuario.getClave());
            pstmt.setInt(4, idRol); // Rol dinámico
            
            // Manejar correo (puede ser NULL)
            if (usuario.getCorreo() != null && !usuario.getCorreo().trim().isEmpty()) {
                pstmt.setString(5, usuario.getCorreo().trim());
                System.out.println("Correo asignado: " + usuario.getCorreo().trim());
            } else {
                pstmt.setNull(5, Types.VARCHAR);
                System.out.println("Correo asignado: NULL");
            }
            
            System.out.println("Parámetros - ID: " + proximoId + 
                             ", Usuario: " + usuario.getUsuario() + 
                             ", Rol: " + idRol + " (" + usuario.getRol() + ")");
            
            int filasAfectadas = pstmt.executeUpdate();
            System.out.println("Filas afectadas: " + filasAfectadas);
            
            if (filasAfectadas > 0) {
                System.out.println("Usuario registrado exitosamente: " + 
                                 usuario.getUsuario() + " (ID: " + proximoId + 
                                 ", Rol: " + usuario.getRol() + ")");
                return true;
            } else {
                System.out.println("No se pudo registrar el usuario: " + usuario.getUsuario());
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("ERROR SQL al registrar usuario: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("ERROR general al registrar usuario: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                System.err.println("Error cerrando recursos: " + e.getMessage());
            }
        }
    }

    // Método para login ACTUALIZADO para cargar detalles_usuario
    public static ClsUsuario MtdLogin(String username, String password) {
        ClsUsuario user = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn == null) {
                System.err.println("No se pudo obtener conexión para login");
                return null;
            }
            
            // Consulta actualizada para incluir detalles_usuario
            String sql = "SELECT u.id_usuario, u.usuario, u.clave, u.id_rol, u.correo, " +
                        "u.token_version, u.ultimo_cambio_clave, u.fecha_registro, " +
                        "d.id_detalle_usuario, d.dni, d.nombres_apellidos, d.ciclo_academico, " +
                        "d.facultad, d.escuela_profesional " +
                        "FROM usuarios u " +
                        "LEFT JOIN detalles_usuario d ON u.id_usuario = d.id_usuario " +
                        "WHERE u.usuario = ? AND u.clave = ?";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username.trim());
            pstmt.setString(2, password.trim());

            rs = pstmt.executeQuery();
            if (rs.next()) {
                String rol = MtdConvertirRol(rs.getInt("id_rol"));
                user = new ClsUsuario();
                
                // Datos de la tabla usuarios
                user.setIdUsuario(rs.getInt("id_usuario"));
                user.setUsuario(rs.getString("usuario"));
                user.setClave(rs.getString("clave"));
                user.setRol(rol);
                user.setCorreo(rs.getString("correo"));
                user.setTokenVersion(rs.getInt("token_version"));
                
                // Cargar fechas
                Timestamp ultimoCambio = rs.getTimestamp("ultimo_cambio_clave");
                if (ultimoCambio != null) {
                    user.setUltimoCambioClave(ultimoCambio.toLocalDateTime());
                }
                
                Timestamp fechaRegistro = rs.getTimestamp("fecha_registro");
                if (fechaRegistro != null) {
                    user.setFechaRegistro(fechaRegistro.toLocalDateTime());
                }
                
                // Datos de la tabla detalles_usuario
                if (rs.getInt("id_detalle_usuario") != 0) {
                    user.setIdDetalleUsuario(rs.getInt("id_detalle_usuario"));
                    user.setDni(rs.getInt("dni"));
                    user.setNombresApellidos(rs.getString("nombres_apellidos"));
                    user.setCicloAcademico(rs.getString("ciclo_academico"));
                    user.setFacultad(rs.getString("facultad"));
                    user.setEscuelaProfesional(rs.getString("escuela_profesional"));
                }
                
                System.out.println("Login exitoso para: " + username + 
                                 " (Rol: " + rol + 
                                 ", Token Version: " + user.getTokenVersion() + 
                                 ", DNI: " + user.getDni() + ")");
            }
        } catch (Exception e) {
            System.err.println("Error en login: " + e.getMessage());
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
        return user;
    }

    // Método para convertir id_rol numérico a texto
    private static String MtdConvertirRol(int idRol) {
        switch (idRol) {
            case 1: return "ADMIN";
            case 2: return "ASISTENTE";
            case 3: return "PARTICIPANTE";
            case 4: return "ORGANIZADOR";
            case 5: return "DECANO";
            case 6: return "DIRECTOR";
            default: return "PARTICIPANTE";
        }
    }
    
    // Método para probar la conexión
    public static boolean MtdProbarConexion() {
        Connection conn = null;
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("CONEXIÓN A BD EXITOSA");
                return true;
            } else {
                System.out.println("CONEXIÓN A BD FALLIDA");
                return false;
            }
        } catch (Exception e) {
            System.err.println("ERROR DE CONEXIÓN A BD: " + e.getMessage());
            return false;
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Actualizar información del perfil de usuario COMPLETO (usuarios + detalles_usuario)
     */
    public static boolean MtdActualizarPerfilCompleto(int idUsuario, String nuevoUsuario, String nuevoCorreo,
                                                     int dni, String nombresApellidos, String cicloAcademico,
                                                     String facultad, String escuelaProfesional) {
        Connection conn = null;
        PreparedStatement pstmtUsuario = null;
        PreparedStatement pstmtDetalles = null;
        
        System.out.println("Actualizando perfil completo para usuario ID: " + idUsuario);
        
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn == null) {
                System.err.println("No se pudo obtener conexión para actualizar perfil completo");
                return false;
            }
            
            conn.setAutoCommit(false); // Iniciar transacción
            
            // 1. Actualizar tabla usuarios
            String sqlUsuario = "UPDATE usuarios SET usuario = ?, correo = ? WHERE id_usuario = ?";
            pstmtUsuario = conn.prepareStatement(sqlUsuario);
            pstmtUsuario.setString(1, nuevoUsuario);
            pstmtUsuario.setString(2, nuevoCorreo);
            pstmtUsuario.setInt(3, idUsuario);
            
            int filasUsuario = pstmtUsuario.executeUpdate();
            System.out.println("Filas afectadas en usuarios: " + filasUsuario);
            
            // 2. Verificar si existe registro en detalles_usuario y actualizar/insertar
            boolean existeDetalle = MtdExisteDetalleUsuario(idUsuario);
            int filasDetalles = 0;
            
            if (existeDetalle) {
                // Actualizar detalles existentes
                String sqlUpdateDetalles = "UPDATE detalles_usuario SET dni = ?, nombres_apellidos = ?, " +
                                         "ciclo_academico = ?, facultad = ?, escuela_profesional = ? " +
                                         "WHERE id_usuario = ?";
                pstmtDetalles = conn.prepareStatement(sqlUpdateDetalles);
                pstmtDetalles.setInt(1, dni);
                pstmtDetalles.setString(2, nombresApellidos);
                pstmtDetalles.setString(3, cicloAcademico);
                pstmtDetalles.setString(4, facultad);
                pstmtDetalles.setString(5, escuelaProfesional);
                pstmtDetalles.setInt(6, idUsuario);
                
                filasDetalles = pstmtDetalles.executeUpdate();
                System.out.println("✅ Filas afectadas al actualizar detalles: " + filasDetalles);
            } else {
                // Insertar nuevos detalles
                String sqlInsertDetalles = "INSERT INTO detalles_usuario (id_detalle_usuario, id_usuario, dni, " +
                                         "nombres_apellidos, ciclo_academico, facultad, escuela_profesional) " +
                                         "VALUES (?, ?, ?, ?, ?, ?, ?)";
                pstmtDetalles = conn.prepareStatement(sqlInsertDetalles);
                pstmtDetalles.setInt(1, MtdObtenerProximoIdDetalle());
                pstmtDetalles.setInt(2, idUsuario);
                pstmtDetalles.setInt(3, dni);
                pstmtDetalles.setString(4, nombresApellidos);
                pstmtDetalles.setString(5, cicloAcademico);
                pstmtDetalles.setString(6, facultad);
                pstmtDetalles.setString(7, escuelaProfesional);
                
                filasDetalles = pstmtDetalles.executeUpdate();
                System.out.println("Filas afectadas al insertar detalles: " + filasDetalles);
            }
            
            // Confirmar transacción si todo salió bien
            if (filasUsuario > 0) {
                conn.commit();
                System.out.println("Perfil completo actualizado exitosamente");
                return true;
            } else {
                conn.rollback();
                System.out.println("No se pudo actualizar el perfil");
                return false;
            }
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Error haciendo rollback: " + ex.getMessage());
            }
            System.err.println("ERROR SQL al actualizar perfil completo: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (pstmtUsuario != null) pstmtUsuario.close();
                if (pstmtDetalles != null) pstmtDetalles.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception e) {
                System.err.println("Error cerrando recursos: " + e.getMessage());
            }
        }
    }

    /**
     * Obtener usuario con detalles completos (usuarios + detalles_usuario)
     */
    public static ClsUsuario MtdObtenerUsuarioConDetalles(int idUsuario) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        ClsUsuario usuario = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn == null) {
                System.err.println("No se pudo obtener conexión para obtener usuario con detalles");
                return null;
            }
            
            String sql = "SELECT u.id_usuario, u.usuario, u.clave, u.id_rol, u.correo, " +
                        "u.token_version, u.ultimo_cambio_clave, u.fecha_registro, " +
                        "d.id_detalle_usuario, d.dni, d.nombres_apellidos, d.ciclo_academico, " +
                        "d.facultad, d.escuela_profesional " +
                        "FROM usuarios u " +
                        "LEFT JOIN detalles_usuario d ON u.id_usuario = d.id_usuario " +
                        "WHERE u.id_usuario = ?";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idUsuario);
            
            rs = pstmt.executeQuery();
            if (rs.next()) {
                String rol = MtdConvertirRol(rs.getInt("id_rol"));
                usuario = new ClsUsuario();
                
                // Datos de la tabla usuarios
                usuario.setIdUsuario(rs.getInt("id_usuario"));
                usuario.setUsuario(rs.getString("usuario"));
                usuario.setClave(rs.getString("clave"));
                usuario.setRol(rol);
                usuario.setCorreo(rs.getString("correo"));
                usuario.setTokenVersion(rs.getInt("token_version"));
                
                // Fechas
                Timestamp ultimoCambio = rs.getTimestamp("ultimo_cambio_clave");
                if (ultimoCambio != null) {
                    usuario.setUltimoCambioClave(ultimoCambio.toLocalDateTime());
                }
                
                Timestamp fechaRegistro = rs.getTimestamp("fecha_registro");
                if (fechaRegistro != null) {
                    usuario.setFechaRegistro(fechaRegistro.toLocalDateTime());
                }
                
                // Datos de la tabla detalles_usuario
                if (rs.getInt("id_detalle_usuario") != 0) {
                    usuario.setIdDetalleUsuario(rs.getInt("id_detalle_usuario"));
                    usuario.setDni(rs.getInt("dni"));
                    usuario.setNombresApellidos(rs.getString("nombres_apellidos"));
                    usuario.setCicloAcademico(rs.getString("ciclo_academico"));
                    usuario.setFacultad(rs.getString("facultad"));
                    usuario.setEscuelaProfesional(rs.getString("escuela_profesional"));
                }
                
                System.out.println("Usuario con detalles obtenido: " + usuario.getUsuario());
            }
        } catch (Exception e) {
            System.err.println("Error obteniendo usuario con detalles: " + e.getMessage());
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
        return usuario;
    }

    /**
     * Verificar contraseña actual del usuario
     */
    public static boolean MtdVerificarPassword(int idUsuario, String passwordActual) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        System.out.println("Verificando contraseña para usuario ID: " + idUsuario);
        
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn == null) {
                System.err.println("No se pudo obtener conexión para verificar contraseña");
                return false;
            }
            
            String sql = "SELECT id_usuario FROM usuarios WHERE id_usuario = ? AND clave = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idUsuario);
            pstmt.setString(2, passwordActual);
            
            rs = pstmt.executeQuery();
            boolean passwordCorrecto = rs.next();
            System.out.println("Contraseña correcta: " + passwordCorrecto);
            
            return passwordCorrecto;
            
        } catch (SQLException e) {
            System.err.println("❌ ERROR SQL al verificar contraseña: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                System.err.println("Error cerrando recursos: " + e.getMessage());
            }
        }
    }

    /**
     * Cambiar contraseña del usuario con registro de fecha
     */
    public static boolean MtdCambiarPassword(int idUsuario, String nuevaPassword) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        System.out.println("Cambiando contraseña para usuario ID: " + idUsuario);
        
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn == null) {
                System.err.println("No se pudo obtener conexión para cambiar contraseña");
                return false;
            }
            
            // SQL actualizado para incluir el campo ultimo_cambio_clave
            String sql = "UPDATE usuarios SET clave = ?, ultimo_cambio_clave = NOW() WHERE id_usuario = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nuevaPassword);
            pstmt.setInt(2, idUsuario);
            
            int filasAfectadas = pstmt.executeUpdate();
            System.out.println("Filas afectadas al cambiar contraseña: " + filasAfectadas);
            
            if (filasAfectadas > 0) {
                System.out.println("Fecha de cambio de contraseña registrada: " + new java.util.Date());
            }
            
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("ERROR SQL al cambiar contraseña: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                System.err.println("Error cerrando recursos: " + e.getMessage());
            }
        }
    }

    // Métodos auxiliares privados

    /**
     * Método auxiliar para verificar si existe detalle de usuario
     */
    private static boolean MtdExisteDetalleUsuario(int idUsuario) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            String sql = "SELECT id_detalle_usuario FROM detalles_usuario WHERE id_usuario = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idUsuario);
            rs = pstmt.executeQuery();
            return rs.next();
        } catch (Exception e) {
            System.err.println("Error verificando existencia de detalles: " + e.getMessage());
            return false;
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Método auxiliar para obtener próximo ID de detalle
     */
    private static int MtdObtenerProximoIdDetalle() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            String sql = "SELECT COALESCE(MAX(id_detalle_usuario), 0) + 1 as proximo_id FROM detalles_usuario";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("proximo_id");
            }
        } catch (Exception e) {
            System.err.println("Error obteniendo próximo ID de detalle: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return 1;
    }

    /**
     * Método para actualizar solo la tabla usuarios (mantener compatibilidad)
     */
    public static boolean MtdActualizarPerfil(int idUsuario, String nuevoUsuario, String nuevoCorreo) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        System.out.println("Actualizando perfil básico para usuario ID: " + idUsuario);
        
        try {
            conn = ClsConexion.MtdgetConnection();
            if (conn == null) {
                System.err.println("No se pudo obtener conexión para actualizar perfil");
                return false;
            }
            
            String sql = "UPDATE usuarios SET usuario = ?, correo = ? WHERE id_usuario = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nuevoUsuario);
            pstmt.setString(2, nuevoCorreo);
            pstmt.setInt(3, idUsuario);
            
            int filasAfectadas = pstmt.executeUpdate();
            System.out.println("Filas afectadas al actualizar perfil: " + filasAfectadas);
            
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("ERROR SQL al actualizar perfil: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                System.err.println("Error cerrando recursos: " + e.getMessage());
            }
        }
    }

    /**
     * Obtener información básica del usuario (mantener compatibilidad)
     */
    public static ClsUsuario MtdObtenerUsuarioCompletoPorId(int idUsuario) {
        // Redirigir al nuevo método que incluye detalles
        return MtdObtenerUsuarioConDetalles(idUsuario);
    }
    
    // Método para obtener usuarios por rol específico
public static List<ClsUsuario> MtdObtenerUsuariosPorRol(String rol) {
    List<ClsUsuario> usuarios = new ArrayList<>();
    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    
    try {
        conn = ClsConexion.MtdgetConnection();
        String sql = "SELECT u.id_usuario, u.usuario, u.correo, d.nombres_apellidos " +
                    "FROM usuarios u " +
                    "LEFT JOIN detalles_usuario d ON u.id_usuario = d.id_usuario " +
                    "WHERE u.id_rol = ? " +
                    "ORDER BY u.id_usuario";
        
        pstmt = conn.prepareStatement(sql);
        
        // Convertir rol a ID numérico
        int idRol = MtdConvertirRolAId(rol);
        pstmt.setInt(1, idRol);
        
        rs = pstmt.executeQuery();
        
        while (rs.next()) {
            ClsUsuario usuario = new ClsUsuario();
            usuario.setIdUsuario(rs.getInt("id_usuario"));
            usuario.setUsuario(rs.getString("usuario"));
            usuario.setCorreo(rs.getString("correo"));
            usuario.setNombresApellidos(rs.getString("nombres_apellidos"));
            usuario.setRol(rol);
            
            usuarios.add(usuario);
        }
        
    } catch (Exception e) {
        System.err.println("Error obteniendo usuarios por rol: " + e.getMessage());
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
    return usuarios;
}
}