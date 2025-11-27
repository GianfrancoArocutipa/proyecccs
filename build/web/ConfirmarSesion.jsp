<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // Verificar si hay login pendiente
    if (session.getAttribute("pendingLogin") == null) {
        response.sendRedirect("Login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Confirmar Sesión - Sistema de Eventos</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        :root {
            --primary: #00b4d8;
            --secondary: #0077b6;
            --warning: #ffc107;
        }
        
        body {
            background: linear-gradient(135deg, #00b4d8, #0077b6);
            height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            font-family: 'Poppins', sans-serif;
        }
        
        .confirm-card {
            background: white;
            border-radius: 20px;
            padding: 2.5rem;
            box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
            max-width: 500px;
            width: 90%;
            text-align: center;
        }
        
        .warning-icon {
            font-size: 4rem;
            color: var(--warning);
            margin-bottom: 1rem;
        }
        
        .btn-confirm {
            background: var(--primary);
            border: none;
            padding: 12px 30px;
            border-radius: 10px;
            color: white;
            font-weight: 600;
            margin: 0 10px;
            transition: all 0.3s ease;
        }
        
        .btn-confirm:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(0, 180, 216, 0.4);
        }
        
        .btn-cancel {
            background: #6c757d;
            border: none;
            padding: 12px 30px;
            border-radius: 10px;
            color: white;
            font-weight: 600;
            margin: 0 10px;
            transition: all 0.3s ease;
        }
        
        .btn-cancel:hover {
            background: #5a6268;
            transform: translateY(-2px);
        }
    </style>
</head>
<body>
    <div class="confirm-card">
        <div class="warning-icon">
            <i class="fas fa-exclamation-triangle"></i>
        </div>
        
        <h3 class="text-warning">¡Sesión Activa Detectada!</h3>
        
        <p class="text-muted mb-4">
            El usuario <strong>${pendingLogin.usuario}</strong> ya tiene una sesión activa 
            en otro dispositivo. Por seguridad, solo se permite una sesión simultánea por usuario.
        </p>
        
        <div class="alert alert-warning">
            <i class="fas fa-info-circle me-2"></i>
            Si continúas, la sesión anterior será cerrada automáticamente.
        </div>
        
        <form action="srvConfirmarSesion" method="POST" class="mt-4">
            <button type="submit" name="accion" value="continuar" class="btn-confirm">
                <i class="fas fa-sign-in-alt me-2"></i>
                Continuar y Cerrar Sesión Anterior
            </button>
            
            <button type="submit" name="accion" value="cancelar" class="btn-cancel">
                <i class="fas fa-times me-2"></i>
                Cancelar
            </button>
        </form>
        
        <div class="mt-4 text-muted small">
            <i class="fas fa-shield-alt me-1"></i>
            Esta medida de seguridad protege tu cuenta contra acceso no autorizado.
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>