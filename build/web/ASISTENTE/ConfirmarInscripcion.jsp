<%-- 
    Document   : ConfirmarInscripcion
    Created on : 13 oct. 2025, 2:29:19 p. m.
    Author     : USUARIO
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Modelo.ClsUsuario"%>
<%@page import="Modelo.ClsEventos"%>
<%
    HttpSession userSession = request.getSession(false);
    ClsUsuario usuario = (ClsUsuario) userSession.getAttribute("usuario");
    
    if (usuario == null) {
        response.sendRedirect("../Login.jsp");
        return;
    }
    
    // Obtener datos de la solicitud
    ClsEventos evento = (ClsEventos) request.getAttribute("evento");
    String codigoVerificacion = (String) request.getAttribute("codigoVerificacion");
    String mensajeError = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Confirmación de Inscripción</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #f0f8ff 0%, #e6f7ff 100%);
            min-height: 100vh;
            font-family: 'Poppins', sans-serif;
        }
        .confirmacion-card {
            border: none;
            border-radius: 20px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.1);
        }
        .codigo-verificacion {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 25px;
            border-radius: 15px;
            text-align: center;
            margin: 20px 0;
            border: 3px dashed rgba(255,255,255,0.3);
        }
        .btn-copiar {
            background: rgba(255,255,255,0.2);
            border: 2px solid rgba(255,255,255,0.5);
            color: white;
            transition: all 0.3s ease;
        }
        .btn-copiar:hover {
            background: rgba(255,255,255,0.3);
            transform: translateY(-2px);
        }
        .icono-exito {
            font-size: 4rem;
            color: #28a745;
            margin-bottom: 20px;
        }
    </style>
