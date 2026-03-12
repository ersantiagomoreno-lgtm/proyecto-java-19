/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reportepdffinal;

import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

// Importaciones de la librería OpenPDF
import com.openpdf.text.Document;
import com.openpdf.text.Font;
import com.openpdf.text.FontFactory;
import com.openpdf.text.PageSize;
import com.openpdf.text.Paragraph;
import com.openpdf.text.Phrase;
import com.openpdf.text.pdf.PdfPTable;
import com.openpdf.text.pdf.PdfPCell;
import com.openpdf.text.pdf.PdfWriter;


public class GenerarReportes {

    public void generarPDF(Connection conn) {
        // Usamos try-with-resources para asegurarnos de que el documento se cierre
        try (Document document = new Document(PageSize.A4)) {
            
            // 1. Definir el archivo de salida
            PdfWriter.getInstance(document, new FileOutputStream("ReporteAdmitidos.pdf"));
            document.open();
            
            // Fuentes para el documento
            Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font fontSubtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font fontCuerpo = FontFactory.getFont(FontFactory.HELVETICA, 10);

            // Título principal
            Paragraph titulo = new Paragraph("Reporte de Admitidos Unillanos", fontTitulo);
            titulo.setAlignment(Paragraph.ALIGN_CENTER);
            document.add(titulo);
            document.add(new Paragraph(" ")); // Espacio

            // --- Reporte #1: Cantidad admitidos por programa ---
            //
            Paragraph subtitulo1 = new Paragraph("Reporte #1: Admitidos por Programa", fontSubtitulo);
            subtitulo1.setSpacingAfter(10);
            document.add(subtitulo1);

            // Crear tabla de 2 columnas
            PdfPTable tabla1 = new PdfPTable(2);
            tabla1.setWidthPercentage(100);
            
            // Encabezados de tabla
            PdfPCell celdaProg = new PdfPCell(new Phrase("Programa", fontHeader));
            PdfPCell celdaCant = new PdfPCell(new Phrase("Cantidad", fontHeader));
            tabla1.addCell(celdaProg);
            tabla1.addCell(celdaCant);

            // Consulta SQL para Reporte 1
            String sql1 = "SELECT PROGRAMA, COUNT(*) AS Cantidad " +
                          "FROM admitidos " +
                          "GROUP BY PROGRAMA " +
                          "ORDER BY Cantidad DESC";

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql1)) {
                
                while (rs.next()) {
                    tabla1.addCell(new Phrase(rs.getString("PROGRAMA"), fontCuerpo));
                    tabla1.addCell(new Phrase(String.valueOf(rs.getInt("Cantidad")), fontCuerpo));
                }
            }
            document.add(tabla1);


            // --- Reporte #2: Cantidad de hombres y mujeres por facultad ---
            //
            document.add(new Paragraph(" ")); // Espacio
            Paragraph subtitulo2 = new Paragraph("Reporte #2: Hombres y Mujeres por Facultad", fontSubtitulo);
            subtitulo2.setSpacingAfter(10);
            document.add(subtitulo2);

            // Crear tabla de 3 columnas
            PdfPTable tabla2 = new PdfPTable(3);
            tabla2.setWidthPercentage(100);

            // Encabezados de tabla
            PdfPCell celdaFac = new PdfPCell(new Phrase("Facultad", fontHeader));
            PdfPCell celdaHom = new PdfPCell(new Phrase("Hombres", fontHeader));
            PdfPCell celdaMuj = new PdfPCell(new Phrase("Mujeres", fontHeader));
            tabla2.addCell(celdaFac);
            tabla2.addCell(celdaHom);
            tabla2.addCell(celdaMuj);

            // Consulta SQL para Reporte 2 (Usamos CASE para pivotar los datos)
            String sql2 = "SELECT FACULTAD, " +
                          "SUM(CASE WHEN GENERO = 'MASCULINO' THEN 1 ELSE 0 END) AS Hombres, " +
                          "SUM(CASE WHEN GENERO = 'FEMENINO' THEN 1 ELSE 0 END) AS Mujeres " +
                          "FROM admitidos " +
                          "GROUP BY FACULTAD " +
                          "ORDER BY FACULTAD";
            
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql2)) {
                
                while (rs.next()) {
                    tabla2.addCell(new Phrase(rs.getString("FACULTAD"), fontCuerpo));
                    tabla2.addCell(new Phrase(String.valueOf(rs.getInt("Hombres")), fontCuerpo));
                    tabla2.addCell(new Phrase(String.valueOf(rs.getInt("Mujeres")), fontCuerpo));
                }
            }
            document.add(tabla2);

            System.out.println("PDF 'ReporteAdmitidos.pdf' generado exitosamente.");

        } catch (Exception e) {
            System.err.println("Error al generar el PDF:");
            e.printStackTrace();
        }
    }
}