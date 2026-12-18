package dao;

import model.ArtikuluMota;
import model.OrgakoLerroa;
import model.ProduktuAukera;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

    @Test
    void trazabilitateAutomatikoaStockAldatzeanTest() {
        StockMugimenduaDAO mugDao = new StockMugimenduaDAO();
        int hasierakoMugimenduak = mugDao.lortuMugimenduGuztiak().size();

        // 1. Stock-a handitu (15 -> 20): sarrera automatikoa (+5)
        assertTrue(pDao.eguneratuProduktua(
                "LI-001", "LI-001", "Bermeoko Historia", "Herriko historia liburua",
                18.50, 20, 5, "liburua", 2
        ));
        assertEquals(5, pDao.getAzkenStockDoikuntza());
        assertEquals(20, pDao.lortuStock("LI-001"));
        ArrayList<String> mug1 = mugDao.lortuMugimenduGuztiak();
        assertEquals(hasierakoMugimenduak + 1, mug1.size());
        assertTrue(mug1.get(0).contains("LI-001;;") && mug1.get(0).contains(";;5;;sartu"));

        // 2. ID-a aldatu eta stock-a jaitsi (20 -> 17): irteera automatikoa ID berriaren pean (-3)
        assertTrue(pDao.eguneratuProduktua(
                "LI-001", "LI-901", "Bermeoko Historia", "Herriko historia liburua",
                18.50, 17, 5, "Libro", 2
        ));
        assertEquals(-3, pDao.getAzkenStockDoikuntza());
        assertEquals(17, pDao.lortuStock("LI-901"));
        ArrayList<String> mug2 = mugDao.lortuMugimenduGuztiak();
        assertEquals(hasierakoMugimenduak + 2, mug2.size());
        assertTrue(mug2.get(0).contains("LI-901;;") && mug2.get(0).contains(";;3;;irten"));

        // 3. Stock-a aldatu gabe prezioa bakarrik editatzean: ez da mugimendu berririk sortzen
        assertTrue(pDao.eguneratuProduktua(
                "LI-901", "LI-901", "Bermeoko Historia", "Herriko historia liburua",
                21.00, 17, 5, "liburua", 2
        ));
        assertEquals(0, pDao.getAzkenStockDoikuntza());
        assertEquals(hasierakoMugimenduak + 2, mugDao.lortuMugimenduGuztiak().size());
    }

    @Test
    void egunekoSalmentakGrafikorakoEtaBukatutaIragazkiaTest() {
        SalmentaDAO salmentaDao = new SalmentaDAO();
        String gaur = LocalDate.now().toString();

        // Itxaronean dagoen salmenta (bukatuta=false) ez da KPI edo grafikoan sartu behar
        int draftId = salmentaDao.gordeItxaronean(null, 3, gaur, List.of(
                new OrgakoLerroa("CD-001", "Bermeoko Kantak", 12.00, 2)
        ));
        assertTrue(draftId > 0);
        assertEquals(0.0, pDao.lortuGaurkoSalmentak(), 0.001);

        // Amaitutako salmenta bat gehitu (18.50 * 2 = 37.00)
        int completedId = salmentaDao.erregistratuSalmentaOsoa(3, gaur, List.of(
                new OrgakoLerroa("LI-001", "Bermeoko Historia", 18.50, 2)
        ));
        assertTrue(completedId > 0);
        assertEquals(37.00, pDao.lortuGaurkoSalmentak(), 0.001);
        assertEquals(37.00, pDao.lortuSalmentaTotalaGuztira(), 0.001);

        Map<LocalDate, Double> seriea = pDao.lortuEgunekoSalmentak(7);
        assertEquals(7, seriea.size());
        assertEquals(37.00, seriea.get(LocalDate.now()), 0.001);
    }
}
