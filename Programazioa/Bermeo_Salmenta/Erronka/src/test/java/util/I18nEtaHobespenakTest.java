package util;

import dao.Konexioa;
import model.ArtikuluMota;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class I18nEtaHobespenakTest {

    @AfterEach
    void garbitu() {
        I18n.setHizkuntza(I18n.EU);
        AplikazioHobespenak.resetTestConfigFile();
        Konexioa.clearCustomJdbcUrl();
    }

    @Test
    void testI18nGakoParekidetasunaEtaArtikuluMotaBihurketak() {
        I18n.setHizkuntza(I18n.EU);
        Set<String> euKeys = new HashSet<>(I18n.getGakoak());
        assertFalse(euKeys.isEmpty());
        assertEquals("Hasiera", I18n.t("admin.menu.home"));

        I18n.setHizkuntza(I18n.ES);
        Set<String> esKeys = new HashSet<>(I18n.getGakoak());
        assertEquals("Inicio", I18n.t("admin.menu.home"));

        Set<String> missingInEs = new HashSet<>(euKeys);
        missingInEs.removeAll(esKeys);
        assertTrue(missingInEs.isEmpty(), "Gaztelanian falta diren gakoak: " + missingInEs);

        Set<String> missingInEu = new HashSet<>(esKeys);
        missingInEu.removeAll(euKeys);
        assertTrue(missingInEu.isEmpty(), "Euskaran falta diren gakoak: " + missingInEu);

        // ArtikuluMota bi hizkuntzetan ondo normalizatzen dela ziurtatu
        assertEquals("liburua", ArtikuluMota.motaDatuBasera("Libro"));
        assertEquals("liburua", ArtikuluMota.motaDatuBasera("Liburua"));
        assertEquals("Guztiak", ArtikuluMota.motaDatuBasera("Todos"));
        assertEquals("SA", ArtikuluMota.aurrizkiaLortu("Entrada", "Museoa"));
        assertEquals("TX", ArtikuluMota.aurrizkiaLortu("Otros", "Txapela"));
    }

    @Test
    void testAplikazioHobespenakGordeEtaKargatuDbMantenduz() throws Exception {
        File tempDir = Files.createTempDirectory("bermeo_cfg_test").toFile();
        File cfgFile = new File(tempDir, "config.properties");
        try {
            Properties hasiera = new Properties();
            hasiera.setProperty("db.host", "db.bermeo.local");
            hasiera.setProperty("db.port", "3307");
            hasiera.setProperty("db.name", "salmentak_bermeo");
            hasiera.setProperty("db.user", "probak");
            hasiera.setProperty("db.password", "sekretua");
            try (FileOutputStream fos = new FileOutputStream(cfgFile)) {
                hasiera.store(fos, "Hasiera");
            }

            AplikazioHobespenak.setTestConfigFile(cfgFile);
            AplikazioHobespenak.kargatu();
            assertFalse(AplikazioHobespenak.isModuIluna());
            assertEquals(AplikazioHobespenak.LANG_EU, AplikazioHobespenak.getHizkuntza());

            AplikazioHobespenak.setModuIluna(true);
            AplikazioHobespenak.setHizkuntza(AplikazioHobespenak.LANG_ES);

            // Berriz irakurri diskotik eta ziurtatu DB ezarpenak ez direla galdu
            Properties irakurriak = new Properties();
            try (FileInputStream fis = new FileInputStream(cfgFile)) {
                irakurriak.load(fis);
            }
            assertEquals("dark", irakurriak.getProperty("ui.theme"));
            assertEquals("es", irakurriak.getProperty("ui.lang"));
            assertEquals("db.bermeo.local", irakurriak.getProperty("db.host"));
            assertEquals("3307", irakurriak.getProperty("db.port"));
            assertEquals("probak", irakurriak.getProperty("db.user"));

            AplikazioHobespenak.resetTestConfigFile();
            AplikazioHobespenak.setTestConfigFile(cfgFile);
            AplikazioHobespenak.kargatu();
            assertTrue(AplikazioHobespenak.isModuIluna());
            assertEquals(AplikazioHobespenak.LANG_ES, AplikazioHobespenak.getHizkuntza());
        } finally {
            cfgFile.delete();
            tempDir.delete();
        }
    }

    @Test
    void testLanAsinkronoaSekuentziaKontrola() {
        long s1 = LanAsinkronoa.hurrengoSekuentzia("probaGakoa");
        assertTrue(LanAsinkronoa.daAzkenSekuentzia("probaGakoa", s1));
        long s2 = LanAsinkronoa.hurrengoSekuentzia("probaGakoa");
        assertFalse(LanAsinkronoa.daAzkenSekuentzia("probaGakoa", s1), "Eskaera zaharra baztertu behar da");
        assertTrue(LanAsinkronoa.daAzkenSekuentzia("probaGakoa", s2));
    }
}
