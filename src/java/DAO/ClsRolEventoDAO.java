package DAO;

import Modelo.ClsRolEvento;
import Util.ClsConexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClsRolEventoDAO {
    private Connection conexion;

    public ClsRolEventoDAO() throws SQLException {
        // Usar tu conexión existente de ClsConexion
        this.conexion = ClsConexion.MtdgetConnection();
    }

    // Obtener rol de evento por usuario y evento
    public ClsRolEvento obtenerRolEventoPorUsuarioYEvento(int idUsuario, int idEvento) throws SQLException {
        ClsRolEvento rolEvento = null;
        String sql = "SELECT * FROM rol_evento WHERE id_usuario = ? AND id_evento = ?";
        
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            stmt = conexion.prepareStatement(sql);
            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);
            
            rs = stmt.executeQuery();
            if (rs.next()) {
                rolEvento = new ClsRolEvento();
                rolEvento.setIdRe(rs.getInt("id_re"));
                rolEvento.setIdEvento(rs.getInt("id_evento"));
                rolEvento.setRolEvento(rs.getInt("rol_evento"));
                rolEvento.setIdUsuario(rs.getInt("id_usuario"));
            }
        } finally {
            ClsConexion.closeResultSet(rs);
            ClsConexion.closeStatement(stmt);
        }
        return rolEvento;
    }

    // Crear nuevo rol de evento
    public boolean crearRolEvento(ClsRolEvento rolEvento) throws SQLException {
        String sql = "INSERT INTO rol_evento (id_re, id_evento, rol_evento, id_usuario) VALUES (?, ?, ?, ?)";
        
        PreparedStatement stmt = null;
        try {
            stmt = conexion.prepareStatement(sql);
            stmt.setInt(1, rolEvento.getIdRe());
            stmt.setInt(2, rolEvento.getIdEvento());
            stmt.setInt(3, rolEvento.getRolEvento());
            stmt.setInt(4, rolEvento.getIdUsuario());
            
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;
        } finally {
            ClsConexion.closeStatement(stmt);
        }
    }

    // Actualizar rol de evento existente
    public boolean actualizarRolEvento(ClsRolEvento rolEvento) throws SQLException {
        String sql = "UPDATE rol_evento SET rol_evento = ? WHERE id_re = ?";
        
        PreparedStatement stmt = null;
        try {
            stmt = conexion.prepareStatement(sql);
            stmt.setInt(1, rolEvento.getRolEvento());
            stmt.setInt(2, rolEvento.getIdRe());
            
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;
        } finally {
            ClsConexion.closeStatement(stmt);
        }
    }

    // Obtener el máximo ID de rol_evento para generar nuevos IDs
    public int obtenerMaximoIdRolEvento() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_re), 0) as max_id FROM rol_evento";
        
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            stmt = conexion.prepareStatement(sql);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("max_id");
            }
            return 0;
        } finally {
            ClsConexion.closeResultSet(rs);
            ClsConexion.closeStatement(stmt);
        }
    }

    // Obtener todos los organizadores de un evento
    public List<ClsRolEvento> obtenerOrganizadoresPorEvento(int idEvento) throws SQLException {
        List<ClsRolEvento> organizadores = new ArrayList<>();
        String sql = "SELECT * FROM rol_evento WHERE id_evento = ? AND rol_evento = 2";
        
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            stmt = conexion.prepareStatement(sql);
            stmt.setInt(1, idEvento);
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                ClsRolEvento rolEvento = new ClsRolEvento();
                rolEvento.setIdRe(rs.getInt("id_re"));
                rolEvento.setIdEvento(rs.getInt("id_evento"));
                rolEvento.setRolEvento(rs.getInt("rol_evento"));
                rolEvento.setIdUsuario(rs.getInt("id_usuario"));
                organizadores.add(rolEvento);
            }
        } finally {
            ClsConexion.closeResultSet(rs);
            ClsConexion.closeStatement(stmt);
        }
        return organizadores;
    }

    // Cerrar conexión
    public void cerrarConexion() {
        ClsConexion.closeConnection(conexion);
    }
}