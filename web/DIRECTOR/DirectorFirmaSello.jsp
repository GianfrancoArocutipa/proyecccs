<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Modelo.ClsUsuario, DAO.ClsEventoDAO, Modelo.ClsEventos, java.util.List"%>
<%
    HttpSession misesion = request.getSession();
    ClsUsuario usuario = (ClsUsuario) misesion.getAttribute("usuario");
    
    if (usuario == null || !"DIRECTOR".equals(usuario.getRol())) {
        response.sendRedirect("../Login.jsp");
        return;
    }

    List<ClsEventos> eventosPendientes = ClsEventoDAO.MtdObtenerEventosPendientesFirmaDirector();
%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Firma y Sello - Director</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        :root {
            --primary: #00b4d8;
            --secondary: #0077b6;
            --dark: #1d3557;
        }
        
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            font-family: 'Poppins', sans-serif;
        }
        
        .main-container {
            background: rgba(255, 255, 255, 0.95);
            border-radius: 20px;
            box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
            backdrop-filter: blur(10px);
            margin: 2rem auto;
            padding: 2rem;
        }
        
        .header-card {
            background: linear-gradient(135deg, var(--primary), var(--secondary));
            color: white;
            border-radius: 15px;
            padding: 2rem;
            margin-bottom: 2rem;
            text-align: center;
        }
        
        .evento-card {
            border: none;
            border-radius: 15px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
            margin-bottom: 1.5rem;
            transition: all 0.3s ease;
            border-left: 4px solid var(--primary);
        }
        
        .evento-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
        }
        
        .btn-firmar {
            background: linear-gradient(135deg, #28a745, #20c997);
            border: none;
            border-radius: 25px;
            padding: 0.5rem 1.5rem;
            font-weight: 600;
            transition: all 0.3s ease;
        }
        
        .btn-firmar:hover {
            transform: scale(1.05);
            box-shadow: 0 5px 15px rgba(40, 167, 69, 0.4);
        }
        
        .badge-pendiente {
            background: linear-gradient(135deg, #ff6b6b, #ee5a24);
            color: white;
            padding: 0.5rem 1rem;
            border-radius: 20px;
            font-size: 0.8rem;
        }
        
        .icon-circle {
            width: 60px;
            height: 60px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 1rem;
        }
        
        .bg-primary-light {
            background: rgba(0, 180, 216, 0.1);
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="main-container">
            <!-- Header -->
            <div class="header-card">
                <div class="row align-items-center">
                    <div class="col-md-8">
                        <h2><i class="fas fa-signature me-2"></i>Sistema de Firma y Sello</h2>
                        <p class="mb-0">Panel del Director - Eventos pendientes de firma</p>
                    </div>
                    <div class="col-md-4 text-end">
                        <div class="bg-white rounded-pill px-3 py-2 d-inline-block">
                            <i class="fas fa-user-tie text-primary me-2"></i>
                            <strong><%= usuario.getUsuario() %></strong>
                            <span class="badge bg-primary ms-2">DIRECTOR</span>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Estadísticas -->
            <div class="row mb-4">
                <div class="col-md-3">
                    <div class="card bg-primary-light border-0">
                        <div class="card-body text-center">
                            <div class="icon-circle bg-primary text-white">
                                <i class="fas fa-file-contract"></i>
                            </div>
                            <h4 class="text-primary"><%= eventosPendientes.size() %></h4>
                            <p class="mb-0 text-muted">Eventos Pendientes</p>
                        </div>
                    </div>
                </div>
                <div class="col-md-9">
                    <div class="card border-0 bg-light">
                        <div class="card-body">
                            <h5 class="card-title"><i class="fas fa-info-circle text-primary me-2"></i>Instrucciones</h5>
                            <p class="mb-0">Revise los eventos pendientes de firma. Cada evento requiere su firma digital como Director antes de proceder con su ejecución.</p>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Lista de Eventos Pendientes -->
            <div class="row">
                <div class="col-12">
                    <h4 class="mb-4">
                        <i class="fas fa-list-alt me-2"></i>
                        Eventos Pendientes de Firma
                        <span class="badge bg-primary rounded-pill"><%= eventosPendientes.size() %></span>
                    </h4>
                    
                    <% if (eventosPendientes.isEmpty()) { %>
                        <div class="text-center py-5">
                            <i class="fas fa-check-circle fa-3x text-success mb-3"></i>
                            <h4 class="text-success">¡No hay eventos pendientes!</h4>
                            <p class="text-muted">Todos los eventos han sido firmados correctamente.</p>
                        </div>
                    <% } else { %>
                        <% for (ClsEventos evento : eventosPendientes) { %>
                        <div class="card evento-card">
                            <div class="card-body">
                                <div class="row align-items-center">
                                    <div class="col-md-8">
                                        <h5 class="card-title text-primary">
                                            <i class="fas fa-calendar-check me-2"></i>
                                            <%= evento.getNombre() %>
                                        </h5>
                                        <p class="text-muted mb-2">
                                            <i class="fas fa-tag me-2"></i><strong>Tipo:</strong> <%= evento.getTipoEvento() %>
                                        </p>
                                        <p class="text-muted mb-2">
                                            <i class="fas fa-user-tie me-2"></i><strong>Ponente:</strong> 
                                            <%= evento.getPonente() != null ? evento.getPonente() : "Por definir" %>
                                        </p>
                                        <p class="text-muted mb-2">
                                            <i class="fas fa-map-marker-alt me-2"></i><strong>Lugar:</strong> 
                                            <%= evento.getLugar() != null ? evento.getLugar() : "Por definir" %>
                                        </p>
                                        <div class="row text-muted">
                                            <div class="col-sm-6">
                                                <small><i class="fas fa-play-circle me-1"></i> Inicio: <%= evento.getDuracionTexto() %></small>
                                            </div>
                                            <% if (evento.getHoraInicio() != null) { %>
                                            <div class="col-sm-6">
                                                <small><i class="fas fa-clock me-1"></i> Hora: <%= evento.getHorarioCompleto() %></small>
                                            </div>
                                            <% } %>
                                        </div>
                                        <% if (evento.getPresupuesto() != null && evento.getPresupuesto() > 0) { %>
                                        <p class="text-success mb-0 mt-2">
                                            <i class="fas fa-money-bill-wave me-2"></i>
                                            <strong>Presupuesto:</strong> <%= evento.getPresupuestoFormateado() %>
                                        </p>
                                        <% } %>
                                    </div>
                                    <div class="col-md-4 text-center">
                                        <span class="badge-pendiente mb-3">
                                            <i class="fas fa-clock me-1"></i>PENDIENTE DE FIRMA
                                        </span>
                                        <br>
                                        <button class="btn btn-firmar" 
                                                onclick="firmarEvento(<%= evento.getIdEvento() %>, '<%= evento.getNombre().replace("'", "\\'") %>')">
                                            <i class="fas fa-pen-fancy me-2"></i>FIRMAR EVENTO
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <% } %>
                    <% } %>
                </div>
            </div>
        </div>
    </div>

    <!-- Modal de Confirmación -->
    <div class="modal fade" id="modalFirma" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header bg-primary text-white">
                    <h5 class="modal-title">
                        <i class="fas fa-signature me-2"></i>Confirmar Firma Digital
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <p>¿Está seguro que desea firmar digitalmente el evento?</p>
                    <div class="alert alert-info">
                        <i class="fas fa-info-circle me-2"></i>
                        <strong>Evento:</strong> <span id="nombreEventoModal"></span>
                    </div>
                    <p class="text-muted small">
                        <i class="fas fa-shield-alt me-1"></i>
                        Esta acción registrará su firma digital y no podrá ser revertida.
                    </p>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                        <i class="fas fa-times me-2"></i>Cancelar
                    </button>
                    <button type="button" class="btn btn-success" id="btnConfirmarFirma">
                        <i class="fas fa-pen-fancy me-2"></i>Confirmar Firma
                    </button>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        let eventoIdFirma = null;
        
        function firmarEvento(idEvento, nombreEvento) {
            eventoIdFirma = idEvento;
            document.getElementById('nombreEventoModal').textContent = nombreEvento;
            const modal = new bootstrap.Modal(document.getElementById('modalFirma'));
            modal.show();
        }
        
        document.getElementById('btnConfirmarFirma').addEventListener('click', function() {
            if (eventoIdFirma) {
                // Mostrar loading
                const btn = this;
                const originalText = btn.innerHTML;
                btn.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>Firmando...';
                btn.disabled = true;
                
                // Enviar solicitud de firma
                fetch('../srvFirma?action=firmar&idEvento=' + eventoIdFirma + '&tipo=DIRECTOR')
                    .then(response => response.json())
                    .then(data => {
                        if (data.success) {
                            // Cerrar modal y recargar página
                            bootstrap.Modal.getInstance(document.getElementById('modalFirma')).hide();
                            setTimeout(() => {
                                location.reload();
                            }, 1000);
                        } else {
                            alert('Error al firmar el evento: ' + data.message);
                            btn.innerHTML = originalText;
                            btn.disabled = false;
                        }
                    })
                    .catch(error => {
                        console.error('Error:', error);
                        alert('Error al procesar la firma');
                        btn.innerHTML = originalText;
                        btn.disabled = false;
                    });
            }
        });
    </script>
</body>
</html>