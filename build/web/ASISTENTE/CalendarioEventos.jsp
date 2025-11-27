<%-- 
    Document   : CalendarioEventos
    Created on : 1 oct. 2025, 1:02:43 p. m.
    Author     : USUARIO
--%>

<%@page import="Modelo.ClsEventos"%>
<%@page import="java.util.ArrayList"%>
<%@page import="java.util.List"%>
<%@page import="DAO.ClsEventoDAO"%>
<%@page import="java.time.LocalDate"%>
<%@page import="java.time.format.DateTimeFormatter"%>
<%@page import="java.time.DayOfWeek"%>
<%@page import="java.util.Map"%>
<%@page import="java.util.HashMap"%>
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
    
    // Obtener parámetros de mes y año para navegación
    String mesParam = request.getParameter("mes");
    String anioParam = request.getParameter("anio");
    
    LocalDate hoy = LocalDate.now();
    LocalDate fechaVisualizacion = hoy;
    
    // Si hay parámetros, usar esa fecha para el calendario
    if (mesParam != null && anioParam != null) {
        try {
            int mes = Integer.parseInt(mesParam);
            int anio = Integer.parseInt(anioParam);
            fechaVisualizacion = LocalDate.of(anio, mes, 1);
        } catch (NumberFormatException e) {
            // Si hay error en los parámetros, usar la fecha actual
            fechaVisualizacion = hoy;
        }
    }
    
    // Obtener datos de la base de datos
    ClsEventoDAO eventoDAO = new ClsEventoDAO();
    List<ClsEventos> eventosProximosLista = eventoDAO.obtenerEventosProximosUsuario(idUsuario);
    
    if (eventosProximosLista == null) {
        eventosProximosLista = new ArrayList<>();
    }
    
    // Preparar datos para el calendario
    Map<LocalDate, List<ClsEventos>> eventosPorFecha = new HashMap<LocalDate, List<ClsEventos>>();
    LocalDate inicioMes = fechaVisualizacion.withDayOfMonth(1);
    LocalDate finMes = fechaVisualizacion.withDayOfMonth(fechaVisualizacion.lengthOfMonth());
    
    // Agrupar eventos por fecha
    for (ClsEventos evento : eventosProximosLista) {
        if (evento.getFechaInicio() != null) {
            LocalDate fechaEvento = evento.getFechaInicio();
            // Solo mostrar eventos del mes actual de visualización o futuros
            if (!fechaEvento.isBefore(inicioMes)) {
                if (!eventosPorFecha.containsKey(fechaEvento)) {
                    eventosPorFecha.put(fechaEvento, new ArrayList<ClsEventos>());
                }
                eventosPorFecha.get(fechaEvento).add(evento);
            }
        }
    }
    
    // Calcular primer día del calendario (lunes de la semana que contiene el primer día del mes)
    LocalDate firstDay = inicioMes;
    while (firstDay.getDayOfWeek() != DayOfWeek.MONDAY) {
        firstDay = firstDay.minusDays(1);
    }
    
    // Calcular fechas para navegación
    LocalDate mesAnterior = fechaVisualizacion.minusMonths(1);
    LocalDate mesSiguiente = fechaVisualizacion.plusMonths(1);
    
    // Formateadores para URLs
    DateTimeFormatter formatterMes = DateTimeFormatter.ofPattern("M");
    DateTimeFormatter formatterAnio = DateTimeFormatter.ofPattern("yyyy");
