package util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.Set;

/**
 * Aplikazioaren nazioartekotzea (Euskara / Gaztelania) kudeatzen duen laguntzailea.
 * UTF-8 kodeketa bermatzen du eta sistemaren locale lehenetsira jaustea eragozten du.
 */
public final class I18n {

    public static final String EU = "eu";
    public static final String ES = "es";
    private static final String BUNDLE_BASE = "i18n.messages";

    private static volatile String unekoHizkuntza = EU;
    private static volatile ResourceBundle unekoBundle = kargatuBundle(EU);

    private I18n() {
    }

    private static ResourceBundle kargatuBundle(String lang) {
        Locale locale = ES.equals(lang) ? new Locale("es") : new Locale("eu");
        return ResourceBundle.getBundle(BUNDLE_BASE, locale, new Utf8Control());
    }

    public static synchronized void setHizkuntza(String kodea) {
        String garbia = kodea == null ? EU : kodea.trim().toLowerCase(Locale.ROOT);
        unekoHizkuntza = ES.equals(garbia) ? ES : EU;
        unekoBundle = kargatuBundle(unekoHizkuntza);
    }

    public static String getHizkuntza() {
        return unekoHizkuntza;
    }

    public static boolean isCastellano() {
        return ES.equals(unekoHizkuntza);
    }

    public static Set<String> getGakoak() {
        return unekoBundle.keySet();
    }

    public static String t(String gakoa) {
        if (gakoa == null) {
            return "";
        }
        try {
            return unekoBundle.getString(gakoa);
        } catch (MissingResourceException e) {
            return gakoa;
        }
    }

    public static String tf(String gakoa, Object... args) {
        String txantiloia = t(gakoa);
        if (args == null || args.length == 0) {
            return txantiloia;
        }
        try {
            return String.format(Locale.US, txantiloia, args);
        } catch (Exception e) {
            return txantiloia;
        }
    }

    private static final class Utf8Control extends ResourceBundle.Control {
        @Override
        public Locale getFallbackLocale(String baseName, Locale locale) {
            // Ez egin fallback sistemaren locale-ra (adib. Windows es_ES denean 'eu' mantentzeko)
            return null;
        }

        @Override
        public ResourceBundle newBundle(String baseName, Locale locale, String format, ClassLoader loader, boolean reload)
                throws IllegalAccessException, InstantiationException, IOException {
            String bundleName = toBundleName(baseName, locale);
            String resourceName = toResourceName(bundleName, "properties");
            InputStream stream = null;
            if (reload) {
                URL url = loader.getResource(resourceName);
                if (url != null) {
                    URLConnection connection = url.openConnection();
                    if (connection != null) {
                        connection.setUseCaches(false);
                        stream = connection.getInputStream();
                    }
                }
            } else {
                stream = loader.getResourceAsStream(resourceName);
            }
            if (stream != null) {
                try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    return new PropertyResourceBundle(reader);
                }
            }
            return null;
        }
    }
}
