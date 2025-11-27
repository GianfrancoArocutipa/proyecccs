<%-- 
    Document   : Eventos
    Created on : 5 oct. 2025, 1:20:43 p. m.
    Author     : USUARIO
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Modelo.ClsUsuario"%>
<%@page import="Modelo.ClsEventos"%>
<%@page import="Modelo.ClsEvento1"%>
<%@page import="DAO.ClsEventoDAO"%>
<%@page import="DAO.ClsInscripcionDAO"%>
<%@page import="java.util.List"%>
<%@page import="java.time.LocalDate"%>
<%@page import="java.time.LocalDateTime"%>
<%@page import="java.util.Iterator"%>
<%
    HttpSession userSession = request.getSession(false);
    ClsUsuario usuario = (ClsUsuario) userSession.getAttribute("usuario");
    
    if (usuario == null) {
        response.sendRedirect("../Login.jsp");
        return;
    }
    
    ClsEventoDAO eventoDAO = new ClsEventoDAO();
    ClsInscripcionDAO inscripcionDAO = new ClsInscripcionDAO();
    
    // ✅ USAR EL NUEVO MÉTODO QUE INCLUYE EVENTOS PUBLICADOS, PENDIENTES Y SUBCVENTOS
    List<ClsEvento1> eventos = inscripcionDAO.obtenerEventosDisponiblesParaUsuario(usuario.getIdUsuario());
    
    // Obtener mensajes de la SESIÓN en lugar del request
    String mensaje = (String) session.getAttribute("mensaje");
    String error = (String) session.getAttribute("error");
    
    // Limpiar los mensajes de la sesión después de mostrarlos
    session.removeAttribute("mensaje");
    session.removeAttribute("error");
