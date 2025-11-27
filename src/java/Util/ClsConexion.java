package Util;

import java.sql.*;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClsConexion {
    private static final Logger logger = Logger.getLogger(ClsConexion.class.getName());
    
    // Configuración de la base de datos
    private static final String URL = "jdbc:mysql://bkna5lh23m46ymtfxdpu-mysql.services.clever-cloud.com:3306/bkna5lh23m46ymtfxdpu";
    private static final String USER = "ugmxca58t57gnfrx";
    private static final String PASSWORD = "rXYyUsupXPiPpQ0ho0Hm";
    
    static {
        // Configurar logging
        System.setProperty("java.util.logging.SimpleFormatter.format", 
            "%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS %4$s %2$s %5$s%6$s%n");
        
        // Cargar el driver de MySQL
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            logger.info("✅ MySQL JDBC Driver cargado correctamente");
        } catch (ClassNotFoundException e) {
            logger.severe("❌ Error al cargar el JDBC Driver: " + e.getMessage());
        }
    }

    /**
     * Obtiene una conexión a la base de datos con configuración precisa
     */
    public static Connection MtdgetConnection() {
        Connection conn = null;
        try {
            // Usar Properties para una configuración más precisa (como en escritorio)
            Properties properties = new Properties();
            properties.setProperty("user", USER);
            properties.setProperty("password", PASSWORD);
            properties.setProperty("useSSL", "false");
            properties.setProperty("allowPublicKeyRetrieval", "true");
            properties.setProperty("serverTimezone", "UTC-5");
            properties.setProperty("logger", "com.mysql.cj.log.StandardLogger");
            properties.setProperty("profileSQL", "false");
            
            // Configuraciones adicionales para mejor rendimiento en web
            properties.setProperty("useUnicode", "true");
            properties.setProperty("characterEncoding", "UTF-8");
            properties.setProperty("autoReconnect", "true");
            properties.setProperty("maxReconnects", "3");
            properties.setProperty("initialTimeout", "2");
            
            conn = DriverManager.getConnection(URL, properties);
            
            if (conn != null && !conn.isClosed()) {
                logger.fine("✅ Conexión establecida correctamente");
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "❌ Error al obtener conexión: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "❌ Error inesperado al obtener conexión: " + e.getMessage(), e);
        }
        return conn;
    }
    
    /**
     * Valida que la conexión esté activa
     */
    public static boolean validarConexion(Connection conn) {
        if (conn == null) return false;
        
        try {
            return !conn.isClosed() && conn.isValid(2); // 2 segundos de timeout
        } catch (SQLException e) {
            logger.warning("⚠️ Conexión inválida: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Método para cerrar una conexión de forma segura
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    logger.fine("✅ Conexión cerrada correctamente");
                }
            } catch (SQLException e) {
                logger.log(Level.WARNING, "⚠️ Error al cerrar conexión: " + e.getMessage(), e);
            }
        }
    }
    
    /**
     * Método para cerrar un PreparedStatement
     */
    public static void closeStatement(PreparedStatement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                logger.log(Level.WARNING, "⚠️ Error al cerrar PreparedStatement: " + e.getMessage(), e);
            }
        }
    }
    
    /**
     * Método para cerrar un ResultSet
     */
    public static void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                logger.log(Level.WARNING, "⚠️ Error al cerrar ResultSet: " + e.getMessage(), e);
            }
        }
    }
    
    /**
     * Método para cerrar todos los recursos de forma segura
     */
    public static void closeConnection(Connection conn, PreparedStatement stmt, ResultSet rs) {
        closeResultSet(rs);
        closeStatement(stmt);
        closeConnection(conn);
    }
    
    /**
     * Método para cerrar Connection y PreparedStatement
     */
    public static void closeConnection(Connection conn, PreparedStatement stmt) {
        closeStatement(stmt);
        closeConnection(conn);
    }
    
    /**
     * Método para cerrar Connection y ResultSet
     */
    public static void closeConnection(Connection conn, ResultSet rs) {
        closeResultSet(rs);
        closeConnection(conn);
    }
    
    /**
     * Método para limpiar los recursos de MySQL al cerrar la aplicación
     */
    public static void limpiarRecursosMySQL() {
        try {
            // Limpiar el thread de cleanup de conexiones abandonadas
            com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
            logger.info("✅ Cleanup thread de MySQL detenido correctamente");
        } catch (Exception e) {
            logger.log(Level.WARNING, "⚠️ Error al limpiar recursos MySQL: " + e.getMessage(), e);
        }
    }
}