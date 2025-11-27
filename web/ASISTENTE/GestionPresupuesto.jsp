<%-- 
    Document   : GestionPresupuesto
    Created on : 1 oct. 2025, 1:02:43 p. m.
    Author     : USUARIO
--%>

<%@page import="Modelo.ClsEventos"%>
<%@page import="java.util.ArrayList"%>
<%@page import="java.util.List"%>
<%@page import="DAO.ClsEventoDAO"%>
<%@page import="DAO.GastoDAO"%>
<%@page import="java.time.LocalDate"%>
<%@page import="java.time.format.DateTimeFormatter"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Modelo.ClsUsuario"%>
<%
    // Verificar si hay sesión activa
    HttpSession userSession = request.getSession(false);
    ClsUsuario usuario = (ClsUsuario) userSession.getAttribute("usuario");
    
    if (usuario == null) {
        response.sendRedirect("../Login.jsp");
        return;
    }
    
    String nombreUsuario = usuario.getUsuario();
    String correoUsuario = usuario.getCorreo();
    String rolUsuario = usuario.getRol();
    int idUsuario = usuario.getIdUsuario();
    
    // Verificar si el usuario es organizador
    ClsEventoDAO eventoDAO = new ClsEventoDAO();
    boolean esOrganizador = eventoDAO.esUsuarioOrganizador(idUsuario);
    
    if (!esOrganizador) {
        response.sendRedirect("AsistEventos.jsp");
        return;
    }
    
    // Obtener eventos donde el usuario es organizador
    List<ClsEventos> eventosOrganizados = eventoDAO.obtenerEventosOrganizados(idUsuario);
    if (eventosOrganizados == null) {
        eventosOrganizados = new ArrayList<>();
    }
    
    // Calcular estadísticas de presupuesto usando gastos reales
    int totalEventos = eventosOrganizados.size();
    double presupuestoTotal = 0;
    double totalGastos = 0;
    
    GastoDAO gastoDAO = new GastoDAO();
    for (ClsEventos evento : eventosOrganizados) {
        if (evento.getPresupuesto() != null && evento.getPresupuesto() > 0) {
            presupuestoTotal += evento.getPresupuesto();
        }
        // Calcular gastos reales del evento
        double gastosEvento = gastoDAO.obtenerTotalGastos(evento.getIdEvento());
        totalGastos += gastosEvento;
    }
    
    double saldoTotal = presupuestoTotal - totalGastos;
