<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.*, Modelo.*, DAO.*, java.sql.*, Util.ClsConexion" %>
<%
    ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
    if (usuario == null) {
        response.sendRedirect("../Login.jsp");
        return;
    }
    
    // Verificar si se solicita exportación
    String exportar = request.getParameter("exportar");
    if ("excel".equals(exportar)) {
        exportarExcel(response, session, usuario);
        return;
    } else if ("pdf".equals(exportar)) {
        exportarPDF(response, session, usuario);
        return;
    }
    
    // Conexión a la base de datos y obtención de datos reales
    List<Map<String, Object>> eventos = new ArrayList<>();
    Connection conexion = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    
    int totalEventos = 0;
    int totalConferencias = 0;
    int totalTalleres = 0;
    int totalSeminarios = 0;
    int totalReuniones = 0;
    int totalCapacidad = 0;
    int totalInscritos = 0;
    int totalAsistencia = 0;
    
    try {
        // Obtener conexión usando tu clase ClsConexion
        conexion = ClsConexion.MtdgetConnection();
        
        if (conexion != null && !conexion.isClosed()) {
            // Consulta para obtener estadísticas de eventos
            String sql = "SELECT " +
                        "e.id_evento, " +
                        "e.tipo_evento, " +
                        "e.nombre_evento, " +
                        "e.fecha_inicio, " +
                        "e.aforo_maximo as capacidad, " +
                        "e.aforo_actual as inscritos, " +
                        "COUNT(DISTINCT va.id_verificacion) as asistencia, " +
                        "es.nombre_estado " +
                        "FROM eventos e " +
                        "LEFT JOIN inscripciones i ON e.id_evento = i.id_evento " +
                        "LEFT JOIN verificaciones_asistencia va ON i.id_inscripcion = va.id_inscripcion AND va.fecha_verificacion IS NOT NULL " +
                        "LEFT JOIN estado es ON e.id_estado = es.id_estado " +
                        "WHERE e.id_estado IN (2, 4, 5) " + // Eventos activos, finalizados o publicados
                        "GROUP BY e.id_evento, e.tipo_evento, e.nombre_evento, e.fecha_inicio, e.aforo_maximo, e.aforo_actual, es.nombre_estado " +
                        "ORDER BY e.fecha_inicio DESC";
            
            pstmt = conexion.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Map<String, Object> evento = new HashMap<>();
                evento.put("id", rs.getInt("id_evento"));
                evento.put("tipo", rs.getString("tipo_evento"));
                evento.put("nombre", rs.getString("nombre_evento"));
                evento.put("fecha", rs.getDate("fecha_inicio") != null ? rs.getDate("fecha_inicio").toString() : "N/A");
                evento.put("capacidad", rs.getInt("capacidad"));
                evento.put("inscritos", rs.getInt("inscritos"));
                evento.put("asistencia", rs.getInt("asistencia"));
                evento.put("estado", rs.getString("nombre_estado"));
                
                eventos.add(evento);
                
                // Calcular estadísticas
                totalEventos++;
                String tipo = rs.getString("tipo_evento");
                if (tipo != null) {
                    String tipoLower = tipo.toLowerCase();
                    if (tipoLower.contains("conferencia")) {
                        totalConferencias++;
                    } else if (tipoLower.contains("taller")) {
                        totalTalleres++;
                    } else if (tipoLower.contains("seminario")) {
                        totalSeminarios++;
                    } else if (tipoLower.contains("reunión") || tipoLower.contains("reunion")) {
                        totalReuniones++;
                    }
                }
                
                totalCapacidad += rs.getInt("capacidad");
                totalInscritos += rs.getInt("inscritos");
                totalAsistencia += rs.getInt("asistencia");
            }
        }
        
    } catch (Exception e) {
        e.printStackTrace();
        // En caso de error, solo mostramos mensaje
        System.out.println("Error al obtener datos de la base de datos: " + e.getMessage());
    } finally {
        // Cerrar recursos usando tu clase ClsConexion
        ClsConexion.closeConnection(conexion, pstmt, rs);
    }
    
    // Calcular estadísticas generales
    double tasaAsistencia = totalInscritos > 0 ? (totalAsistencia * 100.0 / totalInscritos) : 0;
    double ocupacionPromedio = totalCapacidad > 0 ? (totalInscritos * 100.0 / totalCapacidad) : 0;
    
    // Preparar datos para las gráficas
    StringBuilder labelsBuilder = new StringBuilder();
    StringBuilder inscritosBuilder = new StringBuilder();
    StringBuilder asistenciaBuilder = new StringBuilder();
    
    for (int i = 0; i < eventos.size(); i++) {
        Map<String, Object> evento = eventos.get(i);
        String nombre = evento.get("nombre").toString();
        String nombreCorto = nombre.length() > 15 ? nombre.substring(0, 15) + "..." : nombre;
        
        labelsBuilder.append("'").append(nombreCorto).append("'");
        inscritosBuilder.append(evento.get("inscritos"));
        asistenciaBuilder.append(evento.get("asistencia"));
        
        if (i < eventos.size() - 1) {
            labelsBuilder.append(",");
            inscritosBuilder.append(",");
            asistenciaBuilder.append(",");
        }
    }
    
    // Guardar datos en session para exportación
    session.setAttribute("eventosReporte", eventos);
    session.setAttribute("totalEventos", totalEventos);
    session.setAttribute("totalConferencias", totalConferencias);
    session.setAttribute("totalTalleres", totalTalleres);
    session.setAttribute("totalSeminarios", totalSeminarios);
    session.setAttribute("totalReuniones", totalReuniones);
    session.setAttribute("totalCapacidad", totalCapacidad);
    session.setAttribute("totalInscritos", totalInscritos);
    session.setAttribute("totalAsistencia", totalAsistencia);
    session.setAttribute("tasaAsistencia", tasaAsistencia);
    session.setAttribute("ocupacionPromedio", ocupacionPromedio);