%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Calendario de Eventos - Sistema de Eventos</title>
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
            max-width: 1400px;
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
        }
        
        .btn-volver {
            background: rgba(255, 255, 255, 0.2);
            color: white;
            border: 2px solid white;
            border-radius: 8px;
            padding: 0.5rem 1.5rem;
            text-decoration: none;
            transition: all 0.3s ease;
            display: inline-flex;
            align-items: center;
            gap: 8px;
        }
        
        .btn-volver:hover {
            background: white;
            color: var(--primary);
            transform: translateY(-2px);
        }
        
        .calendar-section {
            background: white;
            border-radius: 15px;
            padding: 2rem;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
            margin-bottom: 2rem;
        }
        
        .calendar-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 2rem;
            padding-bottom: 1.5rem;
            border-bottom: 2px solid #e9ecef;
        }
        
        .calendar-nav {
            display: flex;
            gap: 10px;
            align-items: center;
        }
        
        .calendar-nav-btn {
            background: var(--primary);
            color: white;
            border: none;
            border-radius: 8px;
            padding: 0.7rem 1.2rem;
            transition: all 0.3s ease;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            justify-content: center;
        }
        
        .calendar-nav-btn:hover {
            background: var(--secondary);
            transform: translateY(-2px);
            color: white;
        }
        
        .calendar-title {
            font-size: 1.5rem;
            font-weight: 600;
            color: var(--dark);
            min-width: 250px;
            text-align: center;
        }
        
        .btn-hoy {
            background: var(--success);
            color: white;
            border: none;
            border-radius: 8px;
            padding: 0.7rem 1.2rem;
            transition: all 0.3s ease;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            gap: 6px;
        }
        
        .btn-hoy:hover {
            background: #25a18e;
            transform: translateY(-2px);
            color: white;
        }
        
        .calendar-grid {
            display: grid;
            grid-template-columns: repeat(7, 1fr);
            gap: 1px;
            background: #e9ecef;
            border-radius: 10px;
            overflow: hidden;
            border: 2px solid #e9ecef;
        }
        
        .calendar-day-header {
            background: var(--gradient);
            color: white;
            padding: 1.2rem;
            text-align: center;
            font-weight: 600;
            font-size: 1rem;
        }
        
        .calendar-day {
            background: white;
            min-height: 140px;
            padding: 0.8rem;
            border: 1px solid #e9ecef;
            transition: all 0.3s ease;
            position: relative;
        }
        
        .calendar-day:hover {
            background: #f8f9fa;
            transform: scale(1.02);
            z-index: 1;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
        }
        
        .day-number {
            font-weight: 600;
            margin-bottom: 0.8rem;
            color: var(--dark);
            font-size: 1.1rem;
        }
        
        .day-events {
            max-height: 100px;
            overflow-y: auto;
        }
        
        .event-badge {
            background: var(--primary);
            color: white;
            padding: 0.3rem 0.6rem;
            border-radius: 6px;
            font-size: 0.8rem;
            margin-bottom: 0.3rem;
            cursor: pointer;
            transition: all 0.3s ease;
            display: block;
            text-decoration: none;
        }
        
        .event-badge:hover {
            background: var(--secondary);
            transform: translateY(-2px);
        }
        
        .empty-day {
            background: #f8f9fa;
            color: #6c757d;
        }
        
        .today {
            background: #e3f2fd;
            border: 3px solid var(--primary);
        }
        
        .has-events {
            background: #f0f8ff;
        }
        
        .event-tooltip {
            position: absolute;
            bottom: 100%;
            left: 50%;
            transform: translateX(-50%);
            background: var(--dark);
            color: white;
            padding: 0.8rem;
            border-radius: 8px;
            font-size: 0.9rem;
            white-space: nowrap;
            z-index: 10;
            opacity: 0;
            visibility: hidden;
            transition: all 0.3s ease;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        }
        
        .calendar-day:hover .event-tooltip {
            opacity: 1;
            visibility: visible;
        }
        
        .legend {
            display: flex;
            justify-content: center;
            gap: 2rem;
            margin-top: 2rem;
            padding-top: 1.5rem;
            border-top: 1px solid #e9ecef;
        }
        
        .legend-item {
            display: flex;
            align-items: center;
            gap: 0.5rem;
        }
        
        .legend-color {
            width: 20px;
            height: 20px;
            border-radius: 4px;
        }
        
        @media (max-width: 768px) {
            .calendar-grid {
                grid-template-columns: repeat(7, 1fr);
                font-size: 0.8rem;
            }
            
            .calendar-day {
                min-height: 100px;
                padding: 0.4rem;
            }
            
            .calendar-header {
                flex-direction: column;
                gap: 15px;
            }
            
            .calendar-nav {
                order: 2;
            }
            
            .legend {
                flex-direction: column;
                gap: 1rem;
                align-items: center;
            }
        }
    </style>
