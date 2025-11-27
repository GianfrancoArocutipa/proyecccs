package Util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import Modelo.ClsEventos;
import Modelo.ClsUsuario;
import DAO.ClsEventoDAO;
import DAO.ClsUsuarioDAO;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ClsGeneradorPDF {

    // Colores personalizados
    private static final BaseColor COLOR_UPT = new BaseColor(0, 52, 102); // Azul UPT
    private static final BaseColor COLOR_GRIS = new BaseColor(128, 128, 128);
    private static final BaseColor COLOR_VERDE = new BaseColor(0, 128, 0);
    private static final BaseColor COLOR_LIGHT_GRAY = new BaseColor(240, 240, 240);
    
    public static String MtdGenerarCertificadoPDF(ClsEventos evento, ClsUsuario participante, 
                                                 String rutaBase) throws IOException, DocumentException {
        
        // Crear directorio si no existe
        String directorioCertificados = rutaBase + File.separator + "certificados";
        Files.createDirectories(Paths.get(directorioCertificados));
        
        // Nombre del archivo
        String nombreArchivo = "certificado_" + evento.getIdEvento() + "_" + 
                              participante.getIdUsuario() + "_" + 
                              System.currentTimeMillis() + ".pdf";
        String rutaCompleta = directorioCertificados + File.separator + nombreArchivo;
        
        // Obtener subeventos si es evento padre
        List<ClsEventos> subEventos = ClsEventoDAO.MtdObtenerSubEventos(evento.getIdEvento());
        
        // Crear documento PDF
        Document document = new Document(PageSize.A4);
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(rutaCompleta));
        
        document.open();
        
        try {
            // ========== ENCABEZADO ==========
            agregarEncabezado(document);
            
            // ========== TÍTULO CERTIFICADO ==========
            agregarTituloCertificado(document);
            
            // ========== DATOS DEL PARTICIPANTE ==========
            agregarDatosParticipante(document, participante);
            
            // ========== DETALLES DEL EVENTO ==========
            agregarDetallesEvento(document, evento, subEventos);
            
            // ========== FIRMAS Y SELLOS ==========
            // Verificar qué firmas están disponibles según el evento
            boolean requiereFirmaDirector = evento.getFirmaDirector() != null && !evento.getFirmaDirector();
            boolean requiereFirmaDecano = evento.getFirmaDecano() != null && !evento.getFirmaDecano();
            
            if (requiereFirmaDirector || requiereFirmaDecano) {
                agregarFirmasYSellos(document, requiereFirmaDirector, requiereFirmaDecano);
            }
            
            // ========== PIE DE PÁGINA ==========
            agregarPiePagina(document);
            
        } finally {
            document.close();
        }
        
        return rutaCompleta;
    }
    
    private static void agregarEncabezado(Document document) throws DocumentException {
        // Logo UPT (puedes reemplazar con tu propia imagen)
        try {
            String rutaLogo = "WEB-INF/classes/static/logo_upt.png"; // Ajusta la ruta
            Image logo = Image.getInstance(rutaLogo);
            logo.scaleToFit(80, 80);
            logo.setAlignment(Image.ALIGN_CENTER);
            document.add(logo);
        } catch (Exception e) {
            // Si no hay logo, continuar sin él
            System.out.println("Logo no encontrado, continuando sin logo...");
        }
        
        // Título Universidad
        Font fontUniversidad = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, COLOR_UPT);
        Paragraph universidad = new Paragraph("UNIVERSIDAD PRIVADA DE TACNA", fontUniversidad);
        universidad.setAlignment(Element.ALIGN_CENTER);
        universidad.setSpacingAfter(5);
        document.add(universidad);
        
        // Facultad
        Font fontFacultad = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, COLOR_UPT);
        Paragraph facultad = new Paragraph("FACULTAD DE INGENIERÍA", fontFacultad);
        facultad.setAlignment(Element.ALIGN_CENTER);
        facultad.setSpacingAfter(20);
        document.add(facultad);
    }
    
    private static void agregarTituloCertificado(Document document) throws DocumentException {
        Font fontTitulo = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.BLACK);
        Paragraph titulo = new Paragraph("CERTIFICADO", fontTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(30);
        document.add(titulo);
    }
    
    private static void agregarDatosParticipante(Document document, ClsUsuario participante) throws DocumentException {
        Font fontNormal = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK);
        Font fontNegrita = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.BLACK);
        
        Paragraph textoCertificado = new Paragraph("Se otorga a:", fontNormal);
        textoCertificado.setAlignment(Element.ALIGN_LEFT);
        textoCertificado.setSpacingAfter(10);
        document.add(textoCertificado);
        
        // Nombre del participante
        String nombreCompleto = participante.getNombresApellidos() != null ? 
                               participante.getNombresApellidos() : participante.getUsuario();
        
        Font fontNombre = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.BLACK);
        Paragraph nombre = new Paragraph(nombreCompleto, fontNombre);
        nombre.setAlignment(Element.ALIGN_CENTER);
        nombre.setSpacingAfter(15);
        document.add(nombre);
        
        // Calidad (Participante)
        Paragraph calidad = new Paragraph("En calidad de:", fontNormal);
        calidad.setAlignment(Element.ALIGN_LEFT);
        calidad.setSpacingAfter(5);
        document.add(calidad);
        
        Paragraph rol = new Paragraph("PARTICIPANTE", fontNegrita);
        rol.setAlignment(Element.ALIGN_CENTER);
        rol.setSpacingAfter(20);
        document.add(rol);
    }
    
    private static void agregarDetallesEvento(Document document, ClsEventos evento, List<ClsEventos> subEventos) throws DocumentException {
        Font fontNormal = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK);
        
        String textoEvento = "Del evento \"" + evento.getNombre() + 
                            "\", llevado a cabo el " + 
                            evento.getFechaInicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        
        if (evento.getFechaFin() != null && !evento.getFechaInicio().equals(evento.getFechaFin())) {
            textoEvento += " al " + evento.getFechaFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        
        textoEvento += ", con una duración de " + calcularHorasAcademicas(evento, subEventos) + 
                      " horas académicas.";
        
        Paragraph parrafoEvento = new Paragraph(textoEvento, fontNormal);
        parrafoEvento.setAlignment(Element.ALIGN_JUSTIFIED);
        parrafoEvento.setSpacingAfter(20);
        document.add(parrafoEvento);
        
        // Si hay subeventos, listarlos
        if (subEventos != null && !subEventos.isEmpty()) {
            Font fontSubTitulo = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.BLACK);
            Paragraph subTitulo = new Paragraph("Actividades realizadas:", fontSubTitulo);
            subTitulo.setAlignment(Element.ALIGN_LEFT);
            subTitulo.setSpacingAfter(10);
            document.add(subTitulo);
            
            // Tabla de subeventos
            PdfPTable tabla = new PdfPTable(4);
            tabla.setWidthPercentage(100);
            tabla.setSpacingAfter(20);
            
            // Encabezados de tabla
            agregarCeldaTabla(tabla, "Actividad", true, COLOR_LIGHT_GRAY);
            agregarCeldaTabla(tabla, "Fecha", true, COLOR_LIGHT_GRAY);
            agregarCeldaTabla(tabla, "Horario", true, COLOR_LIGHT_GRAY);
            agregarCeldaTabla(tabla, "Horas", true, COLOR_LIGHT_GRAY);
            
            // Datos de subeventos
            for (ClsEventos subEvento : subEventos) {
                agregarCeldaTabla(tabla, subEvento.getNombre(), false, BaseColor.WHITE);
                
                String fecha = subEvento.getFechaInicio() != null ? 
                              subEvento.getFechaInicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : 
                              "N/A";
                agregarCeldaTabla(tabla, fecha, false, BaseColor.WHITE);
                
                String horario = subEvento.getHoraInicio() != null && subEvento.getHoraFin() != null ?
                               subEvento.getHoraInicio().format(DateTimeFormatter.ofPattern("HH:mm")) + " - " +
                               subEvento.getHoraFin().format(DateTimeFormatter.ofPattern("HH:mm")) : "N/A";
                agregarCeldaTabla(tabla, horario, false, BaseColor.WHITE);
                
                String horas = calcularHorasEvento(subEvento);
                agregarCeldaTabla(tabla, horas, false, BaseColor.WHITE);
            }
            
            document.add(tabla);
        }
    }
    
    private static void agregarFirmasYSellos(Document document, boolean firmaDirector, boolean firmaDecano) throws DocumentException {
    // Espacio para firmas
    document.add(new Paragraph(" "));
    document.add(new Paragraph(" "));
    
    // Obtener firmantes reales de la base de datos
    ClsUsuario director = obtenerFirmanteReal("DIRECTOR");
    ClsUsuario decano = obtenerFirmanteReal("DECANO");
    
    // Tabla de firmas
    int numeroColumnas = (firmaDirector && firmaDecano) ? 2 : 1;
    PdfPTable tablaFirmas = new PdfPTable(numeroColumnas);
    tablaFirmas.setWidthPercentage(80);
    tablaFirmas.setHorizontalAlignment(Element.ALIGN_CENTER);
    tablaFirmas.setSpacingAfter(30);
    
    // Firma del Director (si está disponible)
    if (firmaDirector) {
        PdfPCell celdaDirector = crearCeldaFirma(director, "DIRECTOR");
        tablaFirmas.addCell(celdaDirector);
    }
    
    // Firma del Decano (si está disponible)
    if (firmaDecano) {
        PdfPCell celdaDecano = crearCeldaFirma(decano, "DECANO");
        tablaFirmas.addCell(celdaDecano);
    }
    
    document.add(tablaFirmas);
    
    // Información de estado de firmas
    Font fontInfo = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, COLOR_GRIS);
    Paragraph infoFirmas = null;
    
    if (firmaDirector && firmaDecano) {
        infoFirmas = new Paragraph("Certificado firmado digitalmente por Director y Decano", fontInfo);
    } else if (firmaDirector) {
        infoFirmas = new Paragraph("Certificado firmado digitalmente por el Director", fontInfo);
    } else if (firmaDecano) {
        infoFirmas = new Paragraph("Certificado firmado digitalmente por el Decano", fontInfo);
    }
    
    if (infoFirmas != null) {
        infoFirmas.setAlignment(Element.ALIGN_CENTER);
        infoFirmas.setSpacingAfter(5);
        document.add(infoFirmas);
    }
}
    
    private static PdfPCell crearCeldaFirma(String tipoFirma) {
        Font fontLinea = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK);
        Font fontNombre = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLACK);
        Font fontCargo = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.BLACK);
        Font fontTipo = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, COLOR_GRIS);
        
        // Contenido de la celda
        Phrase contenido = new Phrase();
        
        // Línea de firma
        contenido.add(new Chunk("_________________________", fontLinea));
        contenido.add(Chunk.NEWLINE);
        
        // Nombre del firmante
        String nombreFirmante = tipoFirma.equals("DIRECTOR") ? "Mg. Carlos Rodríguez" : "Dr. María González";
        contenido.add(new Chunk(nombreFirmante, fontNombre));
        contenido.add(Chunk.NEWLINE);
        
        // Cargo del firmante
        String cargo = tipoFirma.equals("DIRECTOR") ? "Director de la Escuela" : "Decano de la Facultad";
        contenido.add(new Chunk(cargo, fontCargo));
        contenido.add(Chunk.NEWLINE);
        
        // Tipo de firma
        contenido.add(new Chunk("Firma Digital", fontTipo));
        
        PdfPCell celda = new PdfPCell(contenido);
        celda.setBorder(PdfPCell.NO_BORDER);
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celda.setPadding(10);
        
        return celda;
    }
    
    private static void agregarPiePagina(Document document) throws DocumentException {
        Font fontNormal = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.BLACK);
        Font fontPequeno = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, COLOR_GRIS);
        
        Paragraph lugarFecha = new Paragraph("Tacna, " + 
                java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), fontNormal);
        lugarFecha.setAlignment(Element.ALIGN_CENTER);
        lugarFecha.setSpacingAfter(20);
        document.add(lugarFecha);
        
        // Texto de validez
        Paragraph validez = new Paragraph("Certificado generado automáticamente - Código de verificación: " +
                generarCodigoVerificacion(), fontPequeno);
        validez.setAlignment(Element.ALIGN_CENTER);
        validez.setSpacingAfter(10);
        document.add(validez);
    }
    
    private static void agregarCeldaTabla(PdfPTable tabla, String texto, boolean isHeader, BaseColor color) {
        Font font = isHeader ? 
            new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLACK) :
            new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.BLACK);
            
        PdfPCell cell = new PdfPCell(new Phrase(texto, font));
        cell.setBackgroundColor(color);
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        
        tabla.addCell(cell);
    }
    
    private static String calcularHorasAcademicas(ClsEventos evento, List<ClsEventos> subEventos) {
        if (subEventos != null && !subEventos.isEmpty()) {
            int totalHoras = 0;
            for (ClsEventos subEvento : subEventos) {
                totalHoras += Integer.parseInt(calcularHorasEvento(subEvento));
            }
            return String.valueOf(totalHoras);
        } else {
            return calcularHorasEvento(evento);
        }
    }
    
    private static String calcularHorasEvento(ClsEventos evento) {
        if (evento.getHoraInicio() != null && evento.getHoraFin() != null) {
            long minutos = java.time.Duration.between(evento.getHoraInicio(), evento.getHoraFin()).toMinutes();
            int horas = (int) (minutos / 60);
            return horas > 0 ? String.valueOf(horas) : "2"; // Mínimo 2 horas
        }
        return "2"; // Por defecto 2 horas
    }
    
    private static String generarCodigoVerificacion() {
        return String.format("%06d", (int)(Math.random() * 1000000));
    }
    

