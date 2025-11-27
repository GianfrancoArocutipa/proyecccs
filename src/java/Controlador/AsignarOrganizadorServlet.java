package Controlador;

import DAO.ClsRolEventoDAO;
import Modelo.ClsRolEvento;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/AsignarOrganizadorServlet")
public class AsignarOrganizadorServlet extends HttpServlet {
    
    private ClsRolEventoDAO rolEventoDAO;
    
    @Override
    public void init() throws ServletException {
        try {
            rolEventoDAO = new ClsRolEventoDAO();
        } catch (SQLException e) {
            throw new ServletException("Error inicializando ClsRolEventoDAO", e);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String idEventoStr = request.getParameter("idEvento");
        String idUsuarioStr = request.getParameter("idUsuario");
        
        if (idEventoStr == null || idUsuarioStr == null || idEventoStr.isEmpty() || idUsuarioStr.isEmpty()) {
            response.sendRedirect("Vistas/Eventos/MisEventos.jsp?error=Parámetros+inválidos");
            return;
        }
        
        try {
            int idEvento = Integer.parseInt(idEventoStr);
            int idUsuario = Integer.parseInt(idUsuarioStr);
            
            // Verificar si ya existe un rol para este usuario en este evento
            ClsRolEvento rolExistente = rolEventoDAO.obtenerRolEventoPorUsuarioYEvento(idUsuario, idEvento);
            
            if (rolExistente != null) {
                // Si ya existe, actualizar el rol a organizador (2)
                rolExistente.setRolEvento(2);
                boolean actualizado = rolEventoDAO.actualizarRolEvento(rolExistente);
                
                if (actualizado) {
                    response.sendRedirect("Vistas/Eventos/MisEventos.jsp?mensaje=Te+has+asignado+como+organizador+del+evento");
                } else {
                    response.sendRedirect("Vistas/Eventos/MisEventos.jsp?error=Error+al+asignarte+como+organizador");
                }
            } else {
                // Si no existe, crear nuevo rol de organizador
                ClsRolEvento nuevoRol = new ClsRolEvento();
                nuevoRol.setIdEvento(idEvento);
                nuevoRol.setRolEvento(2); // 2 = Rol organizador
                nuevoRol.setIdUsuario(idUsuario);
                
                // Generar un ID único para el rol evento
                int nuevoId = rolEventoDAO.obtenerMaximoIdRolEvento() + 1;
                nuevoRol.setIdRe(nuevoId);
                
                boolean creado = rolEventoDAO.crearRolEvento(nuevoRol);
                
                if (creado) {
                    response.sendRedirect("Vistas/Eventos/MisEventos.jsp?mensaje=Te+has+asignado+como+organizador+del+evento");
                } else {
                    response.sendRedirect("Vistas/Eventos/MisEventos.jsp?error=Error+al+asignarte+como+organizador");
                }
            }
            
        } catch (NumberFormatException e) {
            e.printStackTrace();
            response.sendRedirect("Vistas/Eventos/MisEventos.jsp?error=Formato+de+parámetros+inválido");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("Vistas/Eventos/MisEventos.jsp?error=Error+de+base+de+datos+al+asignar+organizador");
        }
    }
    
    @Override
    public void destroy() {
        if (rolEventoDAO != null) {
            rolEventoDAO.cerrarConexion();
        }
    }
}