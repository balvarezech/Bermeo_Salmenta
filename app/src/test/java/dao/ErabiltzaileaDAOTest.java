package dao;

import model.Administraria;
import model.Erabiltzailea;
import model.Kudeatzailea;
import model.Salmentaerabiltzailea;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import util.PasahitzaZifratzailea;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class ErabiltzaileaDAOTest {

    private ErabiltzaileaDAO dao;

    @BeforeEach
    void setUp() throws Exception {
        TestDbSetup.initCleanDatabase();
        dao = new ErabiltzaileaDAO();
    }

    @AfterEach
    void cleanUpCacheFile() {
        File cache = new File("erabiltzaileak.dat");
        if (cache.exists()) {
            cache.delete();
        }
    }

    @Test
    void testSaioaHasiRolakEtaKudeatzailea() {
        Erabiltzailea admin = dao.saioaHasi("jartetxe", "1234");
        assertInstanceOf(Administraria.class, admin);
        assertTrue(admin.isAdministraria());
        assertFalse(admin.isKudeatzailea());
        assertEquals("", admin.getPasahitza(), "Pasahitzik ez da memorian utzi behar");

        Erabiltzailea kud = dao.saioaHasi("amendi", "abcd");
        assertInstanceOf(Administraria.class, kud);
        assertInstanceOf(Kudeatzailea.class, kud);
        assertFalse(kud.isAdministraria());
        assertTrue(kud.isKudeatzailea());

        Erabiltzailea saltz = dao.saioaHasi("mgoiko", "5678");
        assertInstanceOf(Salmentaerabiltzailea.class, saltz);
        assertTrue(saltz.isSaltzailea());
    }

    @Test
    void testKudeatzaileaOfflineCacheEtaAldatuPasahitzaPropia() throws Exception {
        // Login arrakastatsu batek kudeatzailearen rola mantendu behar du offline cachean
        assertNotNull(dao.saioaHasi("jartetxe", "1234"));
        Konexioa.setCustomJdbcUrl("jdbc:h2:mem:ez_dago_kud_offline;IFEXISTS=TRUE", "sa", "");
        try {
            Erabiltzailea kudOffline = dao.saioaHasi("amendi", "abcd");
            assertInstanceOf(Kudeatzailea.class, kudOffline);
            assertFalse(kudOffline.isAdministraria());
        } finally {
            TestDbSetup.initCleanDatabase();
        }

        // Pasahitz aldaketa propioa: okerreko uneko pasahitza baztertu
        assertFalse(dao.aldatuPasahitzaPropia(3, "okerra", "berria99"));
        assertFalse(dao.getAzkenErrorea().isEmpty());

        // Pasahitz laburregia baztertu
        assertFalse(dao.aldatuPasahitzaPropia(3, "5678", "ab"));

        // Pasahitz aldaketa baliozkoa
        assertTrue(dao.aldatuPasahitzaPropia(3, "5678", "berria2026"));
        String hashBerria = lortuDbPasahitza("mgoiko");
        assertTrue(PasahitzaZifratzailea.zifratutaDago(hashBerria));
        assertNull(dao.saioaHasi("mgoiko", "5678"));
        assertNotNull(dao.saioaHasi("mgoiko", "berria2026"));
    }

    @Test
    void testGehituEtaEzabatuErabiltzaileaZifratuta() throws Exception {
        String erabiltzailea = "test_user_123";
        boolean emaitza = dao.gehituErabiltzailea(
                "TestIzena", "TestAbizena", erabiltzailea, "pass123", "salmenta_erabiltzailea", "test@bermeo.eus"
        );
        assertTrue(emaitza);

        String dbHash = lortuDbPasahitza(erabiltzailea);
        assertNotNull(dbHash);
        assertNotEquals("pass123", dbHash);
        assertTrue(PasahitzaZifratzailea.zifratutaDago(dbHash));
        assertTrue(PasahitzaZifratzailea.egiaztatu("pass123", dbHash));

        Erabiltzailea sortutakoa = dao.saioaHasi(erabiltzailea, "pass123");
        assertNotNull(sortutakoa);
        assertEquals("", sortutakoa.getPasahitza());
        assertTrue(dao.ezabatuErabiltzailea(sortutakoa.getId()));
    }

    @Test
    void testEguneratuErabiltzaileaPasahitzarekinEtaGabe() throws Exception {
        assertTrue(dao.gehituErabiltzailea(
                "Eguneratu", "Proba", "egun_user", "hasierakoa1", "salmenta_erabiltzailea", "egun@bermeo.eus"
        ));
        Erabiltzailea e = dao.saioaHasi("egun_user", "hasierakoa1");
        assertNotNull(e);
        String jatorrizkoHash = lortuDbPasahitza("egun_user");

        // Pasahitza hutsik utzita: aurreko hashak bere horretan jarraitu behar du
        assertTrue(dao.eguneratuErabiltzailea(
                e.getId(), "Eguneratu2", "Proba", "egun_user", "", "salmenta_erabiltzailea", "egun@bermeo.eus"
        ));
        assertEquals(jatorrizkoHash, lortuDbPasahitza("egun_user"));
        assertNotNull(dao.saioaHasi("egun_user", "hasierakoa1"));

        // Pasahitz berria emanda: hash berria gorde behar da
        assertTrue(dao.eguneratuErabiltzailea(
                e.getId(), "Eguneratu2", "Proba", "egun_user", "berria999", "salmenta_erabiltzailea", "egun@bermeo.eus"
        ));
        String hashBerria = lortuDbPasahitza("egun_user");
        assertNotEquals(jatorrizkoHash, hashBerria);
        assertTrue(PasahitzaZifratzailea.zifratutaDago(hashBerria));
        assertNull(dao.saioaHasi("egun_user", "hasierakoa1"));
        assertNotNull(dao.saioaHasi("egun_user", "berria999"));
    }

    @Test
    void testMigrazioAutomatikoaEtaOfflineCacheZifratua() throws Exception {
        // Hasieran DBko hazi-erabiltzaileak testu lauan daude
        assertEquals("1234", lortuDbPasahitza("jartetxe"));
        assertEquals("5678", lortuDbPasahitza("mgoiko"));

        // Administrariak saioa hastean, berea eta gainerako pasahitz zaharrak migratu behar dira
        Erabiltzailea admin = dao.saioaHasi("jartetxe", "1234");
        assertNotNull(admin);
        assertTrue(PasahitzaZifratzailea.zifratutaDago(lortuDbPasahitza("jartetxe")));
        assertTrue(PasahitzaZifratzailea.zifratutaDago(lortuDbPasahitza("amendi")));
        assertTrue(PasahitzaZifratzailea.zifratutaDago(lortuDbPasahitza("mgoiko")));

        // erabiltzaileak.dat fitxategiak ez du testu lauko pasahitzik eduki behar
        File cache = new File("erabiltzaileak.dat");
        assertTrue(cache.exists());
        String cacheEdukiRaw = new String(Files.readAllBytes(cache.toPath()), StandardCharsets.ISO_8859_1);
        assertFalse(cacheEdukiRaw.contains("1234"));
        assertFalse(cacheEdukiRaw.contains("abcd"));
        assertFalse(cacheEdukiRaw.contains("5678"));

        // DBrik gabeko moduan (offline) egiaztatu saio-hasiera hasharekin dabilela
        Konexioa.setCustomJdbcUrl("jdbc:h2:mem:ez_dago_halakorik;IFEXISTS=TRUE", "sa", "");
        try {
            Erabiltzailea offlineSaltz = dao.saioaHasi("mgoiko", "5678");
            assertInstanceOf(Salmentaerabiltzailea.class, offlineSaltz);
            assertEquals("", offlineSaltz.getPasahitza());
            assertNull(dao.saioaHasi("mgoiko", "okerra"));
        } finally {
            TestDbSetup.initCleanDatabase();
        }
    }

    @Test
    void testZabalduPasahitzaVarchar50ZutabeaAutomatikoki() throws Exception {
        try (Connection con = DriverManager.getConnection(TestDbSetup.H2_URL, TestDbSetup.H2_USER, TestDbSetup.H2_PASS);
             Statement st = con.createStatement()) {
            st.execute("ALTER TABLE erabiltzailea MODIFY COLUMN pasahitza VARCHAR(50) NOT NULL");
        }

        assertTrue(dao.gehituErabiltzailea(
                "Zabaldu", "Proba", "varchar50_user", "sekretuLuzea1", "salmenta_erabiltzailea", "v50@bermeo.eus"
        ));
        assertTrue(PasahitzaZifratzailea.zifratutaDago(lortuDbPasahitza("varchar50_user")));
        assertTrue(dao.zifratuPasahitzZaharrak() >= 3);
    }

    @Test
    void testErroreMezuZehatzakEmailErrepikatuaEtaKonexioEza() throws Exception {
        // Email errepikatua (jon@bermeo.eus dagoeneko existitzen da hazian)
        assertFalse(dao.gehituErabiltzailea(
                "Proba", "Bat", "proba_errep", "pass123", "salmenta_erabiltzailea", "jon@bermeo.eus"
        ));
        assertTrue(dao.getAzkenErrorea().toLowerCase().contains("email"));

        // Konexio eza (ez du esan behar emaila errepikatuta dagoela)
        Konexioa.setCustomJdbcUrl("jdbc:h2:mem:ez_dago_konexiorik;IFEXISTS=TRUE", "sa", "");
        try {
            assertFalse(dao.gehituErabiltzailea(
                    "Proba", "Bi", "proba_kon", "pass123", "salmenta_erabiltzailea", "bakarra@bermeo.eus"
            ));
            assertTrue(dao.getAzkenErrorea().toLowerCase().contains("konektatu"));
            assertFalse(dao.getAzkenErrorea().toLowerCase().contains("email"));
        } finally {
            TestDbSetup.initCleanDatabase();
        }
    }

    @Test
    void testSaioaHasiDatuOkerrak() {
        assertNull(dao.saioaHasi("erabiltzaile_faltsua", "pasahitza_oker"));
        assertNull(dao.saioaHasi("", ""));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -999, 0})
    void testEzabatuErabiltzaileaIdOkerrak(int idOkerra) {
        assertFalse(dao.ezabatuErabiltzailea(idOkerra));
    }

    private String lortuDbPasahitza(String erabiltzailea) throws Exception {
        try (Connection con = DriverManager.getConnection(TestDbSetup.H2_URL, TestDbSetup.H2_USER, TestDbSetup.H2_PASS);
             PreparedStatement ps = con.prepareStatement("SELECT pasahitza FROM erabiltzailea WHERE erabiltzailea = ?")) {
            ps.setString(1, erabiltzailea);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("pasahitza") : null;
            }
        }
    }
}