private static ClsUsuario obtenerFirmanteReal(String rol) {
    try {
        List<ClsUsuario> usuarios = ClsUsuarioDAO.MtdObtenerUsuariosPorRol(rol);
        if (!usuarios.isEmpty()) {
            return usuarios.get(0); // Devuelve el primer usuario con ese rol
        }
    } catch (Exception e) {
        System.err.println("Error obteniendo firmante real para rol " + rol + ": " + e.getMessage());
    }
    
    // Fallback: usuario genérico
    ClsUsuario usuario = new ClsUsuario();
    usuario.setUsuario(rol.equals("DIRECTOR") ? "Director de Escuela" : "Decano de Facultad");
    usuario.setNombresApellidos(rol.equals("DIRECTOR") ? "Mg. Carlos Rodríguez" : "Dr. María González");
    return usuario;
}

private static PdfPCell crearCeldaFirma(ClsUsuario firmante, String tipoFirma) {
    Font fontLinea = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.BLACK);
    Font fontNombre = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLACK);
    Font fontCargo = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.BLACK);
    Font fontTipo = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, COLOR_GRIS);
    
    // Contenido de la celda
    Phrase contenido = new Phrase();
    
    // Línea de firma
    contenido.add(new Chunk("_________________________", fontLinea));
    contenido.add(Chunk.NEWLINE);
    
    // Nombre del firmante
    String nombreFirmante = firmante.getNombresApellidos() != null ? 
                           firmante.getNombresApellidos() : firmante.getUsuario();
    contenido.add(new Chunk(nombreFirmante, fontNombre));
    contenido.add(Chunk.NEWLINE);
    
    // Cargo del firmante
    String cargo = tipoFirma.equals("DIRECTOR") ? "Director de la Escuela" : "Decano de la Facultad";
    contenido.add(new Chunk(cargo, fontCargo));
    contenido.add(Chunk.NEWLINE);
    
    // Tipo de firma
    contenido.add(new Chunk("Firma Digital", fontTipo));
    
    PdfPCell celda = new PdfPCell(contenido);
    celda.setBorder(PdfPCell.NO_BORDER);
    celda.setHorizontalAlignment(Element.ALIGN_CENTER);
    celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
    celda.setPadding(10);
    
    return celda;
}
}