%>

<%!
    // Método para exportar a Excel
    private void exportarExcel(HttpServletResponse response, HttpSession session, ClsUsuario usuario) {
        try {
            // Configurar respuesta para Excel
            response.setContentType("application/vnd.ms-excel");
            response.setHeader("Content-Disposition", "attachment; filename=reporte_eventos_" + 
                new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".xls");
            
            java.io.PrintWriter out = response.getWriter();
            
            // Obtener datos de la sesión
            List<Map<String, Object>> eventos = (List<Map<String, Object>>) session.getAttribute("eventosReporte");
            
            // Escribir cabecera Excel
            out.println("<html>");
            out.println("<head>");
            out.println("<style>");
            out.println("table { border-collapse: collapse; width: 100%; }");
            out.println("th, td { border: 1px solid black; padding: 8px; text-align: left; }");
            out.println("th { background-color: #f2f2f2; font-weight: bold; }");
            out.println(".header { background-color: #4CAF50; color: white; }");
            out.println(".total { background-color: #e7f3ff; font-weight: bold; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            
            // Título del reporte
            out.println("<h2>Reporte de Estadísticas de Eventos</h2>");
            out.println("<p><strong>Generado por:</strong> " + usuario.getUsuario() + "</p>");
            out.println("<p><strong>Fecha:</strong> " + new java.util.Date() + "</p>");
            
            // Estadísticas generales
            out.println("<h3>Estadísticas Generales</h3>");
            out.println("<table>");
            out.println("<tr class='header'><th>Métrica</th><th>Valor</th></tr>");
            out.println("<tr><td>Total Eventos</td><td>" + session.getAttribute("totalEventos") + "</td></tr>");
            out.println("<tr><td>Conferencias</td><td>" + session.getAttribute("totalConferencias") + "</td></tr>");
            out.println("<tr><td>Talleres</td><td>" + session.getAttribute("totalTalleres") + "</td></tr>");
            out.println("<tr><td>Seminarios</td><td>" + session.getAttribute("totalSeminarios") + "</td></tr>");
            out.println("<tr><td>Reuniones</td><td>" + session.getAttribute("totalReuniones") + "</td></tr>");
            out.println("<tr><td>Total Capacidad</td><td>" + session.getAttribute("totalCapacidad") + "</td></tr>");
            out.println("<tr><td>Total Inscritos</td><td>" + session.getAttribute("totalInscritos") + "</td></tr>");
            out.println("<tr><td>Total Asistencia</td><td>" + session.getAttribute("totalAsistencia") + "</td></tr>");
            out.println("<tr><td>Tasa de Asistencia</td><td>" + String.format("%.2f", session.getAttribute("tasaAsistencia")) + "%</td></tr>");
            out.println("<tr><td>Ocupación Promedio</td><td>" + String.format("%.2f", session.getAttribute("ocupacionPromedio")) + "%</td></tr>");
            out.println("</table>");
            
            // Detalle de eventos
            out.println("<h3>Detalle de Eventos</h3>");
            out.println("<table>");
            out.println("<tr class='header'>");
            out.println("<th>ID</th>");
            out.println("<th>Tipo</th>");
            out.println("<th>Nombre del Evento</th>");
            out.println("<th>Fecha</th>");
            out.println("<th>Capacidad</th>");
            out.println("<th>Inscritos</th>");
            out.println("<th>Asistencia</th>");
            out.println("<th>Ocupación (%)</th>");
            out.println("<th>Tasa Asistencia (%)</th>");
            out.println("</tr>");
            
            if (eventos != null) {
                for (Map<String, Object> evento : eventos) {
                    int capacidad = (int) evento.get("capacidad");
                    int inscritos = (int) evento.get("inscritos");
                    int asistencia = (int) evento.get("asistencia");
                    double ocupacion = capacidad > 0 ? (inscritos * 100.0 / capacidad) : 0;
                    double tasa = inscritos > 0 ? (asistencia * 100.0 / inscritos) : 0;
                    
                    out.println("<tr>");
                    out.println("<td>" + evento.get("id") + "</td>");
                    out.println("<td>" + evento.get("tipo") + "</td>");
                    out.println("<td>" + evento.get("nombre") + "</td>");
                    out.println("<td>" + evento.get("fecha") + "</td>");
                    out.println("<td>" + capacidad + "</td>");
                    out.println("<td>" + inscritos + "</td>");
                    out.println("<td>" + asistencia + "</td>");
                    out.println("<td>" + String.format("%.2f", ocupacion) + "</td>");
                    out.println("<td>" + String.format("%.2f", tasa) + "</td>");
                    out.println("</tr>");
                }
            }
            
            out.println("</table>");
            
            // Pie de página
            out.println("<br><br>");
            out.println("<p><em>Reporte generado automáticamente por el Sistema de Eventos</em></p>");
            
            out.println("</body>");
            out.println("</html>");
            
            out.flush();
            out.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Método para exportar a PDF (versión simplificada - en producción usarías iText o similar)
    private void exportarPDF(HttpServletResponse response, HttpSession session, ClsUsuario usuario) {
        try {
            // Configurar respuesta para PDF
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=reporte_eventos_" + 
                new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".pdf");
            
            java.io.PrintWriter out = response.getWriter();
            
            // Obtener datos de la sesión
            List<Map<String, Object>> eventos = (List<Map<String, Object>>) session.getAttribute("eventosReporte");
            
            // Crear contenido HTML simple que se puede convertir a PDF
            // En un entorno real, usarías una librería como iText para PDF nativo
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Reporte de Eventos</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
            out.println("h1 { color: #2c3e50; text-align: center; }");
            out.println("h2 { color: #34495e; border-bottom: 2px solid #3498db; padding-bottom: 5px; }");
            out.println("table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }");
            out.println("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
            out.println("th { background-color: #3498db; color: white; }");
            out.println(".summary { background-color: #ecf0f1; padding: 15px; border-radius: 5px; margin-bottom: 20px; }");
            out.println(".footer { text-align: center; margin-top: 30px; font-style: italic; color: #7f8c8d; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            
            // Encabezado
            out.println("<h1>Reporte de Estadísticas de Eventos</h1>");
            out.println("<div class='summary'>");
            out.println("<p><strong>Generado por:</strong> " + usuario.getUsuario() + "</p>");
            out.println("<p><strong>Fecha de generación:</strong> " + new java.util.Date() + "</p>");
            out.println("</div>");
            
            // Resumen estadístico
            out.println("<h2>Resumen Estadístico</h2>");
            out.println("<table>");
            out.println("<tr><th>Métrica</th><th>Valor</th></tr>");
            out.println("<tr><td>Total de Eventos</td><td>" + session.getAttribute("totalEventos") + "</td></tr>");
            out.println("<tr><td>Conferencias</td><td>" + session.getAttribute("totalConferencias") + "</td></tr>");
            out.println("<tr><td>Talleres</td><td>" + session.getAttribute("totalTalleres") + "</td></tr>");
            out.println("<tr><td>Total Inscritos</td><td>" + session.getAttribute("totalInscritos") + "</td></tr>");
            out.println("<tr><td>Total Asistencia</td><td>" + session.getAttribute("totalAsistencia") + "</td></tr>");
            out.println("<tr><td>Tasa de Asistencia</td><td>" + String.format("%.2f", session.getAttribute("tasaAsistencia")) + "%</td></tr>");
            out.println("<tr><td>Ocupación Promedio</td><td>" + String.format("%.2f", session.getAttribute("ocupacionPromedio")) + "%</td></tr>");
            out.println("</table>");
            
            // Detalle de eventos
            out.println("<h2>Detalle de Eventos</h2>");
            if (eventos != null && !eventos.isEmpty()) {
                out.println("<table>");
                out.println("<tr>");
                out.println("<th>ID</th>");
                out.println("<th>Tipo</th>");
                out.println("<th>Nombre</th>");
                out.println("<th>Fecha</th>");
                out.println("<th>Capacidad</th>");
                out.println("<th>Inscritos</th>");
                out.println("<th>Asistencia</th>");
                out.println("<th>Ocupación</th>");
                out.println("<th>Tasa Asist.</th>");
                out.println("</tr>");
                
                for (Map<String, Object> evento : eventos) {
                    int capacidad = (int) evento.get("capacidad");
                    int inscritos = (int) evento.get("inscritos");
                    int asistencia = (int) evento.get("asistencia");
                    double ocupacion = capacidad > 0 ? (inscritos * 100.0 / capacidad) : 0;
                    double tasa = inscritos > 0 ? (asistencia * 100.0 / inscritos) : 0;
                    
                    out.println("<tr>");
                    out.println("<td>" + evento.get("id") + "</td>");
                    out.println("<td>" + evento.get("tipo") + "</td>");
                    out.println("<td>" + evento.get("nombre") + "</td>");
                    out.println("<td>" + evento.get("fecha") + "</td>");
                    out.println("<td>" + capacidad + "</td>");
                    out.println("<td>" + inscritos + "</td>");
                    out.println("<td>" + asistencia + "</td>");
                    out.println("<td>" + String.format("%.1f", ocupacion) + "%</td>");
                    out.println("<td>" + String.format("%.1f", tasa) + "%</td>");
                    out.println("</tr>");
                }
                out.println("</table>");
            } else {
                out.println("<p>No hay eventos para mostrar.</p>");
            }
            
            // Pie de página
            out.println("<div class='footer'>");
            out.println("<p>Reporte generado automáticamente por el Sistema de Gestión de Eventos</p>");
            out.println("</div>");
            
            out.println("</body>");
            out.println("</html>");
            
            out.flush();
            out.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Reportes - Sistema de Eventos</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <style>
        :root {
            --primary: #00b4d8;
            --secondary: #0077b6;
            --success: #28a745;
            --warning: #ffc107;
            --info: #17a2b8;
            --danger: #dc3545;
        }
        
        body {
            background-color: #f8f9fa;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        
        .navbar {
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
        }
        
        .main-container {
            max-width: 1400px;
            margin: 0 auto;
            padding: 20px;
        }
        
        .card {
            border: none;
            border-radius: 15px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
            margin-bottom: 20px;
            transition: transform 0.3s ease;
        }
        
        .card:hover {
            transform: translateY(-2px);
        }
        
        .card-header {
            background: linear-gradient(135deg, var(--primary), var(--secondary));
            color: white;
            border-radius: 15px 15px 0 0 !important;
            padding: 1rem 1.5rem;
            border: none;
        }
        
        .stat-card {
            text-align: center;
            padding: 1.5rem;
        }
        
        .stat-number {
            font-size: 2.5rem;
            font-weight: bold;
            margin-bottom: 0.5rem;
        }
        
        .stat-label {
            color: #6c757d;
            font-size: 0.9rem;
        }
        
        .chart-container {
            position: relative;
            height: 300px;
            margin: 1rem 0;
        }
        
        .progress {
            height: 8px;
            margin-bottom: 0.5rem;
        }
        
        .table th {
            background-color: #f8f9fa;
            font-weight: 600;
        }
        
        .badge-tipo {
            font-size: 0.75rem;
            padding: 0.4rem 0.8rem;
        }
        
        .filter-section {
            background: white;
            border-radius: 10px;
            padding: 1.5rem;
            margin-bottom: 1.5rem;
        }
        
        .export-btn {
            background: linear-gradient(135deg, var(--success), #20c997);
            border: none;
            border-radius: 8px;
            padding: 10px 20px;
            font-weight: 600;
            color: white;
        }
        
        .export-dropdown {
            background: linear-gradient(135deg, var(--info), #17a2b8);
        }
        
        .kpi-card {
            border-left: 4px solid var(--primary);
        }
        
        .loading {
            text-align: center;
            padding: 2rem;
            color: #6c757d;
        }
        
        .alert-info {
            border-left: 4px solid var(--info);
        }
    </style>
</head>
<body>
    <!-- Navbar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
        <div class="container-fluid">
            <a class="navbar-brand" href="dashboard.jsp">
                <i class="fas fa-calendar-alt me-2"></i>Sistema de Eventos
            </a>
            <div class="d-flex align-items-center">
                <span class="navbar-text me-3">
                    <i class="fas fa-user me-1"></i><%= usuario.getUsuario() %> - <%= usuario.getRol() %>
                </span>
                <a href="<%= request.getContextPath() %>/srvLogout" class="btn btn-outline-light btn-sm">
                    <i class="fas fa-sign-out-alt me-1"></i>Cerrar Sesión
                </a>
            </div>
        </div>
    </nav>

    <div class="main-container">
        <!-- Encabezado -->
        <div class="d-flex justify-content-between align-items-center mb-4">
            <div>
                <h1 class="h3 mb-1">
                    <i class="fas fa-chart-bar text-primary me-2"></i>
                    Reportes y Estadísticas
                </h1>
                <p class="text-muted">Análisis detallado de eventos y asistencias</p>
            </div>
            <a href="dashboard.jsp" class="btn btn-outline-primary">
                <i class="fas fa-arrow-left me-2"></i>Volver al Dashboard
            </a>
        </div>

        <!-- Información de conexión -->
        <% if (eventos.isEmpty()) { %>
        <div class="alert alert-info d-flex align-items-center" role="alert">
            <i class="fas fa-info-circle me-2 fa-lg"></i>
            <div>
                <h5 class="alert-heading mb-1">No hay datos disponibles</h5>
                <p class="mb-0">No se encontraron eventos activos en la base de datos o hay un problema de conexión.</p>
            </div>
        </div>
        <% } %>

        <!-- Filtros -->
        <div class="filter-section">
            <form id="filterForm" class="row g-3">
                <div class="col-md-3">
                    <label class="form-label fw-bold">Tipo de Evento:</label>
                    <select class="form-select" name="tipoEvento">
                        <option value="">Todos los tipos</option>
                        <option value="Conferencia">Conferencia</option>
                        <option value="Taller">Taller</option>
                        <option value="Seminario">Seminario</option>
                        <option value="Reunión">Reunión</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-bold">Fecha Desde:</label>
                    <input type="date" class="form-control" name="fechaDesde">
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-bold">Fecha Hasta:</label>
                    <input type="date" class="form-control" name="fechaHasta">
                </div>
                <div class="col-md-3 d-flex align-items-end">
                    <button type="submit" class="btn btn-primary w-100">
                        <i class="fas fa-filter me-1"></i>Filtrar
                    </button>
                </div>
            </form>
        </div>

        <!-- Tarjetas de Estadísticas -->
        <% if (!eventos.isEmpty()) { %>
        <div class="row mb-4">
            <div class="col-md-2">
                <div class="card stat-card kpi-card">
                    <div class="stat-number text-primary"><%= totalEventos %></div>
                    <div class="stat-label">Total Eventos</div>
                </div>
            </div>
            <div class="col-md-2">
                <div class="card stat-card kpi-card">
                    <div class="stat-number text-info"><%= totalConferencias %></div>
                    <div class="stat-label">Conferencias</div>
                </div>
            </div>
            <div class="col-md-2">
                <div class="card stat-card kpi-card">
                    <div class="stat-number text-warning"><%= totalTalleres %></div>
                    <div class="stat-label">Talleres</div>
                </div>
            </div>
            <div class="col-md-2">
                <div class="card stat-card kpi-card">
                    <div class="stat-number text-success"><%= String.format("%.1f", tasaAsistencia) %>%</div>
                    <div class="stat-label">Tasa Asistencia</div>
                </div>
            </div>
            <div class="col-md-2">
                <div class="card stat-card kpi-card">
                    <div class="stat-number text-info"><%= String.format("%.1f", ocupacionPromedio) %>%</div>
                    <div class="stat-label">Ocupación Promedio</div>
                </div>
            </div>
            <div class="col-md-2">
                <div class="card stat-card kpi-card">
                    <div class="stat-number text-danger"><%= totalInscritos %></div>
                    <div class="stat-label">Total Inscritos</div>
                </div>
            </div>
        </div>

        <!-- Gráficas -->
        <div class="row">
            <!-- Gráfica 1: Distribución por Tipo -->
            <div class="col-md-6">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0"><i class="fas fa-chart-pie me-2"></i>Distribución por Tipo de Evento</h5>
                    </div>
                    <div class="card-body">
                        <div class="chart-container">
                            <canvas id="tipoEventoChart"></canvas>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Gráfica 2: Asistencia por Evento -->
            <div class="col-md-6">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0"><i class="fas fa-chart-bar me-2"></i>Asistencia por Evento</h5>
                    </div>
                    <div class="card-body">
                        <div class="chart-container">
                            <canvas id="asistenciaChart"></canvas>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Tabla de Eventos -->
        <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
                <h5 class="mb-0"><i class="fas fa-list me-2"></i>Detalle de Eventos</h5>
                <div class="dropdown">
                    <button class="btn export-dropdown dropdown-toggle" type="button" data-bs-toggle="dropdown">
                        <i class="fas fa-file-export me-1"></i>Exportar Reporte
                    </button>
                    <ul class="dropdown-menu">
                        <li><a class="dropdown-item" href="?exportar=excel"><i class="fas fa-file-excel me-2 text-success"></i>Exportar a Excel</a></li>
                        <li><a class="dropdown-item" href="?exportar=pdf"><i class="fas fa-file-pdf me-2 text-danger"></i>Exportar a PDF</a></li>
                    </ul>
                </div>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover mb-0">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Tipo</th>
                                <th>Nombre del Evento</th>
                                <th>Fecha</th>
                                <th>Capacidad</th>
                                <th>Inscritos</th>
                                <th>Asistencia</th>
                                <th>Ocupación</th>
                                <th>Tasa Asist.</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Map<String, Object> evento : eventos) { 
                                int capacidad = (int) evento.get("capacidad");
                                int inscritos = (int) evento.get("inscritos");
                                int asistencia = (int) evento.get("asistencia");
                                double ocupacion = capacidad > 0 ? (inscritos * 100.0 / capacidad) : 0;
                                double tasa = inscritos > 0 ? (asistencia * 100.0 / inscritos) : 0;
                                
                                String tipo = evento.get("tipo").toString();
                                String badgeClass = "bg-secondary";
                                if (tipo.toLowerCase().contains("conferencia")) badgeClass = "bg-info";
                                else if (tipo.toLowerCase().contains("taller")) badgeClass = "bg-warning";
                                else if (tipo.toLowerCase().contains("seminario")) badgeClass = "bg-success";
                                else if (tipo.toLowerCase().contains("reunión") || tipo.toLowerCase().contains("reunion")) badgeClass = "bg-primary";
                            %>
                            <tr>
                                <td><%= evento.get("id") %></td>
                                <td>
                                    <span class="badge badge-tipo <%= badgeClass %>">
                                        <%= tipo %>
                                    </span>
                                </td>
                                <td><%= evento.get("nombre") %></td>
                                <td><%= evento.get("fecha") %></td>
                                <td><%= capacidad %></td>
                                <td><%= inscritos %></td>
                                <td><%= asistencia %></td>
                                <td>
                                    <div class="d-flex align-items-center">
                                        <div class="progress flex-grow-1 me-2">
                                            <div class="progress-bar bg-success" style="width: <%= ocupacion %>%"></div>
                                        </div>
                                        <span><%= String.format("%.1f", ocupacion) %>%</span>
                                    </div>
                                </td>
                                <td>
                                    <span class="badge <%= tasa >= 80 ? "bg-success" : tasa >= 60 ? "bg-warning" : "bg-danger" %>">
                                        <%= String.format("%.1f", tasa) %>%
                                    </span>
                                </td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        <% } %>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', function() {
            <% if (!eventos.isEmpty()) { %>
            // Gráfica de distribución por tipo
            const tipoCtx = document.getElementById('tipoEventoChart').getContext('2d');
            const tipoChart = new Chart(tipoCtx, {
                type: 'doughnut',
                data: {
                    labels: ['Conferencias', 'Talleres', 'Seminarios', 'Reuniones'],
                    datasets: [{
                        data: [<%= totalConferencias %>, <%= totalTalleres %>, <%= totalSeminarios %>, <%= totalReuniones %>],
                        backgroundColor: ['#17a2b8', '#ffc107', '#28a745', '#6f42c1'],
                        borderWidth: 2,
                        borderColor: '#fff'
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            position: 'bottom'
                        },
                        title: {
                            display: true,
                            text: 'Distribución de Eventos'
                        }
                    }
                }
            });

            // Gráfica de asistencia por evento
            const asistenciaCtx = document.getElementById('asistenciaChart').getContext('2d');
            const asistenciaChart = new Chart(asistenciaCtx, {
                type: 'bar',
                data: {
                    labels: [<%= labelsBuilder.toString() %>],
                    datasets: [
                        {
                            label: 'Inscritos',
                            data: [<%= inscritosBuilder.toString() %>],
                            backgroundColor: '#00b4d8',
                            borderColor: '#0077b6',
                            borderWidth: 1
                        },
                        {
                            label: 'Asistencia',
                            data: [<%= asistenciaBuilder.toString() %>],
                            backgroundColor: '#28a745',
                            borderColor: '#20c997',
                            borderWidth: 1
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    scales: {
                        y: {
                            beginAtZero: true,
                            title: {
                                display: true,
                                text: 'Cantidad de Personas'
                            }
                        }
                    },
                    plugins: {
                        title: {
                            display: true,
                            text: 'Inscritos vs Asistencia por Evento'
                        }
                    }
                }
            });
            <% } %>

            // Filtrar eventos
            document.getElementById('filterForm').addEventListener('submit', function(e) {
                e.preventDefault();
                // Aquí puedes implementar la lógica de filtrado real
                const formData = new FormData(this);
                const params = new URLSearchParams(formData);
                
                // Recargar la página con los parámetros de filtro
                window.location.href = '?estadisticas.jsp&' + params.toString();
            });
        });
    </script>
</body>
</html>