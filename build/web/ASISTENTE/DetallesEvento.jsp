<%-- 
    Document   : DetallesEvento
    Created on : [Fecha]
    Author     : USUARIO
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="DAO.ClsEventoDAO"%>
<%@page import="DAO.ClsInscripcionDAO"%>
<%@page import="Modelo.ClsEventos"%>
<%@page import="Modelo.ClsEvento1"%>
<%@page import="java.util.List"%>
<%@page import="java.util.ArrayList"%>

<%
    // Obtener parámetro idEvento
    String idEventoParam = request.getParameter("idEvento");
    Integer idEvento = null;
    ClsEventos evento = null;
    List<ClsEvento1> subeventos = new ArrayList<>();
    boolean esCompuesto = false;
    boolean usuarioInscrito = false;
    
    try {
        if (idEventoParam != null && !idEventoParam.isEmpty()) {
            idEvento = Integer.parseInt(idEventoParam);
            
            ClsEventoDAO eventoDAO = new ClsEventoDAO();
            ClsInscripcionDAO inscripcionDAO = new ClsInscripcionDAO();
            
            // Obtener evento principal
            evento = eventoDAO.obtenerEventoPorId(idEvento);
            
            // Verificar si el usuario está inscrito
            Integer idUsuario = (Integer) session.getAttribute("idUsuario");
            if (idUsuario != null && evento != null) {
                usuarioInscrito = inscripcionDAO.verificarInscripcion(idUsuario, idEvento);
            }
            
            // Verificar si es evento compuesto (sin intentar cargar subeventos)
            if (evento != null) {
                // Simplemente marcamos como compuesto si tiene id_evento_padre o es padre
                esCompuesto = (evento.getIdEventoPadre() != null);
                System.out.println("🔍 Evento " + idEvento + " - Es compuesto: " + esCompuesto);
            }
        }
    } catch (NumberFormatException e) {
        System.err.println("❌ Error: ID de evento inválido: " + idEventoParam);
    } catch (Exception e) {
        System.err.println("❌ Error general al cargar detalles del evento: " + e.getMessage());
        e.printStackTrace();
    }

    // Manejo de errores - si no se pudo cargar el evento
    if (evento == null) {
%>
        <div class="alert alert-danger">
            <h4><i class="fas fa-exclamation-triangle"></i> Evento no encontrado</h4>
            <p>El evento solicitado no existe o no está disponible.</p>
            <a href="Eventos.jsp" class="btn btn-primary">Volver a Eventos</a>
        </div>
<%
        return;
    }
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Detalles del Evento - <%= evento.getNombre() != null ? evento.getNombre() : "Evento" %></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <style>
        .evento-header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 3rem 0;
            margin-bottom: 2rem;
            border-radius: 0 0 20px 20px;
        }
        .info-card {
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            margin-bottom: 1.5rem;
        }
        .action-buttons {
            position: sticky;
            top: 20px;
            z-index: 100;
        }
        .detail-item {
            padding: 8px 0;
            border-bottom: 1px solid #f0f0f0;
        }
        .detail-item:last-child {
            border-bottom: none;
        }
        .badge-compuesto {
            background: linear-gradient(135deg, #667eea, #764ba2);
        }
    </style>
</head>
<body>
    <!-- Header del Evento -->
    <div class="evento-header">
        <div class="container">
            <div class="row align-items-center">
                <div class="col-md-8">
                    <nav aria-label="breadcrumb">
                        <ol class="breadcrumb">
                            <li class="breadcrumb-item"><a href="AsistEventos.jsp" class="text-white">Inicio</a></li>
                            <li class="breadcrumb-item"><a href="Eventos.jsp" class="text-white">Eventos</a></li>
                            <li class="breadcrumb-item active text-white">Detalles</li>
                        </ol>
                    </nav>
                    <h1 class="display-5 fw-bold">
                        <%= evento.getNombre() != null ? evento.getNombre() : "Evento" %>
                    </h1>
                    <p class="lead mb-0">
                        <%= evento.getTipoEvento() != null ? evento.getTipoEvento() : "Evento" %>
                        <% if (esCompuesto) { %>
                        <span class="badge badge-compuesto ms-2">Evento Compuesto</span>
                        <% } %>
                    </p>
                </div>
                <div class="col-md-4 text-end">
                    <div class="action-buttons">
                        <div class="d-grid gap-2">
                            <a href="Eventos.jsp" class="btn btn-light">
                                <i class="fas fa-arrow-left me-2"></i>Volver a Eventos
                            </a>
                            <% if (usuarioInscrito) { %>
                            <span class="btn btn-success">
                                <i class="fas fa-check-circle me-2"></i>Ya estás inscrito
                            </span>
                            <% } else if (evento.getAforoActual() < evento.getAforoMaximo()) { %>
                            <form action="../SrvInscripcion" method="post" class="d-grid">
                                <input type="hidden" name="action" value="inscribir">
                                <input type="hidden" name="idEvento" value="<%= idEvento %>">
                                <button type="submit" class="btn btn-warning">
                                    <i class="fas fa-user-plus me-2"></i>Inscribirse
                                </button>
                            </form>
                            <% } else { %>
                            <span class="btn btn-danger">
                                <i class="fas fa-times-circle me-2"></i>Aforo Completo
                            </span>
                            <% } %>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <div class="container">
        <!-- Información Principal -->
        <div class="row">
            <!-- Columna de Información -->
            <div class="col-lg-8">
                <!-- Información Básica del Evento -->
                <div class="card info-card">
                    <div class="card-header bg-primary text-white">
                        <h5 class="mb-0"><i class="fas fa-info-circle me-2"></i>Información General del Evento</h5>
                    </div>
                    <div class="card-body">
                        <div class="row">
                            <div class="col-md-6">
                                <div class="detail-item">
                                    <strong><i class="fas fa-tag me-2"></i>Tipo de Evento:</strong>
                                    <%= evento.getTipoEvento() != null ? evento.getTipoEvento() : "No especificado" %>
                                </div>
                                
                                <div class="detail-item">
                                    <strong><i class="fas fa-calendar me-2"></i>Fecha de Inicio:</strong>
                                    <%= evento.getFechaInicio() != null ? evento.getFechaInicio() : "Por definir" %>
                                </div>
                                
                                <% if (evento.getFechaFin() != null && !evento.getFechaFin().equals(evento.getFechaInicio())) { %>
                                <div class="detail-item">
                                    <strong><i class="fas fa-calendar-alt me-2"></i>Fecha de Fin:</strong>
                                    <%= evento.getFechaFin() %>
                                </div>
                                <% } %>
                                
                                <% if (evento.getHoraInicio() != null) { %>
                                <div class="detail-item">
                                    <strong><i class="fas fa-clock me-2"></i>Hora de Inicio:</strong>
                                    <%= evento.getHoraInicio() %>
                                </div>
                                <% } %>
                                
                                <% if (evento.getHoraFin() != null) { %>
                                <div class="detail-item">
                                    <strong><i class="fas fa-stopwatch me-2"></i>Hora de Fin:</strong>
                                    <%= evento.getHoraFin() %>
                                </div>
                                <% } %>
                                
                                <!-- ✅ AGREGADO: Información del lugar -->
                                <% if (evento.getLugar() != null && !evento.getLugar().trim().isEmpty()) { %>
                                <div class="detail-item">
                                    <strong><i class="fas fa-map-marker-alt me-2"></i>Lugar:</strong>
                                    <%= evento.getLugar() %>
                                </div>
                                <% } %>
                            </div>
                            
                            <div class="col-md-6">
                                <div class="detail-item">
                                    <strong><i class="fas fa-users me-2"></i>Aforo:</strong>
                                    <%= evento.getAforoActual() %>/<%= evento.getAforoMaximo() %>
                                    <small class="text-muted">(<%= evento.getAforoMaximo() > 0 ? 
                                        (evento.getAforoActual() * 100) / evento.getAforoMaximo() : 0 %>% ocupado)</small>
                                </div>
                                
                                <% if (evento.getFechaLimiteInscripcion() != null) { %>
                                <div class="detail-item">
                                    <strong><i class="fas fa-hourglass-end me-2"></i>Límite de Inscripción:</strong>
                                    <%= evento.getFechaLimiteInscripcion().toLocalDate() %>
                                    <% if (evento.getFechaLimiteInscripcion().toLocalTime() != null) { %>
                                        <%= evento.getFechaLimiteInscripcion().toLocalTime() %>
                                    <% } %>
                                </div>
                                <% } %>
                                
                                <% if (evento.getIdEventoPadre() != null) { %>
                                <div class="detail-item">
                                    <strong><i class="fas fa-project-diagram me-2"></i>Evento Padre:</strong>
                                    #<%= evento.getIdEventoPadre() %>
                                </div>
                                <% } %>
                                
                                <!-- ✅ AGREGADO: Información del ponente -->
                                <% if (evento.getPonente() != null && !evento.getPonente().trim().isEmpty()) { %>
                                <div class="detail-item">
                                    <strong><i class="fas fa-chalkboard-teacher me-2"></i>Ponente:</strong>
                                    <%= evento.getPonente() %>
                                </div>
                                <% } %>
                            </div>
                        </div>
                        
                        <!-- Barra de progreso del aforo -->
                        <div class="mt-4">
                            <div class="d-flex justify-content-between mb-1">
                                <small>Ocupación del evento</small>
                                <small>
                                    <%
                                        int porcentaje = evento.getAforoMaximo() > 0 ? 
                                            (evento.getAforoActual() * 100) / evento.getAforoMaximo() : 0;
                                    %>
                                    <%= porcentaje %>%
                                </small>
                            </div>
                            <div class="progress" style="height: 10px;">
                                <div class="progress-bar 
                                    <%= porcentaje >= 90 ? "bg-danger" : porcentaje >= 70 ? "bg-warning" : "bg-success" %>" 
                                    role="progressbar" 
                                    style="width: <%= porcentaje %>%">
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Información de Ubicación -->
                <% if ((evento.getDireccion() != null && !evento.getDireccion().trim().isEmpty()) || 
                      (evento.getReferencia() != null && !evento.getReferencia().trim().isEmpty())) { %>
                <div class="card info-card">
                    <div class="card-header bg-success text-white">
                        <h5 class="mb-0"><i class="fas fa-map-marker-alt me-2"></i>Ubicación y Dirección</h5>
                    </div>
                    <div class="card-body">
                        <% if (evento.getDireccion() != null && !evento.getDireccion().trim().isEmpty()) { %>
                        <div class="detail-item">
                            <strong><i class="fas fa-road me-2"></i>Dirección:</strong>
                            <%= evento.getDireccion() %>
                        </div>
                        <% } %>
                        
                        <% if (evento.getReferencia() != null && !evento.getReferencia().trim().isEmpty()) { %>
                        <div class="detail-item">
                            <strong><i class="fas fa-map-pin me-2"></i>Referencia:</strong>
                            <%= evento.getReferencia() %>
                        </div>
                        <% } %>
                    </div>
                </div>
                <% } %>
            </div>

            <!-- Columna Lateral -->
            <div class="col-lg-4">
                <!-- Estado del Evento -->
                <div class="card info-card">
                    <div class="card-header bg-secondary text-white">
                        <h5 class="mb-0"><i class="fas fa-tasks me-2"></i>Estado del Evento</h5>
                    </div>
                    <div class="card-body">
                        <div class="text-center">
                            <% if (usuarioInscrito) { %>
                            <i class="fas fa-check-circle fa-3x text-success mb-3"></i>
                            <h5 class="text-success">Inscrito</h5>
                            <p class="text-muted">Ya estás participando en este evento</p>
                            <% } else if (evento.getAforoActual() >= evento.getAforoMaximo()) { %>
                            <i class="fas fa-times-circle fa-3x text-danger mb-3"></i>
                            <h5 class="text-danger">Aforo Completo</h5>
                            <p class="text-muted">No hay cupos disponibles</p>
                            <% } else { %>
                            <i class="fas fa-user-plus fa-3x text-primary mb-3"></i>
                            <h5 class="text-primary">Disponible</h5>
                            <p class="text-muted">Puedes inscribirte en este evento</p>
                            <% } %>
                        </div>
                        
                        <!-- Información adicional del estado -->
                        <div class="mt-3">
                            <div class="detail-item">
                                <strong>ID Evento:</strong> #<%= evento.getIdEvento() %>
                            </div>
                            <div class="detail-item">
                                <strong>Estado ID:</strong> <%= evento.getIdEstado() %>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Acciones Rápidas -->
                <div class="card info-card">
                    <div class="card-header bg-success text-white">
                        <h5 class="mb-0"><i class="fas fa-bolt me-2"></i>Acciones Rápidas</h5>
                    </div>
                    <div class="card-body">
                        <div class="d-grid gap-2">
                            <a href="MisEventos.jsp" class="btn btn-outline-primary">
                                <i class="fas fa-calendar-check me-2"></i>Mis Eventos
                            </a>
                            <a href="Eventos.jsp" class="btn btn-outline-info">
                                <i class="fas fa-calendar-plus me-2"></i>Más Eventos
                            </a>
                            <a href="AsistEventos.jsp" class="btn btn-outline-warning">
                                <i class="fas fa-home me-2"></i>Menú Principal
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>