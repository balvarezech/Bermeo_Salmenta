package dao;

import model.OrgakoLerroa;
import model.SalmentaItxaronean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SalmentaEtaStockTest {

    private ProduktuaDAO prodDao;
    private StockMugimenduaDAO mugDao;
    private SalmentaDAO salmentaDao;

    @BeforeEach
    void setUp() throws Exception {
        TestDbSetup.initCleanDatabase();
        prodDao = new ProduktuaDAO();
        mugDao = new StockMugimenduaDAO();
        salmentaDao = new SalmentaDAO();
    }

    @Test
    void mugimenduIrteeraStockaBainoGehiagoEragotziTest() {
        String gaur = LocalDate.now().toString();
        // LI-001 stock-a 15 da; 20 ateratzeak huts egin behar du eta stock-a 15 mantendu
        boolean ok = mugDao.gehituMugimendua("LI-001", 2, 20, gaur, "irten");
        assertFalse(ok);
        assertTrue(mugDao.getAzkenErrorea().contains("15"));
        assertEquals(15, prodDao.lortuStock("LI-001"));

        // Sarrera + Irteera baliozkoak
        assertTrue(mugDao.gehituMugimendua("LI-001", 2, 5, gaur, "sartu"));
        assertEquals(20, prodDao.lortuStock("LI-001"));

        assertTrue(mugDao.gehituMugimendua("LI-001", 2, 20, gaur, "irten"));
        assertEquals(0, prodDao.lortuStock("LI-001"));
    }

    @Test
    void mugimenduBilaketaIzenetikEtaMotaIragazkiaTest() {
        String gaur = LocalDate.now().toString();
        assertTrue(mugDao.gehituMugimendua("CD-001", 2, 4, gaur, "sartu"));
        assertTrue(mugDao.gehituMugimendua("SA-001", 2, 10, gaur, "irten"));

        ArrayList<String> sarrerak = mugDao.bilaketaAurreratua("Kantak", "Sarrera", "Guztiak", gaur, gaur);
        assertEquals(1, sarrerak.size());
        assertTrue(sarrerak.get(0).contains("CD-001;;"));

        ArrayList<String> irteerak = mugDao.bilaketaAurreratua("Sarrera", "Irteera", "Guztiak", gaur, gaur);
        assertEquals(1, irteerak.size());
        assertTrue(irteerak.get(0).contains("SA-001;;"));
    }

    @Test
    void salmentaOsoaTxostenaEtaRollbackStockBaxuanTest() {
        String gaur = LocalDate.now().toString();

        // Stock nahikorik ez badago lerro batean, salmenta osoak rollback egin behar du
        List<OrgakoLerroa> okerra = List.of(
                new OrgakoLerroa("LI-001", "Bermeoko Historia", 18.50, 2),
                new OrgakoLerroa("CD-001", "Bermeoko Kantak", 12.00, 999)
        );
        int idHuts = salmentaDao.erregistratuSalmentaOsoa(3, gaur, okerra);
        assertEquals(-1, idHuts);
        assertEquals(15, prodDao.lortuStock("LI-001"), "Rollback ondoren LI-001 stock-a ez da aldatu behar");
        assertEquals(10, prodDao.lortuStock("CD-001"));

        // Salmenta baliozkoa (errepikatutako produktua bateratuz)
        List<OrgakoLerroa> zuzena = List.of(
                new OrgakoLerroa("LI-001", "Bermeoko Historia", 18.50, 2),
                new OrgakoLerroa("LI-001", "Bermeoko Historia", 18.50, 1),
                new OrgakoLerroa("SA-001", "Arrain Azoka Sarrera", 5.00, 4)
        );
        int idSalmenta = salmentaDao.erregistratuSalmentaOsoa(3, gaur, zuzena);
        assertTrue(idSalmenta > 0);
        assertEquals(12, prodDao.lortuStock("LI-001"));
        assertEquals(96, prodDao.lortuStock("SA-001"));

        // Txostenak ID Salmenta eta Artikuluaren Deskribapena izan behar ditu
        ArrayList<String> txostena = prodDao.lortuSalmentakTxostena(gaur, gaur);
        assertEquals(2, txostena.size());
        assertTrue(txostena.stream().anyMatch(r -> r.startsWith(idSalmenta + ";;") && r.contains("Herriko historia liburua")));
        assertTrue(txostena.stream().anyMatch(r -> r.startsWith(idSalmenta + ";;") && r.contains("Sarrera orokorra")));
    }

    @Test
    void itxaronekoSalmentaGordeBerreskuratuEtaAmaituTest() {
        String gaur = LocalDate.now().toString();

        // 1. Orga itxaronean gorde (stock-a EZ da aldatu behar)
        List<OrgakoLerroa> hasiera = List.of(
                new OrgakoLerroa("LI-001", "Bermeoko Historia", 18.50, 2),
                new OrgakoLerroa("CD-001", "Bermeoko Kantak", 12.00, 1)
        );
        int idDraft = salmentaDao.gordeItxaronean(null, 3, gaur, hasiera);
        assertTrue(idDraft > 0);
        assertEquals(15, prodDao.lortuStock("LI-001"), "Itxaroneko salmentak ez du stockik deskontatu behar");
        assertEquals(10, prodDao.lortuStock("CD-001"));
        assertEquals(0, prodDao.lortuSalmentakTxostena(gaur, gaur).size());

        List<SalmentaItxaronean> itxaronekoak = salmentaDao.lortuItxaronekoSalmentak(3);
        assertEquals(1, itxaronekoak.size());
        assertEquals(idDraft, itxaronekoak.get(0).getIdSalmenta());
        assertEquals(2, itxaronekoak.get(0).getLerroKopurua());
        assertEquals(3, itxaronekoak.get(0).getUnitateGuztira());

        // 2. Itxaroneko bera eguneratu
        List<OrgakoLerroa> eguneratua = List.of(
                new OrgakoLerroa("LI-001", "Bermeoko Historia", 18.50, 3)
        );
        assertEquals(idDraft, salmentaDao.gordeItxaronean(idDraft, 3, gaur, eguneratua));
        List<OrgakoLerroa> lerroakDb = salmentaDao.lortuSalmentarenLerroak(idDraft);
        assertEquals(1, lerroakDb.size());
        assertEquals(3, lerroakDb.get(0).getKantitatea());

        // 3. Itxaroneko salmenta amaitu (bukatuta = true, stock-a deskontatu)
        int amaieraId = salmentaDao.erregistratuSalmentaOsoa(idDraft, 3, gaur, eguneratua);
        assertEquals(idDraft, amaieraId);
        assertTrue(salmentaDao.lortuItxaronekoSalmentak(3).isEmpty());
        assertEquals(12, prodDao.lortuStock("LI-001"));
        assertEquals(1, prodDao.lortuSalmentakTxostena(gaur, gaur).size());

        // Amaitutako salmenta bat ezin da ezabatu itxaronekoen metodotik
        assertFalse(salmentaDao.ezabatuItxaronekoSalmenta(idDraft));

        // 4. Beste itxaroneko bat sortu eta baztertu/ezabatu
        int idDraft2 = salmentaDao.gordeItxaronean(null, 3, gaur, hasiera);
        assertTrue(idDraft2 > 0);
        assertTrue(salmentaDao.ezabatuItxaronekoSalmenta(idDraft2));
        assertTrue(salmentaDao.lortuItxaronekoSalmentak(3).isEmpty());
    }
}
