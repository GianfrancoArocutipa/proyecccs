package Controlador;

import Modelo.ClsGasto;
import Modelo.ClsUsuario;
import DAO.GastoDAO;
import java.io.IOException;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/RegistrarGastoServlet")
public class RegistrarGastoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        System.out.println("=== REGISTRAR GASTO SERVLET INICIADO ===");
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuario") == null) {
            System.out.println("No hay sesión activa - Redirigiendo a login");
            response.sendRedirect("../Login.jsp");
            return;
        }
        
        try {
            // Obtener parámetros del formulario
            String idEventoParam = request.getParameter("idEvento");
            String descripcion = request.getParameter("descripcion");
            String montoParam = request.getParameter("monto");
            String fechaGastoParam = request.getParameter("fechaGasto");
            String categoria = request.getParameter("categoria");
            String comprobante = request.getParameter("comprobante");
            
            System.out.println("Parámetros recibidos:");
            System.out.println("idEvento: " + idEventoParam);
            System.out.println("descripcion: " + descripcion);
            System.out.println("monto: " + montoParam);
            System.out.println("fechaGasto: " + fechaGastoParam);
            System.out.println("categoria: " + categoria);
            System.out.println("comprobante: " + comprobante);
            
            // Validar parámetros obligatorios
            if (idEventoParam == null || idEventoParam.trim().isEmpty()) {
                throw new IllegalArgumentException("ID de evento es obligatorio");
            }
            
            if (descripcion == null || descripcion.trim().isEmpty()) {
                throw new IllegalArgumentException("La descripción es obligatoria");
            }
            
            if (montoParam == null || montoParam.trim().isEmpty()) {
                throw new IllegalArgumentException("El monto es obligatorio");
            }
            
            if (fechaGastoParam == null || fechaGastoParam.trim().isEmpty()) {
                throw new IllegalArgumentException("La fecha es obligatoria");
            }
            
            // Convertir parámetros
            int idEvento = Integer.parseInt(idEventoParam);
            double monto = Double.parseDouble(montoParam);
            LocalDate fechaGasto = LocalDate.parse(fechaGastoParam);
            
            if (monto <= 0) {
                throw new IllegalArgumentException("El monto debe ser mayor a 0");
            }
            
            // Obtener ID del usuario de la sesión
            ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
            int idUsuario = usuario.getIdUsuario();
            
            System.out.println("Usuario ID: " + idUsuario);
            
            // Crear objeto Gasto
            ClsGasto gasto = new ClsGasto();
            gasto.setIdEvento(idEvento);
            gasto.setDescripcion(descripcion.trim());
            gasto.setMonto(monto);
            gasto.setFechaGasto(fechaGasto);
            gasto.setCategoria(categoria != null ? categoria.trim() : "General");
            gasto.setComprobante(comprobante != null ? comprobante.trim() : null);
            gasto.setIdUsuarioRegistro(idUsuario);
            
            System.out.println("Gasto creado: " + gasto.getDescripcion() + " - S/." + gasto.getMonto());
            
            // Guardar en la base de datos
            GastoDAO gastoDAO = new GastoDAO();
            boolean exito = gastoDAO.agregarGasto(gasto);
            
            System.out.println("Resultado de guardar gasto: " + exito);
            
            if (exito) {
                System.out.println("Gasto guardado exitosamente - Redirigiendo...");
                response.sendRedirect("ASISTENTE/GestionGastos.jsp?idEvento=" + idEvento + "&mensaje=Gasto registrado exitosamente");
            } else {
                throw new Exception("Error al guardar el gasto en la base de datos");
            }
            
        } catch (NumberFormatException e) {
            System.err.println("Error de formato numérico: " + e.getMessage());
            String idEvento = request.getParameter("idEvento");
            response.sendRedirect("ASISTENTE/GestionGastos.jsp?idEvento=" + idEvento + "&error=Formato de número inválido");
        } catch (IllegalArgumentException e) {
            System.err.println("Error de validación: " + e.getMessage());
            String idEvento = request.getParameter("idEvento");
            response.sendRedirect("ASISTENTE/GestionGastos.jsp?idEvento=" + idEvento + "&error=" + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error general: " + e.getMessage());
            e.printStackTrace();
            String idEvento = request.getParameter("idEvento");
            response.sendRedirect("ASISTENTE/GestionGastos.jsp?idEvento=" + idEvento + "&error=Error al registrar el gasto: " + e.getMessage());
        }
        
        System.out.println("=== REGISTRAR GASTO SERVLET FINALIZADO ===");
    }
}