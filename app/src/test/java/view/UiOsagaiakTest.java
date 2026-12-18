package view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import dao.ErabiltzaileaDAO;
import model.Administraria;
import model.Kudeatzailea;
import model.OrgakoLerroa;
import model.ProduktuAukera;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import util.I18n;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UiOsagaiakTest {

    @BeforeAll
    static void initLookAndFeel() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            I18n.setHizkuntza(I18n.EU);
            UiTema.aplikatuGaia(false);
        });
    }

    @AfterEach
    void restoreDefaults() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            I18n.setHizkuntza(I18n.EU);
            UiTema.aplikatuGaia(false);
        });
    }

    @Test
    void panelGuztiakEtaIkonoakSortuTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            assertNotNull(new SalmentaBerriaPanela());
            assertNotNull(new ArtikuluBerriaPanela());
            assertNotNull(new ArtikuluaAldatuPanela());
            assertNotNull(new ArtikuluaBilatuPanela());
            assertNotNull(new MugimenduBerriaPanela());
            assertNotNull(new MugimenduakIkusiPanela());
            assertNotNull(new InprimatuPanela());
            assertNotNull(new ErabiltzaileKudeaketaPanela());

            BufferedImage img = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            for (UiTema.Ikonoa ik : UiTema.Ikonoa.values()) {
                Icon icon = UiTema.sortuIkonoa(ik, 16, UiTema.NAVY);
                assertNotNull(icon);
                assertEquals(16, icon.getIconWidth());
                assertEquals(16, icon.getIconHeight());
                icon.paintIcon(null, g2, 4, 4);
            }
            g2.dispose();
        });
    }

    @Test
    void taulaZenbakizkoOrdenazioaTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Prezioa (\u20AC)", "Stock"}, 0);
            model.addRow(new Object[]{"A", "12.00", "100"});
            model.addRow(new Object[]{"B", "5.50", "20"});
            model.addRow(new Object[]{"C", "100.00", "3"});

            JTable taula = new JTable(model);
            UiTema.estiloaEmanTaulari(taula, 2, -1, -1);

            taula.getRowSorter().toggleSortOrder(2); // Stock ASC: 3, 20, 100
            assertEquals("3", taula.getValueAt(0, 2).toString());
            assertEquals("20", taula.getValueAt(1, 2).toString());
            assertEquals("100", taula.getValueAt(2, 2).toString());

            taula.getRowSorter().toggleSortOrder(1); // Prezioa ASC: 5.50, 12.00, 100.00
            assertEquals("5.50", taula.getValueAt(0, 1).toString());
            assertEquals("12.00", taula.getValueAt(1, 1).toString());
            assertEquals("100.00", taula.getValueAt(2, 1).toString());
        });
    }

    @Test
    void salmentaBerriaKatalogoaEtaItzultzekoaTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SalmentaBerriaPanela p = new SalmentaBerriaPanela();
            assertFalse(p.getTxtData().isEditable());
            assertEquals(LocalDate.now().toString(), p.getTxtData().getText());

            List<ProduktuAukera> datuak = Arrays.asList(
                    new ProduktuAukera("LI-001", "Bermeoko Historia", "Liburua", 18.50, 10, 3, "liburua"),
                    new ProduktuAukera("CD-001", "Kanta Zaharrak", "Diskoa", 12.00, 0, 2, "cd")
            );
            p.kargatuProduktuAukerak(datuak);
            assertEquals(2, p.getTaulaKatalogoa().getRowCount());

            p.getChkStockDutenak().doClick();
            assertEquals(1, p.getTaulaKatalogoa().getRowCount());
            assertEquals("LI-001", p.getHautatutakoProduktua().getId());

            p.getChkStockDutenak().doClick();
            p.getTxtBilatuProduktua().setText("Kanta");
            assertEquals(1, p.getTaulaKatalogoa().getRowCount());
            assertEquals("CD-001", p.getHautatutakoProduktua().getId());
            assertFalse(p.getBtnGehituOrgara().isEnabled());

            p.eguneratuOrgaLaburpena(18.50, 1);
            p.getTxtJasotakoa().setText("20");
            assertTrue(p.getLblItzultzekoa().getText().contains("1.50"));
        });
    }

    @Test
    void mugimenduBerriaStockBlokeoaEtaDataFinkoaTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            MugimenduBerriaPanela p = new MugimenduBerriaPanela();
            assertFalse(p.getTxtData().isEditable());
            assertEquals(LocalDate.now().toString(), p.getTxtData().getText());

            p.kargatuProduktuAukerak(Arrays.asList(
                    new ProduktuAukera("KO-001", "Hegaluzea", "Kontserba", 12.50, 5, 3, "kontserba")
            ));

            assertEquals("sartu", p.getMugimenduMotaDb());
            assertTrue(p.getBtnGorde().isEnabled());

            p.ezarriMota("irten");
            assertEquals("irten", p.getMugimenduMotaDb());
            p.getSpKantitatea().setValue(4);
            assertTrue(p.getBtnGorde().isEnabled());

            p.getSpKantitatea().setValue(6);
            assertFalse(p.getBtnGorde().isEnabled());
            assertTrue(p.getLblStockInfo().getText().contains("KONTUZ"));
        });
    }

    @Test
    void artikuluaBilatuStockIragazkiaTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ArtikuluaBilatuPanela p = new ArtikuluaBilatuPanela();
            assertEquals("St. Min", p.getTaulaArtikuluak().getColumnName(5));

            ArrayList<String> datuak = new ArrayList<>();
            datuak.add("LI-001;;Liburua;;Deskr;;18.5;;12;;5;;liburua");
            datuak.add("KO-001;;Kontserba;;Deskr;;12.5;;3;;5;;kontserba");
            datuak.add("CD-001;;Diskoa;;Deskr;;10.0;;0;;2;;cd");
            p.kargatuDatuakTaulan(datuak);

            assertEquals(3, p.getTaulaArtikuluak().getRowCount());

            p.getCbStockEgoera().setSelectedItem("Stock baxua (<= Min)");
            assertEquals(2, p.getTaulaArtikuluak().getRowCount());

            p.getCbStockEgoera().setSelectedItem("Agortuta (= 0)");
            assertEquals(1, p.getTaulaArtikuluak().getRowCount());
            assertEquals("CD-001", p.getTaulaArtikuluak().getValueAt(0, 0));
        });
    }

    @Test
    void erabiltzaileEtaArtikuluAldatuModuakTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            assertEquals("Administraria", ErabiltzaileKudeaketaPanela.rolaBistara("administraria"));
            assertEquals("Kudeatzailea", ErabiltzaileKudeaketaPanela.rolaBistara("kudeatzailea"));
            assertEquals("Saltzailea", ErabiltzaileKudeaketaPanela.rolaBistara("salmenta_erabiltzailea"));

            assertEquals("administraria", ErabiltzaileKudeaketaPanela.rolaDatuBasera("Administraria"));
            assertEquals("kudeatzailea", ErabiltzaileKudeaketaPanela.rolaDatuBasera("Kudeatzailea"));
            assertEquals("salmenta_erabiltzailea", ErabiltzaileKudeaketaPanela.rolaDatuBasera("Saltzailea"));

            ErabiltzaileKudeaketaPanela erabPanel = new ErabiltzaileKudeaketaPanela();
            assertTrue(erabPanel.getBtnGehitu().isVisible());
            assertFalse(erabPanel.getBtnEguneratu().isVisible());
            assertFalse(erabPanel.getBtnEzabatu().isEnabled());

            erabPanel.ezarriEditModua(true, "#1 - Jon");
            assertFalse(erabPanel.getBtnGehitu().isVisible());
            assertTrue(erabPanel.getBtnEguneratu().isVisible());
            assertTrue(erabPanel.getBtnEzabatu().isEnabled());

            ArtikuluaAldatuPanela aldatuPanel = new ArtikuluaAldatuPanela();
            assertFalse(aldatuPanel.getBtnEguneratu().isEnabled());
            assertFalse(aldatuPanel.getBtnEzabatu().isEnabled());

            aldatuPanel.ezarriHautaketaEgoera("LI-001");
            assertTrue(aldatuPanel.getBtnEguneratu().isEnabled());
            assertTrue(aldatuPanel.getBtnEzabatu().isEnabled());
        });
    }

    @Test
    void moduIlunaHizkuntzakGrafikoaRolakEtaProfilaTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            UiTema.aplikatuGaia(true);
            I18n.setHizkuntza(I18n.ES);
            assertTrue(UiTema.isModuIluna());
            assertEquals("Administrador/a", ErabiltzaileKudeaketaPanela.rolaBistara("administraria"));
            assertEquals("Gestor/a", ErabiltzaileKudeaketaPanela.rolaBistara("kudeatzailea"));

            // SalmentaGrafikoPanela marraztu eta datuekin probatu
            SalmentaGrafikoPanela grafikoa = new SalmentaGrafikoPanela();
            Map<LocalDate, Double> datuak = new LinkedHashMap<>();
            LocalDate gaur = LocalDate.now();
            for (int i = 6; i >= 0; i--) {
                datuak.put(gaur.minusDays(i), (7 - i) * 15.5);
            }
            grafikoa.eguneratuDatuak(datuak);
            grafikoa.setSize(760, 250);
            grafikoa.doLayout();
            BufferedImage canvas = new BufferedImage(760, 250, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = canvas.createGraphics();
            grafikoa.paint(g2);
            g2.dispose();

            // AdminIkuspegia rol-bereizketa (#11)
            AdminIkuspegia adminView = new AdminIkuspegia();
            Administraria admin = new Administraria(1, "Jon", "Artetxe", "jartetxe", "", "jon@bermeo.eus");
            adminView.ezarriErabiltzailea(admin);
            assertTrue(adminView.isErabiltzaileKudeaketaBaimenduta());
            assertTrue(adminView.getBtnErabiltzaileak().isVisible());

            Kudeatzailea kud = new Kudeatzailea(2, "Ane", "Mendizabal", "amendi", "", "ane@bermeo.eus");
            adminView.ezarriErabiltzailea(kud);
            assertFalse(adminView.isErabiltzaileKudeaketaBaimenduta());
            assertFalse(adminView.getBtnErabiltzaileak().isVisible());

            // Profila elkarrizketa sortzea mod ilun + gaztelanian
            ProfilaElkarrizketa profDlg = new ProfilaElkarrizketa(adminView, kud, new ErabiltzaileaDAO(), null);
            assertNotNull(profDlg.getBtnAldatu());
            assertNotNull(profDlg.getTxtUnekoa());
            profDlg.dispose();
            adminView.dispose();
        });
    }

    @Test
    void hizkuntzaBotoiaTestuOsoaTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            I18n.setHizkuntza(I18n.EU);
            JButton btnEu = UiTema.sortuHizkuntzaBotoia();
            assertEquals("ES", btnEu.getText());
            assertEquals("ES", kalkulatuErakutsitakoTestua(btnEu));

            I18n.setHizkuntza(I18n.ES);
            JButton btnEs = UiTema.sortuHizkuntzaBotoia();
            assertEquals("EUS", btnEs.getText());
            assertEquals("EUS", kalkulatuErakutsitakoTestua(btnEs));
        });
    }

    private static String kalkulatuErakutsitakoTestua(JButton btn) {
        Dimension pref = btn.getPreferredSize();
        Insets insets = btn.getInsets();
        Rectangle viewR = new Rectangle(
                Math.max(0, pref.width - insets.left - insets.right),
                Math.max(0, pref.height - insets.top - insets.bottom)
        );
        Rectangle iconR = new Rectangle();
        Rectangle textR = new Rectangle();
        return SwingUtilities.layoutCompoundLabel(
                btn,
                btn.getFontMetrics(btn.getFont()),
                btn.getText(),
                btn.getIcon(),
                btn.getVerticalAlignment(),
                btn.getHorizontalAlignment(),
                btn.getVerticalTextPosition(),
                btn.getHorizontalTextPosition(),
                viewR,
                iconR,
                textR,
                btn.getIconTextGap()
        );
    }

    @Test
    void loginTestuEremuakAltueraEtaDescenderTest() throws Exception {
        for (boolean iluna : new boolean[]{false, true}) {
            SwingUtilities.invokeAndWait(() -> {
                UiTema.aplikatuGaia(iluna);
                LoginIkuspegia login = new LoginIkuspegia();
                try {
                    login.addNotify();
                    login.setSize(520, 690);
                    login.validate();
                    login.doLayout();

                    egiaztatuLoginEremuak(login);

                    login.erroreaErakutsi("Errore proba");
                    login.validate();
                    login.doLayout();

                    egiaztatuLoginEremuak(login);
                } finally {
                    login.dispose();
                }
            });
        }
    }

    private static void egiaztatuLoginEremuak(LoginIkuspegia login) {
        JTextField userField = login.getTestuErabiltzailea();
        JPasswordField passField = login.getTestuPasahitza();
        JButton submitBtn = login.getBotoiaSartu();

        assertTrue(userField.getHeight() >= 42, "Erabiltzaile eremuaren altuera: " + userField.getHeight());
        assertTrue(passField.getHeight() >= 42, "Pasahitz eremuaren altuera: " + passField.getHeight());
        assertTrue(submitBtn.getHeight() >= 46, "Sartu botoiaren altuera: " + submitBtn.getHeight());

        egiaztatuAltueraErabilgarria(userField);
        egiaztatuAltueraErabilgarria(passField);
    }

    private static void egiaztatuAltueraErabilgarria(JTextField field) {
        Insets ins = field.getInsets();
        Object padObj = field.getClientProperty(FlatClientProperties.TEXT_FIELD_PADDING);
        Insets pad = (padObj instanceof Insets) ? (Insets) padObj : new Insets(0, 0, 0, 0);
        int barneAltuera = field.getHeight() - ins.top - ins.bottom - pad.top - pad.bottom;
        int fontAltuera = field.getFontMetrics(field.getFont()).getHeight();
        assertTrue(barneAltuera >= fontAltuera,
                "Barne altuera (" + barneAltuera + ") letra-tipoaren altuera (" + fontAltuera + ") baino txikiagoa da");
    }

    @Test
    void hobekuntzaProfesionalakUiTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            // 1. Aplikazio ikonoak (16, 32, 64)
            List<Image> ikonoak = UiTema.sortuAppIkonoak();
            assertEquals(3, ikonoak.size());

            // 2. TxartelPanela azentu-marrarekin eta paint
            UiTema.TxartelPanela card = new UiTema.TxartelPanela();
            card.setAccentColor(UiTema.SKY);
            card.setSize(220, 110);
            card.doLayout();
            BufferedImage img = new BufferedImage(220, 110, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            card.paint(g2);
            g2.dispose();

            // 3. WrapLayout lerro anitzetan altuera handitzen duela
            JPanel wrap = new JPanel(new UiTema.WrapLayout(FlowLayout.LEFT, 8, 6));
            for (int i = 0; i < 6; i++) {
                JButton b = new JButton("Botoi " + i);
                b.setPreferredSize(new Dimension(110, 34));
                wrap.add(b);
            }
            wrap.setSize(300, 200);
            Dimension pref = wrap.getLayout().preferredLayoutSize(wrap);
            assertTrue(pref.height >= 70, "WrapLayout altuera: " + pref.height);

            // 4. TPV eskudiru azkarreko botoiak
            SalmentaBerriaPanela pos = new SalmentaBerriaPanela();
            pos.eguneratuOrgaLaburpena(18.50, 2);
            assertNotNull(pos.getBtnEskudiruZehatza());
            pos.getBtnEskudiruZehatza().doClick();
            assertEquals("18.50", pos.getTxtJasotakoa().getText());
            assertTrue(pos.getLblItzultzekoa().getText().contains("0.00"));

            // 5. KomandoPaletaElkarrizketa iragazkia
            List<KomandoPaletaElkarrizketa.KomandoAukera> cmds = Arrays.asList(
                    new KomandoPaletaElkarrizketa.KomandoAukera("Hasiera", "Nabigazioa", "F1", UiTema.Ikonoa.HASIERA, null),
                    new KomandoPaletaElkarrizketa.KomandoAukera("Txostenak", "Nabigazioa", "", UiTema.Ikonoa.TXOSTENAK, null)
            );
            KomandoPaletaElkarrizketa paleta = new KomandoPaletaElkarrizketa(null, cmds);
            try {
                assertEquals(2, paleta.getListModel().getSize());
                paleta.iragazi("Txost");
                assertEquals(1, paleta.getListModel().getSize());
                assertEquals("Txostenak", paleta.getListModel().getElementAt(0).getIzena());
            } finally {
                paleta.dispose();
            }

            // 6. LoginIkuspegia leiho klasiko garbia (520x690)
            LoginIkuspegia login = new LoginIkuspegia();
            try {
                login.addNotify();
                login.setSize(520, 690);
                login.validate();
                login.doLayout();
                assertEquals(520, login.getWidth());
                assertEquals(690, login.getHeight());
                assertTrue(login.getTestuErabiltzailea().isVisible());
                assertTrue(login.getTestuPasahitza().isVisible());
                assertTrue(login.getBotoiaSartu().isVisible());
            } finally {
                login.dispose();
            }

            // 7. AdminIkuspegia & SalmentaIkuspegia toast, status bar eta dispose
            AdminIkuspegia admin = new AdminIkuspegia();
            SalmentaIkuspegia seller = new SalmentaIkuspegia();
            try {
                admin.setSize(1200, 800);
                admin.ezarriKonexioEgoera(false);
                admin.erakutsiEgoera("Proba mezua", false);
                seller.setSize(1200, 800);
                seller.ezarriKonexioEgoera(true);
                seller.erakutsiEgoera("Errore proba", true);
            } finally {
                admin.dispose();
                seller.dispose();
            }
        });
    }

    @Test
    void erreserbatutakoZutabeaTaulatanTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            // 1. SalmentaBerriaPanela (Euskara)
            I18n.setHizkuntza(I18n.EU);
            SalmentaBerriaPanela posEu = new SalmentaBerriaPanela();
            assertEquals("Erreserbatuta", posEu.getTaulaKatalogoa().getColumnName(5));
            assertEquals("St.Min", posEu.getTaulaKatalogoa().getColumnName(6));

            posEu.kargatuProduktuAukerak(Arrays.asList(
                    new ProduktuAukera("LI-001", "Bermeoko Historia", "Liburua", 18.50, 10, 3, "liburua", 3),
                    new ProduktuAukera("CD-001", "Kanta Zaharrak", "Diskoa", 12.00, 5, 2, "cd", 0)
            ));
            assertEquals("3", posEu.getTaulaKatalogoa().getValueAt(0, 5).toString());
            assertEquals("0", posEu.getTaulaKatalogoa().getValueAt(1, 5).toString());

            posEu.hautatuProduktuaKatalogoan("LI-001");
            assertEquals("LI-001", posEu.getHautatutakoProduktua().getId());
            assertEquals(3, posEu.getHautatutakoProduktua().getErreserbatuta());

            // 2. SalmentaBerriaPanela (Gaztelania)
            I18n.setHizkuntza(I18n.ES);
            SalmentaBerriaPanela posEs = new SalmentaBerriaPanela();
            assertEquals("Reservado", posEs.getTaulaKatalogoa().getColumnName(5));

            // 3. ArtikuluaBilatuPanela (EU: 7 eta 8 eremudun errenkadak + Erreserbatuta iragazkia)
            I18n.setHizkuntza(I18n.EU);
            ArtikuluaBilatuPanela bilatu = new ArtikuluaBilatuPanela();
            assertEquals("St. Min", bilatu.getTaulaArtikuluak().getColumnName(5));
            assertEquals("Erreserbatuta", bilatu.getTaulaArtikuluak().getColumnName(6));
            assertEquals("Mota", bilatu.getTaulaArtikuluak().getColumnName(7));

            ArrayList<String> bilatuDatuak = new ArrayList<>();
            bilatuDatuak.add("LI-001;;Bermeoko Historia;;Liburua;;18.5;;12;;5;;liburua");
            bilatuDatuak.add("CD-001;;Bermeoko Kantak;;Diskoa;;12.0;;8;;2;;cd;;4");
            bilatu.kargatuDatuakTaulan(bilatuDatuak);
            assertEquals(2, bilatu.getTaulaArtikuluak().getRowCount());
            assertEquals("0", bilatu.getTaulaArtikuluak().getValueAt(0, 6).toString());
            assertEquals("4", bilatu.getTaulaArtikuluak().getValueAt(1, 6).toString());

            bilatu.getCbStockEgoera().setSelectedItem("Erreserbatuta (> 0)");
            assertEquals(1, bilatu.getTaulaArtikuluak().getRowCount());
            assertEquals("CD-001", bilatu.getTaulaArtikuluak().getValueAt(0, 0).toString());

            // 4. ArtikuluaAldatuPanela
            ArtikuluaAldatuPanela aldatu = new ArtikuluaAldatuPanela();
            assertEquals("Erreserbatuta", aldatu.getTaulaArtikuluak().getColumnName(6));
            assertEquals("Mota", aldatu.getTaulaArtikuluak().getColumnName(7));
            aldatu.kargatuDatuakTaulan(bilatuDatuak);
            assertEquals("4", aldatu.getTaulaArtikuluak().getValueAt(1, 6).toString());
            assertEquals("CD", aldatu.getTaulaArtikuluak().getValueAt(1, 7).toString());
        });
    }

    @Test
    void irudiAukeratzaileaTest() throws Exception {
        byte[] samplePng;
        BufferedImage img = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(UiTema.NAVY);
        g2.fillRect(0, 0, 40, 40);
        g2.dispose();
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(img, "png", baos);
        samplePng = baos.toByteArray();

        SwingUtilities.invokeAndWait(() -> {
            ArtikuluBerriaPanela berria = new ArtikuluBerriaPanela();
            assertNotNull(berria.getBtnAukeratuIrudia());
            assertNotNull(berria.getBtnKenduIrudia());
            assertFalse(berria.getBtnKenduIrudia().isEnabled());
            assertNull(berria.getIrudiaBytes());

            berria.ezarriIrudia(samplePng, "image/png");
            assertNotNull(berria.getIrudiaBytes());
            assertEquals("image/png", berria.getIrudiaMota());
            assertTrue(berria.getBtnKenduIrudia().isEnabled());

            berria.garbituFormularioa();
            assertNull(berria.getIrudiaBytes());
            assertFalse(berria.getBtnKenduIrudia().isEnabled());

            ArtikuluaAldatuPanela aldatu = new ArtikuluaAldatuPanela();
            assertNotNull(aldatu.getBtnAukeratuIrudia());
            assertNotNull(aldatu.getBtnKenduIrudia());
            assertFalse(aldatu.getBtnAukeratuIrudia().isEnabled());

            aldatu.ezarriHautaketaEgoera("LI-001");
            assertTrue(aldatu.getBtnAukeratuIrudia().isEnabled());
            aldatu.kargatuExistitzenDenIrudia(samplePng, "image/png");
            assertFalse(aldatu.isIrudiaAldatuta());
            assertTrue(aldatu.getBtnKenduIrudia().isEnabled());

            aldatu.ezarriIrudiBerria(samplePng, "image/png");
            assertTrue(aldatu.isIrudiaAldatuta());
            aldatu.getBtnKenduIrudia().doClick();
            assertNull(aldatu.getIrudiaBytes());
            assertTrue(aldatu.isIrudiaAldatuta());
        });
    }

    @Test
    void tpvErreserbaKalkuluaEtaBotoiTestuOsoaTest() throws Exception {
        for (String hizk : new String[]{I18n.EU, I18n.ES}) {
            SwingUtilities.invokeAndWait(() -> {
                I18n.setHizkuntza(hizk);
                SalmentaBerriaPanela pos = new SalmentaBerriaPanela();

                ProduktuAukera prod = new ProduktuAukera(
                        "SA-600", "Sarrera Berezia", "Azoka", 5.0, 600, 10, "sarrera", 599
                );
                pos.kargatuProduktuAukerak(List.of(prod));
                pos.eguneratuItxaronekoKopurua(12);

                assertEquals(599, pos.lortuBesteErreserbatuta(prod));
                assertEquals(1, pos.lortuErreserbarikGabeEskuragarri(prod));

                // Itxaroneko salmenta propioa berreskuratzean, bere 599ak ez dira beste bezeroen erreserba gisa zenbatzen
                pos.ezarriUnekoItxaronekoId(7);
                pos.ezarriItxaronekoJatorrizkoLerroak(List.of(new OrgakoLerroa("SA-600", "Sarrera Berezia", 5.0, 599)));
                assertEquals(0, pos.lortuBesteErreserbatuta(prod));
                assertEquals(600, pos.lortuErreserbarikGabeEskuragarri(prod));

                // TPV botoi nagusiek testu osoa erakusten dutela ("..." moztu gabe)
                JButton[] botoiak = {
                        pos.getBtnItxaronekoak(),
                        pos.getBtnGehituOrgara(),
                        pos.getBtnKenduLerroa(),
                        pos.getBtnGarbituOrga(),
                        pos.getBtnUtziItxaronean(),
                        pos.getBtnBukatuSalmenta()
                };
                for (JButton btn : botoiak) {
                    assertEquals(btn.getText(), kalkulatuErakutsitakoTestua(btn),
                            "Botoiko testua moztu da (" + hizk + "): " + btn.getText());
                }
            });
        }
    }
}
