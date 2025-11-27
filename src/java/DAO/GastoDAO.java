package DAO;

import Modelo.ClsGasto;
import Util.ClsConexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GastoDAO {
    
    private Connection getConexion() throws SQLException {
        return ClsConexion.MtdgetConnection();
    }
    
    private void cerrarRecursos(Connection con, PreparedStatement ps, ResultSet rs) {
        ClsConexion.closeConnection(con, ps, rs);
    }
    
    public boolean agregarGasto(ClsGasto gasto) {
        Connection con = null;
        PreparedStatement ps = null;
        
        try {
            con = getConexion();
            System.out.println("Conexión establecida, preparando INSERT...");
            
            String sql = "INSERT INTO gastos_evento (id_evento, descripcion, monto, fecha_gasto, categoria, comprobante, id_usuario_registro) VALUES (?, ?, ?, ?, ?, ?, ?)";
            ps = con.prepareStatement(sql);
            ps.setInt(1, gasto.getIdEvento());
            ps.setString(2, gasto.getDescripcion());
            ps.setDouble(3, gasto.getMonto());
            ps.setDate(4, java.sql.Date.valueOf(gasto.getFechaGasto()));
            ps.setString(5, gasto.getCategoria());
            ps.setString(6, gasto.getComprobante());
            ps.setInt(7, gasto.getIdUsuarioRegistro());
            
            System.out.println("Ejecutando INSERT...");
            int filasAfectadas = ps.executeUpdate();
            System.out.println("Filas afectadas: " + filasAfectadas);
            
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error SQL al agregar gasto: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }
    
    public List<ClsGasto> obtenerGastosPorEvento(int idEvento) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ClsGasto> gastos = new ArrayList<>();
        
        try {
            con = getConexion();
            String sql = "SELECT * FROM gastos_evento WHERE id_evento = ? ORDER BY fecha_gasto DESC, fecha_registro DESC";
            ps = con.prepareStatement(sql);
            ps.setInt(1, idEvento);
            rs = ps.executeQuery();
            
            while (rs.next()) {
                ClsGasto gasto = new ClsGasto();
                gasto.setIdGasto(rs.getInt("id_gasto"));
                gasto.setIdEvento(rs.getInt("id_evento"));
                gasto.setDescripcion(rs.getString("descripcion"));
                gasto.setMonto(rs.getDouble("monto"));
                
                java.sql.Date fechaGasto = rs.getDate("fecha_gasto");
                if (fechaGasto != null) {
                    gasto.setFechaGasto(fechaGasto.toLocalDate());
                }
                
                gasto.setCategoria(rs.getString("categoria"));
                gasto.setComprobante(rs.getString("comprobante"));
                gasto.setIdUsuarioRegistro(rs.getInt("id_usuario_registro"));
                
                java.sql.Timestamp fechaRegistro = rs.getTimestamp("fecha_registro");
                if (fechaRegistro != null) {
                    gasto.setFechaRegistro(fechaRegistro.toLocalDateTime());
                }
                
                gastos.add(gasto);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener gastos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        
        return gastos;
    }
    
    public double obtenerTotalGastos(int idEvento) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        double total = 0;
        
        try {
            con = getConexion();
            String sql = "SELECT SUM(monto) as total FROM gastos_evento WHERE id_evento = ?";
            ps = con.prepareStatement(sql);
            ps.setInt(1, idEvento);
            rs = ps.executeQuery();
            
            if (rs.next()) {
                total = rs.getDouble("total");
                if (rs.wasNull()) {
                    total = 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener total de gastos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        
        return total;
    }
    
    public boolean eliminarGasto(int idGasto) {
        Connection con = null;
        PreparedStatement ps = null;
        
        try {
            con = getConexion();
            String sql = "DELETE FROM gastos_evento WHERE id_gasto = ?";
            ps = con.prepareStatement(sql);
            ps.setInt(1, idGasto);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar gasto: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }
}