package Controlador;

import DAO.ClsVerificacionDAO;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet(name = "SrvDescargarCertificados", urlPatterns = {"/SrvDescargarCertificados"})
public class SrvDescargarCertificados extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        System.out.println("✅ DEBUG: Iniciando generación de certificado PDF...");
        
        int idVerificacion = 0;
        try {
            idVerificacion = Integer.parseInt(request.getParameter("idVerificacion"));
            System.out.println("✅ DEBUG: ID Verificación: " + idVerificacion);
            
            ClsVerificacionDAO dao = new ClsVerificacionDAO();
            Map<String, Object> info = dao.obtenerInformacionCompletaCertificado(idVerificacion);
            
            if (info == null || info.isEmpty()) {
                System.out.println("⚠️  No se encontró información en BD, usando datos de prueba");
                info = crearDatosPrueba();
            }
            
            // Configurar respuesta PDF
            response.setContentType("application/pdf");
            String nombreArchivo = "certificado_" + idVerificacion + ".pdf";
            response.setHeader("Content-Disposition", "attachment; filename=" + nombreArchivo);
            
            // Generar PDF
            Document document = new Document(PageSize.A4.rotate());
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, baos);
            
            document.open();
            generarCertificadoCompleto(document, info);
            document.close();
            
            // Enviar PDF
            response.setContentLength(baos.size());
            OutputStream os = response.getOutputStream();
            baos.writeTo(os);
            os.flush();
            
            System.out.println("✅ DEBUG: Certificado PDF generado exitosamente");
            
        } catch (Exception e) {
            System.err.println("❌ ERROR: " + e.getMessage());
            e.printStackTrace();
            
            // En caso de error, generar certificado con datos básicos
            try {
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "attachment; filename=certificado_error.pdf");
                
                Document document = new Document(PageSize.A4.rotate());
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                PdfWriter.getInstance(document, baos);
                
                document.open();
                generarCertificadoCompleto(document, crearDatosPrueba());
                document.close();
                
                response.setContentLength(baos.size());
                OutputStream os = response.getOutputStream();
                baos.writeTo(os);
                os.flush();
                
            } catch (Exception ex) {
                response.setContentType("text/plain");
                response.getWriter().println("Error grave: " + ex.getMessage());
            }
        }
    }
    
    private Map<String, Object> crearDatosPrueba() {
        Map<String, Object> info = new HashMap<>();
        info.put("nombre_participante", "ELARD RICARDO RODRIGUEZ MARCA");
        info.put("nombre_evento", "20° Festival Latinoamericano de Software Libre");
        info.put("fecha_evento", "04/05/2024");
        info.put("duracion", 400);
        info.put("tipo_participacion", "PARTICIPANTE");
        info.put("tipo_evento", "Conferencia");
        return info;
    }
    
    private void generarCertificadoCompleto(Document document, Map<String, Object> info) throws Exception {
        // Fuentes
        Font fontTitulo = new Font(Font.FontFamily.HELVETICA, 24, Font.BOLD);
        Font fontSubtitulo = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Font fontNormal = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);
        Font fontNegrita = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        Font fontParticipante = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
        
        // Universidad
        Paragraph universidad = new Paragraph("UNIVERSIDAD PRIVADA DE TACNA", fontTitulo);
        universidad.setAlignment(Element.ALIGN_CENTER);
        document.add(universidad);
        
        // Facultad
        Paragraph facultad = new Paragraph("FACULTAD DE INGENIERÍA", fontSubtitulo);
        facultad.setAlignment(Element.ALIGN_CENTER);
        facultad.setSpacingAfter(20);
        document.add(facultad);
        
        
        // Título CERTIFICADO
        Paragraph certTitulo = new Paragraph("CERTIFICADO", fontSubtitulo);
        certTitulo.setAlignment(Element.ALIGN_CENTER);
        certTitulo.setSpacingAfter(30);
        document.add(certTitulo);
        
        // Texto "Se otorga a:"
        Paragraph otorga = new Paragraph("Se otorga a:", fontNormal);
        otorga.setAlignment(Element.ALIGN_CENTER);
        otorga.setSpacingAfter(10);
        document.add(otorga);
        
        // Nombre del participante
        String nombre = (String) info.get("nombre_participante");
        Paragraph nombreParrafo = new Paragraph(nombre != null ? nombre : "PARTICIPANTE", fontParticipante);
        nombreParrafo.setAlignment(Element.ALIGN_CENTER);
        nombreParrafo.setSpacingAfter(20);
        document.add(nombreParrafo);
        
        // "En calidad de:"
        Paragraph calidad = new Paragraph("En calidad de:", fontNormal);
        calidad.setAlignment(Element.ALIGN_CENTER);
        calidad.setSpacingAfter(10);
        document.add(calidad);
        
        // Tipo de participación
        String tipo = (String) info.get("tipo_participacion");
        Paragraph tipoParrafo = new Paragraph(tipo != null ? tipo.toUpperCase() : "PARTICIPANTE", fontSubtitulo);
        tipoParrafo.setAlignment(Element.ALIGN_CENTER);
        tipoParrafo.setSpacingAfter(30);
        document.add(tipoParrafo);
        
        // Información del evento
        String eventoNombre = (String) info.get("nombre_evento");
        String eventoFecha = (String) info.get("fecha_evento");
        Integer duracionMinutos = (Integer) info.get("duracion");
        
        // Convertir a horas académicas (50 min = 1 hora académica)
        int horasAcademicas = 0;
        if (duracionMinutos != null) {
            horasAcademicas = (int) Math.ceil(duracionMinutos / 50.0);
            System.out.println("🔍 DEBUG: " + duracionMinutos + " minutos = " + horasAcademicas + " horas académicas");
        }
        
        Paragraph evento = new Paragraph();
        evento.add(new Phrase("Del evento \"", fontNormal));
        evento.add(new Phrase(eventoNombre != null ? eventoNombre : "Evento", fontNegrita));
        evento.add(new Phrase("\", llevado a cabo el ", fontNormal));
        evento.add(new Phrase(eventoFecha != null ? eventoFecha : "Fecha no disponible", fontNegrita));
        evento.add(new Phrase(", con una duración de ", fontNormal));
        evento.add(new Phrase(horasAcademicas + " horas académicas.", fontNegrita));
        evento.setAlignment(Element.ALIGN_CENTER);
        evento.setSpacingAfter(20);
        document.add(evento);
        
        // Fecha de emisión
        Paragraph fechaEmision = new Paragraph("Tacna, " + java.time.LocalDate.now(), fontNormal);
        fechaEmision.setAlignment(Element.ALIGN_CENTER);
        fechaEmision.setSpacingAfter(10);
        document.add(fechaEmision);
    }
}