%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Eventos Disponibles</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #f0f8ff 0%, #e6f7ff 100%);
            min-height: 100vh;
            font-family: 'Poppins', sans-serif;
        }
        .evento-card {
            transition: transform 0.3s ease, box-shadow 0.3s ease;
            border: none;
            border-radius: 15px;
        }
        .evento-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 25px rgba(0,0,0,0.1);
        }
        .evento-compuesto {
            border: 2px solid #0d6efd !important;
        }
        .badge-disponible { background-color: #198754; }
        .badge-lleno { background-color: #dc3545; }
        .badge-compuesto { background-color: #0d6efd; }
        .badge-inscrito { background-color: #6c757d; }
        .progress {
            height: 8px;
        }
        .alert {
            border-radius: 10px;
            border: none;
            box-shadow: 0 4px 12px rgba(0,0,0,0.1);
        }
        .hidden {
            display: none !important;
        }
        .btn-inscrito {
            background-color: #6c757d;
            border-color: #6c757d;
            color: white;
        }
        .btn-lleno {
            background-color: #dc3545;
            border-color: #dc3545;
            color: white;
        }
        .btn-compuesto {
            background-color: #0d6efd;
            border-color: #0d6efd;
            color: white;
        }
        .text-limitado {
            color: #dc3545;
            font-weight: bold;
        }
        .subevento-item {
            border-left: 4px solid #0d6efd;
            margin-bottom: 10px;
        }
        .subevento-disponible {
            border-left-color: #198754;
        }
        .subevento-lleno {
            border-left-color: #dc3545;
        }
    </style>
</head>
<body>
    <div class="container py-4">
        <!-- Header -->
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h1><i class="fas fa-calendar-alt me-2"></i>Eventos Disponibles</h1>
            <div>
                <a href="AsistEventos.jsp" class="btn btn-outline-secondary">
                    <i class="fas fa-arrow-left me-1"></i>Volver al Panel
                </a>
            </div>
        </div>

        <!-- Mensajes -->
        <% if (mensaje != null) { %>
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <div class="d-flex align-items-center">
                    <i class="fas fa-check-circle fa-lg me-3"></i>
                    <div>
                        <h5 class="alert-heading mb-1">¡Éxito!</h5>
                        <p class="mb-0"><%= mensaje %></p>
                    </div>
                </div>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>
        
        <% if (error != null) { %>
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <div class="d-flex align-items-center">
                    <i class="fas fa-exclamation-triangle fa-lg me-3"></i>
                    <div>
                        <h5 class="alert-heading mb-1">¡Atención!</h5>
                        <p class="mb-0"><%= error %></p>
                    </div>
                </div>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>

        <!-- Filtros de Búsqueda -->
        <div class="card mb-4">
            <div class="card-body">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label class="form-label">Buscar Evento</label>
                        <input type="text" class="form-control" id="buscarEvento" placeholder="Buscar por nombre, tipo, ponente, fecha...">
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Tipo de Evento</label>
                        <select class="form-select" id="filtroTipo">
                            <option value="">Todos los tipos</option>
                            <option value="conferencia">Conferencia</option>
                            <option value="taller">Taller</option>
                            <option value="workshop">Workshop</option>
                            <option value="seminario">Seminario</option>
                            <option value="curso">Curso</option>
                            <option value="reunion">Reunión</option>
                            <option value="compuesto">Evento Compuesto</option>
                        </select>
                    </div>
                    <div class="col-md-2 d-flex align-items-end">
                        <button class="btn btn-outline-secondary w-100" onclick="limpiarFiltros()">
                            <i class="fas fa-refresh me-1"></i>Limpiar
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- Contador de eventos -->
        <div class="row mb-3">
            <div class="col-12">
                <div class="alert alert-info">
                    <i class="fas fa-info-circle me-2"></i>
                    Mostrando <strong id="contadorEventos"><%= eventos.size() %></strong> eventos disponibles (Publicados y Pendientes)
                </div>
            </div>
        </div>

        <!-- Lista de Eventos -->
        <div class="row" id="listaEventos">
            <% if (eventos.isEmpty()) { %>
                <div class="col-12">
                    <div class="card text-center py-5">
                        <div class="card-body">
                            <i class="fas fa-calendar-times fa-3x text-muted mb-3"></i>
                            <h4 class="text-muted">No hay eventos disponibles</h4>
                            <p class="text-muted">No hay eventos programados para fechas futuras.</p>
                        </div>
                    </div>
                </div>
            <% } else { 
                for (ClsEvento1 evento : eventos) { 
                    boolean esEventoCompuesto = evento.getSubeventosDisponibles() > 0;
                    boolean yaInscrito = false;
                    boolean puedeInscribirse = false;
                    String estado = "";
                    String badgeClass = "";
                    String botonTexto = "";
                    String botonClase = "";
                    boolean deshabilitado = false;
                    
                    try {
                        // Verificar si el usuario ya está inscrito
                        if (inscripcionDAO != null) {
                            yaInscrito = inscripcionDAO.estaInscrito(usuario.getIdUsuario(), evento.getIdEvento());
                        }
                    } catch (Exception e) {
                        yaInscrito = false;
                    }
                    
                    // Determinar estado del evento y configuración del botón
                    if (esEventoCompuesto) {
                        estado = "Compuesto";
                        badgeClass = "badge-compuesto";
                        botonTexto = "Ver Subeventos";
                        botonClase = "btn-compuesto";
                        deshabilitado = false; // Siempre habilitado para ver subeventos
                    } else if (yaInscrito) {
                        estado = "Inscrito";
                        badgeClass = "badge-inscrito";
                        botonTexto = "Inscrito";
                        botonClase = "btn-inscrito";
                        deshabilitado = true;
                    } else if (evento.getAforoActual() >= evento.getAforoMaximo()) {
                        estado = "Lleno";
                        badgeClass = "badge-lleno";
                        botonTexto = "Lleno";
                        botonClase = "btn-lleno";
                        deshabilitado = true;
                    } else {
                        // Verificar si puede inscribirse (sin cruces horarios)
                        puedeInscribirse = inscripcionDAO.puedeInscribirse(usuario.getIdUsuario(), evento.getIdEvento());
                        estado = puedeInscribirse ? "Disponible" : "Conflito Horario";
                        badgeClass = puedeInscribirse ? "badge-disponible" : "badge-lleno";
                        botonTexto = puedeInscribirse ? "Inscribirse" : "Conflito Horario";
                        botonClase = puedeInscribirse ? "btn-success" : "btn-lleno";
                        deshabilitado = !puedeInscribirse;
                    }
            %>
                <div class="col-md-6 col-lg-4 mb-4 evento-item" 
                     data-nombre="<%= evento.getNombreEvento().toLowerCase() %>"
                     data-tipo="<%= evento.getTipoEvento().toLowerCase() %>"
                     data-fecha="<%= evento.getFechaInicio() %>"
                     data-ponente="<%= evento.getPonente() != null ? evento.getPonente().toLowerCase() : "" %>"
                     data-hora="<%= evento.getHoraInicio() != null ? evento.getHoraInicio().toString() : "" %>"
                     data-compuesto="<%= esEventoCompuesto %>">
                    <div class="card evento-card h-100 <%= esEventoCompuesto ? "evento-compuesto" : "" %>">
                        <div class="card-header d-flex justify-content-between align-items-center <%= esEventoCompuesto ? "bg-primary text-white" : "" %>">
                            <h6 class="mb-0 text-truncate">
                                <% if (esEventoCompuesto) { %>
                                    <i class="fas fa-layer-group me-2"></i>
                                <% } %>
                                <%= evento.getNombreEvento() %>
                            </h6>
                            <span class="badge <%= badgeClass %>"><%= estado %></span>
                        </div>
                        <div class="card-body">
                            <div class="mb-3">
                                <small class="<%= esEventoCompuesto ? "text-white-50" : "text-muted" %>">
                                    <i class="fas fa-tag me-1"></i><%= evento.getTipoEvento() %>
                                </small>
                            </div>
                            
                            <p class="mb-2 <%= esEventoCompuesto ? "text-white" : "" %>">
                                <i class="fas fa-calendar me-2 <%= esEventoCompuesto ? "text-white-50" : "text-primary" %>"></i>
                                <strong><%= evento.getFechaInicio() %></strong>
                                <% if (evento.getFechaFin() != null && !evento.getFechaFin().equals(evento.getFechaInicio())) { %>
                                    - <%= evento.getFechaFin() %>
                                <% } %>
                            </p>
                            
                            <% if (evento.getHoraInicio() != null && evento.getHoraFin() != null) { %>
                                <p class="mb-2 <%= esEventoCompuesto ? "text-white" : "" %>">
                                    <i class="fas fa-clock me-2 <%= esEventoCompuesto ? "text-white-50" : "text-primary" %>"></i>
                                    <%= evento.getHoraInicio() %> - <%= evento.getHoraFin() %>
                                </p>
                            <% } %>
                            
                            <% if (evento.getPonente() != null && !evento.getPonente().isEmpty()) { %>
                                <p class="mb-2 <%= esEventoCompuesto ? "text-white" : "" %>">
                                    <i class="fas fa-user-tie me-2 <%= esEventoCompuesto ? "text-white-50" : "text-info" %>"></i>
                                    <small class="<%= esEventoCompuesto ? "text-white-50" : "text-muted" %>">Ponente: <%= evento.getPonente() %></small>
                                </p>
                            <% } %>
                            
                            <% if (esEventoCompuesto) { %>
                                <div class="alert alert-info py-2 mb-3">
                                    <small>
                                        <i class="fas fa-info-circle me-1"></i>
                                        Contiene <strong><%= evento.getSubeventosDisponibles() %></strong> subeventos disponibles.
                                        Elige uno específico para inscribirte.
                                    </small>
                                </div>
                            <% } else { %>
                                <div class="mb-3">
                                    <small class="<%= esEventoCompuesto ? "text-white-50" : "text-muted" %>">Cupos disponibles</small>
                                    <div class="progress mt-1">
                                        <div class="progress-bar 
                                            <% if (evento.getAforoActual() >= evento.getAforoMaximo()) { %>
                                                bg-danger
                                            <% } else if (evento.getAforoActual() > evento.getAforoMaximo() * 0.8) { %>
                                                bg-warning
                                            <% } else { %>
                                                bg-success
                                            <% } %>" 
                                            role="progressbar" 
                                            style="width: <%= (evento.getAforoActual() * 100) / evento.getAforoMaximo() %>%"
                                            aria-valuenow="<%= evento.getAforoActual() %>" 
                                            aria-valuemin="0" 
                                            aria-valuemax="<%= evento.getAforoMaximo() %>">
                                        </div>
                                    </div>
                                    <small class="<%= esEventoCompuesto ? "text-white-50" : "text-muted" %>">
                                        <%= evento.getAforoActual() %> / <%= evento.getAforoMaximo() %> inscritos
                                    </small>
                                </div>
                            <% } %>
                            
                            <% if (evento.getFechaLimiteInscripcion() != null) { %>
                                <p class="mb-2 <%= esEventoCompuesto ? "text-white" : "" %>">
                                    <i class="fas fa-hourglass-end me-2 <%= esEventoCompuesto ? "text-white-50" : "text-warning" %>"></i>
                                    <small class="text-limitado">
                                        Límite: <%= evento.getFechaLimiteInscripcion() %>
                                    </small>
                                </p>
                            <% } %>
                        </div>
                        <div class="card-footer bg-transparent">
                            <div class="d-grid">
                                <% if (esEventoCompuesto) { %>
                                    <!-- Botón para ver subeventos de evento compuesto -->
                                    <button class="btn <%= botonClase %> btn-sm" 
                                            onclick="verSubeventos(<%= evento.getIdEvento() %>, '<%= evento.getNombreEvento() %>')">
                                        <i class="fas fa-list me-1"></i><%= botonTexto %>
                                    </button>
                                <% } else if (!deshabilitado) { %>
                                    <!-- Botón para inscribirse en evento simple -->
                                    <form action="../SrvInscripcion" method="POST" class="d-grid" id="formInscripcion<%= evento.getIdEvento() %>">
                                        <input type="hidden" name="action" value="inscribir">
                                        <input type="hidden" name="idEvento" value="<%= evento.getIdEvento() %>">
                                        <input type="hidden" name="idUsuario" value="<%= usuario.getIdUsuario() %>">
                                        <button type="submit" class="btn <%= botonClase %> btn-sm">
                                            <i class="fas fa-user-plus me-1"></i><%= botonTexto %>
                                        </button>
                                    </form>
                                <% } else { %>
                                    <!-- Botón deshabilitado para eventos llenos, ya inscritos o con conflictos -->
                                    <button class="btn <%= botonClase %> btn-sm" disabled>
                                        <i class="fas 
                                            <% if (yaInscrito) { %>
                                                fa-check-circle
                                            <% } else { %>
                                                fa-ban
                                            <% } %> me-1"></i><%= botonTexto %>
                                    </button>
                                <% } %>
                            </div>
                        </div>
                    </div>
                </div>
            <% } 
            } %>
        </div>
    </div>

    <!-- Modal para subeventos -->
    <div class="modal fade" id="modalSubeventos" tabindex="-1">
        <div class="modal-dialog modal-lg">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="modalSubeventosTitle">Subeventos Disponibles</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body" id="contenidoSubeventos">
                    <!-- Los subeventos se cargarán aquí via AJAX -->
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cerrar</button>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Función para ver subeventos de un evento compuesto
        function verSubeventos(idEventoPadre, nombreEvento) {
            document.getElementById('modalSubeventosTitle').textContent = 'Subeventos - ' + nombreEvento;
            document.getElementById('contenidoSubeventos').innerHTML = `
                <div class="text-center py-4">
                    <div class="spinner-border text-primary" role="status">
                        <span class="visually-hidden">Cargando subeventos...</span>
                    </div>
                    <p class="mt-2">Cargando subeventos disponibles...</p>
                </div>
            `;
            
            const modal = new bootstrap.Modal(document.getElementById('modalSubeventos'));
            modal.show();
            
            // Cargar subeventos via AJAX
            fetch('../SrvEventos?action=obtenerSubeventos&idEventoPadre=' + idEventoPadre + '&idUsuario=<%= usuario.getIdUsuario() %>')
                .then(response => {
                    if (!response.ok) {
                        throw new Error('Error al cargar subeventos');
                    }
                    return response.text();
                })
                .then(html => {
                    document.getElementById('contenidoSubeventos').innerHTML = html;
                })
                .catch(error => {
                    console.error('Error:', error);
                    document.getElementById('contenidoSubeventos').innerHTML = `
                        <div class="alert alert-danger">
                            <i class="fas fa-exclamation-triangle me-2"></i>
                            Error al cargar los subeventos: ${error.message}
                        </div>
                    `;
                });
        }

        // Filtrado de eventos desde la lista
        function filtrarEventos() {
            const buscar = document.getElementById('buscarEvento').value.toLowerCase();
            const tipo = document.getElementById('filtroTipo').value;
            
            const eventos = document.querySelectorAll('.evento-item');
            let eventosVisibles = 0;
            
            eventos.forEach(evento => {
                const nombre = evento.getAttribute('data-nombre');
                const eventoTipo = evento.getAttribute('data-tipo');
                const fecha = evento.getAttribute('data-fecha');
                const ponente = evento.getAttribute('data-ponente');
                const hora = evento.getAttribute('data-hora');
                const esCompuesto = evento.getAttribute('data-compuesto') === 'true';
                
                // Determinar tipo para filtro
                let tipoEvento = eventoTipo;
                if (esCompuesto && tipo === 'compuesto') {
                    tipoEvento = 'compuesto';
                }
                
                // Buscar en múltiples campos
                const coincideBusqueda = buscar === '' || 
                    nombre.includes(buscar) || 
                    eventoTipo.includes(buscar) ||
                    fecha.includes(buscar) ||
                    ponente.includes(buscar) ||
                    hora.includes(buscar);
                
                const coincideTipo = tipo === '' || 
                    (tipo === 'compuesto' && esCompuesto) ||
                    (tipo !== 'compuesto' && !esCompuesto && eventoTipo === tipo);
                
                if (coincideBusqueda && coincideTipo) {
                    evento.classList.remove('hidden');
                    eventosVisibles++;
                } else {
                    evento.classList.add('hidden');
                }
            });
            
            // Actualizar contador
            document.getElementById('contadorEventos').textContent = eventosVisibles;
            
            // Mostrar mensaje si no hay resultados
            if (eventosVisibles === 0 && eventos.length > 0) {
                if (!document.getElementById('sinResultados')) {
                    const sinResultados = document.createElement('div');
                    sinResultados.id = 'sinResultados';
                    sinResultados.className = 'col-12';
                    sinResultados.innerHTML = `
                        <div class="card text-center py-5">
                            <div class="card-body">
                                <i class="fas fa-search fa-3x text-muted mb-3"></i>
                                <h4 class="text-muted">No se encontraron eventos</h4>
                                <p class="text-muted">Intenta con otros términos de búsqueda.</p>
                                <button class="btn btn-primary mt-2" onclick="limpiarFiltros()">
                                    <i class="fas fa-refresh me-1"></i>Mostrar todos los eventos
                                </button>
                            </div>
                        </div>
                    `;
                    document.getElementById('listaEventos').appendChild(sinResultados);
                }
            } else {
                const sinResultados = document.getElementById('sinResultados');
                if (sinResultados) {
                    sinResultados.remove();
                }
            }
        }
        
        // Limpiar filtros
        function limpiarFiltros() {
            document.getElementById('buscarEvento').value = '';
            document.getElementById('filtroTipo').value = '';
            filtrarEventos();
        }
        
        // Confirmación antes de inscribirse
        document.addEventListener('DOMContentLoaded', function() {
            const forms = document.querySelectorAll('form[action*="SrvInscripcion"]');
            forms.forEach(form => {
                form.addEventListener('submit', function(e) {
                    const idEvento = this.querySelector('input[name="idEvento"]').value;
                    const eventoNombre = this.closest('.evento-item').querySelector('.card-header h6').textContent;
                    
                    if (!confirm(`¿Estás seguro de que quieres inscribirte en el evento:\n"${eventoNombre}"?`)) {
                        e.preventDefault();
                    } else {
                        // Mostrar mensaje de carga
                        const btn = this.querySelector('button[type="submit"]');
                        btn.innerHTML = '<i class="fas fa-spinner fa-spin me-1"></i>Inscribiendo...';
                        btn.disabled = true;
                    }
                });
            });
            
            // Inicializar filtros
            filtrarEventos();
        });
        
        // Event listeners para filtros
        document.getElementById('buscarEvento').addEventListener('input', filtrarEventos);
        document.getElementById('filtroTipo').addEventListener('change', filtrarEventos);
        
        // Búsqueda en tiempo real con debounce
        let searchTimeout;
        document.getElementById('buscarEvento').addEventListener('input', function() {
            clearTimeout(searchTimeout);
            searchTimeout = setTimeout(filtrarEventos, 300);
        });
        
        // Auto-ocultar mensajes después de 5 segundos
        setTimeout(() => {
            const alerts = document.querySelectorAll('.alert');
            alerts.forEach(alert => {
                const bsAlert = new bootstrap.Alert(alert);
                bsAlert.close();
            });
        }, 8000);
        
        // Mostrar mensaje de bienvenida si no hay mensajes específicos
        document.addEventListener('DOMContentLoaded', function() {
            <% if (mensaje == null && error == null) { %>
                const hasSeenWelcome = sessionStorage.getItem('hasSeenEventsWelcome');
                if (!hasSeenWelcome) {
                    const welcomeAlert = document.createElement('div');
                    welcomeAlert.className = 'alert alert-info alert-dismissible fade show';
                    welcomeAlert.innerHTML = `
                        <div class="d-flex align-items-center">
                            <i class="fas fa-info-circle fa-lg me-3"></i>
                            <div>
                                <h5 class="alert-heading mb-1">¡Bienvenido a los Eventos!</h5>
                                <p class="mb-0">Aquí puedes ver todos los eventos <strong>publicados y pendientes</strong> a partir de hoy. Los eventos compuestos requieren que elijas un subevento específico.</p>
                            </div>
                        </div>
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    `;
                    document.querySelector('.container').insertBefore(welcomeAlert, document.querySelector('.alert'));
                    sessionStorage.setItem('hasSeenEventsWelcome', 'true');
                    
                    setTimeout(() => {
                        const bsAlert = new bootstrap.Alert(welcomeAlert);
                        bsAlert.close();
                    }, 5000);
                }
            <% } %>
        });

        // Función para mostrar tooltips en los botones de detalles
        document.addEventListener('DOMContentLoaded', function() {
            const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
            const tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
                return new bootstrap.Tooltip(tooltipTriggerEl);
            });
        });
    </script>
</body>
</html>