</head>
<body>
    <div class="container py-5">
        <div class="row justify-content-center">
            <div class="col-md-8 col-lg-6">
                
                <% if (mensajeError != null) { %>
                    <!-- Mensaje de Error -->
                    <div class="card confirmacion-card">
                        <div class="card-body text-center py-5">
                            <i class="fas fa-exclamation-triangle fa-4x text-danger mb-4"></i>
                            <h2 class="text-danger mb-3">Error en la Inscripción</h2>
                            <p class="lead"><%= mensajeError %></p>
                            <div class="mt-4">
                                <a href="<%= request.getContextPath() %>/ASISTENTE/Eventos.jsp" class="btn btn-primary me-2">
                                    <i class="fas fa-arrow-left me-1"></i>Volver a Eventos
                                </a>
                                <a href="<%= request.getContextPath() %>/ASISTENTE/AsistEventos.jsp" class="btn btn-outline-secondary">
                                    <i class="fas fa-home me-1"></i>Ir al Panel
                                </a>
                            </div>
                        </div>
                    </div>
                <% } else if (evento != null && codigoVerificacion != null) { %>
                    <!-- Confirmación Exitosa -->
                    <div class="card confirmacion-card">
                        <div class="card-body text-center py-5">
                            <!-- Icono de éxito -->
                            <div class="icono-exito">
                                <i class="fas fa-check-circle"></i>
                            </div>
                            
                            <!-- Título -->
                            <h2 class="text-success mb-3">¡Inscripción Exitosa!</h2>
                            
                            <!-- Información del Evento -->
                            <div class="card mb-4">
                                <div class="card-body text-start">
                                    <h5 class="card-title">Detalles del Evento</h5>
                                    <hr>
                                    <p class="mb-2"><strong>Evento:</strong> <%= evento.getNombre() %></p>
                                    <p class="mb-2"><strong>Fecha:</strong> <%= evento.getFechaInicio() %></p>
                                    <% if (evento.getHoraInicio() != null && evento.getHoraFin() != null) { %>
                                        <p class="mb-2"><strong>Horario:</strong> <%= evento.getHoraInicio() %> - <%= evento.getHoraFin() %></p>
                                    <% } %>
                                    <p class="mb-0"><strong>Tipo:</strong> <%= evento.getTipoEvento() %></p>
                                </div>
                            </div>
                            
                            <!-- Código de Verificación -->
                            <div class="codigo-verificacion">
                                <h4 class="mb-3">Código de Verificación</h4>
                                <div class="display-4 fw-bold mb-3" id="codigoTexto"><%= codigoVerificacion %></div>
                                <p class="mb-3">
                                    <i class="fas fa-info-circle me-1"></i>
                                    Guarde este código para verificar su asistencia el día del evento.
                                </p>
                                <button class="btn btn-copiar" onclick="copiarCodigo()">
                                    <i class="fas fa-copy me-1"></i>Copiar Código
                                </button>
                            </div>
                            
                            <!-- Instrucciones -->
                            <div class="alert alert-warning mt-4">
                                <h6><i class="fas fa-exclamation-triangle me-1"></i>Importante</h6>
                                <p class="mb-0 small">
                                    Presente este código al ingresar al evento. Es su comprobante de inscripción.
                                </p>
                            </div>
                            
                            <!-- Botones de acción -->
                            <div class="mt-4">
                                <button class="btn btn-success me-2" onclick="imprimirComprobante()">
                                    <i class="fas fa-print me-1"></i>Imprimir Comprobante
                                </button>
                                <a href="<%= request.getContextPath() %>/ASISTENTE/Eventos.jsp" class="btn btn-primary me-2">
                                    <i class="fas fa-calendar me-1"></i>Ver Más Eventos
                                </a>
                                <a href="<%= request.getContextPath() %>/SrvInscripcion?action=misEventos" class="btn btn-outline-primary">
                                    <i class="fas fa-clipboard-list me-1"></i>Mis Eventos
                                </a>
                            </div>
                        </div>
                    </div>
                <% } else { %>
                    <!-- Estado inesperado -->
                    <div class="card confirmacion-card">
                        <div class="card-body text-center py-5">
                            <i class="fas fa-question-circle fa-4x text-warning mb-4"></i>
                            <h2 class="text-warning mb-3">Estado Desconocido</h2>
                            <p class="lead">No se pudo procesar la información de inscripción.</p>
                            <div class="mt-4">
                                <a href="<%= request.getContextPath() %>/ASISTENTE/Eventos.jsp" class="btn btn-primary">
                                    <i class="fas fa-arrow-left me-1"></i>Volver a Eventos
                                </a>
                            </div>
                        </div>
                    </div>
                <% } %>
                
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Función para copiar el código al portapapeles
        function copiarCodigo() {
            const codigo = document.getElementById('codigoTexto').textContent;
            navigator.clipboard.writeText(codigo).then(function() {
                // Mostrar mensaje de éxito
                const btn = document.querySelector('.btn-copiar');
                const originalHTML = btn.innerHTML;
                btn.innerHTML = '<i class="fas fa-check me-1"></i>¡Copiado!';
                btn.classList.remove('btn-copiar');
                btn.classList.add('btn-success');
                
                setTimeout(() => {
                    btn.innerHTML = originalHTML;
                    btn.classList.remove('btn-success');
                    btn.classList.add('btn-copiar');
                }, 2000);
            }).catch(function(err) {
                alert('Error al copiar el código: ' + err);
            });
        }
        
        // Función para imprimir el comprobante
        function imprimirComprobante() {
            const ventana = window.open('', '_blank');
            const fechaEmision = new Date().toLocaleString();
            
            ventana.document.write(`
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Comprobante de Inscripción</title>
                    <style>
                        body { font-family: Arial, sans-serif; padding: 20px; }
                        .header { text-align: center; margin-bottom: 30px; }
                        .codigo { font-size: 24px; font-weight: bold; text-align: center; 
                                 background: #f8f9fa; padding: 15px; margin: 20px 0; 
                                 border: 2px dashed #ccc; }
                        .evento-info { margin: 20px 0; }
                        .footer { margin-top: 30px; font-size: 12px; color: #666; }
                    </style>
                </head>
                <body>
                    <div class="header">
                        <h2>Comprobante de Inscripción</h2>
                        <p><strong>Fecha de emisión:</strong> ${fechaEmision}</p>
                    </div>
                    <div class="evento-info">
                        <p><strong>Evento:</strong> <%= evento.getNombre() %></p>
                        <p><strong>Fecha:</strong> <%= evento.getFechaInicio() %></p>
                        <% if (evento.getHoraInicio() != null && evento.getHoraFin() != null) { %>
                            <p><strong>Horario:</strong> <%= evento.getHoraInicio() %> - <%= evento.getHoraFin() %></p>
                        <% } %>
                        <p><strong>Participante:</strong> <%= usuario.getUsuario() %></p>
                    </div>
                    <div class="codigo">
                        Código de Verificación: <%= codigoVerificacion %>
                    </div>
                    <div class="footer">
                        <p><strong>Instrucciones:</strong> Presente este código al ingresar al evento para verificar su asistencia.</p>
                        <p>Este es un comprobante generado automáticamente.</p>
                    </div>
                </body>
                </html>
            `);
            ventana.document.close();
            ventana.print();
        }
        
        // Auto-enfocar el botón de copiar al cargar la página
        document.addEventListener('DOMContentLoaded', function() {
            // Mostrar mensaje de bienvenida en consola (para debugging)
            console.log('Página de confirmación cargada correctamente');
        });
    </script>
</body>
</html>