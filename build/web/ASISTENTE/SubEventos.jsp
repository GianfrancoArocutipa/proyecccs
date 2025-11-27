<%-- subeventos.jsp --%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Modelo.ClsEventos"%>
<%@page import="DAO.ClsEventoDAO"%>
<%@page import="DAO.ClsInscripcionDAO"%>
<%@page import="java.util.List"%>
<%@page import="java.time.format.DateTimeFormatter"%>
<%
    int idEventoPadre = Integer.parseInt(request.getParameter("idEventoPadre"));
    int idUsuario = Integer.parseInt(request.getParameter("idUsuario"));
    
    ClsEventoDAO eventoDAO = new ClsEventoDAO();
    ClsInscripcionDAO inscripcionDAO = new ClsInscripcionDAO();
    
    List<ClsEventos> subeventos = eventoDAO.obtenerSubeventosPorEventoPadre(idEventoPadre);
    
    if (subeventos.isEmpty()) {
%>
        <div class="alert alert-warning">
            <i class="fas fa-exclamation-triangle me-2"></i>
            No hay subeventos disponibles para este evento.
        </div>
<%
    } else {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (ClsEventos subevento : subeventos) {
            boolean yaInscrito = inscripcionDAO.estaInscrito(idUsuario, subevento.getIdEvento());
            boolean puedeInscribirse = inscripcionDAO.puedeInscribirse(idUsuario, subevento.getIdEvento());
            boolean deshabilitado = yaInscrito || !puedeInscribirse || subevento.getAforoActual() >= subevento.getAforoMaximo();
            
            String fechaEvento = subevento.getFechaInicio() != null ? 
                                subevento.getFechaInicio().format(dateFormatter) : "Fecha no definida";
%>
            <div class="card subevento-item <%= puedeInscribirse && !yaInscrito ? "subevento-disponible" : "subevento-lleno" %> mb-3">
                <div class="card-body">
                    <div class="row align-items-center">
                        <div class="col-md-8">
                            <h6 class="card-title mb-1"><%= subevento.getNombre() %></h6>
                            
                            <!-- ✅ NUEVO: Mostrar fecha del subevento -->
                            <p class="card-text mb-1">
                                <small class="text-muted">
                                    <i class="fas fa-calendar me-1"></i>
                                    Fecha: <strong><%= fechaEvento %></strong>
                                </small>
                            </p>
                            
                            <p class="card-text mb-1">
                                <small class="text-muted">
                                    <i class="fas fa-clock me-1"></i>
                                    <%= subevento.getHoraInicio() != null ? subevento.getHoraInicio() : "Sin horario" %> 
                                    <% if (subevento.getHoraFin() != null) { %>- <%= subevento.getHoraFin() %><% } %>
                                </small>
                            </p>
                            
                            <% if (subevento.getPonente() != null && !subevento.getPonente().isEmpty()) { %>
                                <p class="card-text mb-1">
                                    <small class="text-muted">
                                        <i class="fas fa-user-tie me-1"></i>
                                        Ponente: <%= subevento.getPonente() %>
                                    </small>
                                </p>
                            <% } %>
                            
                            <p class="card-text mb-0">
                                <small class="text-muted">
                                    <i class="fas fa-users me-1"></i>
                                    <%= subevento.getAforoActual() %> / <%= subevento.getAforoMaximo() %> inscritos
                                </small>
                            </p>
                        </div>
                        <div class="col-md-4 text-end">
                            <% if (yaInscrito) { %>
                                <span class="badge bg-success mb-2">Ya Inscrito</span>
                            <% } else if (!puedeInscribirse) { %>
                                <span class="badge bg-warning mb-2">Conflito Horario</span>
                            <% } else if (subevento.getAforoActual() >= subevento.getAforoMaximo()) { %>
                                <span class="badge bg-danger mb-2">Lleno</span>
                            <% } %>
                            
                            <form action="../SrvInscripcion" method="POST" class="d-inline">
                                <input type="hidden" name="action" value="inscribir">
                                <input type="hidden" name="idEvento" value="<%= subevento.getIdEvento() %>">
                                <input type="hidden" name="idUsuario" value="<%= idUsuario %>">
                                <button type="submit" 
                                        class="btn btn-sm <%= deshabilitado ? "btn-outline-secondary" : "btn-primary" %>"
                                        <%= deshabilitado ? "disabled" : "" %>>
                                    <i class="fas fa-user-plus me-1"></i>
                                    <%= yaInscrito ? "Inscrito" : (puedeInscribirse ? "Inscribirse" : "No Disponible") %>
                                </button>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
<%
        }
    }
%>