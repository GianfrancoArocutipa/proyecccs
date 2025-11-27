package Modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class ClsEventos {
    private int idEvento;
    private String tipoEvento;
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private LocalDateTime fechaLimiteInscripcion;
    private int aforoMaximo;
    private int aforoActual;
    private int idEstado;
    private Integer idEventoPadre;
    private LocalDateTime fechaCreacion;
    private boolean notificacionEnviada;
    private boolean eventoPago;
    private String ponente;
    private String lugar;
    private String direccion;
    private String referencia;
    private Integer presupuesto;
    private Boolean firmaDecano;
    private Boolean firmaDirector;
    
    // Constructor vacío
    public ClsEventos() {
        this.aforoActual = 0;
        this.idEstado = 4; // Pendiente por defecto
        this.fechaCreacion = LocalDateTime.now();
        this.notificacionEnviada = false;
        this.eventoPago = false;
    }
    
    // Constructor completo
    public ClsEventos(int idEvento, String tipoEvento, String nombre, 
                     LocalDate fechaInicio, LocalDate fechaFin, 
                     LocalTime horaInicio, LocalTime horaFin,
                     LocalDateTime fechaLimiteInscripcion, int aforoMaximo, 
                     int aforoActual, int idEstado, Integer idEventoPadre,
                     LocalDateTime fechaCreacion, boolean notificacionEnviada, 
                     boolean eventoPago, String ponente, String lugar, 
                     String direccion, String referencia, Integer presupuesto,
                     Boolean firmaDecano, Boolean firmaDirector) {
        this.idEvento = idEvento;
        this.tipoEvento = tipoEvento;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.fechaLimiteInscripcion = fechaLimiteInscripcion;
        this.aforoMaximo = aforoMaximo;
        this.aforoActual = aforoActual;
        this.idEstado = idEstado;
        this.idEventoPadre = idEventoPadre;
        this.fechaCreacion = fechaCreacion;
        this.notificacionEnviada = notificacionEnviada;
        this.eventoPago = eventoPago;
        this.ponente = ponente;
        this.lugar = lugar;
        this.direccion = direccion;
        this.referencia = referencia;
        this.presupuesto = presupuesto;
        this.firmaDecano = firmaDecano;
        this.firmaDirector = firmaDirector;
    }
    
    // Getters y Setters
    public int getIdEvento() { return idEvento; }
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }
    
    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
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
    
    public Integer getIdEventoPadre() { return idEventoPadre; }
    public void setIdEventoPadre(Integer idEventoPadre) { this.idEventoPadre = idEventoPadre; }
    
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    
    public boolean isNotificacionEnviada() { return notificacionEnviada; }
    public void setNotificacionEnviada(boolean notificacionEnviada) { 
        this.notificacionEnviada = notificacionEnviada; 
    }
    
    public boolean isEventoPago() { return eventoPago; }
    public void setEventoPago(boolean eventoPago) { this.eventoPago = eventoPago; }
    
    public String getPonente() { return ponente; }
    public void setPonente(String ponente) { this.ponente = ponente; }
    
    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }
    
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    
    public Integer getPresupuesto() { return presupuesto; }
    public void setPresupuesto(Integer presupuesto) { this.presupuesto = presupuesto; }
    
    public Boolean getFirmaDecano() { return firmaDecano; }
    public void setFirmaDecano(Boolean firmaDecano) { this.firmaDecano = firmaDecano; }
    
    public Boolean getFirmaDirector() { return firmaDirector; }
    public void setFirmaDirector(Boolean firmaDirector) { this.firmaDirector = firmaDirector; }
    
    // Métodos utilitarios adicionales
    public boolean tieneFirmaDecano() {
        return firmaDecano != null && firmaDecano;
    }
    
    public boolean tieneFirmaDirector() {
        return firmaDirector != null && firmaDirector;
    }
    
    public String getPresupuestoFormateado() {
        if (presupuesto == null || presupuesto == 0) {
            return "No especificado";
        }
        return String.format("S/. %,d", presupuesto);
    }
    
    public String getDuracionTexto() {
        if (fechaInicio == null) return "No definida";
        
        if (fechaFin == null || fechaInicio.equals(fechaFin)) {
            return fechaInicio.toString();
        } else {
            return fechaInicio + " al " + fechaFin;
        }
    }
    
    public String getHorarioCompleto() {
        if (horaInicio == null) return "Horario no definido";
        
        if (horaFin == null) {
            return horaInicio.toString();
        } else {
            return horaInicio + " - " + horaFin;
        }
    }
    
    public int getPorcentajeOcupacion() {
        if (aforoMaximo == 0) return 0;
        return (aforoActual * 100) / aforoMaximo;
    }
    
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
    
    // ========== VALIDACIONES DE NEGOCIO ==========
    
    /**
     * Validación básica de campos obligatorios
     */
    public boolean esValido() {
        return tipoEvento != null && !tipoEvento.trim().isEmpty() &&
               nombre != null && !nombre.trim().isEmpty() &&
               fechaInicio != null &&
               aforoMaximo > 0;
    }
    
    /**
     * Validación completa del evento - ✅ CORREGIDO: Considera si es compuesto
     */
    public String validar() {
        return validar(false); // Por defecto no es compuesto
    }
    
    /**
     * Validación completa del evento con parámetro para eventos compuestos
     */
    public String validar(boolean esEventoCompuesto) {
        StringBuilder errores = new StringBuilder();

        // Validaciones básicas
        if (tipoEvento == null || tipoEvento.trim().isEmpty()) {
            errores.append("El tipo de evento es obligatorio.\n");
        }

        if (nombre == null || nombre.trim().isEmpty()) {
            errores.append("El nombre del evento es obligatorio.\n");
        }

        if (fechaInicio == null) {
            errores.append("La fecha de inicio es obligatoria.\n");
        }

        if (aforoMaximo <= 0) {
            errores.append("El aforo máximo debe ser mayor a 0.\n");
        }

        // Si hay errores básicos, no continuar con validaciones complejas
        if (errores.length() > 0) {
            return errores.toString();
        }

        // ✅ CORRECCIÓN: Validación de coherencia de fechas MÁS FLEXIBLE para eventos compuestos
        if (!fechasSonCoherentes(esEventoCompuesto)) {
            errores.append("Las fechas del evento no son coherentes.\n");
        }

        if (!esFechaValida()) {
            errores.append("La fecha del evento no puede ser anterior a la fecha actual.\n");
        }

        // ✅ CORRECCIÓN: Solo validar ponente para eventos simples
        if (!esEventoCompuesto && (ponente == null || ponente.trim().isEmpty())) {
            errores.append("El ponente es obligatorio para eventos simples.\n");
        }

        return errores.length() > 0 ? errores.toString() : null;
    }
    
    /**
     * Validar coherencia entre fechas y horas
     */
    public boolean fechasSonCoherentes(boolean esEventoCompuesto) {
        if (fechaInicio == null) return false;

        // Validar fecha fin
        if (fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            return false;
        }

        // ✅ CORRECCIÓN: Para eventos compuestos de larga duración, las horas pueden ser null
        if (esEventoCompuesto && esEventoLargaDuracion()) {
            // Para eventos compuestos de larga duración, las horas principales pueden ser null
            // Las horas se configuran en cada sub-evento
            System.out.println("✅ Evento compuesto de larga duración - horas principales pueden ser null");
            return true;
        }

        // Validar horas solo si ambas están presentes
        if (horaInicio != null && horaFin != null) {
            if (!horaFin.isAfter(horaInicio)) {
                return false;
            }
        }

        // Validar fecha límite de inscripción
        if (fechaLimiteInscripcion != null) {
            LocalDateTime inicioEvento = fechaInicio.atTime(
                horaInicio != null ? horaInicio : LocalTime.MIN
            );
            if (fechaLimiteInscripcion.isAfter(inicioEvento)) {
                return false;
            }
        }

        return true;
    }
    
    /**
     * Validar que las fechas no sean anteriores a hoy
     */
    public boolean esFechaValida() {
        if (fechaInicio == null) return false;
        
        // Validar fecha inicio
        if (fechaInicio.isBefore(LocalDate.now())) {
            return false;
        }
        
        // Validar hora inicio si el evento es hoy
        if (fechaInicio.equals(LocalDate.now()) && horaInicio != null) {
            if (horaInicio.isBefore(LocalTime.now())) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Determinar si es evento compuesto
     */
    public boolean esEventoCompuesto() {
        return idEventoPadre == null && 
               fechaInicio != null && fechaFin != null &&
               !fechaInicio.equals(fechaFin);
    }
    
    /**
     * Determinar si es evento de larga duración (2+ días)
     */
    public boolean esEventoLargaDuracion() {
        if (fechaInicio == null || fechaFin == null) return false;
        long diasDiferencia = java.time.temporal.ChronoUnit.DAYS.between(fechaInicio, fechaFin);
        return diasDiferencia >= 1; // 2 días o más
    }
    
    /**
     * Validar sub-evento contra evento principal
     */
    public String validarSubEvento(ClsEventos eventoPrincipal) {
        StringBuilder errores = new StringBuilder();
        
        // Validación básica del sub-evento
        String erroresBasicos = this.validar(true); // ✅ CORREGIDO: Pasar true para indicar que es sub-evento
        if (erroresBasicos != null) {
            errores.append(erroresBasicos);
        }
        
        // Validar que esté dentro del rango del evento principal
        if (fechaInicio != null && eventoPrincipal.getFechaInicio() != null) {
            if (fechaInicio.isBefore(eventoPrincipal.getFechaInicio())) {
                errores.append("La fecha del sub-evento no puede ser anterior a la fecha de inicio del evento principal.\n");
            }
            
            if (eventoPrincipal.getFechaFin() != null && fechaInicio.isAfter(eventoPrincipal.getFechaFin())) {
                errores.append("La fecha del sub-evento no puede ser posterior a la fecha fin del evento principal.\n");
            }
        }
        
        return errores.length() > 0 ? errores.toString() : null;
    }
    
    /**
     * Método utilitario para obtener descripción de errores
     */
    public static String obtenerMensajeError(String validacion) {
        if (validacion == null) return null;
        
        return "Errores de validación:\n" + validacion;
    }
    
    @Override
    public String toString() {
        return "ClsEventos{" +
                "idEvento=" + idEvento +
                ", nombre='" + nombre + '\'' +
                ", tipoEvento='" + tipoEvento + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", eventoPago=" + eventoPago +
                ", ponente='" + ponente + '\'' +
                ", lugar='" + lugar + '\'' +
                '}';
    }
}