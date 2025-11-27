/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import DAO.ClsEventoDAO;
import Modelo.ClsEventos;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/SrvEventos")
public class SrvEventos extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if ("obtenerSubeventos".equals(action)) {
            int idEventoPadre = Integer.parseInt(request.getParameter("idEventoPadre"));
            ClsEventoDAO eventoDAO = new ClsEventoDAO();
            List<ClsEventos> subeventos = eventoDAO.obtenerSubeventosPorEventoPadre(idEventoPadre);
            
            request.setAttribute("subeventos", subeventos);
            request.getRequestDispatcher("/ASISTENTE/SubEventos.jsp").forward(request, response);
        }
    }
}
