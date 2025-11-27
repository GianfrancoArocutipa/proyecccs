<%-- 
    Document   : MisEventos
    Created on : 5 oct. 2025, 1:20:43 p. m.
    Author     : USUARIO
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="DAO.ClsInscripcionDAO" %>
<%@ page import="DAO.ClsRolEventoDAO" %>
<%@ page import="Modelo.ClsEvento1" %>
<%@ page import="Modelo.ClsUsuario" %>
<%@ page import="Modelo.ClsRolEvento" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.sql.SQLException" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="java.time.LocalDateTime" %>
<%@ page import="java.time.LocalDate" %>

<%
    // Verificar sesión
    HttpSession userSession = request.getSession(false);
    ClsUsuario usuario = (ClsUsuario) userSession.getAttribute("usuario");
    
    if (usuario == null) {
        response.sendRedirect("../Login.jsp");
        return;
    }

    int idUsuario = usuario.getIdUsuario();
    List<ClsEvento1> eventosInscritos = new ArrayList<>();
    boolean errorCarga = false;
    String mensajeError = "";
    
    try {
        ClsInscripcionDAO inscripcionDAO = new ClsInscripcionDAO();
        eventosInscritos = inscripcionDAO.obtenerEventosInscritosPorUsuario(idUsuario);
    } catch (Exception e) {
        errorCarga = true;
        mensajeError = "Error al cargar los eventos: " + e.getMessage();
        e.printStackTrace();
    }

    // Manejar mensajes
    String mensaje = request.getParameter("mensaje");
    String error = request.getParameter("error");
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mis Eventos Inscritos</title>
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <style>
        .card {
            transition: transform 0.2s;
            margin-bottom: 20px;
            border: 1px solid #e0e0e0;
            border-radius: 10px;
        }
        .card:hover {
            transform: translateY(-5px);
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
        }
        .status-badge {
            font-size: 0.8em;
            padding: 5px 10px;
            border-radius: 15px;
        }
        .empty-state {
            text-align: center;
            padding: 50px 20px;
            color: #6c757d;
        }
        .empty-state i {
            font-size: 4rem;
            margin-bottom: 20px;
            color: #dee2e6;
        }
        .evento-compuesto {
            border-left: 4px solid #0d6efd;
        }
        .badge-compuesto {
            background-color: #0d6efd;
        }
        .evento-subevento {
            border-left: 4px solid #20c997;
        }
        .badge-subevento {
            background-color: #20c997;
        }
        .nav-buttons {
            margin-bottom: 20px;
        }
        .card-header {
            background: linear-gradient(135deg, #f8f9fa, #e9ecef);
            border-bottom: 1px solid #dee2e6;
        }
        .event-title {
            color: #2c3e50;
            font-weight: 600;
        }
        .event-details {
            font-size: 0.9rem;
        }
        .progress {
            height: 8px;
        }
        .btn-asignar-organizador {
            background: linear-gradient(135deg, #28a745, #20c997);
            border: none;
            color: white;
            font-weight: 500;
        }
        .btn-asignar-organizador:hover {
            background: linear-gradient(135deg, #218838, #1e9e8a);
            color: white;
            transform: translateY(-1px);
        }
        .organizador-badge {
            background: linear-gradient(135deg, #ffc107, #fd7e14);
            color: #000;
            font-weight: 600;
        }
        .fecha-limite {
            font-weight: 600;
        }
        .fecha-limite.vencida {
            color: #dc3545 !important;
        }
        .fecha-limite.vigente {
            color: #198754 !important;
        }
        .error-state {
            background: linear-gradient(135deg, #f8d7da, #f5c6cb);
            border: 1px solid #f5c6cb;
            border-radius: 10px;
            padding: 30px;
            text-align: center;
        }
        /* Estilos específicos para colores de fecha */
        .texto-vencido {
            color: #dc3545 !important;
            font-weight: bold;
        }
        .texto-vigente {
            color: #198754 !important;
            font-weight: bold;
        }
    </style>
</head>
<body>
    <!-- Contenido Principal -->
    <div class="container mt-4">
        <!-- Alertas -->
        <% if (mensaje != null) { %>
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="fas fa-check-circle me-2"></i><%= mensaje %>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <% } %>
        
        <% if (error != null) { %>
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <i class="fas fa-exclamation-circle me-2"></i><%= error %>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <% } %>

        <!-- Header -->
        <div class="row mb-4">
            <div class="col-12">
                <div class="d-flex justify-content-between align-items-center">
                    <h1 class="h3">
                        <i class="fas fa-calendar-check text-primary me-2"></i>Mis Eventos Inscritos
                    </h1>
                    <% if (!errorCarga) { %>
                    <span class="badge bg-primary fs-6">
                        <%= eventosInscritos.size() %> eventos
                    </span>
                    <% } %>
                </div>
                <p class="text-muted">Gestiona y visualiza todos los eventos en los que estás inscrito</p>
            </div>
        </div>

        <!-- Botones de Navegación -->
        <div class="row nav-buttons">
            <div class="col-12">
                <div class="d-flex gap-2 flex-wrap">
                    <a href="AsistEventos.jsp" class="btn btn-primary">
                        <i class="fas fa-home me-2"></i>Menú Principal
                    </a>
                    <a href="Eventos.jsp" class="btn btn-outline-primary">
                        <i class="fas fa-calendar-plus me-2"></i>Explorar Más Eventos
                    </a>
                </div>
            </div>
        </div>

        <!-- Estado de Error -->
        <% if (errorCarga) { %>
        <div class="row mb-4">
            <div class="col-12">
                <div class="error-state">
                    <i class="fas fa-exclamation-triangle fa-3x text-danger mb-3"></i>
                    <h3 class="text-danger">Error al cargar los eventos</h3>
                    <p class="mb-3"><%= mensajeError %></p>
                    <div class="d-flex justify-content-center gap-2 flex-wrap">
                        <button onclick="window.location.reload()" class="btn btn-warning">
                            <i class="fas fa-redo me-2"></i>Reintentar
                        </button>
                        <a href="AsistEventos.jsp" class="btn btn-secondary">
                            <i class="fas fa-home me-2"></i>Volver al Menú
                        </a>
                    </div>
                </div>
            </div>
        </div>
        <% } else { %>
        
        <!-- Filtros -->
        <div class="row mb-4">
            <div class="col-md-6">
                <div class="input-group">
                    <span class="input-group-text"><i class="fas fa-search"></i></span>
                    <input type="text" id="searchInput" class="form-control" placeholder="Buscar en mis eventos...">
                </div>
            </div>
            <div class="col-md-6">
                <select id="statusFilter" class="form-select">
                    <option value="all">Todos los estados</option>
                    <option value="active">Activos</option>
                    <option value="completed">Finalizados</option>
                    <option value="upcoming">Próximos</option>
                </select>
            </div>
        </div>

        <!-- Lista de Eventos -->
        <div class="row">
            <%
                if (eventosInscritos != null && !eventosInscritos.isEmpty()) {
                    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
                    DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                    
                    for (ClsEvento1 evento : eventosInscritos) {
                        boolean esEventoCompuesto = evento.getIdEventoPadre() == null && 
                                                   evento.getFechaInicio() != null && 
                                                   evento.getFechaFin() != null &&
                                                   !evento.getFechaInicio().equals(evento.getFechaFin());
                        boolean esSubevento = evento.getIdEventoPadre() != null;
                        
                        // Verificar si el usuario ya es organizador de este evento
                        boolean esOrganizador = false;
                        try {
                            ClsRolEventoDAO rolEventoDAO = new ClsRolEventoDAO();
                            ClsRolEvento rolEvento = rolEventoDAO.obtenerRolEventoPorUsuarioYEvento(idUsuario, evento.getIdEvento());
                            esOrganizador = (rolEvento != null && rolEvento.getRolEvento() == 2); // 2 = Rol organizador
                            rolEventoDAO.cerrarConexion();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        
                        // CORRECCIÓN MEJORADA: Lógica simplificada para estado del evento
                        String estado = "Activo";
                        String estadoClass = "bg-success";
                        LocalDate hoy = LocalDate.now();
                        LocalDateTime ahora = LocalDateTime.now();
                        
                        if (evento.getFechaInicio() != null && evento.getFechaInicio().isAfter(hoy)) {
                            estado = "Próximo";
                            estadoClass = "bg-info";
                        } else if (evento.getFechaFin() != null && evento.getFechaFin().isBefore(hoy)) {
                            estado = "Finalizado";
                            estadoClass = "bg-secondary";
                        }
                        
                        // CORRECCIÓN MEJORADA: Lógica para fecha límite
                        boolean fechaLimiteVencida = false;
                        if (evento.getFechaLimiteInscripcion() != null) {
                            fechaLimiteVencida = evento.getFechaLimiteInscripcion().isBefore(ahora);
                        }
                        
                        // CORRECCIÓN CRÍTICA: Lógica simplificada para mostrar botón de organizador
                        boolean mostrarBotonOrganizador = !esOrganizador && 
                                                         (estado.equals("Activo") || estado.equals("Próximo")) &&
                                                         !fechaLimiteVencida;
                        
                        // DEBUG: Mostrar información para diagnóstico
                        boolean debug = false; // Cambiar a true para ver información de diagnóstico
                        if (debug) {
                            System.out.println("Evento: " + evento.getNombreEvento());
                            System.out.println("  - Es organizador: " + esOrganizador);
                            System.out.println("  - Estado: " + estado);
                            System.out.println("  - Fecha límite vencida: " + fechaLimiteVencida);
                            System.out.println("  - Mostrar botón: " + mostrarBotonOrganizador);
                        }
                        
                        // Determinar clase CSS según el tipo de evento
                        String cardClass = "";
                        if (esEventoCompuesto) {
                            cardClass = "evento-compuesto";
                        } else if (esSubevento) {
                            cardClass = "evento-subevento";
                        }
            %>
            <div class="col-lg-6 col-xl-4 mb-4 event-card">
                <div class="card h-100 shadow-sm <%= cardClass %>">
                    <div class="card-header">
                        <div class="d-flex justify-content-between align-items-center">
                            <div>
                                <span class="badge <%= estadoClass %> status-badge">
                                    <%= estado %>
                                </span>
                                <% if (esEventoCompuesto) { %>
                                <span class="badge badge-compuesto status-badge ms-1">
                                    <i class="fas fa-layer-group me-1"></i>Compuesto
                                </span>
                                <% } else if (esSubevento) { %>
                                <span class="badge badge-subevento status-badge ms-1">
                                    <i class="fas fa-link me-1"></i>Subevento
                                </span>
                                <% } %>
                                <% if (esOrganizador) { %>
                                <span class="badge organizador-badge status-badge ms-1">
                                    <i class="fas fa-crown me-1"></i>Organizador
                                </span>
                                <% } %>
                            </div>
                            <small class="text-muted">
                                #<%= evento.getIdEvento() %>
                            </small>
                        </div>
                    </div>
                    <div class="card-body">
                        <h5 class="card-title event-title">
                            <i class="fas fa-calendar me-2 text-primary"></i><%= evento.getNombreEvento() != null ? evento.getNombreEvento() : "Evento sin nombre" %>
                        </h5>
                        <p class="card-text text-muted mb-2">
                            <i class="fas fa-tag me-2"></i><%= evento.getTipoEvento() != null ? evento.getTipoEvento() : "General" %>
                        </p>
                        
                        <div class="event-details">
                            <!-- Fechas del evento -->
                            <% if (esEventoCompuesto) { %>
                            <p class="mb-1">
                                <i class="fas fa-calendar-range me-2"></i>
                                <strong>Duración:</strong> 
                                <%= evento.getFechaInicio() != null ? evento.getFechaInicio().format(dateFormatter) : "No definida" %>
                                <% if (evento.getFechaFin() != null && !evento.getFechaFin().equals(evento.getFechaInicio())) { %>
                                    al <%= evento.getFechaFin().format(dateFormatter) %>
                                <% } %>
                            </p>
                            <% } else { %>
                            <p class="mb-1">
                                <i class="fas fa-calendar-day me-2"></i>
                                <strong>Fecha:</strong> 
                                <%= evento.getFechaInicio() != null ? evento.getFechaInicio().format(dateFormatter) : "No definida" %>
                                <% if (evento.getHoraInicio() != null) { %>
                                    a las <%= evento.getHoraInicio() %>
                                <% } %>
                            </p>
                            <% } %>
                            
                            <!-- Límite de inscripción con colores -->
                            <% if (evento.getFechaLimiteInscripcion() != null) { 
                                String textoColorClass = fechaLimiteVencida ? "texto-vencido" : "texto-vigente";
                                String icono = fechaLimiteVencida ? "fa-exclamation-triangle" : "fa-check-circle";
                            %>
                            <p class="mb-1">
                                <i class="fas fa-clock me-2"></i>
                                <strong>Límite inscripción:</strong> 
                                <span class="<%= textoColorClass %>">
                                    <%= evento.getFechaLimiteInscripcion().format(dateTimeFormatter) %>
                                    <i class="fas <%= icono %> ms-1"></i>
                                </span>
                            </p>
                            <% } %>
                            
                            <!-- Aforo -->
                            <p class="mb-1">
                                <i class="fas fa-users me-2"></i>
                                <strong>Aforo:</strong> 
                                <%= evento.getAforoActual() %>/<%= evento.getAforoMaximo() %>
                            </p>
                            
                            <!-- Ponente -->
                            <% if (evento.getPonente() != null && !evento.getPonente().trim().isEmpty()) { %>
                            <p class="mb-1">
                                <i class="fas fa-chalkboard-teacher me-2"></i>
                                <strong>Ponente:</strong> 
                                <%= evento.getPonente() %>
                            </p>
                            <% } %>
                            
                            <!-- Estado del evento -->
                            <p class="mb-1">
                                <i class="fas fa-info-circle me-2"></i>
                                <strong>Estado:</strong> 
                                <span class="badge <%= evento.getNombreEstado() != null && evento.getNombreEstado().equals("Activo") ? "bg-success" : "bg-secondary" %>">
                                    <%= evento.getNombreEstado() != null ? evento.getNombreEstado() : "No definido" %>
                                </span>
                            </p>
                            
                            <!-- Barra de progreso del aforo -->
                            <div class="progress mb-2">
                                <%
                                    int aforoActual = evento.getAforoActual();
                                    int aforoMaximo = evento.getAforoMaximo();
                                    int porcentaje = aforoMaximo > 0 ? (int) ((double) aforoActual / aforoMaximo * 100) : 0;
                                    String progressClass = porcentaje >= 90 ? "bg-danger" : porcentaje >= 70 ? "bg-warning" : "bg-success";
                                %>
                                <div class="progress-bar <%= progressClass %>" 
                                     role="progressbar" 
                                     style="width: <%= porcentaje %>%;"
                                     aria-valuenow="<%= porcentaje %>" 
                                     aria-valuemin="0" 
                                     aria-valuemax="100">
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="card-footer bg-white">
                        <div class="d-grid gap-2">
                            <!-- CORRECCIÓN CRÍTICA: Botón para asignarse como organizador - lógica simplificada -->
                            <% if (mostrarBotonOrganizador) { %>
                            <form action="../AsignarOrganizadorServlet" method="POST" class="d-grid">
                                <input type="hidden" name="idEvento" value="<%= evento.getIdEvento() %>">
                                <input type="hidden" name="idUsuario" value="<%= idUsuario %>">
                                <button type="submit" class="btn btn-asignar-organizador btn-sm" 
                                        onclick="return confirm('¿Estás seguro de que quieres asignarte como organizador de este evento?')">
                                    <i class="fas fa-user-plus me-2"></i>
                                    Asignarme como Organizador
                                </button>
                            </form>
                            <% } %>
                            
                            <!-- Botón para ver detalles -->
                            <a href="DetallesEvento.jsp?idEvento=<%= evento.getIdEvento() %>" 
                               class="btn btn-outline-primary btn-sm">
                                <i class="fas fa-info-circle me-2"></i>
                                Ver Detalles
                            </a>
                            
                            <!-- Botón para cancelar inscripción (solo para eventos futuros) -->
                            <% if (evento.getFechaInicio() != null && evento.getFechaInicio().isAfter(LocalDate.now())) { %>
                            <form action="../CancelarInscripcionServlet" method="POST" class="d-grid">
                                <input type="hidden" name="idEvento" value="<%= evento.getIdEvento() %>">
                                <button type="submit" class="btn btn-outline-danger btn-sm" 
                                        onclick="return confirm('¿Estás seguro de cancelar tu inscripción?')">
                                    <i class="fas fa-times me-2"></i>
                                    Cancelar Inscripción
                                </button>
                            </form>
                            <% } %>
                        </div>
                    </div>
                </div>
            </div>
            <%
                    }
                } else if (!errorCarga) {
            %>
            <!-- Estado vacío -->
            <div class="col-12">
                <div class="empty-state">
                    <i class="fas fa-calendar-times"></i>
                    <h3>No tienes eventos inscritos</h3>
                    <p class="mb-4">Aún no te has inscrito a ningún evento.</p>
                    <div class="d-flex justify-content-center gap-3 flex-wrap">
                        <a href="AsistEventos.jsp" class="btn btn-primary btn-lg">
                            <i class="fas fa-home me-2"></i>Menú Principal
                        </a>
                        <a href="Eventos.jsp" class="btn btn-outline-primary btn-lg">
                            <i class="fas fa-calendar-plus me-2"></i>Explorar Eventos
                        </a>
                    </div>
                </div>
            </div>
            <%
                }
            %>
        </div>
        <% } // Cierre del else de errorCarga %>
    </div>

    <!-- Bootstrap JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    
    <!-- Script para filtros -->
    <script>
        document.addEventListener('DOMContentLoaded', function() {
            const searchInput = document.getElementById('searchInput');
            const statusFilter = document.getElementById('statusFilter');
            const eventCards = document.querySelectorAll('.event-card');
            
            function filterEvents() {
                const searchTerm = searchInput.value.toLowerCase();
                const statusValue = statusFilter.value;
                
                eventCards.forEach(card => {
                    const eventText = card.textContent.toLowerCase();
                    const eventStatus = card.querySelector('.status-badge').textContent.toLowerCase();
                    
                    let matchesSearch = eventText.includes(searchTerm);
                    let matchesStatus = true;
                    
                    if (statusValue === 'active') {
                        matchesStatus = eventStatus.includes('activo') || eventStatus.includes('curso');
                    } else if (statusValue === 'completed') {
                        matchesStatus = eventStatus.includes('finalizado');
                    } else if (statusValue === 'upcoming') {
                        matchesStatus = eventStatus.includes('próximo');
                    }
                    
                    if (matchesSearch && matchesStatus) {
                        card.style.display = 'block';
                    } else {
                        card.style.display = 'none';
                    }
                });
            }
            
            if (searchInput) {
                searchInput.addEventListener('input', filterEvents);
            }
            if (statusFilter) {
                statusFilter.addEventListener('change', filterEvents);
            }
        });
    </script>
</body>
</html>