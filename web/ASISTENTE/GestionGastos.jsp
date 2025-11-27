<%-- 
    Document   : GestionGastos
    Created on : 1 oct. 2025, 1:02:43 p. m.
    Author     : USUARIO
--%>

<%@page import="Modelo.ClsEventos"%>
<%@page import="Modelo.ClsGasto"%>
<%@page import="DAO.ClsEventoDAO"%>
<%@page import="DAO.GastoDAO"%>
<%@page import="java.util.List"%>
<%@page import="java.time.LocalDate"%>
<%@page import="java.time.format.DateTimeFormatter"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Modelo.ClsUsuario"%>
<%
    // Verificar sesión y permisos
    HttpSession userSession = request.getSession(false);
    ClsUsuario usuario = (ClsUsuario) userSession.getAttribute("usuario");
    
    if (usuario == null) {
        response.sendRedirect("../Login.jsp");
        return;
    }
    
    int idUsuario = usuario.getIdUsuario();
    ClsEventoDAO eventoDAO = new ClsEventoDAO();
    
    // Verificar organizador
    if (!eventoDAO.esUsuarioOrganizador(idUsuario)) {
        response.sendRedirect("AsistEventos.jsp");
        return;
    }
    
    // Obtener evento con validación
    String idEventoParam = request.getParameter("idEvento");
    if (idEventoParam == null || idEventoParam.trim().isEmpty()) {
        response.sendRedirect("GestionPresupuesto.jsp?error=ID de evento no especificado");
        return;
    }
    
    int idEvento;
    try {
        idEvento = Integer.parseInt(idEventoParam);
    } catch (NumberFormatException e) {
        response.sendRedirect("GestionPresupuesto.jsp?error=ID de evento inválido");
        return;
    }
    
    ClsEventos evento = eventoDAO.obtenerEventoPorId(idEvento);
    if (evento == null) {
        response.sendRedirect("GestionPresupuesto.jsp?error=Evento no encontrado");
        return;
    }
    
    // Verificar permisos sobre este evento
    if (!eventoDAO.esOrganizadorDeEvento(idUsuario, idEvento)) {
        response.sendRedirect("GestionPresupuesto.jsp?error=No tienes permisos para gestionar este evento");
        return;
    }
    
    // Obtener gastos
    GastoDAO gastoDAO = new GastoDAO();
    List<ClsGasto> gastos = gastoDAO.obtenerGastosPorEvento(idEvento);
    double totalGastos = gastoDAO.obtenerTotalGastos(idEvento);
    
    // Calcular saldo
    double presupuesto = evento.getPresupuesto() != null ? evento.getPresupuesto() : 0;
    double saldo = presupuesto - totalGastos;
    
    // Manejar mensajes
    String mensaje = request.getParameter("mensaje");
    String error = request.getParameter("error");
%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Gestión de Gastos - Sistema de Eventos</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        :root {
            --success: #27ae60;
            --danger: #e74c3c;
            --warning: #f39c12;
        }
        
        .saldo-positivo { color: var(--success); font-weight: bold; }
        .saldo-negativo { color: var(--danger); font-weight: bold; }
        .saldo-cero { color: var(--warning); font-weight: bold; }
    </style>
