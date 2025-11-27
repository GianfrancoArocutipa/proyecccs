<%-- 
    Document   : AdminEventos
    Created on : 1 oct. 2025, 1:02:24 p. m.
    Author     : USUARIO
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Panel de Administración - Sistema de Eventos</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <style>
        :root {
            --primary: #00b4d8;
            --secondary: #0077b6;
            --success: #2ec4b6;
            --dark: #1d3557;
            --light: #f8f9fa;
            --gradient: linear-gradient(135deg, #00b4d8, #0077b6);
        }
        
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: 'Poppins', sans-serif;
            background: linear-gradient(135deg, #f0f8ff 0%, #e6f7ff 100%);
            min-height: 100vh;
            color: #333;
        }
        
        .dashboard-container {
            max-width: 1200px;
            margin: 0 auto;
            padding: 20px;
        }
        
        .header {
            background: var(--gradient);
            color: white;
            padding: 1.5rem 2rem;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0, 180, 216, 0.3);
            margin-bottom: 2rem;
            display: flex;
            justify-content: space-between;
            align-items: center;
            animation: slideDown 0.8s ease-out;
        }
        
        .header h1 {
            font-weight: 600;
            font-size: 1.8rem;
            margin: 0;
        }
        
        .user-info {
            display: flex;
            align-items: center;
            gap: 10px;
        }
        
        .user-avatar {
            width: 45px;
            height: 45px;
            border-radius: 50%;
            background: rgba(255, 255, 255, 0.2);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.2rem;
        }
        
        .dashboard-cards {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
            gap: 25px;
            margin-bottom: 2rem;
        }
        
        .card {
            background: white;
            border-radius: 15px;
            overflow: hidden;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
            transition: all 0.3s ease;
            border: none;
            animation: fadeInUp 0.6s ease-out;
            animation-fill-mode: both;
        }
        
        .card:nth-child(1) { animation-delay: 0.1s; }
        .card:nth-child(2) { animation-delay: 0.2s; }
        .card:nth-child(3) { animation-delay: 0.3s; }
        .card:nth-child(4) { animation-delay: 0.4s; }
        .card:nth-child(5) { animation-delay: 0.5s; }
        
        .card:hover {
            transform: translateY(-10px);
            box-shadow: 0 15px 30px rgba(0, 0, 0, 0.15);
        }
        
        .card-header {
            background: var(--gradient);
            color: white;
            padding: 1.2rem;
            display: flex;
            align-items: center;
            gap: 12px;
        }
        
        .card-header i {
            font-size: 1.5rem;
        }
        
        .card-body {
            padding: 1.5rem;
        }
        
        .card-title {
            font-weight: 600;
            margin-bottom: 0.5rem;
            color: var(--dark);
        }
        
        .card-text {
            color: #666;
            font-size: 0.9rem;
            margin-bottom: 1.2rem;
        }
        
        .btn-card {
            background: var(--primary);
            color: white;
            border: none;
            border-radius: 8px;
            padding: 0.6rem 1.2rem;
            font-weight: 500;
            transition: all 0.3s ease;
            width: 100%;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
        }
        
        .btn-card:hover {
            background: var(--secondary);
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(0, 180, 216, 0.4);
        }
        
        .logout-section {
            text-align: center;
            margin-top: 2rem;
            animation: fadeIn 0.8s ease-out 0.7s both;
        }
        
        .btn-logout {
            background: #e63946;
            color: white;
            border: none;
            border-radius: 10px;
            padding: 0.8rem 2rem;
            font-weight: 500;
            transition: all 0.3s ease;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            box-shadow: 0 5px 15px rgba(230, 57, 70, 0.3);
        }
        
        .btn-logout:hover {
            background: #d00000;
            transform: translateY(-3px);
            box-shadow: 0 8px 20px rgba(230, 57, 70, 0.4);
        }
        
        /* Animaciones */
        @keyframes slideDown {
            from {
                opacity: 0;
                transform: translateY(-30px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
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
        
        @keyframes fadeIn {
            from { opacity: 0; }
            to { opacity: 1; }
        }
        
        /* Responsive */
        @media (max-width: 768px) {
            .header {
                flex-direction: column;
                gap: 15px;
                text-align: center;
            }
            
            .dashboard-cards {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>
<body>
    <div class="dashboard-container">
        <!-- Header -->
        <div class="header">
            <h1><i class="fas fa-calendar-alt me-2"></i>Panel de Administración de Eventos</h1>
            <div class="user-info">
                <div class="user-avatar">
                    <i class="fas fa-user-shield"></i>
                </div>
                <div>
                    <div class="fw-bold">Administrador</div>
                    <div class="small">Sistema de Eventos</div>
                </div>
            </div>
        </div>
        
        <!-- Tarjetas de Funcionalidades -->
        <div class="dashboard-cards">
            <!-- Crear Eventos -->
            <div class="card">
                <div class="card-header">
                    <i class="fas fa-plus-circle"></i>
                    <h5 class="mb-0">Crear Eventos</h5>
                </div>
                <div class="card-body">
                    <h6 class="card-title">Nuevo Evento</h6>
                    <p class="card-text">Crea y configura nuevos eventos en el sistema con toda la información necesaria.</p>
                    <a href="CrearEventos.jsp" class="btn btn-card">
                        <i class="fas fa-plus me-1"></i> Crear Evento
                    </a>
                </div>
            </div>
            
            <!-- Gestionar Eventos -->
            <div class="card">
                <div class="card-header">
                    <i class="fas fa-tasks"></i>
                    <h5 class="mb-0">Gestionar Eventos</h5>
                </div>
                <div class="card-body">
                    <h6 class="card-title">Administrar Eventos</h6>
                    <p class="card-text">Visualiza, edita o elimina eventos existentes en el sistema.</p>
                    <a href="GestionEventos.jsp" class="btn btn-card">
                        <i class="fas fa-edit me-1"></i> Gestionar
                    </a>
                </div>
            </div>
            
            <!-- Modificar Usuarios -->
            <div class="card">
                <div class="card-header">
                    <i class="fas fa-users-cog"></i>
                    <h5 class="mb-0">Modificar Usuarios</h5>
                </div>
                <div class="card-body">
                    <h6 class="card-title">Gestión de Usuarios</h6>
                    <p class="card-text">Administra los usuarios del sistema, sus roles y permisos.</p>
                    <a href="GestionUsuarios.jsp" class="btn btn-card">
                        <i class="fas fa-user-edit me-1"></i> Administrar
                    </a>
                </div>
            </div>
            
            <!-- Verificar Asistencia -->
            <div class="card">
                <div class="card-header">
                    <i class="fas fa-clipboard-check"></i>
                    <h5 class="mb-0">Verificar Asistencia</h5>
                </div>
                <div class="card-body">
                    <h6 class="card-title">Control de Asistencia</h6>
                    <p class="card-text">Registra y verifica la asistencia a los eventos programados.</p>
                    <a href="SrvVerificacionAsistencia" class="btn btn-card">
                        <i class="fas fa-check-circle me-1"></i> Verificar
                    </a>
                </div>
            </div>
            
            <!-- Reportes -->
            <div class="card">
                <div class="card-header">
                    <i class="fas fa-chart-bar"></i>
                    <h5 class="mb-0">Reportes y Estadísticas</h5>
                </div>
                <div class="card-body">
                    <h6 class="card-title">Análisis de Datos</h6>
                    <p class="card-text">Genera reportes detallados y visualiza estadísticas de eventos.</p>
                    <a href="Reportes.jsp" class="btn btn-card">
                        <i class="fas fa-chart-line me-1"></i> Ver Reportes
                    </a>
                </div>
            </div>
        </div>
        
        <!-- Cerrar Sesión -->
        <div class="logout-section">
            <a href="../Login.jsp" class="btn btn-logout">
                <i class="fas fa-sign-out-alt me-1"></i> Cerrar Sesión
            </a>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Efectos de interacción adicionales
        document.addEventListener('DOMContentLoaded', function() {
            const cards = document.querySelectorAll('.card');
            
            cards.forEach(card => {
                card.addEventListener('mouseenter', function() {
                    this.style.transform = 'translateY(-10px)';
                });
                
                card.addEventListener('mouseleave', function() {
                    this.style.transform = 'translateY(0)';
                });
            });
        });
    </script>
</body>
</html>