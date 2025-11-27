<%-- 
    Document   : AsistEventos
    Created on : 1 oct. 2025, 1:02:43 p. m.
    Author     : USUARIO
--%>

<%@page import="Modelo.ClsEventos"%>
<%@page import="java.util.ArrayList"%>
<%@page import="java.util.List"%>
<%@page import="DAO.ClsEventoDAO"%>
<%@page import="java.time.LocalDate"%>
<%@page import="java.time.format.DateTimeFormatter"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Modelo.ClsUsuario"%>
<%
    // Verificar si hay sesión activa
    HttpSession userSession = request.getSession(false);
    ClsUsuario usuario = (ClsUsuario) userSession.getAttribute("usuario");
    
    if (usuario == null) {
        response.sendRedirect("../Login.jsp");
        return;
    }
    
    String nombreUsuario = usuario.getUsuario();
    String correoUsuario = usuario.getCorreo();
    String rolUsuario = usuario.getRol();
    int idUsuario = usuario.getIdUsuario();
    
    // Si el correo es null o vacío, mostrar un valor por defecto
    if (correoUsuario == null || correoUsuario.trim().isEmpty()) {
        correoUsuario = "No especificado";
    }
    
    // Obtener datos de la base de datos
    ClsEventoDAO eventoDAO = new ClsEventoDAO();
    
    // Declarar todas las variables UNA SOLA VEZ
    int eventosHoy = 0;
    int totalInscrito = 0;
    int asistenciasConfirmadas = 0;
    int eventosProximos = 0;
    List<ClsEventos> eventosProximosLista = new ArrayList<>();
    
    // Verificar si el usuario es organizador en algún evento
    boolean esOrganizador = eventoDAO.esUsuarioOrganizador(idUsuario);
    
    try {
        // Inicializar las variables
        eventosHoy = eventoDAO.contarEventosHoy();
        totalInscrito = eventoDAO.contarInscripcionesUsuario(idUsuario);
        asistenciasConfirmadas = eventoDAO.contarAsistenciasConfirmadas(idUsuario);
        eventosProximos = eventoDAO.contarEventosProximosUsuario(idUsuario);
        eventosProximosLista = eventoDAO.obtenerEventosProximosUsuario(idUsuario);
        
        // Si hay error, mantener listas vacías
        if (eventosProximosLista == null) {
            eventosProximosLista = new ArrayList<>();
        }
        
        // Debug en consola
        System.out.println("📊 Estadísticas para usuario " + idUsuario + ":");
        System.out.println("Eventos hoy: " + eventosHoy);
        System.out.println("Total inscrito: " + totalInscrito);
        System.out.println("Asistencias confirmadas: " + asistenciasConfirmadas);
        System.out.println("Eventos próximos: " + eventosProximos);
        System.out.println("Es organizador: " + esOrganizador);
        
    } catch (Exception e) {
        System.err.println("Error al cargar estadísticas: " + e.getMessage());
        e.printStackTrace();
        // Las variables mantienen sus valores por defecto (0 y lista vacía)
    }
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Panel del Asistente - Sistema de Eventos</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <style>
        :root {
            --primary: #00b4d8;
            --secondary: #0077b6;
            --success: #2ec4b6;
            --warning: #ff9f1c;
            --light: #f8f9fa;
            --dark: #1d3557;
            --gradient: linear-gradient(135deg, #00b4d8, #0077b6);
            --budget: linear-gradient(135deg, #27ae60, #2ecc71);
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
        
        /* Header */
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
            display: flex;
            align-items: center;
            gap: 12px;
        }
        
        .user-info {
            display: flex;
            align-items: center;
            gap: 15px;
            background: rgba(255, 255, 255, 0.2);
            padding: 1rem 1.5rem;
            border-radius: 12px;
            backdrop-filter: blur(10px);
            min-width: 250px;
        }
        
        .user-avatar {
            width: 50px;
            height: 50px;
            border-radius: 50%;
            background: rgba(255, 255, 255, 0.3);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.3rem;
            border: 2px solid white;
        }
        
        .user-details {
            text-align: right;
            flex: 1;
        }
        
        .user-name {
            font-weight: 600;
            font-size: 1.1rem;
            margin-bottom: 2px;
        }
        
        .user-email {
            font-size: 0.85rem;
            opacity: 0.9;
            margin-bottom: 4px;
            word-break: break-word;
        }
        
        .user-role {
            font-size: 0.8rem;
            opacity: 0.9;
            background: rgba(255, 255, 255, 0.3);
            padding: 0.2rem 0.8rem;
            border-radius: 20px;
            display: inline-block;
        }
        
        /* Botones de acción del usuario */
        .user-actions {
            display: flex;
            flex-direction: column;
            gap: 8px;
            margin-left: 15px;
        }
        
        .btn-chat, .btn-pasarela {
            background: rgba(255, 255, 255, 0.9);
            color: var(--dark);
            border: none;
            border-radius: 8px;
            padding: 0.5rem 1rem;
            font-weight: 500;
            transition: all 0.3s ease;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 6px;
            font-size: 0.85rem;
            min-width: 90px;
            text-decoration: none;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
        }
        
        .btn-chat:hover {
            background: white;
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
            color: var(--primary);
            text-decoration: none;
        }
        
        .btn-pasarela:hover {
            background: white;
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
            color: var(--success);
            text-decoration: none;
        }
        
        /* Estadísticas Rápidas */
        .stats-container {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
            margin-bottom: 2rem;
        }
        
        .stat-card {
            background: white;
            padding: 1.5rem;
            border-radius: 12px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
            text-align: center;
            transition: all 0.3s ease;
            border-left: 4px solid var(--primary);
        }
        
        .stat-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
        }
        
        .stat-icon {
            font-size: 2rem;
            color: var(--primary);
            margin-bottom: 0.8rem;
        }
        
        .stat-number {
            font-size: 2rem;
            font-weight: 700;
            color: var(--dark);
            margin-bottom: 0.5rem;
        }
        
        .stat-label {
            color: #666;
            font-size: 0.9rem;
            font-weight: 500;
        }
        
        /* Tarjetas de Acción */
        .action-cards {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
            gap: 25px;
            margin-bottom: 2rem;
        }
        
        .action-card {
            background: white;
            border-radius: 15px;
            overflow: hidden;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
            transition: all 0.3s ease;
            border: none;
            animation: fadeInUp 0.6s ease-out;
            animation-fill-mode: both;
        }
        
        .action-card:nth-child(1) { animation-delay: 0.1s; }
        .action-card:nth-child(2) { animation-delay: 0.2s; }
        .action-card:nth-child(3) { animation-delay: 0.3s; }
        .action-card:nth-child(4) { animation-delay: 0.4s; }
        .action-card:nth-child(5) { animation-delay: 0.5s; }
        
        .action-card:hover {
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
        
        .card-header.budget {
            background: var(--budget);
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
            line-height: 1.5;
        }
        
        .btn-action {
            background: var(--primary);
            color: white;
            border: none;
            border-radius: 8px;
            padding: 0.7rem 1.5rem;
            font-weight: 500;
            transition: all 0.3s ease;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            width: 100%;
        }
        
        .btn-action.budget {
            background: #27ae60;
        }
        
        .btn-action.budget:hover {
            background: #219a52;
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(39, 174, 96, 0.4);
        }
        
        .btn-action:hover {
            background: var(--secondary);
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(0, 180, 216, 0.4);
        }
        
        /* Footer */
        .footer {
            text-align: center;
            padding: 2rem 0;
            color: #666;
            border-top: 1px solid #e9ecef;
            margin-top: 2rem;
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
        
        /* Responsive */
        @media (max-width: 768px) {
            .header {
                flex-direction: column;
                gap: 15px;
                text-align: center;
            }
            
            .user-info {
                flex-direction: column;
                text-align: center;
                min-width: auto;
            }
            
            .user-details {
                text-align: center;
            }
            
            .user-actions {
                flex-direction: row;
                margin-left: 0;
                margin-top: 10px;
                justify-content: center;
            }
            
            .action-cards {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>
<body>
    <div class="dashboard-container">
        <!-- Header -->
        <div class="header">
            <h1>
                <i class="fas fa-calendar-check"></i>
                Panel del Asistente
            </h1>
            <div style="display: flex; align-items: center;">
                <div class="user-info">
                    <div class="user-avatar">
                        <i class="fas fa-user"></i>
                    </div>
                    <div class="user-details">
                        <div class="user-name"><%= nombreUsuario %></div>
                        <div class="user-email">
                            <i class="fas fa-envelope me-1"></i>
                            <%= correoUsuario %>
                        </div>
                        <div class="user-role">
                            <i class="fas fa-user-tag me-1"></i>
                            <%= rolUsuario %>
                        </div>
                    </div>
                </div>
                <!-- Botones agregados aquí -->
                <div class="user-actions">
                    <a href="#" class="btn-chat">
                        <i class="fas fa-comments"></i> Chat
                    </a>
                    <a href="#" class="btn-pasarela">
                        <i class="fas fa-credit-card"></i> Pasarela
                    </a>
                </div>
            </div>
        </div>
        
        <!-- Estadísticas Rápidas -->
        <div class="stats-container">
            <div class="stat-card">
                <i class="fas fa-calendar-day stat-icon"></i>
                <div class="stat-number"><%= eventosHoy %></div>
                <div class="stat-label">Eventos Hoy</div>
            </div>
            <div class="stat-card">
                <i class="fas fa-ticket-alt stat-icon"></i>
                <div class="stat-number"><%= totalInscrito %></div>
                <div class="stat-label">Total Inscrito</div>
            </div>
            <div class="stat-card">
                <i class="fas fa-check-circle stat-icon"></i>
                <div class="stat-number"><%= asistenciasConfirmadas %></div>
                <div class="stat-label">Asistencias</div>
            </div>
            <div class="stat-card">
                <i class="fas fa-clock stat-icon"></i>
                <div class="stat-number"><%= eventosProximos %></div>
                <div class="stat-label">Próximos</div>
            </div>
        </div>
        
        <!-- Acciones Principales -->
        <div class="action-cards">
            <div class="action-card">
                <div class="card-header">
                    <i class="fas fa-list"></i>
                    <h5 class="mb-0">Ir a Eventos</h5>
                </div>
                <div class="card-body">
                    <h6 class="card-title">Explorar Eventos</h6>
                    <p class="card-text">Descubre y regístrate en nuevos eventos disponibles. Encuentra eventos por categoría, fecha o ubicación.</p>
                    <a href="Eventos.jsp" class="btn btn-action">
                        <i class="fas fa-arrow-right me-1"></i> Ver Todos los Eventos
                    </a>
                </div>
            </div>
            
            <div class="action-card">
                <div class="card-header">
                    <i class="fas fa-calendar-check"></i>
                    <h5 class="mb-0">Mis Inscripciones</h5>
                </div>
                <div class="card-body">
                    <h6 class="card-title">Gestionar Asistencias</h6>
                    <p class="card-text">Revisa tus eventos inscritos, confirma asistencia y descarga materiales o certificados.</p>
                    <a href="MisEventos.jsp" class="btn btn-action">
                        <i class="fas fa-clipboard-list me-1"></i> Ver Mis Eventos
                    </a>
                </div>
            </div>
            
            <div class="action-card">
                <div class="card-header">
                    <i class="fas fa-calendar-alt"></i>
                    <h5 class="mb-0">Calendario</h5>
                </div>
                <div class="card-body">
                    <h6 class="card-title">Ver Calendario Completo</h6>
                    <p class="card-text">Consulta todos tus eventos en una vista de calendario mensual con navegación entre meses.</p>
                    <a href="CalendarioEventos.jsp" class="btn btn-action">
                        <i class="fas fa-calendar me-1"></i> Ver Calendario
                    </a>
                </div>
            </div>
            
            <div class="action-card">
                <div class="card-header">
                    <i class="fas fa-user-edit"></i>
                    <h5 class="mb-0">Mi Perfil</h5>
                </div>
                <div class="card-body">
                    <h6 class="card-title">Actualizar Información</h6>
                    <p class="card-text">Modifica tus datos personales, preferencias de notificación y configuración de cuenta.</p>
                    <a href="MiPerfil.jsp" class="btn btn-action">
                        <i class="fas fa-cog me-1"></i> Editar Perfil
                    </a>
                </div>
            </div>
            
            <!-- Tarjeta exclusiva para organizadores - Gestión de Presupuesto -->
            <% if (esOrganizador) { %>
            <div class="action-card">
                <div class="card-header budget">
                    <i class="fas fa-money-bill-wave"></i>
                    <h5 class="mb-0">Gestión de Presupuesto</h5>
                </div>
                <div class="card-body">
                    <h6 class="card-title">Administrar Presupuestos de Eventos</h6>
                    <p class="card-text">Gestiona el presupuesto de los eventos que organizas. Controla gastos, asignaciones y seguimiento financiero.</p>
                    <a href="GestionPresupuesto.jsp" class="btn btn-action budget">
                        <i class="fas fa-chart-line me-1"></i> Gestionar Presupuestos
                    </a>
                </div>
            </div>
            <% } %>
        </div>
        
        <!-- Cerrar Sesión -->
        <div class="text-center mt-4">
            <a href="../Login.jsp" class="btn btn-logout">
                <i class="fas fa-sign-out-alt me-1"></i> Cerrar Sesión
            </a>
        </div>
        
        <!-- Footer -->
        <div class="footer">
            <p class="mb-1">© 2025 Sistema de Gestión de Eventos - Versión 3.0</p>
            <small class="text-muted">
                <i class="fas fa-shield-alt me-1"></i>
                Tu información está protegida y segura
            </small>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Efectos de interacción
        document.addEventListener('DOMContentLoaded', function() {
            const cards = document.querySelectorAll('.action-card, .stat-card');
            
            cards.forEach(card => {
                card.addEventListener('mouseenter', function() {
                    this.style.transform = this.classList.contains('action-card') 
                        ? 'translateY(-10px)' 
                        : 'translateY(-5px)';
                });
                
                card.addEventListener('mouseleave', function() {
                    this.style.transform = 'translateY(0)';
                });
            });
        });
    </script>
</body>
</html>