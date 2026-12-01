package dao;

import model.Administraria;
import model.Erabiltzailea;
import model.Salmentaerabiltzailea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ErabiltzaileaDAOTest {

    private ErabiltzaileaDAO dao;

    @BeforeEach
    void setUp() throws Exception {
        TestDbSetup.initCleanDatabase();
        dao = new ErabiltzaileaDAO();
    }

    @Test
    void testSaioaHasiRolakEtaKudeatzailea() {
        Erabiltzailea admin = dao.saioaHasi("jartetxe", "1234");
        assertInstanceOf(Administraria.class, admin);

        Erabiltzailea kud = dao.saioaHasi("amendi", "abcd");
        assertInstanceOf(Administraria.class, kud);

        Erabiltzailea saltz = dao.saioaHasi("mgoiko", "5678");
        assertInstanceOf(Salmentaerabiltzailea.class, saltz);
    }

    @Test
    void testGehituEtaEzabatuErabiltzailea() {
        String erabiltzailea = "test_user_123";
        boolean emaitza = dao.gehituErabiltzailea(
                "TestIzena", "TestAbizena", erabiltzailea, "pass123", "salmenta_erabiltzailea", "test@bermeo.eus"
        );
        assertTrue(emaitza);

        Erabiltzailea sortutakoa = dao.saioaHasi(erabiltzailea, "pass123");
        assertNotNull(sortutakoa);
        assertTrue(dao.ezabatuErabiltzailea(sortutakoa.getId()));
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
}