%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Gestión de Presupuesto - Sistema de Eventos</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <style>
        :root {
            --primary: #00b4d8;
            --secondary: #0077b6;
            --success: #27ae60;
            --warning: #f39c12;
            --danger: #e74c3c;
            --light: #f8f9fa;
            --dark: #1d3557;
            --budget: linear-gradient(135deg, #27ae60, #2ecc71);
        }
        
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: 'Poppins', sans-serif;
            background: linear-gradient(135deg, #f0f8ff 0%, #e6f7ff 100%);
            min-height: 100vh;
            color: #333;
        }
        
        .dashboard-container {
            max-width: 1400px;
            margin: 0 auto;
            padding: 20px;
        }
        
        .header {
            background: var(--budget);
            color: white;
            padding: 1.5rem 2rem;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(39, 174, 96, 0.3);
            margin-bottom: 2rem;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        
        .btn-volver {
            background: rgba(255, 255, 255, 0.2);
            color: white;
            border: 2px solid white;
            border-radius: 8px;
            padding: 0.5rem 1.5rem;
            text-decoration: none;
            transition: all 0.3s ease;
            display: inline-flex;
            align-items: center;
            gap: 8px;
        }
        
        .btn-volver:hover {
            background: white;
            color: var(--success);
            transform: translateY(-2px);
        }
        
        /* Estadísticas de Presupuesto */
        .budget-stats {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 20px;
            margin-bottom: 2rem;
        }
        
        .budget-stat-card {
            background: white;
            padding: 1.5rem;
            border-radius: 12px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
            text-align: center;
            transition: all 0.3s ease;
            border-left: 4px solid var(--success);
        }
        
        .budget-stat-card.warning {
            border-left-color: var(--warning);
        }
        
        .budget-stat-card.danger {
            border-left-color: var(--danger);
        }
        
        .budget-stat-card.ganancia {
            border-left-color: var(--success);
        }
        
        .budget-stat-card.perdida {
            border-left-color: var(--danger);
        }
        
        .budget-stat-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
        }
        
        .budget-stat-icon {
            font-size: 2rem;
            color: var(--success);
            margin-bottom: 0.8rem;
        }
        
        .budget-stat-icon.warning {
            color: var(--warning);
        }
        
        .budget-stat-icon.danger {
            color: var(--danger);
        }
        
        .budget-stat-number {
            font-size: 2rem;
            font-weight: 700;
            color: var(--dark);
            margin-bottom: 0.5rem;
        }
        
        .budget-stat-label {
            color: #666;
            font-size: 0.9rem;
            font-weight: 500;
        }
        
        /* Tabla de Eventos */
        .events-section {
            background: white;
            border-radius: 15px;
            padding: 2rem;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
            margin-bottom: 2rem;
        }
        
        .section-title {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 1.5rem;
            color: var(--dark);
            font-weight: 600;
        }
        
        .section-title h3 {
            margin: 0;
            display: flex;
            align-items: center;
            gap: 10px;
        }
        
        .table-responsive {
            border-radius: 10px;
            overflow: hidden;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
        }
        
        .table {
            margin-bottom: 0;
        }
        
        .table thead {
            background: var(--budget);
            color: white;
        }
        
        .table th {
            border: none;
            padding: 1rem;
            font-weight: 600;
            font-size: 0.9rem;
        }
        
        .table td {
            padding: 1rem;
            vertical-align: middle;
            border-color: #e9ecef;
        }
        
        .event-name {
            font-weight: 600;
            color: var(--dark);
        }
        
        .event-date {
            color: #666;
            font-size: 0.85rem;
        }
        
        .budget-amount {
            font-weight: 700;
            color: var(--success);
        }
        
        .gasto-amount {
            font-weight: 700;
            color: var(--danger);
        }
        
        .saldo-positivo {
            font-weight: 700;
            color: var(--success);
        }
        
        .saldo-negativo {
            font-weight: 700;
            color: var(--danger);
        }
        
        .status-badge {
            padding: 0.3rem 0.8rem;
            border-radius: 20px;
            font-size: 0.8rem;
            font-weight: 600;
        }
        
        .status-activo {
            background: #d4edda;
            color: #155724;
        }
        
        .status-finalizado {
            background: #e2e3e5;
            color: #383d41;
        }
        
        .status-pendiente {
            background: #fff3cd;
            color: #856404;
        }
        
        .btn-action {
            background: var(--primary);
            color: white;
            border: none;
            border-radius: 6px;
            padding: 0.5rem 1rem;
            font-weight: 500;
            transition: all 0.3s ease;
            display: inline-flex;
            align-items: center;
            gap: 5px;
            font-size: 0.8rem;
            text-decoration: none;
        }
        
        .btn-action:hover {
            background: var(--secondary);
            transform: translateY(-2px);
            color: white;
            text-decoration: none;
        }
        
        .btn-gastos {
            background: var(--danger);
        }
        
        .btn-gastos:hover {
            background: #c0392b;
        }
        
        /* Sin eventos */
        .no-events {
            text-align: center;
            padding: 3rem;
            color: #666;
        }
        
        .no-events i {
            font-size: 4rem;
            color: #ddd;
            margin-bottom: 1rem;
        }
        
        /* Footer */
        .footer {
            text-align: center;
            padding: 2rem 0;
            color: #666;
            border-top: 1px solid #e9ecef;
            margin-top: 2rem;
        }
        
        @media (max-width: 768px) {
            .header {
                flex-direction: column;
                gap: 15px;
                text-align: center;
            }
            
            .budget-stats {
                grid-template-columns: 1fr;
            }
            
            .section-title {
                flex-direction: column;
                gap: 10px;
                align-items: flex-start;
            }
            
            .table-responsive {
                font-size: 0.8rem;
            }
            
            .btn-action {
                padding: 0.3rem 0.6rem;
                font-size: 0.7rem;
            }
        }
    </style>
</head>
<body>
    <div class="dashboard-container">
        <!-- Header -->
        <div class="header">
            <h1>
                <i class="fas fa-money-bill-wave"></i>
                Gestión de Presupuesto
            </h1>
            <a href="AsistEventos.jsp" class="btn-volver">
                <i class="fas fa-arrow-left"></i> Volver al Panel
            </a>
        </div>
        
        <!-- Estadísticas de Presupuesto -->
        <div class="budget-stats">
            <div class="budget-stat-card">
                <i class="fas fa-calendar-alt budget-stat-icon"></i>
                <div class="budget-stat-number"><%= totalEventos %></div>
                <div class="budget-stat-label">Eventos Organizados</div>
            </div>
            
            <div class="budget-stat-card">
                <i class="fas fa-wallet budget-stat-icon"></i>
                <div class="budget-stat-number">S/. <%= String.format("%,.2f", presupuestoTotal) %></div>
                <div class="budget-stat-label">Presupuesto Total</div>
            </div>
            
            <div class="budget-stat-card danger">
                <i class="fas fa-receipt budget-stat-icon danger"></i>
                <div class="budget-stat-number">S/. <%= String.format("%,.2f", totalGastos) %></div>
                <div class="budget-stat-label">Total Gastos</div>
            </div>
            
            <div class="budget-stat-card <%= saldoTotal >= 0 ? "ganancia" : "perdida" %>">
                <i class="fas fa-chart-line budget-stat-icon <%= saldoTotal >= 0 ? "" : "danger" %>"></i>
                <div class="budget-stat-number">S/. <%= String.format("%,.2f", saldoTotal) %></div>
                <div class="budget-stat-label"><%= saldoTotal >= 0 ? "Ganancia Total" : "Pérdida Total" %></div>
            </div>
        </div>
        
        <!-- Lista de Eventos con Presupuesto -->
        <div class="events-section">
            <div class="section-title">
                <h3>
                    <i class="fas fa-list"></i>
                    Resumen Financiero por Evento
                </h3>
            </div>
            
            <% if (eventosOrganizados.isEmpty()) { %>
                <div class="no-events">
                    <i class="fas fa-money-bill-wave"></i>
                    <h4>No tienes eventos organizados</h4>
                    <p>Cuando organices eventos, podrás gestionar sus presupuestos aquí.</p>
                </div>
            <% } else { %>
                <div class="table-responsive">
                    <table class="table table-hover">
                        <thead>
                            <tr>
                                <th>Evento</th>
                                <th>Fechas</th>
                                <th>Presupuesto</th>
                                <th>Gastos</th>
                                <th>Saldo</th>
                                <th>Estado</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% 
                                for (ClsEventos evento : eventosOrganizados) {
                                    double presupuestoEvento = evento.getPresupuesto() != null ? evento.getPresupuesto() : 0;
                                    double gastosEvento = gastoDAO.obtenerTotalGastos(evento.getIdEvento());
                                    double saldoEvento = presupuestoEvento - gastosEvento;
                                    
                                    String estadoClase = "status-activo";
                                    String estadoTexto = "Activo";
                                    
                                    if (evento.getFechaFin() != null && evento.getFechaFin().isBefore(LocalDate.now())) {
                                        estadoClase = "status-finalizado";
                                        estadoTexto = "Finalizado";
                                    } else if (evento.getFechaInicio() != null && evento.getFechaInicio().isAfter(LocalDate.now())) {
                                        estadoClase = "status-pendiente";
                                        estadoTexto = "Pendiente";
                                    }
                            %>
                            <tr>
                                <td>
                                    <div class="event-name"><%= evento.getNombre() %></div>
                                    <div class="event-date"><%= evento.getTipoEvento() != null ? evento.getTipoEvento() : "Evento" %></div>
                                </td>
                                <td>
                                    <div class="event-date">
                                        <%= evento.getFechaInicio() != null ? evento.getFechaInicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "No definida" %>
                                    </div>
                                    <div class="event-date">
                                        <%= evento.getFechaFin() != null ? evento.getFechaFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "" %>
                                    </div>
                                </td>
                                <td class="budget-amount">S/. <%= String.format("%,.2f", presupuestoEvento) %></td>
                                <td class="gasto-amount">S/. <%= String.format("%,.2f", gastosEvento) %></td>
                                <td class="<%= saldoEvento >= 0 ? "saldo-positivo" : "saldo-negativo" %>">
                                    S/. <%= String.format("%,.2f", saldoEvento) %>
                                </td>
                                <td>
                                    <span class="status-badge <%= estadoClase %>"><%= estadoTexto %></span>
                                </td>
                                <td>
                                    <div class="d-flex gap-2">
                                        <a href="GestionGastos.jsp?idEvento=<%= evento.getIdEvento() %>" class="btn btn-action btn-gastos">
                                            <i class="fas fa-money-bill-wave"></i> Gastos
                                        </a>
                                    </div>
                                </td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </div>
        
        <!-- Footer -->
        <div class="footer">
            <p class="mb-1">© 2025 Sistema de Gestión de Eventos - Versión 3.0</p>
            <small class="text-muted">
                <i class="fas fa-shield-alt me-1"></i>
                Gestión financiera segura y confiable
            </small>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Efectos de interacción
        document.addEventListener('DOMContentLoaded', function() {
            const cards = document.querySelectorAll('.budget-stat-card');
            
            cards.forEach(card => {
                card.addEventListener('mouseenter', function() {
                    this.style.transform = 'translateY(-5px)';
                });
                
                card.addEventListener('mouseleave', function() {
                    this.style.transform = 'translateY(0)';
                });
            });
        });
    </script>
</body>
</html>