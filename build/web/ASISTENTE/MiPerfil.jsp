<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Modelo.ClsUsuario"%>
<%
    // Manejo seguro de sesión con try-catch
    HttpSession userSession = request.getSession(false);
    if (userSession == null) {
        response.sendRedirect("../Login.jsp");
        return;
    }
    
    Object usuarioObj = userSession.getAttribute("usuario");
    if (usuarioObj == null) {
        response.sendRedirect("../Login.jsp");
        return;
    }
    
    ClsUsuario usuario = (ClsUsuario) usuarioObj;
    
    // Valores por defecto con manejo seguro de null
    String nombreUsuario = "";
    String correoUsuario = "";
    String rolUsuario = "";
    int idUsuario = 0;
    int dni = 0;
    String nombresApellidos = "";
    String cicloAcademico = "";
    String facultad = "";
    String escuelaProfesional = "";
    
    try {
        nombreUsuario = usuario.getUsuario() != null ? usuario.getUsuario() : "";
        correoUsuario = usuario.getCorreo() != null ? usuario.getCorreo() : "";
        rolUsuario = usuario.getRol() != null ? usuario.getRol() : "";
        idUsuario = usuario.getIdUsuario();
        dni = usuario.getDni();
        nombresApellidos = usuario.getNombresApellidos() != null ? usuario.getNombresApellidos() : "";
        cicloAcademico = usuario.getCicloAcademico() != null ? usuario.getCicloAcademico() : "";
        facultad = usuario.getFacultad() != null ? usuario.getFacultad() : "";
        escuelaProfesional = usuario.getEscuelaProfesional() != null ? usuario.getEscuelaProfesional() : "";
    } catch (Exception e) {
        System.out.println("Error en JSP MiPerfil: " + e.getMessage());
    }
    
    // Manejo seguro de mensajes
    String mensaje = "";
    String error = "";
    try {
        Object mensajeObj = request.getAttribute("mensaje");
        Object errorObj = request.getAttribute("error");
        mensaje = mensajeObj != null ? mensajeObj.toString() : "";
        error = errorObj != null ? errorObj.toString() : "";
    } catch (Exception e) {
        System.out.println("Error obteniendo mensajes: " + e.getMessage());
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Mi Perfil</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        :root {
            --azul-metalico: #2c3e50;
            --dorado: #d4af37;
            --dorado-hover: #b8941f;
            --gris-claro: #f8f9fa;
            --gris-medio: #e9ecef;
            --gris-oscuro: #6c757d;
        }
        
        body {
            background-color: #f5f7fa;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        
        .profile-card {
            border-radius: 8px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            border: none;
            margin-bottom: 24px;
            background: white;
        }
        
        .card-header {
            background: var(--azul-metalico);
            color: white;
            border-radius: 8px 8px 0 0 !important;
            border: none;
            padding: 16px 20px;
            font-weight: 600;
        }
        
        .card-header-warning {
            background: var(--dorado);
            color: #000;
        }
        
        .card-body {
            padding: 24px;
        }
        
        .btn-primary {
            background: var(--azul-metalico);
            border: none;
            padding: 10px 20px;
            font-weight: 500;
            border-radius: 6px;
            transition: all 0.3s ease;
        }
        
        .btn-primary:hover {
            background: #1a252f;
            transform: translateY(-1px);
        }
        
        .btn-success {
            background: var(--dorado);
            border: none;
            color: #000;
            font-weight: 500;
            padding: 10px 16px;
            border-radius: 6px;
            transition: all 0.3s ease;
            height: 42px;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        
        .btn-success:hover {
            background: var(--dorado-hover);
            color: #000;
            transform: translateY(-1px);
        }
        
        .btn-warning {
            background: var(--dorado);
            border: none;
            color: #000;
            font-weight: 500;
            padding: 10px 20px;
            border-radius: 6px;
            transition: all 0.3s ease;
        }
        
        .btn-warning:hover {
            background: var(--dorado-hover);
            color: #000;
            transform: translateY(-1px);
        }
        
        .btn-outline-secondary {
            border: 1px solid var(--gris-oscuro);
            color: var(--gris-oscuro);
            padding: 10px 20px;
            border-radius: 6px;
            transition: all 0.3s ease;
        }
        
        .btn-outline-secondary:hover {
            background: var(--gris-oscuro);
            color: white;
            transform: translateY(-1px);
        }
        
        .dni-search-container {
            background: var(--gris-claro);
            padding: 20px;
            border-radius: 8px;
            margin-bottom: 20px;
            border: 1px solid var(--gris-medio);
        }
        
        .dni-search-row {
            display: flex;
            gap: 12px;
            align-items: flex-end;
        }
        
        .dni-search-input {
            flex: 1;
        }
        
        .dni-search-button {
            flex: 0 0 auto;
            margin-bottom: 8px;
        }
        
        .form-control {
            height: 42px;
        }
        
        .form-control:focus {
            border-color: var(--azul-metalico);
            box-shadow: 0 0 0 2px rgba(44, 62, 80, 0.1);
        }
        
        .form-control:read-only {
            background-color: var(--gris-claro);
            color: var(--gris-oscuro);
        }
        
        .form-label {
            font-weight: 600;
            color: var(--azul-metalico);
            margin-bottom: 6px;
            font-size: 0.9rem;
        }
        
        .form-text {
            color: var(--gris-oscuro);
            font-size: 0.8rem;
            margin-top: 4px;
        }
        
        .loading-spinner {
            display: inline-block;
            width: 14px;
            height: 14px;
            border: 2px solid #f3f3f3;
            border-top: 2px solid var(--azul-metalico);
            border-radius: 50%;
            animation: spin 1s linear infinite;
        }
        
        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }
        
        .password-toggle {
            cursor: pointer;
            transition: color 0.3s ease;
            background: white;
            border: 1px solid var(--gris-medio);
            border-left: none;
            height: 42px;
            display: flex;
            align-items: center;
            padding: 0 12px;
        }
        
        .password-toggle:hover {
            color: var(--azul-metalico);
        }
        
        .input-group-text {
            background: white;
            border: 1px solid var(--gris-medio);
            border-left: none;
            border-radius: 0 6px 6px 0;
        }
        
        .alert {
            border-radius: 6px;
            border: none;
        }
        
        .alert-info {
            background: #e3f2fd;
            color: var(--azul-metalico);
            border-left: 4px solid var(--azul-metalico);
        }
        
        .user-avatar {
            background: var(--azul-metalico);
            width: 80px;
            height: 80px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 16px;
        }
        
        .user-avatar i {
            font-size: 2rem;
            color: white;
        }
        
        .badge-primary {
            background: var(--azul-metalico);
            color: white;
            padding: 6px 12px;
            border-radius: 16px;
            font-weight: 500;
            font-size: 0.8rem;
        }
        
        .section-title {
            color: var(--azul-metalico);
            font-weight: 600;
            border-bottom: 2px solid var(--dorado);
            padding-bottom: 6px;
            margin-bottom: 16px;
            font-size: 1rem;
        }
        
        .back-btn {
            background: white;
            color: var(--azul-metalico);
            border: 1px solid var(--azul-metalico);
            border-radius: 6px;
            padding: 8px 16px;
            font-weight: 500;
            transition: all 0.3s ease;
        }
        
        .back-btn:hover {
            background: var(--azul-metalico);
            color: white;
            transform: translateY(-1px);
        }
        
        .input-group {
            align-items: stretch;
        }
        
        .input-group .form-control {
            height: 42px;
        }
    </style>
</head>
<body>
    <div class="container py-4">
        <!-- Header -->
        <div class="d-flex justify-content-between align-items-center mb-4">
            <div>
                <h1 class="h3" style="color: var(--azul-metalico);">
                    <i class="fas fa-user me-2"></i>Mi Perfil
                </h1>
                <p class="text-muted mb-0">Gestiona tu información personal</p>
            </div>
            <a href="AsistEventos.jsp" class="back-btn">
                <i class="fas fa-arrow-left me-2"></i>Volver al Panel
            </a>
        </div>

        <!-- Mensajes del servidor -->
        <% if (mensaje != null && !mensaje.isEmpty()) { %>
            <div class="alert alert-success alert-dismissible fade show mb-4" role="alert">
                <i class="fas fa-check-circle me-2"></i><%= mensaje %>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>
        
        <% if (error != null && !error.isEmpty()) { %>
            <div class="alert alert-danger alert-dismissible fade show mb-4" role="alert">
                <i class="fas fa-exclamation-triangle me-2"></i><%= error %>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>

        <!-- Container para mensajes dinámicos -->
        <div id="messageContainer"></div>

        <div class="row">
            <!-- Columna Izquierda - Información Personal y Cambio de Contraseña -->
            <div class="col-lg-8">
                <!-- Información Personal -->
                <div class="profile-card mb-4">
                    <div class="card-header">
                        <h5 class="mb-0"><i class="fas fa-user me-2"></i>Información Personal</h5>
                    </div>
                    <div class="card-body">
                        <form action="../srvUsuario" method="POST" id="formPerfil">
                            <input type="hidden" name="action" value="actualizarPerfilCompleto">
                            <input type="hidden" name="idUsuario" value="<%= idUsuario %>">
                            
                            <!-- Sección de consulta DNI -->
                            <div class="dni-search-container">
                                <h6 class="section-title">Consulta de DNI</h6>
                                <div class="dni-search-row">
                                    <div class="dni-search-input">
                                        <label class="form-label">Número de DNI</label>
                                        <input type="text" class="form-control" id="dniConsulta" 
                                               placeholder="Ingrese 8 dígitos del DNI"
                                               maxlength="8" 
                                               value="<%= dni != 0 ? String.valueOf(dni) : "" %>">
                                        <div class="form-text">Ingrese solo números (8 dígitos)</div>
                                    </div>
                                    <div class="dni-search-button">
                                        <button type="button" id="btnBuscarDNI" class="btn btn-success" 
                                                <%= dni != 0 ? "" : "disabled" %>>
                                            Consultar
                                        </button>
                                    </div>
                                </div>
                            </div>

                            <!-- Campos del formulario -->
                            <div class="row mb-3">
                                <div class="col-md-6">
                                    <label class="form-label">Nombre de Usuario *</label>
                                    <input type="text" class="form-control" name="usuario" 
                                           value="<%= nombreUsuario %>" required>
                                    <div class="form-text">Este es tu nombre para iniciar sesión</div>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label">Correo Electrónico</label>
                                    <input type="email" class="form-control" name="correo" 
                                           value="<%= correoUsuario %>"
                                           placeholder="ejemplo@correo.com">
                                    <div class="form-text">Opcional - para recuperación de cuenta</div>
                                </div>
                            </div>
                            
                            <div class="row mb-3">
                                <div class="col-md-6">
                                    <label class="form-label">DNI *</label>
                                    <input type="text" class="form-control" name="dni" id="dni" 
                                           value="<%= dni != 0 ? String.valueOf(dni) : "" %>" 
                                           readonly required
                                           placeholder="Se completará automáticamente">
                                    <div class="form-text">DNI consultado automáticamente</div>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label">Nombres y Apellidos *</label>
                                    <input type="text" class="form-control" name="nombresApellidos" id="nombresApellidos" 
                                           value="<%= nombresApellidos %>" readonly required
                                           placeholder="Se completará automáticamente">
                                    <div class="form-text">Este campo se completa automáticamente</div>
                                </div>
                            </div>
                            
                            <div class="row mb-3">
                                <div class="col-md-4">
                                    <label class="form-label">Ciclo Académico</label>
                                    <input type="text" class="form-control" name="cicloAcademico" 
                                           value="<%= cicloAcademico %>"
                                           placeholder="Ej: X Ciclo">
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label">Facultad</label>
                                    <input type="text" class="form-control" name="facultad" 
                                           value="<%= facultad %>"
                                           placeholder="Ej: Ingeniería">
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label">Escuela Profesional</label>
                                    <input type="text" class="form-control" name="escuelaProfesional" 
                                           value="<%= escuelaProfesional %>"
                                           placeholder="Ej: Sistemas">
                                </div>
                            </div>
                            
                            <div class="row mb-4">
                                <div class="col-md-6">
                                    <label class="form-label">Rol</label>
                                    <input type="text" class="form-control" value="<%= rolUsuario %>" readonly>
                                    <div class="form-text">El rol no se puede modificar</div>
                                </div>
                            </div>
                            
                            <div class="mt-4">
                                <button type="submit" class="btn btn-primary me-2">
                                    <i class="fas fa-save me-2"></i>Guardar Cambios
                                </button>
                                <button type="button" id="btnLimpiar" class="btn btn-outline-secondary">
                                    <i class="fas fa-eraser me-2"></i>Limpiar
                                </button>
                            </div>
                        </form>
                    </div>
                </div>

                <!-- Cambio de Contraseña -->
                <div class="profile-card">
                    <div class="card-header card-header-warning">
                        <h5 class="mb-0"><i class="fas fa-lock me-2"></i>Cambiar Contraseña</h5>
                    </div>
                    <div class="card-body">
                        <form action="../srvUsuario" method="POST" id="formPassword">
                            <input type="hidden" name="action" value="cambiarPassword">
                            <input type="hidden" name="idUsuario" value="<%= idUsuario %>">
                            
                            <div class="row mb-3">
                                <div class="col-md-6">
                                    <label class="form-label">Contraseña Actual *</label>
                                    <div class="input-group">
                                        <input type="password" class="form-control" name="claveActual" id="claveActual" required>
                                        <span class="input-group-text password-toggle" onclick="togglePassword('claveActual')">
                                            <i class="fas fa-eye"></i>
                                        </span>
                                    </div>
                                    <div class="form-text">Ingresa tu contraseña actual</div>
                                </div>
                            </div>
                            
                            <div class="row mb-3">
                                <div class="col-md-6">
                                    <label class="form-label">Nueva Contraseña *</label>
                                    <div class="input-group">
                                        <input type="password" class="form-control" name="nuevaClave" id="nuevaClave" required 
                                               pattern=".{6,}" title="Mínimo 6 caracteres">
                                        <span class="input-group-text password-toggle" onclick="togglePassword('nuevaClave')">
                                            <i class="fas fa-eye"></i>
                                        </span>
                                    </div>
                                    <div class="form-text">Mínimo 6 caracteres</div>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label">Confirmar Contraseña *</label>
                                    <div class="input-group">
                                        <input type="password" class="form-control" name="confirmarClave" id="confirmarClave" required>
                                        <span class="input-group-text password-toggle" onclick="togglePassword('confirmarClave')">
                                            <i class="fas fa-eye"></i>
                                        </span>
                                    </div>
                                    <div class="form-text">Debe coincidir con la nueva contraseña</div>
                                </div>
                            </div>

                            <div class="alert alert-info mb-4">
                                <div class="d-flex">
                                    <i class="fas fa-info-circle me-3 mt-1"></i>
                                    <div>
                                        <h6 class="fw-bold mb-2">Recomendaciones de seguridad:</h6>
                                        <ul class="mb-0 ps-3 small">
                                            <li>Usa al menos 6 caracteres</li>
                                            <li>Combina letras, números y símbolos</li>
                                            <li>No uses contraseñas obvias o información personal</li>
                                            <li>Después del cambio, se cerrará tu sesión por seguridad</li>
                                        </ul>
                                    </div>
                                </div>
                            </div>
                            
                            <button type="submit" class="btn btn-warning">
                                <i class="fas fa-key me-2"></i>Cambiar Contraseña
                            </button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Panel Lateral -->
            <div class="col-lg-4">
                <!-- Información de Usuario -->
                <div class="profile-card">
                    <div class="card-body text-center">
                        <div class="user-avatar">
                            <i class="fas fa-user"></i>
                        </div>
                        <h5 class="fw-bold" style="color: var(--azul-metalico);"><%= nombreUsuario %></h5>
                        <span class="badge-primary"><%= rolUsuario %></span>
                        
                        <div class="mt-4 text-start">
                            <div class="mb-3">
                                <i class="fas fa-envelope text-muted me-2"></i>
                                <span class="text-muted"><%= !correoUsuario.isEmpty() ? correoUsuario : "Sin correo" %></span>
                            </div>
                            <% if (dni != 0) { %>
                            <div class="mb-3">
                                <i class="fas fa-id-card text-muted me-2"></i>
                                <span class="text-muted">DNI: <%= dni %></span>
                            </div>
                            <% } %>
                            <% if (!nombresApellidos.isEmpty()) { %>
                            <div class="mb-3">
                                <i class="fas fa-user text-muted me-2"></i>
                                <span class="text-muted"><%= nombresApellidos %></span>
                            </div>
                            <% } %>
                            <div class="mb-3">
                                <i class="fas fa-calendar text-muted me-2"></i>
                                <span class="text-muted">ID: <%= idUsuario %></span>
                            </div>
                        </div>
                    </div>
                </div>
                
                <!-- Información Académica (solo si hay datos) -->
                <% if (!cicloAcademico.isEmpty() || !facultad.isEmpty() || !escuelaProfesional.isEmpty()) { %>
                <div class="profile-card mt-4">
                    <div class="card-body">
                        <h6 class="section-title">Información Académica</h6>
                        <% if (!cicloAcademico.isEmpty()) { %>
                        <div class="mb-2">
                            <small class="text-muted">Ciclo:</small>
                            <div><%= cicloAcademico %></div>
                        </div>
                        <% } %>
                        <% if (!facultad.isEmpty()) { %>
                        <div class="mb-2">
                            <small class="text-muted">Facultad:</small>
                            <div><%= facultad %></div>
                        </div>
                        <% } %>
                        <% if (!escuelaProfesional.isEmpty()) { %>
                        <div class="mb-2">
                            <small class="text-muted">Escuela:</small>
                            <div><%= escuelaProfesional %></div>
                        </div>
                        <% } %>
                    </div>
                </div>
                <% } %>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Función para mostrar/ocultar contraseña
        function togglePassword(inputId) {
            const input = document.getElementById(inputId);
            const icon = input.parentNode.querySelector('i');
            
            if (input.type === 'password') {
                input.type = 'text';
                icon.classList.remove('fa-eye');
                icon.classList.add('fa-eye-slash');
            } else {
                input.type = 'password';
                icon.classList.remove('fa-eye-slash');
                icon.classList.add('fa-eye');
            }
        }

        // Función para mostrar mensajes
        function showMessage(message, type) {
            const container = document.getElementById('messageContainer');
            const alertClass = type === 'success' ? 'alert-success' : 
                             type === 'error' ? 'alert-danger' : 'alert-info';
            
            let iconClass = 'fa-info-circle';
            if (type === 'success') {
                iconClass = 'fa-check-circle';
            } else if (type === 'error') {
                iconClass = 'fa-exclamation-triangle';
            }
            
            container.innerHTML = 
                '<div class="alert ' + alertClass + ' alert-dismissible fade show mb-3">' +
                '    <i class="fas ' + iconClass + ' me-2"></i>' +
                '    ' + message +
                '    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>' +
                '</div>';
            
            setTimeout(function() {
                container.innerHTML = '';
            }, 5000);
        }

        // Sistema de consulta DNI
        document.addEventListener('DOMContentLoaded', function() {
            const dniConsulta = document.getElementById('dniConsulta');
            const btnBuscarDNI = document.getElementById('btnBuscarDNI');
            const dniInput = document.getElementById('dni');
            const nombresInput = document.getElementById('nombresApellidos');
            const btnLimpiar = document.getElementById('btnLimpiar');

            // Validar entrada de DNI (solo números)
            dniConsulta.addEventListener('input', function() {
                let value = this.value.replace(/\D/g, '');
                if (value.length > 8) {
                    value = value.slice(0, 8);
                }
                this.value = value;
                btnBuscarDNI.disabled = value.length !== 8;
            });

            // Consultar DNI
            btnBuscarDNI.addEventListener('click', function() {
                const dni = dniConsulta.value.trim();
                
                if (dni.length !== 8) {
                    showMessage('El DNI debe tener exactamente 8 dígitos', 'error');
                    return;
                }

                const originalText = btnBuscarDNI.innerHTML;
                btnBuscarDNI.innerHTML = '<span class="loading-spinner me-2"></span> Consultando...';
                btnBuscarDNI.disabled = true;
                dniConsulta.disabled = true;

                fetch('../srvReniec?action=consultarDocumento&documento=' + encodeURIComponent(dni))
                    .then(function(response) {
                        if (!response.ok) {
                            throw new Error('Error del servidor: ' + response.status);
                        }
                        return response.json();
                    })
                    .then(function(data) {
                        if (data.success) {
                            const nombres = data.nombresCompletos || 
                                          (data.nombres || '') + ' ' + (data.apellidoPaterno || '') + ' ' + (data.apellidoMaterno || '');
                            const nombresTrim = nombres.trim();
                            
                            if (nombresTrim && nombresTrim !== '') {
                                dniInput.value = dni;
                                nombresInput.value = nombresTrim;
                                showMessage('Datos encontrados: ' + nombresTrim, 'success');
                            } else {
                                throw new Error('No se encontraron datos para este DNI');
                            }
                        } else {
                            throw new Error(data.mensaje || 'Error en la consulta');
                        }
                    })
                    .catch(function(error) {
                        showMessage(error.message, 'error');
                        dniInput.value = '';
                        nombresInput.value = '';
                    })
                    .finally(function() {
                        btnBuscarDNI.innerHTML = '<i class="fas fa-search me-2"></i>Consultar';
                        btnBuscarDNI.disabled = false;
                        dniConsulta.disabled = false;
                        dniConsulta.focus();
                    });
            });

            // Consultar con Enter
            dniConsulta.addEventListener('keypress', function(e) {
                if (e.key === 'Enter' && this.value.length === 8) {
                    e.preventDefault();
                    btnBuscarDNI.click();
                }
            });

            // Limpiar formulario
            btnLimpiar.addEventListener('click', function() {
                dniConsulta.value = '';
                dniInput.value = '';
                nombresInput.value = '';
                btnBuscarDNI.disabled = true;
                showMessage('Formulario limpiado', 'info');
                dniConsulta.focus();
            });

            // Validar formulario de perfil
            document.getElementById('formPerfil').addEventListener('submit', function(e) {
                const dni = dniInput.value.trim();
                const nombres = nombresInput.value.trim();
                const usuario = document.querySelector('input[name="usuario"]').value.trim();
                
                if (dni.length !== 8) {
                    e.preventDefault();
                    showMessage('Debe consultar un DNI válido primero (8 dígitos)', 'error');
                    dniConsulta.focus();
                    return;
                }
                
                if (!nombres) {
                    e.preventDefault();
                    showMessage('Debe consultar los nombres completos primero', 'error');
                    return;
                }
                
                if (!usuario) {
                    e.preventDefault();
                    showMessage('El nombre de usuario es requerido', 'error');
                    return;
                }
                
                showMessage('Guardando cambios...', 'info');
            });

            // Validar formulario de contraseña
            document.getElementById('formPassword').addEventListener('submit', function(e) {
                const claveActual = document.getElementById('claveActual').value.trim();
                const nuevaClave = document.getElementById('nuevaClave').value.trim();
                const confirmarClave = document.getElementById('confirmarClave').value.trim();
                
                if (!claveActual) {
                    e.preventDefault();
                    showMessage('La contraseña actual es requerida', 'error');
                    document.getElementById('claveActual').focus();
                    return;
                }
                
                if (!nuevaClave) {
                    e.preventDefault();
                    showMessage('La nueva contraseña es requerida', 'error');
                    document.getElementById('nuevaClave').focus();
                    return;
                }
                
                if (nuevaClave.length < 6) {
                    e.preventDefault();
                    showMessage('La nueva contraseña debe tener al menos 6 caracteres', 'error');
                    document.getElementById('nuevaClave').focus();
                    return;
                }
                
                if (!confirmarClave) {
                    e.preventDefault();
                    showMessage('Debe confirmar la nueva contraseña', 'error');
                    document.getElementById('confirmarClave').focus();
                    return;
                }
                
                if (nuevaClave !== confirmarClave) {
                    e.preventDefault();
                    showMessage('Las contraseñas no coinciden', 'error');
                    document.getElementById('confirmarClave').focus();
                    return;
                }
                
                showMessage('Cambiando contraseña...', 'info');
            });

            // Inicializar estado del botón
            if (dniConsulta.value.length === 8) {
                btnBuscarDNI.disabled = false;
            }
        });
    </script>
</body>
</html>