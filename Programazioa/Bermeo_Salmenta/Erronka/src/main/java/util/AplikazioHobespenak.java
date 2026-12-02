package util;

import dao.Konexioa;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Properties;

/**
 * Aplikazioaren erabiltzaile-hobespenak (gaia eta hizkuntza) kudeatzen ditu,
 * config.properties fitxategian gordeta eta datu-basearen ezarpenak errespetatuz.
 */
public final class AplikazioHobespenak {

    public static final String KEY_THEME = "ui.theme";
    public static final String KEY_LANG = "ui.lang";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";
    public static final String LANG_EU = "eu";
    public static final String LANG_ES = "es";

    private static volatile boolean moduIluna = false;
    private static volatile String hizkuntza = LANG_EU;
    private static volatile File testConfigFileOverride = null;

    private AplikazioHobespenak() {
    }

    /**
     * Testetarako konfigurazio fitxategi alternatibo bat ezartzen du (benetako config.properties ez ukitzeko).
     */
    public static synchronized void setTestConfigFile(File file) {
        testConfigFileOverride = file;
    }

    /**
     * Testetako override-a kendu eta lehenetsitako balioetara itzultzen da.
     */
    public static synchronized void resetTestConfigFile() {
        testConfigFileOverride = null;
        moduIluna = false;
        hizkuntza = LANG_EU;
    }

    private static File lortuConfigFitxategia() {
        if (testConfigFileOverride != null) {
            return testConfigFileOverride;
        }
        return Konexioa.getConfigFile();
    }

    /**
     * config.properties fitxategitik gaia eta hizkuntza kargatzen ditu.
     */
    public static synchronized void kargatu() {
        File file = lortuConfigFitxategia();
        Properties props = new Properties();
        if (file != null && file.exists()) {
            try (FileInputStream fis = new FileInputStream(file)) {
                props.load(fis);
            } catch (IOException ignored) {
            }
        }
        String theme = props.getProperty(KEY_THEME, THEME_LIGHT).trim().toLowerCase(Locale.ROOT);
        moduIluna = THEME_DARK.equals(theme);

        String lang = props.getProperty(KEY_LANG, LANG_EU).trim().toLowerCase(Locale.ROOT);
        hizkuntza = LANG_ES.equals(lang) ? LANG_ES : LANG_EU;
    }

    public static boolean isModuIluna() {
        return moduIluna;
    }

    public static synchronized void setModuIluna(boolean iluna) {
        moduIluna = iluna;
        gordeEzarpenak();
    }

    public static String getHizkuntza() {
        return hizkuntza;
    }

    public static synchronized void setHizkuntza(String kodea) {
        String garbia = kodea == null ? LANG_EU : kodea.trim().toLowerCase(Locale.ROOT);
        hizkuntza = LANG_ES.equals(garbia) ? LANG_ES : LANG_EU;
        gordeEzarpenak();
    }

    private static void gordeEzarpenak() {
        File file = lortuConfigFitxategia();
        if (file == null) {
            return;
        }
        Properties props = new Properties();
        if (file.exists()) {
            try (FileInputStream fis = new FileInputStream(file)) {
                props.load(fis);
            } catch (IOException ignored) {
            }
        }
        props.setProperty(KEY_THEME, moduIluna ? THEME_DARK : THEME_LIGHT);
        props.setProperty(KEY_LANG, hizkuntza);

        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (FileOutputStream fos = new FileOutputStream(file)) {
            props.store(fos, "Bermeo Salmenta - Aplikazioaren Konfigurazioa");
        } catch (IOException e) {
            System.err.println("Ezin izan dira UI hobespenak gorde: " + e.getMessage());
        }
    }
}
