package Modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ClsGasto {
    private int idGasto;
    private int idEvento;
    private String descripcion;
    private double monto;
    private LocalDate fechaGasto;
    private String categoria;
    private String comprobante;
    private int idUsuarioRegistro;
    private LocalDateTime fechaRegistro;
    
    // Constructores
    public ClsGasto() {}
    
    public ClsGasto(int idGasto, int idEvento, String descripcion, double monto, 
                   LocalDate fechaGasto, String categoria, String comprobante,
                   int idUsuarioRegistro, LocalDateTime fechaRegistro) {
        this.idGasto = idGasto;
        this.idEvento = idEvento;
        this.descripcion = descripcion;
        this.monto = monto;
        this.fechaGasto = fechaGasto;
        this.categoria = categoria;
        this.comprobante = comprobante;
        this.idUsuarioRegistro = idUsuarioRegistro;
        this.fechaRegistro = fechaRegistro;
    }
    
    // Getters y Setters
    public int getIdGasto() { return idGasto; }
    public void setIdGasto(int idGasto) { this.idGasto = idGasto; }
    
    public int getIdEvento() { return idEvento; }
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }
    
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
    
    public LocalDate getFechaGasto() { return fechaGasto; }
    public void setFechaGasto(LocalDate fechaGasto) { this.fechaGasto = fechaGasto; }
    
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    
    public String getComprobante() { return comprobante; }
    public void setComprobante(String comprobante) { this.comprobante = comprobante; }
    
    public int getIdUsuarioRegistro() { return idUsuarioRegistro; }
    public void setIdUsuarioRegistro(int idUsuarioRegistro) { this.idUsuarioRegistro = idUsuarioRegistro; }
    
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}