<%-- 
    Document   : Registro
    Created on : 7 oct. 2025, 1:08:24 a. m.
    Author     : USUARIO
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    // Obtener mensajes de la sesión en lugar del request
    HttpSession userSession = request.getSession();
    String error = (String) userSession.getAttribute("error");
    String mensaje = (String) userSession.getAttribute("mensaje");
    String tipo = (String) userSession.getAttribute("tipo");
    String savedUsername = (String) userSession.getAttribute("username");
    String savedEmail = (String) userSession.getAttribute("email");
    String savedRol = (String) userSession.getAttribute("rol");
    
    // Limpiar los mensajes de la sesión después de mostrarlos
    if (error != null) {
        userSession.removeAttribute("error");
    }
    if (mensaje != null) {
        userSession.removeAttribute("mensaje");
        userSession.removeAttribute("tipo");
    }
    if (savedUsername != null) {
        userSession.removeAttribute("username");
    }
    if (savedEmail != null) {
        userSession.removeAttribute("email");
    }
    if (savedRol != null) {
        userSession.removeAttribute("rol");
    }
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Registro - Sistema de Eventos</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        :root {
            --primary: #00b4d8;
            --secondary: #0077b6;
            --asistente: #f39c12;
            --participante: #27ae60;
        }
        
        body {
            background: linear-gradient(135deg, #00b4d8, #0077b6);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            font-family: 'Poppins', sans-serif;
            margin: 0;
            padding: 20px;
        }
        
        .register-card {
            background: #fff;
            border-radius: 20px;
            padding: 2.5rem;
            box-shadow: 0 15px 35px rgba(0, 180, 216, 0.3);
            width: 100%;
            max-width: 500px;
        }
        
        .register-card h2 {
            margin-bottom: 1.5rem;
            font-weight: 600;
            color: #1d3557;
            text-align: center;
        }
        
        .btn-register {
            background: linear-gradient(135deg, var(--primary), var(--secondary));
            border: none;
            border-radius: 10px;
            padding: 0.75rem;
            font-weight: 600;
            transition: all 0.3s ease;
        }
        
        .btn-register:hover {
            transform: translateY(-2px);
            box-shadow: 0 8px 20px rgba(0, 180, 216, 0.4);
        }
        
        .is-invalid {
            border-color: #dc3545 !important;
        }
        
        .is-valid {
            border-color: #198754 !important;
        }
        
        .alert-auto-close {
            animation: fadeOut 5s forwards;
        }
        
        @keyframes fadeOut {
            0% { opacity: 1; }
            80% { opacity: 1; }
            100% { opacity: 0; display: none; }
        }
    </style>
</head>
<body>
    <div class="register-card">
        <h2>
            <i class="fas fa-user-plus me-2"></i>Crear Cuenta
        </h2>
        
        <!-- Mostrar mensajes -->
        <% if (error != null) { %>
            <div class="alert alert-danger alert-dismissible fade show">
                <i class="fas fa-exclamation-triangle me-2"></i>
                <%= error %>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>
        
        <% if (mensaje != null) { %>
            <div class="alert alert-success alert-dismissible fade show alert-auto-close">
                <i class="fas fa-check-circle me-2"></i>
                <%= mensaje %>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>
        
        <form action="SrvRegistro" method="POST" id="registroForm" novalidate>
            <!-- Nombre de Usuario -->
            <div class="mb-3">
                <label class="form-label">Usuario *</label>
                <div class="input-group">
                    <span class="input-group-text"><i class="fas fa-user"></i></span>
                    <input type="text" name="username" class="form-control" 
                           value="<%= savedUsername != null ? savedUsername : "" %>" required 
                           placeholder="Solo letras, números y _"
                           pattern="^[a-zA-Z0-9_]+$"
                           oninput="validarUsuario(this)">
                </div>
                <div class="invalid-feedback" id="usuarioError">
                    Solo se permiten letras, números y guiones bajos
                </div>
            </div>
            
            <!-- Correo Electrónico (Opcional) -->
            <div class="mb-3">
                <label class="form-label">Correo electrónico <small class="text-muted">(opcional)</small></label>
                <div class="input-group">
                    <span class="input-group-text"><i class="fas fa-envelope"></i></span>
                    <input type="email" name="email" class="form-control" 
                           value="<%= savedEmail != null ? savedEmail : "" %>" 
                           placeholder="ejemplo@correo.com"
                           oninput="validarEmail(this)">
                </div>
                <div class="invalid-feedback" id="emailError">
                    Formato de correo electrónico no válido
                </div>
            </div>
            
            <!-- Rol fijo como Participante -->
            <input type="hidden" name="rol" value="PARTICIPANTE">
            
            <!-- Contraseña -->
            <div class="mb-3">
                <label class="form-label">Contraseña *</label>
                <div class="input-group">
                    <span class="input-group-text"><i class="fas fa-lock"></i></span>
                    <input type="password" name="password" class="form-control" 
                           required minlength="6" 
                           placeholder="Mínimo 6 caracteres"
                           oninput="validarContraseña(this)">
                    <button type="button" class="btn btn-outline-secondary" onclick="togglePassword('password')">
                        <i class="fas fa-eye"></i>
                    </button>
                </div>
                <div class="invalid-feedback" id="passwordError">
                    La contraseña debe tener al menos 6 caracteres
                </div>
            </div>
            
            <!-- Confirmar Contraseña -->
            <div class="mb-3">
                <label class="form-label">Confirmar Contraseña *</label>
                <div class="input-group">
                    <span class="input-group-text"><i class="fas fa-lock"></i></span>
                    <input type="password" name="confirmPassword" class="form-control" 
                           required 
                           placeholder="Repite tu contraseña"
                           oninput="validarConfirmacion(this)">
                    <button type="button" class="btn btn-outline-secondary" onclick="togglePassword('confirmPassword')">
                        <i class="fas fa-eye"></i>
                    </button>
                </div>
                <div class="invalid-feedback" id="confirmPasswordError">
                    Las contraseñas no coinciden
                </div>
            </div>
            
            <button type="submit" class="btn btn-primary w-100 btn-register">
                <i class="fas fa-user-plus me-2"></i>Registrarse
            </button>
        </form>
        
        <div class="text-center mt-4 pt-3 border-top">
            <p class="mb-0">¿Ya tienes una cuenta? <a href="Login.jsp" class="text-decoration-none fw-bold">Inicia sesión aquí</a></p>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Función para mostrar/ocultar contraseña
        function togglePassword(inputName) {
            const input = document.querySelector(`input[name="${inputName}"]`);
            const button = input.parentNode.querySelector('button');
            const icon = button.querySelector('i');
            
            if (input.type === 'password') {
                input.type = 'text';
                icon.className = 'fas fa-eye-slash';
            } else {
                input.type = 'password';
                icon.className = 'fas fa-eye';
            }
        }
        
        // Validaciones en tiempo real
        function validarUsuario(input) {
            const regex = /^[a-zA-Z0-9_]+$/;
            const isValid = regex.test(input.value);
            
            if (input.value === '') {
                input.classList.remove('is-valid', 'is-invalid');
            } else if (isValid) {
                input.classList.add('is-valid');
                input.classList.remove('is-invalid');
            } else {
                input.classList.add('is-invalid');
                input.classList.remove('is-valid');
            }
        }
        
        function validarEmail(input) {
            if (input.value === '') {
                input.classList.remove('is-valid', 'is-invalid');
                return;
            }
            
            const regex = /^[\w._%+-]+@[\w.-]+\.[a-zA-Z]{2,}$/;
            const isValid = regex.test(input.value);
            
            if (isValid) {
                input.classList.add('is-valid');
                input.classList.remove('is-invalid');
            } else {
                input.classList.add('is-invalid');
                input.classList.remove('is-valid');
            }
        }
        
        function validarContraseña(input) {
            const isValid = input.value.length >= 6;
            
            if (input.value === '') {
                input.classList.remove('is-valid', 'is-invalid');
            } else if (isValid) {
                input.classList.add('is-valid');
                input.classList.remove('is-invalid');
            } else {
                input.classList.add('is-invalid');
                input.classList.remove('is-valid');
            }
            
            // También validar la confirmación
            const confirmInput = document.querySelector('input[name="confirmPassword"]');
            if (confirmInput.value !== '') {
                validarConfirmacion(confirmInput);
            }
        }
        
        function validarConfirmacion(input) {
            const password = document.querySelector('input[name="password"]').value;
            const isValid = input.value === password;
            
            if (input.value === '') {
                input.classList.remove('is-valid', 'is-invalid');
            } else if (isValid) {
                input.classList.add('is-valid');
                input.classList.remove('is-invalid');
            } else {
                input.classList.add('is-invalid');
                input.classList.remove('is-valid');
            }
        }
        
        // Validación del formulario antes de enviar
        document.getElementById('registroForm').addEventListener('submit', function(e) {
            const usuario = document.querySelector('input[name="username"]');
            const email = document.querySelector('input[name="email"]');
            const password = document.querySelector('input[name="password"]');
            const confirmPassword = document.querySelector('input[name="confirmPassword"]');
            
            let isValid = true;
            
            // Validar usuario
            if (!usuario.value || !/^[a-zA-Z0-9_]+$/.test(usuario.value)) {
                usuario.classList.add('is-invalid');
                isValid = false;
            }
            
            // Validar email si se ingresó
            if (email.value && !/^[\w._%+-]+@[\w.-]+\.[a-zA-Z]{2,}$/.test(email.value)) {
                email.classList.add('is-invalid');
                isValid = false;
            }
            
            // Validar contraseña
            if (password.value.length < 6) {
                password.classList.add('is-invalid');
                isValid = false;
            }
            
            // Validar confirmación
            if (password.value !== confirmPassword.value) {
                confirmPassword.classList.add('is-invalid');
                isValid = false;
            }
            
            if (!isValid) {
                e.preventDefault();
                alert('Por favor, corrige los errores en el formulario antes de enviar.');
            }
        });
        
        // Auto-cerrar mensajes de éxito después de 5 segundos
        document.addEventListener('DOMContentLoaded', function() {
            const successAlert = document.querySelector('.alert-auto-close');
            if (successAlert) {
                setTimeout(() => {
                    successAlert.remove();
                }, 5000);
            }
        });
    </script>
</body>
</html>