</head>
<body>
    <div class="dashboard-container">
        <!-- Header -->
        <div class="header">
            <h1>
                <i class="fas fa-calendar-alt"></i>
                Calendario de Eventos
            </h1>
            <a href="AsistEventos.jsp" class="btn-volver">
                <i class="fas fa-arrow-left"></i> Volver al Panel
            </a>
        </div>
        
        <!-- Calendario Completo -->
        <div class="calendar-section">
            <div class="calendar-header">
                <h2 class="section-title">
                    <i class="fas fa-calendar me-2"></i>
                    Vista Mensual
                </h2>
                <div class="calendar-nav">
                    <a href="CalendarioEventos.jsp?mes=<%= mesAnterior.format(formatterMes) %>&anio=<%= mesAnterior.format(formatterAnio) %>" 
                       class="calendar-nav-btn" title="Mes anterior">
                        <i class="fas fa-chevron-left"></i> Anterior
                    </a>
                    
                    <span class="calendar-title">
                        <%= fechaVisualizacion.format(DateTimeFormatter.ofPattern("MMMM yyyy")) %>
                    </span>
                    
                    <a href="CalendarioEventos.jsp?mes=<%= mesSiguiente.format(formatterMes) %>&anio=<%= mesSiguiente.format(formatterAnio) %>" 
                       class="calendar-nav-btn" title="Mes siguiente">
                        Siguiente <i class="fas fa-chevron-right"></i>
                    </a>
                    
                    <a href="CalendarioEventos.jsp" class="btn-hoy" title="Ir al mes actual">
                        <i class="fas fa-home"></i> Hoy
                    </a>
                </div>
            </div>
            
            <div class="calendar-grid">
                <!-- Encabezados de días -->
                <div class="calendar-day-header">Lun</div>
                <div class="calendar-day-header">Mar</div>
                <div class="calendar-day-header">Mié</div>
                <div class="calendar-day-header">Jue</div>
                <div class="calendar-day-header">Vie</div>
                <div class="calendar-day-header">Sáb</div>
                <div class="calendar-day-header">Dom</div>
                
                <!-- Días del calendario -->
                <%
                    for (int i = 0; i < 42; i++) {
                        LocalDate currentDate = firstDay.plusDays(i);
                        boolean isCurrentMonth = !currentDate.isBefore(inicioMes) && !currentDate.isAfter(finMes);
                        boolean isToday = currentDate.equals(hoy);
                        List<ClsEventos> eventosDelDia = eventosPorFecha.get(currentDate);
                        boolean hasEvents = eventosDelDia != null && !eventosDelDia.isEmpty();
                %>
                    <div class="calendar-day 
                         <%= !isCurrentMonth ? "empty-day" : "" %>
                         <%= isToday ? "today" : "" %>
                         <%= hasEvents ? "has-events" : "" %>">
                        
                        <div class="day-number">
                            <%= currentDate.getDayOfMonth() %>
                            <% if (isToday) { %>
                                <i class="fas fa-circle text-primary" style="font-size: 0.6rem;"></i>
                            <% } %>
                        </div>
                        
                        <div class="day-events">
                            <% if (hasEvents) { 
                                for (ClsEventos evento : eventosDelDia) { 
                            %>
                                <a href="DetallesEvento.jsp?idEvento=<%= evento.getIdEvento() %>" 
                                   class="event-badge"
                                   title="<%= evento.getNombre() %> - <%= evento.getHoraInicio() != null ? evento.getHoraInicio() : "" %>">
                                    <i class="fas fa-calendar me-1"></i>
                                    <%= evento.getNombre().length() > 12 ? evento.getNombre().substring(0, 12) + "..." : evento.getNombre() %>
                                </a>
                            <% } 
                            } %>
                        </div>
                        
                        <% if (hasEvents) { %>
                            <div class="event-tooltip">
                                <% for (ClsEventos evento : eventosDelDia) { %>
                                    <div class="mb-1">
                                        <strong><i class="fas fa-calendar me-1"></i><%= evento.getNombre() %></strong><br>
                                        <small><i class="fas fa-clock me-1"></i><%= evento.getHoraInicio() != null ? evento.getHoraInicio() : "Horario por definir" %></small>
                                    </div>
                                <% } %>
                            </div>
                        <% } %>
                    </div>
                <% } %>
            </div>
            
            <!-- Leyenda -->
            <div class="legend">
                <div class="legend-item">
                    <div class="legend-color" style="background: #e3f2fd; border: 2px solid var(--primary);"></div>
                    <span>Hoy</span>
                </div>
                <div class="legend-item">
                    <div class="legend-color" style="background: #f0f8ff;"></div>
                    <span>Días con eventos</span>
                </div>
                <div class="legend-item">
                    <div class="legend-color" style="background: var(--primary);"></div>
                    <span>Eventos disponibles</span>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>