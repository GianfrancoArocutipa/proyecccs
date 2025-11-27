<%-- 
    Document   : MisCertificados
    Created on : [Fecha]
    Author     : USUARIO
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="DAO.ClsVerificacionDAO" %>
<%@ page import="Modelo.ClsVerificacion" %>
<%@ page import="java.util.List" %>
<%@ page import="java.sql.SQLException" %>
<%@ page import="java.util.Map" %>

<%
    Integer idUsuario = (Integer) session.getAttribute("idUsuario");
    System.out.println("DEBUG: idUsuario = " + idUsuario);
    
    List<ClsVerificacion> verificaciones = null;
    ClsVerificacionDAO dao = null;
    
    if (idUsuario != null) {
        try {
            dao = new ClsVerificacionDAO();
            verificaciones = dao.obtenerVerificacionesPorUsuarioEventosFinalizados(idUsuario);
            System.out.println("DEBUG: Verificaciones obtenidas: " + (verificaciones != null ? verificaciones.size() : "null"));
        } catch (Exception e) {
            System.err.println("DEBUG: Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mis Certificados</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <style>
        .certificado-card {
            border-left: 4px solid #198754;
            transition: transform 0.2s;
            margin-bottom: 20px;
        }
        .certificado-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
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
        .codigo-verificacion {
            background: #f8f9fa;
            border: 2px dashed #dee2e6;
            border-radius: 8px;
            padding: 10px;
            text-align: center;
            font-family: 'Courier New', monospace;
            font-size: 1.1rem;
            font-weight: bold;
            color: #198754;
        }
        .badge-certificado {
            background: linear-gradient(135deg, #198754, #20c997);
        }
        .header-gradient {
            background: linear-gradient(135deg, #198754, #20c997);
            color: white;
            padding: 2rem 0;
            margin-bottom: 2rem;
            border-radius: 0 0 20px 20px;
        }
        .nav-buttons {
            margin-bottom: 30px;
        }
        .evento-nombre {
            font-weight: 600;
            color: #2c3e50;
            font-size: 1.1rem;
            line-height: 1.4;
        }
        .evento-tipo {
            font-size: 0.9rem;
            color: #6c757d;
        }
    </style>
</head>
<body>
    <!-- Header con gradiente -->
    <div class="header-gradient">
        <div class="container">
            <div class="row align-items-center">
                <div class="col-md-8">
                    <h1 class="display-5 fw-bold">
                        <i class="fas fa-award me-3"></i>Mis Certificados
                    </h1>
                    <p class="lead mb-0">Descarga tus certificados de asistencia verificada</p>
                </div>
                <div class="col-md-4 text-end">
                    <span class="badge bg-light text-success fs-6 p-3">
                        <i class="fas fa-certificate me-2"></i>
                        <%= verificaciones != null ? verificaciones.size() : 0 %> certificados
                    </span>
                </div>
            </div>
        </div>
    </div>

    <div class="container">
        <!-- Botones de Navegación -->
        <div class="row nav-buttons">
            <div class="col-12">
                <div class="d-flex gap-2 flex-wrap">
                    <a href="MisEventos.jsp" class="btn btn-primary btn-lg">
                        <i class="fas fa-calendar-check me-2"></i>Ver Mis Eventos
                    </a>
                    <a href="Eventos.jsp" class="btn btn-outline-primary btn-lg">
                        <i class="fas fa-calendar-plus me-2"></i>Explorar Eventos
                    </a>
                    <a href="AsistEventos.jsp" class="btn btn-outline-success btn-lg">
                        <i class="fas fa-home me-2"></i>Inicio
                    </a>
                </div>
            </div>
        </div>

        <!-- Contenido Principal -->
        <%
            if (idUsuario == null) {
        %>
        <div class="row">
            <div class="col-12">
                <div class="alert alert-warning text-center py-4">
                    <i class="fas fa-exclamation-triangle fa-2x mb-3"></i>
                    <h3>No estás autenticado</h3>
                    <p class="mb-3">Para ver tus certificados, necesitas iniciar sesión.</p>
                    <a href="login.jsp" class="btn btn-warning btn-lg">
                        <i class="fas fa-sign-in-alt me-2"></i>Iniciar Sesión
                    </a>
                </div>
            </div>
        </div>
        <%
            } else if (verificaciones == null) {
        %>
        <div class="row">
            <div class="col-12">
                <div class="alert alert-danger text-center py-4">
                    <i class="fas fa-exclamation-circle fa-2x mb-3"></i>
                    <h3>Error al cargar certificados</h3>
                    <p class="mb-0">Ha ocurrido un error al cargar tus certificados. Por favor, intenta más tarde.</p>
                </div>
            </div>
        </div>
        <%
            } else if (verificaciones.isEmpty()) {
        %>
        <div class="row">
            <div class="col-12">
                <div class="empty-state">
                    <i class="fas fa-award"></i>
                    <h3>No tienes certificados disponibles</h3>
                    <p class="mb-4">Los certificados estarán disponibles cuando:</p>
                    <div class="alert alert-info text-start">
                        <i class="fas fa-info-circle me-2"></i>
                        <strong>Requisitos para certificados:</strong><br>
                        1. Estés inscrito en un evento<br>
                        2. Tu asistencia haya sido verificada<br>
                        3. El evento tenga estado "Finalizado"<br>
                        4. El evento NO sea de pago<br>
                        5. Tu verificación esté activa
                    </div>
                    <div class="mt-4">
                        <p class="text-muted">
                            <i class="fas fa-lightbulb me-2"></i>
                            <strong>Nota:</strong> Solo se muestran certificados de eventos finalizados gratuitos donde tu asistencia fue verificada y está activa.
                        </p>
                    </div>
                    <div class="d-flex justify-content-center gap-3 mt-4 flex-wrap">
                        <a href="MisEventos.jsp" class="btn btn-primary btn-lg">
                            <i class="fas fa-calendar-check me-2"></i>Ver Mis Eventos
                        </a>
                        <a href="index.jsp" class="btn btn-success btn-lg">
                            <i class="fas fa-calendar-plus me-2"></i>Explorar Eventos
                        </a>
                    </div>
                </div>
            </div>
        </div>
        <%
            } else {
        %>
        <div class="row">
            <%
                for (ClsVerificacion v : verificaciones) {
                    // Obtener información del evento para esta verificación
                    Map<String, Object> eventoInfo = null;
                    String nombreEvento = "Evento no disponible";
                    String tipoEvento = "No especificado";
                    
                    if (dao != null) {
                        try {
                            eventoInfo = dao.obtenerInformacionEventoPorVerificacion(v.getIdVerificacion());
                            if (eventoInfo != null) {
                                nombreEvento = (String) eventoInfo.get("nombre_evento");
                                tipoEvento = (String) eventoInfo.get("tipo_evento");
                                if (nombreEvento == null) nombreEvento = "Evento no disponible";
                                if (tipoEvento == null) tipoEvento = "No especificado";
                            }
                        } catch (Exception e) {
                            System.err.println("❌ Error al obtener info del evento: " + e.getMessage());
                        }
                    }
            %>
            <div class="col-lg-6 col-xl-4 mb-4">
                <div class="card h-100 shadow-sm certificado-card">
                    <div class="card-header bg-light">
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="badge badge-certificado text-white">
                                <i class="fas fa-award me-1"></i>Certificado
                            </span>
                            <small class="text-muted">#<%= v.getIdVerificacion() %></small>
                        </div>
                    </div>
                    
                    <div class="card-body">
                        <!-- Icono central -->
                        <div class="text-center mb-3">
                            <i class="fas fa-certificate fa-3x text-success"></i>
                        </div>
                        
                        <!-- Información del Evento -->
                        <div class="text-center mb-4">
                            <div class="evento-nombre mb-2">
                                <%= nombreEvento %>
                            </div>
                            <div class="evento-tipo">
                                <i class="fas fa-tag me-1"></i><%= tipoEvento %>
                            </div>
                        </div>
                        
                        <!-- Información del certificado -->
                        <div class="certificado-info">
                            <!-- Código de verificación -->
                            <div class="mb-3">
                                <label class="form-label fw-bold text-muted small">
                                    <i class="fas fa-fingerprint me-1"></i>Código de Verificación:
                                </label>
                                <div class="codigo-verificacion">
                                    <%= v.getCodigoVerificacion() %>
                                </div>
                            </div>
                            
                            <!-- Fecha de verificación -->
                            <div class="mb-2">
                                <i class="fas fa-calendar-check me-2 text-muted"></i>
                                <strong class="text-muted">Fecha de verificación:</strong><br>
                                <span class="ms-4">
                                    <%= v.getFechaVerificacion() != null ? 
                                        v.getFechaVerificacion().toLocalDate() + " " + 
                                        v.getFechaVerificacion().toLocalTime() : 
                                        "No verificada" %>
                                </span>
                            </div>
                            
                            <!-- Verificador -->
                            <div class="mb-2">
                                <i class="fas fa-user-check me-2 text-muted"></i>
                                <strong class="text-muted">Verificador ID:</strong>
                                <span class="ms-1"><%= v.getVerificadorId() %></span>
                            </div>
                            
                            <!-- Inscripción -->
                            <div class="mb-2">
                                <i class="fas fa-id-card me-2 text-muted"></i>
                                <strong class="text-muted">Inscripción ID:</strong>
                                <span class="ms-1">#<%= v.getIdInscripcion() %></span>
                            </div>
                        </div>
                    </div>
                    
                    <!-- Botones de acción -->
                    <div class="card-footer bg-white border-0 pt-0">
                        <div class="d-grid gap-2">
                            <!-- Descargar PDF -->
                            <form action="${pageContext.request.contextPath}/SrvDescargarCertificados" method="post" class="d-grid">
                                <input type="hidden" name="idVerificacion" value="<%= v.getIdVerificacion() %>">
                                <button type="submit" class="btn btn-success btn-lg">
                                    <i class="fas fa-download me-2"></i>Descargar PDF
                                </button>
                            </form>
                            
                            <!-- Ver código -->
                            <button type="button" class="btn btn-outline-primary" 
                                    onclick="mostrarCodigo('<%= v.getCodigoVerificacion() %>')">
                                <i class="fas fa-search me-2"></i>Ver Código
                            </button>
                        </div>
                    </div>
                </div>
            </div>
            <%
                }
            %>
        </div>
        <%
            }
        %>
    </div>

    <!-- Modal para ver código -->
    <div class="modal fade" id="codigoModal" tabindex="-1">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">
                        <i class="fas fa-search me-2"></i>Código de Verificación
                    </h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body text-center">
                    <div class="codigo-verificacion mb-4" style="font-size: 1.3rem;">
                        <span id="codigoTexto"></span>
                    </div>
                    <p class="text-muted mb-3">
                        <i class="fas fa-info-circle me-2"></i>
                        Este código puede ser utilizado para verificar la autenticidad del certificado.
                    </p>
                </div>
                <div class="modal-footer justify-content-center">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                        <i class="fas fa-times me-2"></i>Cerrar
                    </button>
                    <button type="button" class="btn btn-primary" onclick="copiarCodigo()">
                        <i class="fas fa-copy me-2"></i>Copiar Código
                    </button>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Función para mostrar código en modal
        function mostrarCodigo(codigo) {
            document.getElementById('codigoTexto').textContent = codigo;
            const modal = new bootstrap.Modal(document.getElementById('codigoModal'));
            modal.show();
        }

        // Función para copiar código al portapapeles
        function copiarCodigo() {
            const codigo = document.getElementById('codigoTexto').textContent;
            if (navigator.clipboard && navigator.clipboard.writeText) {
                navigator.clipboard.writeText(codigo).then(() => {
                    alert('✅ Código copiado al portapapeles');
                }).catch(err => {
                    console.error('Error al copiar: ', err);
                    copiarFallback(codigo);
                });
            } else {
                copiarFallback(codigo);
            }
        }

        // Fallback para copiar
        function copiarFallback(text) {
            const textArea = document.createElement('textarea');
            textArea.value = text;
            document.body.appendChild(textArea);
            textArea.select();
            try {
                document.execCommand('copy');
                alert('✅ Código copiado al portapapeles');
            } catch (err) {
                console.error('Error al copiar: ', err);
                alert('❌ Error al copiar el código');
            }
            document.body.removeChild(textArea);
        }

        // Efectos visuales adicionales
        document.addEventListener('DOMContentLoaded', function() {
            // Agregar animación suave a las tarjetas
            const cards = document.querySelectorAll('.certificado-card');
            cards.forEach((card, index) => {
                card.style.opacity = '0';
                card.style.transform = 'translateY(20px)';
                
                setTimeout(() => {
                    card.style.transition = 'all 0.5s ease';
                    card.style.opacity = '1';
                    card.style.transform = 'translateY(0)';
                }, index * 100);
            });
        });
    </script>

    <!-- Footer -->
    <footer class="bg-light mt-5 py-4">
        <div class="container text-center">
            <p class="text-muted mb-0">
                <i class="fas fa-graduation-cap me-2"></i>
                Sistema de Certificados - Todos los derechos reservados
            </p>
        </div>
    </footer>
</body>
</html>