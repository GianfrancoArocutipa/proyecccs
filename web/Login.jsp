<%-- 
    Document   : Login
    Created on : 1 oct. 2025, 1:01:59 p. m.
    Author     : USUARIO
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    // Limpiar el atributo de error cada vez que se vuelve a esta página
    session.removeAttribute("error");
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Login - Sistema de Eventos</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        :root {
            --primary: #00b4d8;
            --secondary: #0077b6;
            --success: #2ec4b6;
            --dark: #1d3557;
            --gradient: linear-gradient(135deg, #00b4d8, #0077b6);
        }
        
        /* Animación de entrada estilo Spotify */
        #spotify-loader {
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: linear-gradient(135deg, #00b4d8, #0077b6);
            display: flex;
            justify-content: center;
            align-items: center;
            z-index: 9999;
            opacity: 1;
            transition: opacity 0.8s ease-out;
        }
        
        #spotify-loader.fade-out {
            opacity: 0;
            pointer-events: none;
        }
        
        .spotify-dots {
            display: flex;
            gap: 12px;
        }
        
        .spotify-dot {
            width: 20px;
            height: 20px;
            border-radius: 50%;
            background-color: white;
            animation: spotify-pulse 1.5s ease-in-out infinite;
        }
        
        .spotify-dot:nth-child(2) {
            animation-delay: 0.2s;
        }
        
        .spotify-dot:nth-child(3) {
            animation-delay: 0.4s;
        }
        
        .spotify-dot:nth-child(4) {
            animation-delay: 0.6s;
        }
        
        .spotify-dot:nth-child(5) {
            animation-delay: 0.8s;
        }
        
        @keyframes spotify-pulse {
            0%, 100% {
                transform: scale(0.8);
                opacity: 0.5;
            }
            50% {
                transform: scale(1.2);
                opacity: 1;
            }
        }
        
        .spotify-text {
            color: white;
            font-family: 'Poppins', sans-serif;
            font-weight: 600;
            font-size: 1.5rem;
            margin-top: 30px;
            text-align: center;
            opacity: 0;
            animation: spotify-text-fade 1.5s ease-in-out forwards;
            animation-delay: 0.5s;
        }
        
        @keyframes spotify-text-fade {
            0% {
                opacity: 0;
                transform: translateY(10px);
            }
            100% {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        /* Resto de estilos de tu página */
        body {
            background: linear-gradient(135deg, #00b4d8, #0077b6);
            height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            font-family: 'Poppins', sans-serif;
            margin: 0;
            padding: 0;
            opacity: 0;
            animation: body-fade-in 0.8s ease-out forwards;
            animation-delay: 0.5s;
        }
        
        @keyframes body-fade-in {
            0% {
                opacity: 0;
            }
            100% {
                opacity: 1;
            }
        }
        
        .page-enter {
            opacity: 0;
            transform: translateY(30px);
            animation: fadeInUp 0.8s ease-out forwards;
        }

        @keyframes fadeInUp {
            from {
                opacity: 0;
                transform: translateY(30px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        .page-exit {
            animation: fadeOutUp 0.6s ease-in forwards;
        }

        @keyframes fadeOutUp {
            from {
                opacity: 1;
                transform: translateY(0);
            }
            to {
                opacity: 0;
                transform: translateY(-30px);
            }
        }
        
        .login-card {
            background: #fff;
            border-radius: 20px;
            padding: 2.5rem;
            box-shadow: 0 15px 35px rgba(0, 180, 216, 0.3);
            width: 100%;
            max-width: 420px;
            text-align: center;
            transition: all 0.3s ease;
            position: relative;
            overflow: hidden;
        }
        
        .login-card::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 4px;
            background: linear-gradient(90deg, #00b4d8, #0077b6);
        }
        
        .login-card h2 {
            margin-bottom: 2rem;
            font-weight: 600;
            color: #1d3557;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
        }
        
        .login-icon {
            color: #00b4d8;
            font-size: 1.8rem;
        }
        
        .input-group {
            position: relative;
            margin-bottom: 1.5rem;
        }
        
        .input-group .form-control {
            border-radius: 12px;
            padding: 0.75rem 1rem 0.75rem 3rem;
            border: 2px solid #e9ecef;
            transition: all 0.3s ease;
            font-size: 0.95rem;
        }
        
        .input-group .form-control:focus {
            border-color: #00b4d8;
            box-shadow: 0 0 0 3px rgba(0, 180, 216, 0.1);
            transform: translateY(-2px);
        }
        
        .input-icon {
            position: absolute;
            left: 1rem;
            top: 50%;
            transform: translateY(-50%);
            color: #6c757d;
            font-size: 1.1rem;
            transition: all 0.3s ease;
            z-index: 5;
        }
        
        .input-group .form-control:focus + .input-icon {
            color: #00b4d8;
            transform: translateY(-50%) scale(1.1);
        }
        
        .btn-login {
            border-radius: 12px;
            padding: 0.75rem;
            font-weight: 600;
            position: relative;
            overflow: hidden;
            background: linear-gradient(135deg, #00b4d8, #0077b6);
            border: none;
            transition: all 0.3s ease;
            font-size: 1rem;
        }
        
        .btn-login:hover {
            transform: translateY(-2px);
            box-shadow: 0 8px 20px rgba(0, 180, 216, 0.4);
        }
        
        .btn-login:active {
            transform: translateY(0);
        }
        
        .btn-content {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
        }
        
        .error-msg {
            color: #dc3545;
            margin-top: 1rem;
            font-size: 0.9rem;
            padding: 0.75rem;
            background: rgba(220, 53, 69, 0.1);
            border-radius: 8px;
            border-left: 4px solid #dc3545;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            animation: shake 0.5s ease-in-out;
        }
        
        @keyframes shake {
            0%, 100% { transform: translateX(0); }
            25% { transform: translateX(-5px); }
            75% { transform: translateX(5px); }
        }
        
        /* Loading Spinner */
        .loading-spinner {
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0, 0, 0, 0.8);
            z-index: 9999;
            justify-content: center;
            align-items: center;
            flex-direction: column;
        }
        
        .spinner {
            width: 60px;
            height: 60px;
            border: 4px solid rgba(255, 255, 255, 0.3);
            border-top: 4px solid #00b4d8;
            border-radius: 50%;
            animation: spin 1s linear infinite;
            margin-bottom: 20px;
        }
        
        .loading-text {
            color: white;
            font-size: 1.2rem;
            font-weight: 500;
            display: flex;
            align-items: center;
            gap: 10px;
        }
        
        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }
        
        /* Efecto de desvanecimiento del formulario */
        .fade-out {
            opacity: 0;
            transform: scale(0.9) translateY(-20px);
            transition: all 0.5s ease;
        }
        
        /* Botón deshabilitado */
        .btn:disabled {
            opacity: 0.7;
            cursor: not-allowed;
            transform: none !important;
        }
        
        /* Efectos adicionales */
        .password-toggle {
            position: absolute;
            right: 1rem;
            top: 50%;
            transform: translateY(-50%);
            background: none;
            border: none;
            color: #6c757d;
            cursor: pointer;
            z-index: 6;
            transition: all 0.3s ease;
        }
        
        .password-toggle:hover {
            color: #00b4d8;
            transform: translateY(-50%) scale(1.1);
        }
        
        .welcome-text {
            color: #6c757d;
            margin-bottom: 2rem;
            font-size: 0.95rem;
        }
        
        /* Responsive */
        @media (max-width: 480px) {
            .login-card {
                margin: 1rem;
                padding: 2rem 1.5rem;
            }
        }
    </style>
</head>
<body class="page-enter">

<!-- Animación de entrada estilo Spotify -->
<div id="spotify-loader">
    <div class="spotify-content">
        <div class="spotify-dots">
            <div class="spotify-dot"></div>
            <div class="spotify-dot"></div>
            <div class="spotify-dot"></div>
            <div class="spotify-dot"></div>
            <div class="spotify-dot"></div>
        </div>
        <div class="spotify-text">SSS+</div>
    </div>
</div>

<!-- Spinner de carga -->
<div class="loading-spinner" id="loadingSpinner">
    <div class="spinner"></div>
    <div class="loading-text">
        <i class="fas fa-spinner fa-spin"></i>
        Iniciando sesión...
    </div>
</div>

<div class="login-card" id="loginCard">
    <h2>
        <i class="fas fa-calendar-alt login-icon"></i>
        Iniciar Sesión
    </h2>
    
    <p class="welcome-text">
        <i class="fas fa-door-open me-2"></i>
        Bienvenido al Sistema de Gestión de Eventos
    </p>
    
    <form action="srvLogin" method="POST" id="loginForm">
        <!-- Campo Usuario -->
        <div class="input-group">
            <input type="text" name="username" class="form-control" placeholder="Usuario" required id="username">
            <i class="fas fa-user input-icon"></i>
        </div>
        
        <!-- Campo Contraseña -->
        <div class="input-group">
            <input type="password" name="password" class="form-control" placeholder="Contraseña" required id="password">
            <i class="fas fa-lock input-icon"></i>
            <button type="button" class="password-toggle" id="passwordToggle">
                <i class="fas fa-eye"></i>
            </button>
        </div>
        
        <!-- Botón de Login -->
        <button type="submit" class="btn btn-primary w-100 btn-login" id="loginBtn">
            <span class="btn-content" id="btnContent">
                <i class="fas fa-sign-in-alt"></i>
                <span id="btnText">Ingresar</span>
            </span>
            <div class="spinner-border spinner-border-sm text-light" role="status" style="display: none;" id="btnSpinner">
                <span class="visually-hidden">Cargando...</span>
            </div>
        </button>
    </form>
    
    <div class="text-center mt-3">
        <p class="text-muted">¿No tienes cuenta? 
            <a href="Registro.jsp" class="text-primary text-decoration-none fw-bold">
                Regístrate aquí
            </a>
        </p>
    </div>
    
    <!-- Mensaje de error -->
    <p class="error-msg" id="errorMsg" style="${empty error ? 'display: none;' : ''}">
        <i class="fas fa-exclamation-triangle"></i>
        ${error}
    </p>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
    document.addEventListener('DOMContentLoaded', function() {
        // Ocultar la animación de Spotify después de 2.5 segundos
        setTimeout(function() {
            const spotifyLoader = document.getElementById('spotify-loader');
            spotifyLoader.classList.add('fade-out');
            
            // Eliminar el elemento del DOM después de la animación
            setTimeout(function() {
                spotifyLoader.remove();
            }, 800);
        }, 2500);
        
        const loginForm = document.getElementById('loginForm');
        const loginCard = document.getElementById('loginCard');
        const loadingSpinner = document.getElementById('loadingSpinner');
        const loginBtn = document.getElementById('loginBtn');
        const btnText = document.getElementById('btnText');
        const btnContent = document.getElementById('btnContent');
        const btnSpinner = document.getElementById('btnSpinner');
        const passwordToggle = document.getElementById('passwordToggle');
        const passwordInput = document.getElementById('password');
        const errorMsg = document.getElementById('errorMsg');
        
        // Toggle para mostrar/ocultar contraseña
        passwordToggle.addEventListener('click', function() {
            const type = passwordInput.getAttribute('type') === 'password' ? 'text' : 'password';
            passwordInput.setAttribute('type', type);
            this.innerHTML = type === 'password' ? '<i class="fas fa-eye"></i>' : '<i class="fas fa-eye-slash"></i>';
        });
        
        // Envío del formulario
        loginForm.addEventListener('submit', function(e) {
            e.preventDefault();
            
            // Ocultar mensaje de error si existe
            errorMsg.style.display = 'none';
            
            // Deshabilitar el botón y mostrar spinner
            loginBtn.disabled = true;
            btnContent.style.display = 'none';
            btnSpinner.style.display = 'block';
            
            // Agregar animación de salida al card
            loginCard.classList.add('fade-out');
            
            // Mostrar spinner de pantalla completa después de un breve delay
            setTimeout(() => {
                loadingSpinner.style.display = 'flex';
                
                // Enviar el formulario después de mostrar la animación
                setTimeout(() => {
                    this.submit();
                }, 1500);
                
            }, 500);
        });
        
        // Efectos de focus en los inputs
        const inputs = document.querySelectorAll('.form-control');
        inputs.forEach(input => {
            input.addEventListener('focus', function() {
                this.style.borderColor = '#00b4d8';
                this.parentElement.querySelector('.input-icon').style.color = '#00b4d8';
            });
            
            input.addEventListener('blur', function() {
                if (!this.value) {
                    this.style.borderColor = '#e9ecef';
                    this.parentElement.querySelector('.input-icon').style.color = '#6c757d';
                }
            });
        });
        
        // Si hay un error al cargar la página, mostrarlo con animación
        if (errorMsg.textContent.trim() !== '') {
            errorMsg.style.display = 'flex';
            // Agregar efecto shake al card cuando hay error
            loginCard.style.animation = 'shake 0.5s ease-in-out';
        }
        
        // Efecto de entrada mejorado para inputs
        setTimeout(() => {
            inputs.forEach((input, index) => {
                setTimeout(() => {
                    input.style.opacity = '1';
                    input.style.transform = 'translateY(0)';
                }, index * 200);
            });
        }, 300);
    });
</script>
</body>
</html>