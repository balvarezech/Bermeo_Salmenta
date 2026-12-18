package Logger;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Errore-fitxategiak mota guztietako salbuespenak eta ustekabeko erroreak jasotzen ditu.
 * Jarduera-logak erabiltzaileek egiten dituzten ekintza guztiak erregistratzen ditu.
 */
public class LoggerHtml {

    private static final String LOG_FILE = "log.html";
    private static volatile boolean fileWritable = true;

    private static synchronized void initLogFile() {
        if (!fileWritable) return;
        File file = new File(LOG_FILE);
        if (!file.exists()) {
            try (Writer fw = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                fw.write("<!DOCTYPE html>\n");
                fw.write("<html lang=\"eu\">\n");
                fw.write("<head>\n");
                fw.write("<meta charset=\"UTF-8\">\n");
                fw.write("<title>Aplikazioaren Log-ak</title>\n");
                fw.write("<style>\n");
                fw.write("body { font-family: Arial, sans-serif; margin: 20px; }\n");
                fw.write("table { width: 100%; border-collapse: collapse; margin-top: 20px; }\n");
                fw.write("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }\n");
                fw.write("th { background-color: #f2f2f2; }\n");
                fw.write(".error { background-color: #ffe6e6; }\n");
                fw.write(".info { background-color: #e6ffe6; }\n");
                fw.write("</style>\n");
                fw.write("</head>\n");
                fw.write("<body>\n");
                fw.write("<h2>Aplikazioaren Erregistroa (Log-a)</h2>\n");
                fw.write("<table>\n");
                fw.write("<tr><th>Data eta Ordua</th><th>Mota</th><th>Deskribapena</th></tr>\n");
            } catch (IOException e) {
                fileWritable = false;
                System.err.println("Errorea log fitxategia sortzean: " + e.getMessage());
            }
        }
    }

    public static synchronized void logActivity(String ekintza) {
        initLogFile();
        if (!fileWritable) return;
        try (Writer fw = new OutputStreamWriter(new FileOutputStream(LOG_FILE, true), StandardCharsets.UTF_8)) {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            fw.write("<tr class=\"info\"><td>" + timestamp + "</td><td>Jarduera</td><td>" + escapeHtml(ekintza) + "</td></tr>\n");
        } catch (IOException e) {
            fileWritable = false;
            System.err.println("Errorea jarduera log-ean idaztean: " + e.getMessage());
        }
    }

    public static synchronized void logError(String errorea, Exception ex) {
        initLogFile();
        if (!fileWritable) return;
        try (Writer fw = new OutputStreamWriter(new FileOutputStream(LOG_FILE, true), StandardCharsets.UTF_8)) {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            String errorMessage = errorea != null ? errorea : "";
            if (ex != null) {
                errorMessage += " - Salbuespena: " + ex.toString();
            }
            fw.write("<tr class=\"error\"><td>" + timestamp + "</td><td>Errorea</td><td>" + escapeHtml(errorMessage) + "</td></tr>\n");
        } catch (IOException e) {
            fileWritable = false;
            System.err.println("Errorea errore log-ean idaztean: " + e.getMessage());
        }
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
