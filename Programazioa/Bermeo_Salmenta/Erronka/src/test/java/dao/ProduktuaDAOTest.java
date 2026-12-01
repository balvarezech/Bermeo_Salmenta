package dao;

import model.ArtikuluMota;
import model.ProduktuAukera;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ProduktuaDAOTest {

    private ProduktuaDAO pDao;

    @BeforeEach
    void hasieratu() throws Exception {
        TestDbSetup.initCleanDatabase();
        pDao = new ProduktuaDAO();
    }

    @Test
    void produktuGuztiakEtaAukerakLortuTest() {
        ArrayList<String> produktuak = pDao.lortuProduktuGuztiak();
        assertEquals(4, produktuak.size());

        ArrayList<ProduktuAukera> aukerak = pDao.lortuProduktuAukerak();
        assertEquals(4, aukerak.size());
        assertTrue(aukerak.stream().anyMatch(p -> "LI-001".equals(p.getId())));
    }

    @Test
    void idPertsonalizatuaEtaAurrizkiProposamenaTest() {
        assertEquals("LI-002", pDao.proposatuHurrengoId(ArtikuluMota.aurrizkiaLortu("Liburua", "Beste liburu bat")));
        assertEquals("CD-002", pDao.proposatuHurrengoId(ArtikuluMota.aurrizkiaLortu("CD", "Diskoa")));
        assertEquals("SA-002", pDao.proposatuHurrengoId(ArtikuluMota.aurrizkiaLortu("Sarrera", "Museoa")));

        // Erabiltzaileak berak asmatutako ID librea
        boolean sortuDa = pDao.gehituProduktua(
                "BERMEO-KULT-99", "Kultur Gida", "Gida berezia", 9.95, 25, 5, "liburua"
        );
        assertTrue(sortuDa);
        assertTrue(pDao.existitzenDaId("bermeo-kult-99"));

        // ID bikoiztua baztertu behar da
        boolean bikoiztua = pDao.gehituProduktua(
                "BERMEO-KULT-99", "Beste bat", "Deskr", 10.0, 5, 1, "liburua"
        );
        assertFalse(bikoiztua);
        assertFalse(pDao.getAzkenErrorea().isEmpty());

        assertTrue(pDao.ezabatuProduktua("BERMEO-KULT-99"));
    }

    @Test
    void stockNegatiboaEragotziProduktuanTest() {
        boolean negStock = pDao.gehituProduktua("LI-099", "Liburu Okerra", "Deskr", 10.0, -5, 2, "liburua");
        assertFalse(negStock, "Ezin da stock negatiboarekin artikulua sortu");

        boolean negPrezio = pDao.gehituProduktua("LI-099", "Liburu Okerra", "Deskr", -1.0, 5, 2, "liburua");
        assertFalse(negPrezio, "Ezin da prezio negatiboarekin artikulua sortu");

        boolean eguneratuNeg = pDao.eguneratuProduktua("LI-001", "LI-001", "Bermeoko Historia", "Deskr", 18.5, -1, 5, "liburua");
        assertFalse(eguneratuNeg, "Ezin da stock negatiboarekin eguneratu");
    }

    @Test
    void idAldaketaCascadeEtaBilaketaAurreratuaTest() {
        boolean eguneratua = pDao.eguneratuProduktua(
                "CD-001", "CD-BERM-01", "Bermeoko Kantak Edizio Berria", "Disko berritua", 14.0, 12, 3, "cd"
        );
        assertTrue(eguneratua);
        assertNotNull(pDao.lortuProduktuaIdtik("CD-BERM-01"));
        assertNull(pDao.lortuProduktuaIdtik("CD-001"));

        ArrayList<String> bilaketa = pDao.bilaketaAurreratua("berritua", "CD", "10", "20");
        assertEquals(1, bilaketa.size());
        assertTrue(bilaketa.get(0).startsWith("CD-BERM-01;;"));
    }
}