</head>
<body>
    <div class="container-fluid">
        <!-- Alertas -->
        <% if (mensaje != null) { %>
        <div class="alert alert-success alert-dismissible fade show mt-3" role="alert">
            <i class="fas fa-check-circle me-2"></i><%= mensaje %>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <% } %>
        
        <% if (error != null) { %>
        <div class="alert alert-danger alert-dismissible fade show mt-3" role="alert">
            <i class="fas fa-exclamation-circle me-2"></i><%= error %>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <% } %>
        
        <div class="row">
            <div class="col-md-8 mx-auto">
                <!-- Header -->
                <div class="d-flex justify-content-between align-items-center mb-4 mt-3">
                    <h2 class="mb-0">
                        <i class="fas fa-money-bill-wave me-2"></i>
                        Gestión de Gastos
                    </h2>
                    <a href="GestionPresupuesto.jsp" class="btn btn-outline-secondary">
                        <i class="fas fa-arrow-left me-1"></i> Volver
                    </a>
                </div>

                <!-- Información del Evento -->
                <div class="card mb-4">
                    <div class="card-header bg-light">
                        <h5 class="mb-0">
                            <i class="fas fa-info-circle me-2"></i>
                            Información del Evento
                        </h5>
                    </div>
                    <div class="card-body">
                        <div class="row">
                            <div class="col-md-6">
                                <strong>Evento:</strong> <%= evento.getNombre() %><br>
                                <strong>Tipo:</strong> <%= evento.getTipoEvento() != null ? evento.getTipoEvento() : "No especificado" %><br>
                                <strong>Fecha:</strong> 
                                <%= evento.getFechaInicio() != null ? 
                                    evento.getFechaInicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : 
                                    "No definida" %>
                            </div>
                            <div class="col-md-6">
                                <strong>Presupuesto:</strong> 
                                <span class="text-success">S/. <%= String.format("%,.2f", presupuesto) %></span><br>
                                <strong>Total Gastos:</strong> 
                                <span class="text-danger">S/. <%= String.format("%,.2f", totalGastos) %></span><br>
                                <strong>Saldo:</strong> 
                                <span class="<%= saldo >= 0 ? "saldo-positivo" : "saldo-negativo" %>">
                                    S/. <%= String.format("%,.2f", saldo) %>
                                </span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Resumen Financiero -->
                <div class="card mb-4">
                    <div class="card-header">
                        <h5 class="mb-0">
                            <i class="fas fa-chart-bar me-2"></i>
                            Resumen Financiero
                        </h5>
                    </div>
                    <div class="card-body">
                        <div class="row text-center">
                            <div class="col-md-4">
                                <h6>Presupuesto</h6>
                                <h4 class="text-success">S/. <%= String.format("%,.2f", presupuesto) %></h4>
                            </div>
                            <div class="col-md-4">
                                <h6>Total Gastos</h6>
                                <h4 class="text-danger">S/. <%= String.format("%,.2f", totalGastos) %></h4>
                            </div>
                            <div class="col-md-4">
                                <h6>Saldo</h6>
                                <h4 class="<%= saldo >= 0 ? "saldo-positivo" : "saldo-negativo" %>">
                                    S/. <%= String.format("%,.2f", saldo) %>
                                </h4>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Lista de Gastos -->
                <div class="card">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <h5 class="mb-0">
                            <i class="fas fa-receipt me-2"></i>
                            Gastos Registrados
                        </h5>
                        <button class="btn btn-success btn-sm" data-bs-toggle="modal" data-bs-target="#modalAgregarGasto">
                            <i class="fas fa-plus me-1"></i> Nuevo Gasto
                        </button>
                    </div>
                    <div class="card-body">
                        <% if (gastos.isEmpty()) { %>
                            <div class="text-center text-muted py-4">
                                <i class="fas fa-receipt fa-3x mb-3"></i>
                                <p>No hay gastos registrados</p>
                            </div>
                        <% } else { %>
                            <div class="table-responsive">
                                <table class="table table-striped">
                                    <thead>
                                        <tr>
                                            <th>Fecha</th>
                                            <th>Descripción</th>
                                            <th>Categoría</th>
                                            <th>Monto</th>
                                            <th>Acciones</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <% for (ClsGasto gasto : gastos) { %>
                                        <tr>
                                            <td><%= gasto.getFechaGasto().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) %></td>
                                            <td><%= gasto.getDescripcion() %></td>
                                            <td><span class="badge bg-secondary"><%= gasto.getCategoria() != null ? gasto.getCategoria() : "General" %></span></td>
                                            <td class="text-danger">S/. <%= String.format("%,.2f", gasto.getMonto()) %></td>
                                            <td>
                                                <form action="../EliminarGastoServlet" method="POST" style="display: inline;">
                                                    <input type="hidden" name="idGasto" value="<%= gasto.getIdGasto() %>">
                                                    <input type="hidden" name="idEvento" value="<%= idEvento %>">
                                                    <button type="submit" class="btn btn-sm btn-outline-danger" onclick="return confirm('¿Estás seguro de eliminar este gasto?')">
                                                        <i class="fas fa-trash"></i>
                                                    </button>
                                                </form>
                                            </td>
                                        </tr>
                                        <% } %>
                                    </tbody>
                                </table>
                            </div>
                        <% } %>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Modal Agregar Gasto -->
    <div class="modal fade" id="modalAgregarGasto" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">
                        <i class="fas fa-plus me-2"></i>Registrar Nuevo Gasto
                    </h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <form action="../RegistrarGastoServlet" method="POST">
                    <input type="hidden" name="idEvento" value="<%= idEvento %>">
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label">Descripción *</label>
                            <input type="text" class="form-control" name="descripcion" required 
                                   placeholder="Ej: Alquiler de equipo de sonido">
                        </div>
                        <div class="row">
                            <div class="col-md-6">
                                <div class="mb-3">
                                    <label class="form-label">Monto (S/.) *</label>
                                    <input type="number" class="form-control" name="monto" 
                                           step="0.01" min="0.01" required placeholder="0.00">
                                </div>
                            </div>
                            <div class="col-md-6">
                                <div class="mb-3">
                                    <label class="form-label">Fecha del Gasto *</label>
                                    <input type="date" class="form-control" name="fechaGasto" 
                                           value="<%= LocalDate.now().toString() %>" 
                                           max="<%= LocalDate.now().toString() %>" 
                                           required readonly>
                                    <small class="form-text text-muted">Solo se permite la fecha actual</small>
                                </div>
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Categoría</label>
                            <select class="form-select" name="categoria">
                                <option value="Logística">Logística</option>
                                <option value="Ponentes">Ponentes</option>
                                <option value="Publicidad">Publicidad</option>
                                <option value="Alimentación">Alimentación</option>
                                <option value="Transporte">Transporte</option>
                                <option value="Materiales">Materiales</option>
                                <option value="Otros">Otros</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Comprobante (opcional)</label>
                            <input type="text" class="form-control" name="comprobante" 
                                   placeholder="Número de factura o boleta">
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                        <button type="submit" class="btn btn-success">
                            <i class="fas fa-save me-1"></i> Registrar Gasto
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Bloquear cambios en la fecha
        document.addEventListener('DOMContentLoaded', function() {
            const fechaInput = document.querySelector('input[name="fechaGasto"]');
            
            // Prevenir cambios manuales
            fechaInput.addEventListener('keydown', function(e) {
                e.preventDefault();
            });
            
            // Prevenir cambios desde el selector de fecha
            fechaInput.addEventListener('input', function(e) {
                this.value = '<%= LocalDate.now().toString() %>';
            });
            
            // Prevenir cambios desde el inspector
            fechaInput.addEventListener('change', function(e) {
                this.value = '<%= LocalDate.now().toString() %>';
            });
        });
    </script>
</body>
</html>