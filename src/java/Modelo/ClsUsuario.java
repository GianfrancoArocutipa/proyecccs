package Modelo;

import java.time.LocalDateTime;

public class ClsUsuario {
    private int idUsuario;
    private String usuario;
    private String clave;
    private String rol;
    private String correo;
    private int tokenVersion;
    private LocalDateTime ultimoCambioClave;
    private LocalDateTime fechaRegistro;
    private String nombreRol; // Nuevo campo desde escritorio
    private int idRol; // Nuevo campo desde escritorio

    // Campos de detalles_usuario
    private int idDetalleUsuario;
    private int dni;
    private String nombresApellidos;
    private String cicloAcademico;
    private String facultad;
    private String escuelaProfesional;

    public ClsUsuario() {
    }

    public ClsUsuario(int idUsuario, String usuario, String clave, String rol, String correo, int tokenVersion) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.clave = clave;
        this.rol = rol;
        this.correo = correo;
        this.tokenVersion = tokenVersion;
    }

    public ClsUsuario(int idUsuario, String usuario, String clave, String rol, String correo, int tokenVersion, 
                     LocalDateTime ultimoCambioClave, LocalDateTime fechaRegistro) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.clave = clave;
        this.rol = rol;
        this.correo = correo;
        this.tokenVersion = tokenVersion;
        this.ultimoCambioClave = ultimoCambioClave;
        this.fechaRegistro = fechaRegistro;
    }

    // Constructor desde escritorio
    public ClsUsuario(int idUsuario, String usuario, String nombreRol, String correo) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.nombreRol = nombreRol;
        this.correo = correo;
    }

    // Constructor con detalles_usuario
    public ClsUsuario(int idUsuario, String usuario, String clave, String rol, String correo, int tokenVersion, 
                     LocalDateTime ultimoCambioClave, LocalDateTime fechaRegistro,
                     int dni, String nombresApellidos, String cicloAcademico, 
                     String facultad, String escuelaProfesional) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.clave = clave;
        this.rol = rol;
        this.correo = correo;
        this.tokenVersion = tokenVersion;
        this.ultimoCambioClave = ultimoCambioClave;
        this.fechaRegistro = fechaRegistro;
        this.dni = dni;
        this.nombresApellidos = nombresApellidos;
        this.cicloAcademico = cicloAcademico;
        this.facultad = facultad;
        this.escuelaProfesional = escuelaProfesional;
    }

    // Método que usa tu servlet
    public String MtdGetRol() {
        return this.rol;
    }

    // Getters y Setters para campos existentes
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public int getTokenVersion() { return tokenVersion; }
    public void setTokenVersion(int tokenVersion) { this.tokenVersion = tokenVersion; }

    public LocalDateTime getUltimoCambioClave() { return ultimoCambioClave; }
    public void setUltimoCambioClave(LocalDateTime ultimoCambioClave) { this.ultimoCambioClave = ultimoCambioClave; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getNombreRol() { return nombreRol; }
    public void setNombreRol(String nombreRol) { this.nombreRol = nombreRol; }

    public int getIdRol() { return idRol; }
    public void setIdRol(int idRol) { this.idRol = idRol; }

    // Getters y Setters para detalles_usuario
    public int getIdDetalleUsuario() { return idDetalleUsuario; }
    public void setIdDetalleUsuario(int idDetalleUsuario) { this.idDetalleUsuario = idDetalleUsuario; }

    public int getDni() { return dni; }
    public void setDni(int dni) { this.dni = dni; }

    public String getNombresApellidos() { return nombresApellidos; }
    public void setNombresApellidos(String nombresApellidos) { this.nombresApellidos = nombresApellidos; }

    public String getCicloAcademico() { return cicloAcademico; }
    public void setCicloAcademico(String cicloAcademico) { this.cicloAcademico = cicloAcademico; }

    public String getFacultad() { return facultad; }
    public void setFacultad(String facultad) { this.facultad = facultad; }

    public String getEscuelaProfesional() { return escuelaProfesional; }
    public void setEscuelaProfesional(String escuelaProfesional) { this.escuelaProfesional = escuelaProfesional; }

    // Métodos auxiliares (mantener los existentes)
    public String getUltimoCambioClaveFormateado() {
        if (ultimoCambioClave != null) {
            java.time.format.DateTimeFormatter formatter = 
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            return ultimoCambioClave.format(formatter);
        }
        return "No registrado";
    }

    public String getFechaRegistroFormateada() {
        if (fechaRegistro != null) {
            java.time.format.DateTimeFormatter formatter = 
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return fechaRegistro.format(formatter);
        }
        return "No registrado";
    }

    public boolean isPasswordExpirado(int diasExpiracion) {
        if (ultimoCambioClave == null) {
            return false;
        }
        LocalDateTime fechaExpiracion = ultimoCambioClave.plusDays(diasExpiracion);
        return LocalDateTime.now().isAfter(fechaExpiracion);
    }

    // Método auxiliar para verificar si tiene datos académicos
    public boolean tieneDatosAcademicos() {
        return (nombresApellidos != null && !nombresApellidos.trim().isEmpty()) ||
               (cicloAcademico != null && !cicloAcademico.trim().isEmpty()) ||
               (facultad != null && !facultad.trim().isEmpty()) ||
               (escuelaProfesional != null && !escuelaProfesional.trim().isEmpty());
    }

    // Método auxiliar para verificar si tiene detalles de usuario
    public boolean tieneDetallesUsuario() {
        return idDetalleUsuario > 0;
    }

    @Override
    public String toString() {
        return "ClsUsuario{" +
                "idUsuario=" + idUsuario +
                ", usuario='" + usuario + '\'' +
                ", rol='" + rol + '\'' +
                ", correo='" + correo + '\'' +
                ", tokenVersion=" + tokenVersion +
                ", ultimoCambioClave=" + ultimoCambioClave +
                ", fechaRegistro=" + fechaRegistro +
                ", idDetalleUsuario=" + idDetalleUsuario +
                ", dni=" + dni +
                ", nombresApellidos='" + nombresApellidos + '\'' +
                ", cicloAcademico='" + cicloAcademico + '\'' +
                ", facultad='" + facultad + '\'' +
                ", escuelaProfesional='" + escuelaProfesional + '\'' +
                '}';
    }
}