package Modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class ClsEvento1 {
    private int idEvento;
    private String tipoEvento;
    private String nombreEvento;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private LocalDateTime fechaLimiteInscripcion;
    private int aforoMaximo;
    private int aforoActual;
    private int idEstado;
    private String nombreEstado;
    private Integer idEventoPadre;
    private LocalDateTime fechaCreacion;
    private boolean notificacionEnviada;
    private boolean esEventoCompuesto;
    private int subeventosDisponibles;
    private String ponente; // ✅ AGREGADO: Campo ponente
    
    // Constructor vacío
    public ClsEvento1() {}
    
    // Constructor completo
    public ClsEvento1(int idEvento, String tipoEvento, String nombreEvento, 
                     LocalDate fechaInicio, LocalDate fechaFin, 
                     LocalTime horaInicio, LocalTime horaFin,
                     LocalDateTime fechaLimiteInscripcion, int aforoMaximo, 
                     int aforoActual, int idEstado, String nombreEstado,
                     Integer idEventoPadre, LocalDateTime fechaCreacion, 
                     boolean notificacionEnviada, String ponente) {
        this.idEvento = idEvento;
        this.tipoEvento = tipoEvento;
        this.nombreEvento = nombreEvento;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.fechaLimiteInscripcion = fechaLimiteInscripcion;
        this.aforoMaximo = aforoMaximo;
        this.aforoActual = aforoActual;
        this.idEstado = idEstado;
        this.nombreEstado = nombreEstado;
        this.idEventoPadre = idEventoPadre;
        this.fechaCreacion = fechaCreacion;
        this.notificacionEnviada = notificacionEnviada;
        this.ponente = ponente; // ✅ AGREGADO
    }
    
    // Getters y Setters
    public int getIdEvento() { return idEvento; }
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }
    
    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }
    
    public String getNombreEvento() { return nombreEvento; }
    public void setNombreEvento(String nombreEvento) { this.nombreEvento = nombreEvento; }
    
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    
    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
    
    public LocalDateTime getFechaLimiteInscripcion() { return fechaLimiteInscripcion; }
    public void setFechaLimiteInscripcion(LocalDateTime fechaLimiteInscripcion) { 
        this.fechaLimiteInscripcion = fechaLimiteInscripcion; 
    }
    
    public int getAforoMaximo() { return aforoMaximo; }
    public void setAforoMaximo(int aforoMaximo) { this.aforoMaximo = aforoMaximo; }
    
    public int getAforoActual() { return aforoActual; }
    public void setAforoActual(int aforoActual) { this.aforoActual = aforoActual; }
    
    public int getIdEstado() { return idEstado; }
    public void setIdEstado(int idEstado) { this.idEstado = idEstado; }
    
    public String getNombreEstado() { return nombreEstado; }
    public void setNombreEstado(String nombreEstado) { this.nombreEstado = nombreEstado; }
    
    public Integer getIdEventoPadre() { return idEventoPadre; }
    public void setIdEventoPadre(Integer idEventoPadre) { this.idEventoPadre = idEventoPadre; }
    
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    
    public boolean isNotificacionEnviada() { return notificacionEnviada; }
    public void setNotificacionEnviada(boolean notificacionEnviada) { 
        this.notificacionEnviada = notificacionEnviada; 
    }
    
    public boolean isEsEventoCompuesto() { return esEventoCompuesto; }
    public void setEsEventoCompuesto(boolean esEventoCompuesto) { 
        this.esEventoCompuesto = esEventoCompuesto; 
    }
    
    public int getSubeventosDisponibles() { return subeventosDisponibles; }
    public void setSubeventosDisponibles(int subeventosDisponibles) { 
        this.subeventosDisponibles = subeventosDisponibles; 
    }
    
    // ✅ CORREGIDO: Getter y Setter para ponente
    public String getPonente() { return ponente; }
    public void setPonente(String ponente) { this.ponente = ponente; }
    
    // Métodos auxiliares para la presentación
    public String getNombre() { return nombreEvento; }
    
    public LocalDate getFecha() { return fechaInicio; }
    
    public String getDescripcion() { return tipoEvento; }
    
    public int getCapacidad() { return aforoMaximo; }
    
    public int getInscritos() { return aforoActual; }
    
    // Método para verificar si es evento principal
    public boolean esEventoPrincipal() {
        return idEventoPadre == null || idEventoPadre == 0;
    }
    
    // Método para verificar si es subevento
    public boolean esSubevento() {
        return idEventoPadre != null && idEventoPadre != 0;
    }
    
    public String getEstadoDisplay() {
        // Lógica para mostrar el estado de manera amigable
        LocalDateTime ahora = LocalDateTime.now();
        
        if (fechaLimiteInscripcion != null && ahora.isAfter(fechaLimiteInscripcion)) {
            return "Inscripciones Cerradas";
        }
        
        if (aforoActual >= aforoMaximo) {
            return "Lleno";
        }
        
        return "Disponible";
    }
    
    // Método para obtener porcentaje de ocupación
    public int getPorcentajeOcupacion() {
        if (aforoMaximo == 0) return 0;
        return (aforoActual * 100) / aforoMaximo;
    }
    
    // Método para verificar si está disponible para inscripción
    public boolean estaDisponible() {
        LocalDateTime ahora = LocalDateTime.now();
        
        // Verificar fecha límite
        if (fechaLimiteInscripcion != null && ahora.isAfter(fechaLimiteInscripcion)) {
            return false;
        }
        
        // Verificar aforo
        if (aforoActual >= aforoMaximo) {
            return false;
        }
        
        // Verificar fecha de inicio
        if (fechaInicio != null && fechaInicio.isBefore(LocalDate.now())) {
            return false;
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        return "ClsEvento1{" +
                "idEvento=" + idEvento +
                ", nombreEvento='" + nombreEvento + '\'' +
                ", tipoEvento='" + tipoEvento + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", esEventoCompuesto=" + esEventoCompuesto +
                ", subeventosDisponibles=" + subeventosDisponibles +
                '}';
    }
}