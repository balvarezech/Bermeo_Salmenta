package util;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TxostenEsportatzaileaTest {

    @TempDir
    Path tempDir;

    @Test
    void esportatuExcelEtaPdfSalmentakTxostenaTest() throws Exception {
        String[] zutabeak = {
                "ID Salmenta", "Data", "Saltzailea", "ID Artikulua", "Artikulua",
                "Artikuluaren Deskribapena", "Kantitatea", "Prezioa (€)", "Subtotala (€)", "Salmenta Totala (€)"
        };
        Object[][] datuak = {
                {"101", "2026-12-01", "Mikel", "LI-001", "Bermeoko Historia", "Herriko historia liburua", "2", "18.50", "37.00", "49.00"},
                {"101", "2026-12-01", "Mikel", "CD-001", "Bermeoko Kantak", "Musika tradizionala", "1", "12.00", "12.00", "49.00"}
        };

        File xlsxFile = tempDir.resolve("salmentak_test.xlsx").toFile();
        TxostenEsportatzailea.esportatuExcel(xlsxFile, "Salmentak", zutabeak, datuak, 8);
        assertTrue(xlsxFile.exists() && xlsxFile.length() > 0);

        try (FileInputStream fis = new FileInputStream(xlsxFile);
             XSSFWorkbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheetAt(0);
            assertEquals("ID Salmenta", sheet.getRow(2).getCell(0).getStringCellValue());
            assertEquals("Artikuluaren Deskribapena", sheet.getRow(2).getCell(5).getStringCellValue());
            assertEquals("Herriko historia liburua", sheet.getRow(3).getCell(5).getStringCellValue());
            assertEquals(49.0, sheet.getRow(5).getCell(8).getNumericCellValue(), 0.01);
        }

        File pdfFile = tempDir.resolve("salmentak_test.pdf").toFile();
        TxostenEsportatzailea.esportatuPDF(pdfFile, "Salmentak", zutabeak, datuak);
        assertTrue(pdfFile.exists() && pdfFile.length() > 100);
        byte[] bytes = Files.readAllBytes(pdfFile.toPath());
        assertEquals("%PDF-", new String(bytes, 0, 5));
    }
}
