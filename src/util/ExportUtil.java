package util;

import javax.swing.JTable;
import javax.swing.table.TableModel;
import java.io.FileOutputStream;
import java.io.File;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExportUtil {

    // Export ke PDF
    public static void exportToPDF(JTable table, String filePath) {
        try {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            Paragraph title = new Paragraph("Laporan Keuangan",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            PdfPTable pdfTable = new PdfPTable(table.getColumnCount());
            pdfTable.setWidthPercentage(100);

            // Header
            for (int i = 0; i < table.getColumnCount(); i++) {
                PdfPCell cell = new PdfPCell(new Phrase(table.getColumnName(i)));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                pdfTable.addCell(cell);
            }

            // Data
            TableModel model = table.getModel();
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object value = model.getValueAt(r, c);
                    pdfTable.addCell(value == null ? "" : value.toString());
                }
            }

            document.add(pdfTable);
            document.close();

            javax.swing.JOptionPane.showMessageDialog(null,
                    "Export PDF berhasil: " + filePath);

        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null,
                    "Gagal export PDF: " + e.getMessage());
        }
    }

    // Export ke Excel (XLSX)
    public static void exportToXLSX(JTable table, String filePath) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Laporan Keuangan");
            TableModel model = table.getModel();

            // Header
            Row header = sheet.createRow(0);
            for (int i = 0; i < model.getColumnCount(); i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(model.getColumnName(i));

                CellStyle style = workbook.createCellStyle();
                org.apache.poi.ss.usermodel.Font excelFont = workbook.createFont();
                excelFont.setBold(true);
                style.setFont(excelFont);
                cell.setCellStyle(style);
            }

            // Data
            for (int r = 0; r < model.getRowCount(); r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object value = model.getValueAt(r, c);
                    row.createCell(c).setCellValue(
                            value == null ? "" : value.toString());
                }
            }

            // Autosize kolom
            for (int i = 0; i < model.getColumnCount(); i++) {
                sheet.autoSizeColumn(i);
            }

            // Simpan file
            FileOutputStream out = new FileOutputStream(new File(filePath));
            workbook.write(out);
            out.close();

            javax.swing.JOptionPane.showMessageDialog(null,
                    "Export XLSX berhasil: " + filePath);

        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null,
                    "Gagal export XLSX: " + e.getMessage());
        }
    }
}
