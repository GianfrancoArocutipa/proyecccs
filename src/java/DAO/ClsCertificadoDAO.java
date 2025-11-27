package DAO;

import Util.ClsConexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClsCertificadoDAO {

    // Método para obtener participantes de un evento que son organizadores
    public static List<Integer> MtdObtenerOrganizadoresEvento(int idEvento) {
        List<Integer> organizadores = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            String sql = "SELECT DISTINCT re.id_usuario " +
                        "FROM rol_evento re " +
                        "WHERE re.id_evento = ? AND re.rol_evento = 2"; // 2 = Organizador
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idEvento);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                organizadores.add(rs.getInt("id_usuario"));
            }
            
        } catch (Exception e) {
            System.err.println("Error obteniendo organizadores del evento: " + e.getMessage());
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
        return organizadores;
    }

    // Método para obtener participantes inscritos en un evento
    public static List<Integer> MtdObtenerParticipantesEvento(int idEvento) {
        List<Integer> participantes = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            String sql = "SELECT DISTINCT i.id_usuario " +
                        "FROM inscripciones i " +
                        "WHERE i.id_evento = ?";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idEvento);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                participantes.add(rs.getInt("id_usuario"));
            }
            
        } catch (Exception e) {
            System.err.println("Error obteniendo participantes del evento: " + e.getMessage());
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
        return participantes;
    }

    // Método para registrar certificado PDF en la base de datos
    public static boolean MtdRegistrarCertificadoPDF(int idEvento, int idUsuarioParticipante, 
                                                    int idOrganizador, String rolFirmante, 
                                                    String tipoFirma, String rutaPdf, 
                                                    String nombreArchivo) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = ClsConexion.MtdgetConnection();
            String sql = "INSERT INTO certificados_pdf (id_evento, id_usuario_participante, " +
                        "id_organizador, rol_firmante, tipo_firma, ruta_pdf, nombre_archivo, " +
                        "hash_certificado, fecha_firma) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())";
            
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idEvento);
            pstmt.setInt(2, idUsuarioParticipante);
            pstmt.setInt(3, idOrganizador);
            pstmt.setString(4, rolFirmante);
            pstmt.setString(5, tipoFirma);
            pstmt.setString(6, rutaPdf);
            pstmt.setString(7, nombreArchivo);
            pstmt.setString(8, generarHashCertificado(idEvento, idUsuarioParticipante));
            
            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (Exception e) {
            System.err.println("Error registrando certificado PDF: " + e.getMessage());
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
    
    private static String generarHashCertificado(int idEvento, int idUsuario) {
        String texto = idEvento + "-" + idUsuario + "-" + System.currentTimeMillis();
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(texto.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString().substring(0, 32);
        } catch (Exception e) {
            return texto.hashCode() + "";
        }
    }
}