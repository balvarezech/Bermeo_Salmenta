package util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.swing.table.TableModel;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Txostenak eta taulak Excel (.xlsx) eta PDF (.pdf) formatuetan esportatzeko utilitatea.
 */
public class TxostenEsportatzailea {

    private static final Color NAVY_COLOR = new Color(0, 51, 102);
    private static final Color ZEBRA_COLOR = new Color(248, 250, 252);
    private static final Color BORDER_COLOR = new Color(203, 213, 225);

    /**
     * TableModel batetik datu matrizea erauzten du.
     */
    public static Object[][] ateraDatuak(TableModel model, int zutabeKopurua) {
        int rows = model.getRowCount();
        Object[][] datuak = new Object[rows][zutabeKopurua];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < zutabeKopurua; j++) {
                datuak[i][j] = model.getValueAt(i, j);
            }
        }
        return datuak;
    }

    /**
     * Datuak Excel (.xlsx) fitxategi formatudun batera esportatzen ditu Apache POI erabiliz.
     */
    public static void esportatuExcel(File fitxategia, String izenburua, String[] zutabeak,
                                      Object[][] datuak, Integer totalZutabeIndizea) throws IOException {
        if (zutabeak == null || zutabeak.length == 0) {
            throw new IllegalArgumentException("Zutabeak ezin dira hutsik egon.");
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            String orriIzena = (izenburua != null && !izenburua.trim().isEmpty())
                    ? izenburua.trim().replaceAll("[\\\\/?*\\[\\]:]", "_")
                    : I18n.t("export.default.sheet");
            if (orriIzena.length() > 31) {
                orriIzena = orriIzena.substring(0, 31);
            }
            Sheet sheet = workbook.createSheet(orriIzena);

            DataFormat dataFormat = workbook.createDataFormat();

            // Tituluaren estiloa
            XSSFCellStyle titleStyle = workbook.createCellStyle();
            XSSFFont titleFont = workbook.createFont();
            titleFont.setFontName("Calibri");
            titleFont.setFontHeightInPoints((short) 14);
            titleFont.setBold(true);
            titleFont.setColor(new XSSFColor(new byte[]{0, 51, 102}, null));
            titleStyle.setFont(titleFont);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // Azpitituluaren estiloa
            XSSFCellStyle subtitleStyle = workbook.createCellStyle();
            XSSFFont subtitleFont = workbook.createFont();
            subtitleFont.setFontName("Calibri");
            subtitleFont.setFontHeightInPoints((short) 10);
            subtitleFont.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
            subtitleStyle.setFont(subtitleFont);

            // Goiburuaren estiloa
            XSSFCellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(new XSSFColor(new byte[]{0, 51, 102}, null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.LEFT);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            apliBorder(headerStyle, BorderStyle.THIN);
            XSSFFont headerFont = workbook.createFont();
            headerFont.setFontName("Calibri");
            headerFont.setFontHeightInPoints((short) 11);
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);

            // Datu estiloak (zuria eta zebra)
            XSSFCellStyle evenText = sortuDatuEstiloa(workbook, false, null);
            XSSFCellStyle oddText = sortuDatuEstiloa(workbook, true, null);
            XSSFCellStyle evenMoney = sortuDatuEstiloa(workbook, false, dataFormat.getFormat("#,##0.00 \"€\""));
            XSSFCellStyle oddMoney = sortuDatuEstiloa(workbook, true, dataFormat.getFormat("#,##0.00 \"€\""));
            XSSFCellStyle evenInt = sortuDatuEstiloa(workbook, false, dataFormat.getFormat("#,##0"));
            XSSFCellStyle oddInt = sortuDatuEstiloa(workbook, true, dataFormat.getFormat("#,##0"));

            // Titulu errenkada
            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(26);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(I18n.t("app.entity").toUpperCase() + " - "
                    + (izenburua != null ? izenburua.toUpperCase() : I18n.t("export.default.sheet").toUpperCase()));
            titleCell.setCellStyle(titleStyle);
            if (zutabeak.length > 1) {
                sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, zutabeak.length - 1));
            }

            // Data eta kopuru errenkada
            Row subRow = sheet.createRow(1);
            subRow.setHeightInPoints(18);
            Cell subCell = subRow.createCell(0);
            String ordua = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            int rowCount = datuak != null ? datuak.length : 0;
            subCell.setCellValue(I18n.tf("export.created.at", ordua, rowCount));
            subCell.setCellStyle(subtitleStyle);
            if (zutabeak.length > 1) {
                sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, zutabeak.length - 1));
            }

            // Goiburua (2. errenkada)
            Row headerRow = sheet.createRow(2);
            headerRow.setHeightInPoints(24);
            for (int c = 0; c < zutabeak.length; c++) {
                Cell cell = headerRow.createCell(c);
                cell.setCellValue(zutabeak[c]);
                cell.setCellStyle(headerStyle);
            }

            double totalBatura = 0.0;

            // Datuak
            if (datuak != null) {
                for (int r = 0; r < datuak.length; r++) {
                    Row row = sheet.createRow(r + 3);
                    row.setHeightInPoints(20);
                    boolean zebra = (r % 2 == 1);

                    for (int c = 0; c < zutabeak.length; c++) {
                        Cell cell = row.createCell(c);
                        Object rawVal = (c < datuak[r].length) ? datuak[r][c] : "";
                        String strVal = rawVal != null ? rawVal.toString().trim() : "";
                        String colHeader = zutabeak[c] != null ? zutabeak[c] : "";

                        if (daDiruZutabea(colHeader)) {
                            Double num = saiatuDouble(strVal);
                            if (num != null) {
                                cell.setCellValue(num);
                                cell.setCellStyle(zebra ? oddMoney : evenMoney);
                                if (totalZutabeIndizea != null && totalZutabeIndizea == c) {
                                    totalBatura += num;
                                }
                                continue;
                            }
                        } else if (daOsoaZutabea(colHeader)) {
                            Integer numInt = saiatuInt(strVal);
                            if (numInt != null) {
                                cell.setCellValue(numInt);
                                cell.setCellStyle(zebra ? oddInt : evenInt);
                                if (totalZutabeIndizea != null && totalZutabeIndizea == c) {
                                    totalBatura += numInt;
                                }
                                continue;
                            }
                        }

                        cell.setCellValue(strVal);
                        cell.setCellStyle(zebra ? oddText : evenText);
                    }
                }
            }

            // Total errenkada (eskatu bada)
            if (totalZutabeIndizea != null && totalZutabeIndizea >= 0 && totalZutabeIndizea < zutabeak.length && rowCount > 0) {
                int totalRowIdx = rowCount + 3;
                Row totalRow = sheet.createRow(totalRowIdx);
                totalRow.setHeightInPoints(24);

                XSSFCellStyle totalStyle = workbook.createCellStyle();
                totalStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 226, (byte) 232, (byte) 240}, null));
                totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                apliBorder(totalStyle, BorderStyle.MEDIUM);
                XSSFFont totalFont = workbook.createFont();
                totalFont.setFontName("Calibri");
                totalFont.setFontHeightInPoints((short) 11);
                totalFont.setBold(true);
                totalStyle.setFont(totalFont);
                totalStyle.setDataFormat(dataFormat.getFormat("#,##0.00 \"€\""));

                for (int c = 0; c < zutabeak.length; c++) {
                    Cell cell = totalRow.createCell(c);
                    cell.setCellStyle(totalStyle);
                    if (c == totalZutabeIndizea - 1 || (totalZutabeIndizea == 0 && c == 0)) {
                        cell.setCellValue(I18n.t("export.total.label"));
                    } else if (c == totalZutabeIndizea) {
                        cell.setCellValue(totalBatura);
                    }
                }
            }

            sheet.createFreezePane(0, 3);
            if (rowCount > 0) {
                sheet.setAutoFilter(new CellRangeAddress(2, rowCount + 2, 0, zutabeak.length - 1));
            }

            for (int c = 0; c < zutabeak.length; c++) {
                sheet.autoSizeColumn(c);
                int width = sheet.getColumnWidth(c) + 512;
                int minW = 12 * 256;
                int maxW = 48 * 256;
                sheet.setColumnWidth(c, Math.max(minW, Math.min(width, maxW)));
            }

            try (FileOutputStream fos = new FileOutputStream(fitxategia)) {
                workbook.write(fos);
            }
        }
    }

    /**
     * Datuak PDF formatura esportatzen ditu OpenPDF erabiliz.
     */
    public static void esportatuPDF(File fitxategia, String izenburua, String[] zutabeak, Object[][] datuak) throws IOException {
        if (zutabeak == null || zutabeak.length == 0) {
            throw new IllegalArgumentException("Zutabeak ezin dira hutsik egon.");
        }

        Document doc = new Document(zutabeak.length > 6 ? PageSize.A4.rotate() : PageSize.A4, 24, 24, 30, 30);
        try (FileOutputStream fos = new FileOutputStream(fitxategia)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, NAVY_COLOR);
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(100, 116, 139));
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Color.WHITE);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 8f, new Color(30, 41, 59));

            Paragraph title = new Paragraph(I18n.t("app.entity").toUpperCase() + " - "
                    + (izenburua != null ? izenburua.toUpperCase() : I18n.t("export.default.sheet").toUpperCase()), titleFont);
            title.setSpacingAfter(4f);
            doc.add(title);

            String dataGaur = LocalDate.now().toString();
            int rowCount = datuak != null ? datuak.length : 0;
            Paragraph meta = new Paragraph(I18n.tf("export.created.at", dataGaur, rowCount), subFont);
            meta.setSpacingAfter(12f);
            doc.add(meta);

            PdfPTable table = new PdfPTable(zutabeak.length);
            table.setWidthPercentage(100f);
            table.setHeaderRows(1);

            for (String col : zutabeak) {
                PdfPCell cell = new PdfPCell(new Phrase(col, headerFont));
                cell.setBackgroundColor(NAVY_COLOR);
                cell.setBorderColor(NAVY_COLOR);
                cell.setPadding(6f);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                table.addCell(cell);
            }

            if (datuak != null) {
                for (int r = 0; r < datuak.length; r++) {
                    Color rowBg = (r % 2 == 1) ? ZEBRA_COLOR : Color.WHITE;
                    for (int c = 0; c < zutabeak.length; c++) {
                        Object rawVal = (c < datuak[r].length) ? datuak[r][c] : "";
                        String strVal = rawVal != null ? rawVal.toString() : "";
                        PdfPCell cell = new PdfPCell(new Phrase(strVal, cellFont));
                        cell.setBackgroundColor(rowBg);
                        cell.setBorderColor(BORDER_COLOR);
                        cell.setPadding(5f);
                        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                        if (daDiruZutabea(zutabeak[c]) || daOsoaZutabea(zutabeak[c])) {
                            cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                        }
                        table.addCell(cell);
                    }
                }
            }

            doc.add(table);
            doc.close();
        } catch (Exception e) {
            throw new IOException("Errorea PDF fitxategia sortzean: " + e.getMessage(), e);
        }
    }

    private static XSSFCellStyle sortuDatuEstiloa(XSSFWorkbook wb, boolean zebra, Short dataFormatId) {
        XSSFCellStyle style = wb.createCellStyle();
        if (zebra) {
            style.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 248, (byte) 250, (byte) 252}, null));
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        XSSFFont font = wb.createFont();
        font.setFontName("Calibri");
        font.setFontHeightInPoints((short) 10);
        style.setFont(font);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        apliBorder(style, BorderStyle.THIN);
        if (dataFormatId != null) {
            style.setDataFormat(dataFormatId);
            style.setAlignment(HorizontalAlignment.RIGHT);
        } else {
            style.setAlignment(HorizontalAlignment.LEFT);
        }
        return style;
    }

    private static void apliBorder(CellStyle style, BorderStyle border) {
        style.setBorderTop(border);
        style.setBorderBottom(border);
        style.setBorderLeft(border);
        style.setBorderRight(border);
        style.setTopBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setLeftBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setRightBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
    }

    private static boolean daDiruZutabea(String header) {
        if (header == null) return false;
        String h = header.toLowerCase();
        return h.contains("€") || h.contains("prezioa") || h.contains("precio")
                || h.contains("subtotala") || h.contains("subtotal")
                || h.contains("totala") || h.contains("total");
    }

    private static boolean daOsoaZutabea(String header) {
        if (header == null) return false;
        String h = header.toLowerCase();
        return h.equals("kantitatea") || h.equals("cantidad")
                || h.equals("stock") || h.equals("erreserbatuta") || h.equals("reservado") || h.equals("apartado")
                || h.equals("minimoa") || h.equals("mínimo")
                || h.equals("st.min") || h.equals("st. min") || h.equals("st.mín") || h.equals("st. mín")
                || h.equals("id salmenta") || h.equals("id venta")
                || h.equals("id mugimendua") || h.equals("id movimiento")
                || h.equals("lerroak") || h.equals("líneas")
                || h.equals("unitateak") || h.equals("unidades");
    }

    private static Double saiatuDouble(String s) {
        if (s == null || s.isEmpty() || "-".equals(s)) return null;
        try {
            return Double.parseDouble(s.replace("€", "").replace(",", ".").trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer saiatuInt(String s) {
        if (s == null || s.isEmpty() || "-".equals(s)) return null;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
