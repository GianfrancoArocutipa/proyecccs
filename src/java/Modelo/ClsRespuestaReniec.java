package Modelo;

public class ClsRespuestaReniec {
    private boolean success;
    private String tipoDocumento;
    private String dni;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String nombresCompletos;
    private String mensaje;

    // Constructores
    public ClsRespuestaReniec() {
    }

    public ClsRespuestaReniec(boolean success, String mensaje) {
        this.success = success;
        this.mensaje = mensaje;
    }

    // Getters y Setters COMPLETOS
    public boolean isSuccess() { 
        return success; 
    }
    
    public void setSuccess(boolean success) { 
        this.success = success; 
    }

    public String getTipoDocumento() { 
        return tipoDocumento; 
    }
    
    public void setTipoDocumento(String tipoDocumento) { 
        this.tipoDocumento = tipoDocumento; 
    }

    public String getDni() { 
        return dni; 
    }
    
    public void setDni(String dni) { 
        this.dni = dni; 
    }

    public String getNombres() { 
        return nombres; 
    }
    
    public void setNombres(String nombres) { 
        this.nombres = nombres; 
    }

    public String getApellidoPaterno() { 
        return apellidoPaterno; 
    }
    
    public void setApellidoPaterno(String apellidoPaterno) { 
        this.apellidoPaterno = apellidoPaterno; 
    }

    public String getApellidoMaterno() { 
        return apellidoMaterno; 
    }
    
    public void setApellidoMaterno(String apellidoMaterno) { 
        this.apellidoMaterno = apellidoMaterno; 
    }

    public String getNombresCompletos() { 
        if (nombresCompletos != null && !nombresCompletos.isEmpty()) {
            return nombresCompletos;
        }
        // Si no hay nombresCompletos, construirlos a partir de los componentes
        return construirNombresCompletos();
    }
    
    public void setNombresCompletos(String nombresCompletos) { 
        this.nombresCompletos = nombresCompletos; 
    }

    public String getMensaje() { 
        return mensaje; 
    }
    
    public void setMensaje(String mensaje) { 
        this.mensaje = mensaje; 
    }

    /**
     * Construye nombres completos de forma segura
     */
    private String construirNombresCompletos() {
        StringBuilder sb = new StringBuilder();
        
        if (nombres != null && !nombres.isEmpty()) {
            sb.append(nombres);
        }
        
        if (apellidoPaterno != null && !apellidoPaterno.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(apellidoPaterno);
        }
        
        if (apellidoMaterno != null && !apellidoMaterno.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(apellidoMaterno);
        }
        
        return sb.toString().trim();
    }

    // Método toString para debugging
    @Override
    public String toString() {
        return "ClsRespuestaReniec{" +
                "success=" + success +
                ", tipoDocumento='" + tipoDocumento + '\'' +
                ", dni='" + dni + '\'' +
                ", nombres='" + nombres + '\'' +
                ", apellidoPaterno='" + apellidoPaterno + '\'' +
                ", apellidoMaterno='" + apellidoMaterno + '\'' +
                ", nombresCompletos='" + nombresCompletos + '\'' +
                ", mensaje='" + mensaje + '\'' +
                '}';
    }
}