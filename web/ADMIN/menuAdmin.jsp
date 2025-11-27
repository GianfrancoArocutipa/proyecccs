<%@page contentType="text/html" pageEncoding="UTF-8"%>
<div class="bg-light border-end vh-100 p-3">
    <div class="list-group list-group-flush">
        <a href="<%= request.getContextPath() %>/admin/dashboard.jsp" 
           class="list-group-item list-group-item-action">
            <i class="fas fa-tachometer-alt me-2"></i>Dashboard
        </a>
        <a href="<%= request.getContextPath() %>/admin/usuarios" 
           class="list-group-item list-group-item-action active">
            <i class="fas fa-users me-2"></i>Gestión de Usuarios
        </a>
        <a href="#" class="list-group-item list-group-item-action">
            <i class="fas fa-calendar me-2"></i>Eventos
        </a>
        <a href="#" class="list-group-item list-group-item-action">
            <i class="fas fa-chart-bar me-2"></i>Reportes
        </a>
        <a href="#" class="list-group-item list-group-item-action">
            <i class="fas fa-cog me-2"></i>Configuración
        </a>
    </div>
</div>