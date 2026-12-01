package controller;

import dao.ErabiltzaileaDAO;
import dao.ProduktuaDAO;
import dao.SalmentaDAO;
import dao.StockMugimenduaDAO;
import model.Administraria;
import model.ArtikuluMota;
import model.Erabiltzailea;
import model.OrgakoLerroa;
import model.ProduktuAukera;
import model.Salmentaerabiltzailea;
import util.TxostenEsportatzailea;
import view.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * MVC patroiaren kontroladorea, ikuspegien eta datu-baseko DAOen arteko komunikazioa kudeatzen duena.
 *
 * @author Beñat eta Jon Ander
 * @version 01/05/2026
 */
public class Kontroladorea {
    private final LoginIkuspegia loginIkuspegia;
    private AdminIkuspegia adminIkuspegia;
    private SalmentaIkuspegia salmentaIkuspegia;
    private final ErabiltzaileaDAO dao;
    private final ProduktuaDAO prodDao;
    private final SalmentaDAO salmentaDao;
    private final StockMugimenduaDAO mugDao;

    private ErabiltzaileKudeaketaPanela erabKudPanela;
    private ArtikuluBerriaPanela artikuluBerriaPanela;
    private ArtikuluaBilatuPanela artBilatuPanela;
    private ArtikuluaAldatuPanela artAldatuPanela;
    private MugimenduakIkusiPanela mugIkusiPanela;
    private MugimenduBerriaPanela mugBerriaPanela;
    private InprimatuPanela inprimatuPanela;
    private SalmentaBerriaPanela salmentaBerriaPanela;
    private Erabiltzailea unekoErabiltzailea;

    public Kontroladorea(LoginIkuspegia ikuspegia, ErabiltzaileaDAO dao) {
        this.loginIkuspegia = ikuspegia;
        this.dao = dao;
        this.prodDao = new ProduktuaDAO();
        this.salmentaDao = new SalmentaDAO();
        this.mugDao = new StockMugimenduaDAO();
        this.loginIkuspegia.getBotoiaSartu().addActionListener(e -> saioaEgiaztatu());
    }

    private void saioaEgiaztatu() {
        String erabiltzaileIzena = loginIkuspegia.getErabiltzaileTestua();
        String pasahitza = loginIkuspegia.getPasahitzaTestua();

        if (erabiltzaileIzena.isEmpty() || pasahitza.isEmpty()) {
            loginIkuspegia.erroreaErakutsi("Mesedez, bete erabiltzaile eta pasahitza eremuak.");
            return;
        }

        unekoErabiltzailea = dao.saioaHasi(erabiltzaileIzena, pasahitza);

        if (unekoErabiltzailea != null) {
            loginIkuspegia.dispose();
            if (unekoErabiltzailea instanceof Administraria) {
                hasiAdminPanela();
            } else if (unekoErabiltzailea instanceof Salmentaerabiltzailea) {
                hasiSalmentaPanela();
            }
        } else {
            loginIkuspegia.erroreaErakutsi("Erabiltzaile izena edo pasahitza ez dira zuzenak.");
        }
    }

    private void hasiAdminPanela() {
        adminIkuspegia = new AdminIkuspegia();
        adminIkuspegia.ezarriErabiltzailea(unekoErabiltzailea);

        artikuluBerriaPanela = new ArtikuluBerriaPanela();
        erabKudPanela = new ErabiltzaileKudeaketaPanela();
        artBilatuPanela = new ArtikuluaBilatuPanela();
        artAldatuPanela = new ArtikuluaAldatuPanela();
        mugIkusiPanela = new MugimenduakIkusiPanela();
        mugBerriaPanela = new MugimenduBerriaPanela();
        inprimatuPanela = new InprimatuPanela();

        mugBerriaPanela.getTxtIdKudeatzailea().setText(
                unekoErabiltzailea.getId() + " - " + unekoErabiltzailea.getIzena()
        );

        adminIkuspegia.gehituPanela(artikuluBerriaPanela, "ARTIKULU_BERRIA");
        adminIkuspegia.gehituPanela(erabKudPanela, "ERABILTZAILEAK");
        adminIkuspegia.gehituPanela(artBilatuPanela, "ARTIKULUA_BILATU");
        adminIkuspegia.gehituPanela(artAldatuPanela, "ALDAKETA");
        adminIkuspegia.gehituPanela(mugIkusiPanela, "MUGIMENDUAK");
        adminIkuspegia.gehituPanela(mugBerriaPanela, "MUGIMENDU_BERRIA");
        adminIkuspegia.gehituPanela(inprimatuPanela, "TXOSTENAK");

        hasieratuErabiltzaileKudeaketaGertaerak();
        hasieratuArtikuluGertaerak();
        hasieratuMugimenduGertaerak();

        adminIkuspegia.getBtnArtikuluBerria().addActionListener(e -> {
            artikuluBerriaPanela.setIdEskuzEditatua(false);
            proposatuIdBerria();
            adminIkuspegia.erakutsiPanela("ARTIKULU_BERRIA");
        });
        adminIkuspegia.getBtnErabiltzaileak().addActionListener(e -> {
            erabKudPanela.getBtnGarbitu().doClick();
            datuakEguneratu();
            adminIkuspegia.erakutsiPanela("ERABILTZAILEAK");
        });
        adminIkuspegia.getBtnArtikuluaBilatu().addActionListener(e -> {
            artBilatuPanela.getBtnGarbituFiltroak().doClick();
            artikuluDatuakEguneratuBilatu();
            adminIkuspegia.erakutsiPanela("ARTIKULUA_BILATU");
        });
        adminIkuspegia.getBtnAldaketa().addActionListener(e -> {
            garbituArtikuluFormularioa();
            artikuluDatuakEguneratuAldatu();
            adminIkuspegia.erakutsiPanela("ALDAKETA");
        });
        adminIkuspegia.getBtnMugimenduakIkusi().addActionListener(e -> {
            mugIkusiPanela.getBtnGarbituFiltroak().doClick();
            mugimenduDatuakEguneratu();
            adminIkuspegia.erakutsiPanela("MUGIMENDUAK");
        });
        adminIkuspegia.getBtnMugimenduBerria().addActionListener(e -> {
            mugBerriaPanela.berriztatuData();
            mugBerriaPanela.getTxtBilatuProduktua().setText("");
            mugBerriaPanela.kargatuProduktuAukerak(prodDao.lortuProduktuAukerak());
            adminIkuspegia.erakutsiPanela("MUGIMENDU_BERRIA");
        });
        adminIkuspegia.getBtnInprimatu().addActionListener(e -> {
            inprimatuPanela.kargatuArtikuluak(prodDao.lortuProduktuGuztiak());
            inprimatuPanela.kargatuKudeatzaileak(dao.lortuErabiltzaileGuztiak());
            adminIkuspegia.erakutsiPanela("TXOSTENAK");
        });

        artikuluBerriaPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        erabKudPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        artBilatuPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        artAldatuPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        mugIkusiPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        mugBerriaPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        inprimatuPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());

        inprimatuPanela.getBtnInprimatuSalmentak().addActionListener(e -> inprimatuPDF("Salmentak"));
        inprimatuPanela.getBtnInprimatuMugimenduak().addActionListener(e -> inprimatuPDF("Mugimenduak"));
        inprimatuPanela.getBtnInprimatuArtikuluak().addActionListener(e -> inprimatuPDF("Artikuluak"));

        inprimatuPanela.getBtnEsportatuExcelSalmentak().addActionListener(e -> esportatuTxostenaExcel("Salmentak"));
        inprimatuPanela.getBtnEsportatuExcelMugimenduak().addActionListener(e -> esportatuTxostenaExcel("Mugimenduak"));
        inprimatuPanela.getBtnEsportatuExcelArtikuluak().addActionListener(e -> esportatuTxostenaExcel("Artikuluak"));

        adminIkuspegia.getLblLogo().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                itzuliAdminMenura();
            }
        });

        adminIkuspegia.getBtnIrten().addActionListener(e -> {
            adminIkuspegia.dispose();
            new Kontroladorea(new LoginIkuspegia(), new ErabiltzaileaDAO()).loginIkuspegia.setVisible(true);
        });

        adminIkuspegia.getCbDenboraEpea().addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                eguneratuProduktuSalduenakAdmin();
            }
        });

        eguneratuAdminDashboard();
        adminIkuspegia.setVisible(true);
    }

    private void itzuliAdminMenura() {
        eguneratuAdminDashboard();
        adminIkuspegia.erakutsiPanela("MENUA");
    }

    private void eguneratuAdminDashboard() {
        if (adminIkuspegia == null) return;
        eguneratuProduktuSalduenakAdmin();
        eguneratuAbisuakAdmin();
        adminIkuspegia.eguneratuKpiak(
                prodDao.lortuSalmentaTotalaGuztira(),
                prodDao.lortuGaurkoSalmentak(),
                prodDao.lortuProduktuKopurua(),
                prodDao.lortuStockBaxukoKopurua()
        );
    }

    private void hasiSalmentaPanela() {
        salmentaIkuspegia = new SalmentaIkuspegia();
        salmentaIkuspegia.ezarriErabiltzailea(unekoErabiltzailea);

        artBilatuPanela = new ArtikuluaBilatuPanela();
        mugIkusiPanela = new MugimenduakIkusiPanela();
        salmentaBerriaPanela = new SalmentaBerriaPanela();

        salmentaIkuspegia.gehituPanela(salmentaBerriaPanela, "SALMENTA_BERRIA");
        salmentaIkuspegia.gehituPanela(artBilatuPanela, "ARTIKULUA_BILATU");
        salmentaIkuspegia.gehituPanela(mugIkusiPanela, "MUGIMENDUAK");
        hasieratuArtikuluBilaketaGertaerakBakarrik();
        hasieratuMugimenduGertaerak();

        salmentaIkuspegia.getBtnSalmentaBerria().addActionListener(e -> {
            salmentaBerriaPanela.berriztatuData();
            salmentaBerriaPanela.kargatuProduktuAukerak(prodDao.lortuProduktuAukerak());
            salmentaIkuspegia.erakutsiPanela("SALMENTA_BERRIA");
        });
        salmentaIkuspegia.getBtnArtikuluaBilatu().addActionListener(e -> {
            artBilatuPanela.getBtnGarbituFiltroak().doClick();
            artikuluDatuakEguneratuBilatu();
            salmentaIkuspegia.erakutsiPanela("ARTIKULUA_BILATU");
        });
        salmentaIkuspegia.getBtnMugimenduakIkusi().addActionListener(e -> {
            mugIkusiPanela.getBtnGarbituFiltroak().doClick();
            mugimenduDatuakEguneratu();
            salmentaIkuspegia.erakutsiPanela("MUGIMENDUAK");
        });

        salmentaBerriaPanela.getBtnAtzera().addActionListener(e -> itzuliSalmentaMenura());
        salmentaBerriaPanela.getBtnGehituOrgara().addActionListener(e -> gehituOrgara());
        salmentaBerriaPanela.getBtnKenduLerroa().addActionListener(e -> kenduOrgakoLerroa());
        salmentaBerriaPanela.getBtnGarbituOrga().addActionListener(e -> garbituOrga());
        salmentaBerriaPanela.getBtnBukatuSalmenta().addActionListener(e -> bukatuSalmenta());
        artBilatuPanela.getBtnAtzera().addActionListener(e -> itzuliSalmentaMenura());
        mugIkusiPanela.getBtnAtzera().addActionListener(e -> itzuliSalmentaMenura());

        salmentaIkuspegia.getLblLogo().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                itzuliSalmentaMenura();
            }
        });

        salmentaIkuspegia.getBtnIrten().addActionListener(e -> {
            salmentaIkuspegia.dispose();
            new Kontroladorea(new LoginIkuspegia(), new ErabiltzaileaDAO()).loginIkuspegia.setVisible(true);
        });

        salmentaIkuspegia.getCbDenboraEpea().addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                eguneratuProduktuSalduenakSalmenta();
            }
        });

        eguneratuSalmentaDashboard();
        salmentaIkuspegia.setVisible(true);
    }

    private void itzuliSalmentaMenura() {
        eguneratuSalmentaDashboard();
        salmentaIkuspegia.erakutsiPanela("MENUA");
    }

    private void eguneratuSalmentaDashboard() {
        if (salmentaIkuspegia == null) return;
        eguneratuProduktuSalduenakSalmenta();
        salmentaIkuspegia.eguneratuKpiak(
                prodDao.lortuSalmentaTotalaGuztira(),
                prodDao.lortuGaurkoSalmentak(),
                prodDao.lortuProduktuKopurua(),
                prodDao.lortuStockBaxukoKopurua()
        );
    }

    private void eguneratuProduktuSalduenakAdmin() {
        if (adminIkuspegia != null) {
            int index = adminIkuspegia.getCbDenboraEpea().getSelectedIndex();
            int hilabeteak = (index == 1) ? 6 : (index == 2 ? 12 : 1);
            adminIkuspegia.kargatuProduktuSalduenak(prodDao.lortuProduktuSalduenak(hilabeteak));
        }
    }

    private void eguneratuProduktuSalduenakSalmenta() {
        if (salmentaIkuspegia != null) {
            int index = salmentaIkuspegia.getCbDenboraEpea().getSelectedIndex();
            int hilabeteak = (index == 1) ? 6 : (index == 2 ? 12 : 1);
            salmentaIkuspegia.kargatuProduktuSalduenak(prodDao.lortuProduktuSalduenak(hilabeteak));
        }
    }

    private void eguneratuAbisuakAdmin() {
        if (adminIkuspegia != null) {
            adminIkuspegia.kargatuAbisuak(prodDao.lortuProduktuAbisuak());
        }
    }

    private void hasieratuErabiltzaileKudeaketaGertaerak() {
        erabKudPanela.getBtnGehitu().addActionListener(e -> gehituErabiltzailea());
        erabKudPanela.getBtnEzabatu().addActionListener(e -> ezabatuErabiltzailea());
        erabKudPanela.getBtnGarbitu().addActionListener(e -> garbituErabiltzaileFormularioa());

        if (erabKudPanela.getBtnEguneratu() != null) {
            erabKudPanela.getBtnEguneratu().addActionListener(e -> eguneratuErabiltzailea());
        }

        erabKudPanela.getTxtBilatu().getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { bilatuErabiltzaileak(); }
            public void removeUpdate(DocumentEvent e) { bilatuErabiltzaileak(); }
            public void changedUpdate(DocumentEvent e) { bilatuErabiltzaileak(); }

            private void bilatuErabiltzaileak() {
                String testua = erabKudPanela.getTxtBilatu().getText();
                erabKudPanela.kargatuDatuakTaulan(dao.lortuErabiltzaileakIzenetik(testua));
            }
        });

        erabKudPanela.getTaulaErabiltzaileak().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                beteErabiltzaileFormularioaHautatutakoarekin();
            }
        });
    }

    private void hasieratuArtikuluGertaerak() {
        hasieratuArtikuluBilaketaGertaerakBakarrik();

        if (artikuluBerriaPanela != null) {
            artikuluBerriaPanela.getBtnGorde().addActionListener(e -> gehituArtikuluBerria());
            artikuluBerriaPanela.getBtnSortuId().addActionListener(e -> {
                artikuluBerriaPanela.setIdEskuzEditatua(false);
                proposatuIdBerria();
            });
            artikuluBerriaPanela.getTxtId().addKeyListener(new KeyAdapter() {
                @Override
                public void keyTyped(KeyEvent e) {
                    artikuluBerriaPanela.setIdEskuzEditatua(true);
                }
            });
            artikuluBerriaPanela.getCbMota().addItemListener(e -> {
                if (e.getStateChange() == ItemEvent.SELECTED && !artikuluBerriaPanela.isIdEskuzEditatua()) {
                    proposatuIdBerria();
                }
            });
            artikuluBerriaPanela.getTxtIzena().getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { eguneratuIdIzenarekin(); }
                public void removeUpdate(DocumentEvent e) { eguneratuIdIzenarekin(); }
                public void changedUpdate(DocumentEvent e) { eguneratuIdIzenarekin(); }
                private void eguneratuIdIzenarekin() {
                    if (!artikuluBerriaPanela.isIdEskuzEditatua()) {
                        String mota = (String) artikuluBerriaPanela.getCbMota().getSelectedItem();
                        if ("Bestelakoak".equalsIgnoreCase(mota)) {
                            proposatuIdBerria();
                        }
                    }
                }
            });
        }

        if (artAldatuPanela != null) {
            artAldatuPanela.getBtnEguneratu().addActionListener(e -> eguneratuProduktua());
            artAldatuPanela.getBtnEzabatu().addActionListener(e -> ezabatuProduktua());
            artAldatuPanela.getBtnGarbitu().addActionListener(e -> garbituArtikuluFormularioa());

            artAldatuPanela.getTxtBilatu().getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { bilatuProduktuakAldatu(); }
                public void removeUpdate(DocumentEvent e) { bilatuProduktuakAldatu(); }
                public void changedUpdate(DocumentEvent e) { bilatuProduktuakAldatu(); }

                private void bilatuProduktuakAldatu() {
                    String testua = artAldatuPanela.getTxtBilatu().getText();
                    artAldatuPanela.kargatuDatuakTaulan(prodDao.lortuProduktuakIzenetik(testua));
                }
            });

            artAldatuPanela.getTaulaArtikuluak().addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    JTable t = artAldatuPanela.getTaulaArtikuluak();
                    int viewRow = t.getSelectedRow();
                    if (viewRow != -1) {
                        int fila = t.convertRowIndexToModel(viewRow);
                        DefaultTableModel m = (DefaultTableModel) t.getModel();
                        String id = m.getValueAt(fila, 0).toString();
                        artAldatuPanela.setJatorrizkoId(id);
                        artAldatuPanela.getTxtId().setText(id);
                        artAldatuPanela.getTxtIzena().setText(m.getValueAt(fila, 1).toString());
                        artAldatuPanela.getTxtDeskribapena().setText(m.getValueAt(fila, 2).toString());
                        artAldatuPanela.getTxtPrezioa().setText(m.getValueAt(fila, 3).toString());
                        artAldatuPanela.getTxtStock().setText(m.getValueAt(fila, 4).toString());
                        artAldatuPanela.getTxtStockMinimoa().setText(m.getValueAt(fila, 5).toString());
                        artAldatuPanela.getCbMota().setSelectedItem(m.getValueAt(fila, 6).toString().toLowerCase(Locale.ROOT));
                    }
                }
            });
        }
    }

    private void proposatuIdBerria() {
        if (artikuluBerriaPanela == null) return;
        String mota = (String) artikuluBerriaPanela.getCbMota().getSelectedItem();
        String izena = artikuluBerriaPanela.getTxtIzena().getText();
        String aurrizkia = ArtikuluMota.aurrizkiaLortu(mota, izena);
        artikuluBerriaPanela.getTxtId().setText(prodDao.proposatuHurrengoId(aurrizkia));
    }

    private void hasieratuArtikuluBilaketaGertaerakBakarrik() {
        if (artBilatuPanela != null) {
            artBilatuPanela.getBtnBilatu().addActionListener(e -> {
                String testua = artBilatuPanela.getTxtBilatu().getText();
                String mota = (String) artBilatuPanela.getCbMotaBilatu().getSelectedItem();
                String pMin = artBilatuPanela.getTxtPrezioMin().getText();
                String pMax = artBilatuPanela.getTxtPrezioMax().getText();
                artBilatuPanela.kargatuDatuakTaulan(prodDao.bilaketaAurreratua(testua, mota, pMin, pMax));
            });

            artBilatuPanela.getBtnGarbituFiltroak().addActionListener(e -> {
                artBilatuPanela.getTxtBilatu().setText("");
                artBilatuPanela.getCbMotaBilatu().setSelectedIndex(0);
                artBilatuPanela.getTxtPrezioMin().setText("");
                artBilatuPanela.getTxtPrezioMax().setText("");
                artikuluDatuakEguneratuBilatu();
            });

            artBilatuPanela.getBtnEsportatuXML().addActionListener(e -> esportatuArtikuluakXML());
            artBilatuPanela.getBtnEsportatuExcel().addActionListener(e ->
                    esportatuTaulaExcel(artBilatuPanela, "Artikuluak", artBilatuPanela.getTaulaArtikuluak(), null));
        }
    }

    private void esportatuArtikuluakXML() {
        if (artBilatuPanela == null) return;
        DefaultTableModel eredua = (DefaultTableModel) artBilatuPanela.getTaulaArtikuluak().getModel();
        if (eredua.getRowCount() == 0) {
            JOptionPane.showMessageDialog(artBilatuPanela, "Ez dago artikulurik esportatzeko.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Gorde XML artxiboa");
        fileChooser.setSelectedFile(new File("artikuluak_" + LocalDate.now() + ".xml"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("XML artxiboak", "xml"));

        if (fileChooser.showSaveDialog(artBilatuPanela) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase(Locale.ROOT).endsWith(".xml")) {
                filePath += ".xml";
            }

            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, java.nio.charset.StandardCharsets.UTF_8))) {
                writer.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
                writer.println("<artikuluak>");
                for (int i = 0; i < eredua.getRowCount(); i++) {
                    writer.println("    <artikulua>");
                    writer.println("        <id><![CDATA[" + eredua.getValueAt(i, 0) + "]]></id>");
                    writer.println("        <izena><![CDATA[" + eredua.getValueAt(i, 1) + "]]></izena>");
                    writer.println("        <deskribapena><![CDATA[" + eredua.getValueAt(i, 2) + "]]></deskribapena>");
                    writer.println("        <prezioa>" + eredua.getValueAt(i, 3) + "</prezioa>");
                    writer.println("        <stock>" + eredua.getValueAt(i, 4) + "</stock>");
                    writer.println("        <mota><![CDATA[" + eredua.getValueAt(i, 5) + "]]></mota>");
                    writer.println("    </artikulua>");
                }
                writer.println("</artikuluak>");
                JOptionPane.showMessageDialog(artBilatuPanela, "Artikuluak ondo esportatu dira XML formatuan.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(artBilatuPanela, "Errorea XML artxiboa gordetzean: " + ex.getMessage(),
                        "Errorea", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void hasieratuMugimenduGertaerak() {
        if (mugIkusiPanela != null) {
            mugIkusiPanela.getBtnBilatu().addActionListener(e -> {
                String testua = mugIkusiPanela.getTxtBilatu().getText();
                String mota = (String) mugIkusiPanela.getCbMotaMugimendua().getSelectedItem();
                String dHasiera = mugIkusiPanela.getTxtDataHasiera().getText();
                String dAmaiera = mugIkusiPanela.getTxtDataAmaiera().getText();
                mugIkusiPanela.kargatuDatuakTaulan(mugDao.bilaketaAurreratua(testua, mota, "Guztiak", dHasiera, dAmaiera));
            });

            mugIkusiPanela.getBtnGarbituFiltroak().addActionListener(e -> {
                mugIkusiPanela.getTxtBilatu().setText("");
                mugIkusiPanela.getCbMotaMugimendua().setSelectedIndex(0);
                mugIkusiPanela.getTxtDataHasiera().setText("");
                mugIkusiPanela.getTxtDataAmaiera().setText("");
                mugimenduDatuakEguneratu();
            });

            mugIkusiPanela.getBtnEsportatuExcel().addActionListener(e ->
                    esportatuTaulaExcel(mugIkusiPanela, "Stock Mugimenduak", mugIkusiPanela.getTaulaMugimenduak(), null));
        }

        if (mugBerriaPanela != null) {
            mugBerriaPanela.getBtnGorde().addActionListener(e -> gehituMugimenduBerria());
            if (mugBerriaPanela.getBtnInportatuXml() != null) {
                mugBerriaPanela.getBtnInportatuXml().addActionListener(e -> inportatuSalmentaXml());
            }
        }
    }

    public void datuakEguneratu() {
        erabKudPanela.kargatuDatuakTaulan(dao.lortuErabiltzaileGuztiak());
    }

    public void artikuluDatuakEguneratuBilatu() {
        if (artBilatuPanela != null) {
            artBilatuPanela.kargatuDatuakTaulan(prodDao.lortuProduktuGuztiak());
        }
    }

    public void artikuluDatuakEguneratuAldatu() {
        if (artAldatuPanela != null) {
            artAldatuPanela.kargatuDatuakTaulan(prodDao.lortuProduktuGuztiak());
        }
    }

    public void mugimenduDatuakEguneratu() {
        if (mugIkusiPanela != null) {
            mugIkusiPanela.kargatuDatuakTaulan(mugDao.lortuMugimenduGuztiak());
        }
    }

    private void gehituArtikuluBerria() {
        try {
            String id = artikuluBerriaPanela.getTxtId().getText().trim();
            String izena = artikuluBerriaPanela.getTxtIzena().getText().trim();
            String deskribapena = artikuluBerriaPanela.getTxtDeskribapena().getText().trim();
            String prezioaStr = artikuluBerriaPanela.getTxtPrezioa().getText().trim().replace(",", ".");
            String stockStr = artikuluBerriaPanela.getTxtStock().getText().trim();
            String stockMinimoaStr = artikuluBerriaPanela.getTxtStockMinimoa().getText().trim();

            if (id.isEmpty() || izena.isEmpty() || prezioaStr.isEmpty() || stockStr.isEmpty() || stockMinimoaStr.isEmpty()) {
                JOptionPane.showMessageDialog(artikuluBerriaPanela, "Mesedez, bete derrigorrezko eremu guztiak.");
                return;
            }

            double prezioa = Double.parseDouble(prezioaStr);
            int stock = Integer.parseInt(stockStr);
            int stockMinimoa = Integer.parseInt(stockMinimoaStr);
            String mota = ((String) artikuluBerriaPanela.getCbMota().getSelectedItem()).toLowerCase(Locale.ROOT);

            if (prezioa < 0 || stock < 0 || stockMinimoa < 0) {
                JOptionPane.showMessageDialog(artikuluBerriaPanela,
                        "Prezioa, stock-a eta stock minimoa ezin dira negatiboak izan.",
                        "Balio baliogabea", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (prodDao.gehituProduktua(id, izena, deskribapena, prezioa, stock, stockMinimoa, mota)) {
                JOptionPane.showMessageDialog(artikuluBerriaPanela, "Artikulua ondo erregistratu da (ID: " + id + ").");
                artikuluBerriaPanela.getTxtIzena().setText("");
                artikuluBerriaPanela.getTxtDeskribapena().setText("");
                artikuluBerriaPanela.getTxtPrezioa().setText("");
                artikuluBerriaPanela.getTxtStock().setText("");
                artikuluBerriaPanela.getTxtStockMinimoa().setText("");
                artikuluBerriaPanela.setIdEskuzEditatua(false);
                proposatuIdBerria();
                eguneratuAdminDashboard();
            } else {
                String err = prodDao.getAzkenErrorea().isEmpty() ? "Errorea artikulua erregistratzean." : prodDao.getAzkenErrorea();
                JOptionPane.showMessageDialog(artikuluBerriaPanela, err, "Errorea", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(artikuluBerriaPanela, "Prezioa, Stock-a eta Stock Minimoa zenbakiak izan behar dira.");
        }
    }

    private void gehituMugimenduBerria() {
        ProduktuAukera hautatua = (ProduktuAukera) mugBerriaPanela.getCbProduktua().getSelectedItem();
        if (hautatua == null) {
            JOptionPane.showMessageDialog(mugBerriaPanela, "Mesedez, hautatu artikulu bat zerrendatik edo aurkibidetik.");
            return;
        }

        int kantitatea = (int) mugBerriaPanela.getSpKantitatea().getValue();
        String mota = (String) mugBerriaPanela.getCbMota().getSelectedItem();
        String data = LocalDate.now().toString(); // Data finkoa: gaurko data
        mugBerriaPanela.berriztatuData();

        if ("irten".equalsIgnoreCase(mota) && kantitatea > hautatua.getStock()) {
            JOptionPane.showMessageDialog(mugBerriaPanela,
                    "Ezin da stock-a minusen jarri!\nUneko stock-a: " + hautatua.getStock() + "\nEskatutako irteera: " + kantitatea,
                    "Stock nahikorik ez", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (mugDao.gehituMugimendua(hautatua.getId(), unekoErabiltzailea.getId(), kantitatea, data, mota)) {
            JOptionPane.showMessageDialog(mugBerriaPanela, "Mugimendua ondo erregistratu da (" + hautatua.getId() + " - " + hautatua.getIzena() + ").");
            mugBerriaPanela.getSpKantitatea().setValue(1);
            mugBerriaPanela.kargatuProduktuAukerak(prodDao.lortuProduktuAukerak());
            eguneratuAdminDashboard();
        } else {
            String err = mugDao.getAzkenErrorea().isEmpty() ? "Errorea mugimendua erregistratzean." : mugDao.getAzkenErrorea();
            JOptionPane.showMessageDialog(mugBerriaPanela, err, "Errorea", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eguneratuProduktua() {
        String jatorrizkoId = artAldatuPanela.getJatorrizkoId();
        String idBerria = artAldatuPanela.getTxtId().getText().trim();
        if (jatorrizkoId.isEmpty() || idBerria.isEmpty()) {
            JOptionPane.showMessageDialog(artAldatuPanela, "Hautatu artikulu bat taulan.");
            return;
        }
        try {
            String izena = artAldatuPanela.getTxtIzena().getText().trim();
            String deskribapena = artAldatuPanela.getTxtDeskribapena().getText().trim();
            double prezioa = Double.parseDouble(artAldatuPanela.getTxtPrezioa().getText().trim().replace(",", "."));
            int stock = Integer.parseInt(artAldatuPanela.getTxtStock().getText().trim());
            int stockMinimoa = Integer.parseInt(artAldatuPanela.getTxtStockMinimoa().getText().trim());
            String mota = ((String) artAldatuPanela.getCbMota().getSelectedItem()).toLowerCase(Locale.ROOT);

            if (prezioa < 0 || stock < 0 || stockMinimoa < 0) {
                JOptionPane.showMessageDialog(artAldatuPanela,
                        "Prezioa, stock-a eta stock minimoa ezin dira negatiboak izan.",
                        "Balio baliogabea", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (prodDao.eguneratuProduktua(jatorrizkoId, idBerria, izena, deskribapena, prezioa, stock, stockMinimoa, mota)) {
                JOptionPane.showMessageDialog(artAldatuPanela, "Artikulua ondo eguneratu da.");
                artikuluDatuakEguneratuAldatu();
                garbituArtikuluFormularioa();
                eguneratuAdminDashboard();
            } else {
                String err = prodDao.getAzkenErrorea().isEmpty() ? "Errorea artikulua eguneratzean." : prodDao.getAzkenErrorea();
                JOptionPane.showMessageDialog(artAldatuPanela, err, "Errorea", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(artAldatuPanela, "Prezioa, Stock-a eta Stock Minimoa zenbakiak izan behar dira.");
        }
    }

    private void ezabatuProduktua() {
        String id = artAldatuPanela.getJatorrizkoId();
        if (id.isEmpty()) {
            id = artAldatuPanela.getTxtId().getText().trim();
        }
        if (id.isEmpty()) return;

        int konf = JOptionPane.showConfirmDialog(artAldatuPanela, "Ziur zaude '" + id + "' artikulua ezabatu nahi duzula?", "Kontuz", JOptionPane.YES_NO_OPTION);
        if (konf == JOptionPane.YES_OPTION) {
            if (prodDao.ezabatuProduktua(id)) {
                artikuluDatuakEguneratuAldatu();
                garbituArtikuluFormularioa();
                JOptionPane.showMessageDialog(artAldatuPanela, "Artikulua ondo ezabatu da.");
                eguneratuAdminDashboard();
            } else {
                JOptionPane.showMessageDialog(artAldatuPanela, "Ezin da artikulua ezabatu (salmentekin edo mugimenduekin lotuta egon daiteke).");
            }
        }
    }

    private void garbituArtikuluFormularioa() {
        artAldatuPanela.setJatorrizkoId("");
        artAldatuPanela.getTxtId().setText("");
        artAldatuPanela.getTxtIzena().setText("");
        artAldatuPanela.getTxtDeskribapena().setText("");
        artAldatuPanela.getTxtPrezioa().setText("");
        artAldatuPanela.getTxtStock().setText("");
        artAldatuPanela.getTxtStockMinimoa().setText("");
        artAldatuPanela.getTxtBilatu().setText("");
        artAldatuPanela.getTaulaArtikuluak().clearSelection();
    }

    private void gehituErabiltzailea() {
        String izena = erabKudPanela.getTxtIzena().getText().trim();
        String abizena = erabKudPanela.getTxtAbizena().getText().trim();
        String erab = erabKudPanela.getTxtErabiltzailea().getText().trim();
        String pass = new String(erabKudPanela.getTxtPasahitza().getPassword());
        String email = erabKudPanela.getTxtEmaila().getText().trim();
        String rola = (String) erabKudPanela.getCbRola().getSelectedItem();

        if (izena.isEmpty() || erab.isEmpty() || pass.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(erabKudPanela, "Mesedez, bete derrigorrezko eremu guztiak.");
            return;
        }

        if (dao.gehituErabiltzailea(izena, abizena, erab, pass, rola, email)) {
            JOptionPane.showMessageDialog(erabKudPanela, "Erabiltzailea ondo gehitu da.");
            datuakEguneratu();
            garbituErabiltzaileFormularioa();
        } else {
            JOptionPane.showMessageDialog(erabKudPanela, "Errorea erabiltzailea gehitzean (baliteke emaila errepikatuta egotea).", "Errorea", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eguneratuErabiltzailea() {
        String idStr = erabKudPanela.getTxtId().getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(erabKudPanela, "Hautatu erabiltzaile bat taulan.");
            return;
        }

        int id = Integer.parseInt(idStr);
        String izena = erabKudPanela.getTxtIzena().getText().trim();
        String abizena = erabKudPanela.getTxtAbizena().getText().trim();
        String erab = erabKudPanela.getTxtErabiltzailea().getText().trim();
        String pass = new String(erabKudPanela.getTxtPasahitza().getPassword());
        String email = erabKudPanela.getTxtEmaila().getText().trim();
        String rola = (String) erabKudPanela.getCbRola().getSelectedItem();

        if (dao.eguneratuErabiltzailea(id, izena, abizena, erab, pass, rola, email)) {
            JOptionPane.showMessageDialog(erabKudPanela, "Erabiltzailea eguneratu da.");
            datuakEguneratu();
            garbituErabiltzaileFormularioa();
        }
    }

    private void ezabatuErabiltzailea() {
        String idStr = erabKudPanela.getTxtId().getText();
        if (idStr.isEmpty()) return;

        int konf = JOptionPane.showConfirmDialog(erabKudPanela, "Ziur zaude?", "Kontuz", JOptionPane.YES_NO_OPTION);
        if (konf == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(idStr);
            if (dao.ezabatuErabiltzailea(id)) {
                datuakEguneratu();
                garbituErabiltzaileFormularioa();
            } else {
                JOptionPane.showMessageDialog(erabKudPanela, "Ezin da erabiltzailea ezabatu (salmentekin lotuta egon daiteke).");
            }
        }
    }

    private void beteErabiltzaileFormularioaHautatutakoarekin() {
        JTable t = erabKudPanela.getTaulaErabiltzaileak();
        int viewRow = t.getSelectedRow();
        if (viewRow != -1) {
            int fila = t.convertRowIndexToModel(viewRow);
            DefaultTableModel m = (DefaultTableModel) t.getModel();
            erabKudPanela.getTxtId().setText(m.getValueAt(fila, 0).toString());
            erabKudPanela.getTxtIzena().setText(m.getValueAt(fila, 1).toString());
            erabKudPanela.getTxtAbizena().setText(m.getValueAt(fila, 2).toString());
            erabKudPanela.getTxtErabiltzailea().setText(m.getValueAt(fila, 3).toString());
            erabKudPanela.getCbRola().setSelectedItem(m.getValueAt(fila, 4).toString());
            erabKudPanela.getTxtEmaila().setText(m.getValueAt(fila, 5).toString());
            erabKudPanela.getTxtPasahitza().setText("");
            erabKudPanela.getBtnEguneratu().setVisible(true);
        }
    }

    private void garbituErabiltzaileFormularioa() {
        erabKudPanela.getTxtId().setText("");
        erabKudPanela.getTxtIzena().setText("");
        erabKudPanela.getTxtAbizena().setText("");
        erabKudPanela.getTxtErabiltzailea().setText("");
        erabKudPanela.getTxtPasahitza().setText("");
        erabKudPanela.getTxtEmaila().setText("");
        erabKudPanela.getTxtBilatu().setText("");
        erabKudPanela.getBtnGehitu().setVisible(true);
        erabKudPanela.getBtnEguneratu().setVisible(false);
        erabKudPanela.getTaulaErabiltzaileak().clearSelection();
    }

    private void gehituOrgara() {
        ProduktuAukera hautatua = (ProduktuAukera) salmentaBerriaPanela.getCbProduktua().getSelectedItem();
        if (hautatua == null) return;

        int kantitatea = (int) salmentaBerriaPanela.getSpKantitatea().getValue();
        if (kantitatea <= 0) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela, "Kantitatea 0 baino handiagoa izan behar da.");
            return;
        }
        if (hautatua.getStock() <= 0) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela,
                    "'" + hautatua.getIzena() + "' artikulua agortuta dago (Stock: 0).",
                    "Stockik ez", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DefaultTableModel eredua = salmentaBerriaPanela.getTaulaEredua();
        int existitzenDaLerroa = -1;
        int lehendikKantitatea = 0;
        for (int i = 0; i < eredua.getRowCount(); i++) {
            if (hautatua.getId().equals(eredua.getValueAt(i, 0).toString())) {
                existitzenDaLerroa = i;
                lehendikKantitatea = Integer.parseInt(eredua.getValueAt(i, 3).toString());
                break;
            }
        }

        int guztiraEskatuta = lehendikKantitatea + kantitatea;
        if (guztiraEskatuta > hautatua.getStock()) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela,
                    "Ezin duzu stock-a baino gehiago saldu!\nUneko stock-a: " + hautatua.getStock()
                            + (lehendikKantitatea > 0 ? " (Organ dagoeneko: " + lehendikKantitatea + ")" : ""),
                    "Stock nahikorik ez", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double subtotalBerria = hautatua.getPrezioa() * guztiraEskatuta;
        if (existitzenDaLerroa != -1) {
            eredua.setValueAt(guztiraEskatuta, existitzenDaLerroa, 3);
            eredua.setValueAt(Math.round(subtotalBerria * 100.0) / 100.0, existitzenDaLerroa, 4);
        } else {
            eredua.addRow(new Object[]{
                    hautatua.getId(),
                    hautatua.getIzena(),
                    hautatua.getPrezioa(),
                    kantitatea,
                    Math.round(subtotalBerria * 100.0) / 100.0
            });
        }

        eguneratuTotala();
        salmentaBerriaPanela.getSpKantitatea().setValue(1);
    }

    private void kenduOrgakoLerroa() {
        JTable t = salmentaBerriaPanela.getTaulaOrga();
        int viewRow = t.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela, "Hautatu kendu nahi duzun lerroa taulan.");
            return;
        }
        int modelRow = t.convertRowIndexToModel(viewRow);
        salmentaBerriaPanela.getTaulaEredua().removeRow(modelRow);
        eguneratuTotala();
    }

    private void garbituOrga() {
        salmentaBerriaPanela.getTaulaEredua().setRowCount(0);
        eguneratuTotala();
    }

    private void eguneratuTotala() {
        double totala = 0;
        DefaultTableModel eredua = salmentaBerriaPanela.getTaulaEredua();
        for (int i = 0; i < eredua.getRowCount(); i++) {
            totala += Double.parseDouble(eredua.getValueAt(i, 4).toString());
        }
        salmentaBerriaPanela.getLblTotala().setText(String.format(Locale.US, "TOTALA: %.2f €", totala));
    }

    private void bukatuSalmenta() {
        DefaultTableModel eredua = salmentaBerriaPanela.getTaulaEredua();
        if (eredua.getRowCount() == 0) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela, "Orga hutsik dago.");
            return;
        }

        String data = LocalDate.now().toString(); // Data finkoa: gaurko data
        salmentaBerriaPanela.berriztatuData();

        List<OrgakoLerroa> lerroak = new ArrayList<>();
        for (int i = 0; i < eredua.getRowCount(); i++) {
            String idProduktua = eredua.getValueAt(i, 0).toString();
            String izena = eredua.getValueAt(i, 1).toString();
            double prezioa = Double.parseDouble(eredua.getValueAt(i, 2).toString());
            int kantitatea = Integer.parseInt(eredua.getValueAt(i, 3).toString());
            lerroak.add(new OrgakoLerroa(idProduktua, izena, prezioa, kantitatea));
        }

        int idSalmenta = salmentaDao.erregistratuSalmentaOsoa(unekoErabiltzailea.getId(), data, lerroak);
        if (idSalmenta != -1) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela,
                    "Salmenta ondo burutu da!\nSalmenta ID: " + idSalmenta);
            eredua.setRowCount(0);
            eguneratuTotala();
            salmentaBerriaPanela.getSpKantitatea().setValue(1);
            salmentaBerriaPanela.kargatuProduktuAukerak(prodDao.lortuProduktuAukerak());
            eguneratuSalmentaDashboard();
        } else {
            String err = salmentaDao.getAzkenErrorea().isEmpty() ? "Errorea salmenta burutzean." : salmentaDao.getAzkenErrorea();
            JOptionPane.showMessageDialog(salmentaBerriaPanela, err, "Errorea", JOptionPane.ERROR_MESSAGE);
            salmentaBerriaPanela.kargatuProduktuAukerak(prodDao.lortuProduktuAukerak());
        }
    }

    private static class TxostenDatuak {
        final String[] zutabeak;
        final Object[][] datuMatrizea;
        final Integer totalZutabeIndizea;

        TxostenDatuak(String[] zutabeak, Object[][] datuMatrizea, Integer totalZutabeIndizea) {
            this.zutabeak = zutabeak;
            this.datuMatrizea = datuMatrizea;
            this.totalZutabeIndizea = totalZutabeIndizea;
        }
    }

    private TxostenDatuak txostenDatuakPrestatu(String txostenMota) {
        String[] zutabeak = null;
        ArrayList<String> datuak = new ArrayList<>();
        Integer totalCol = null;

        if ("Salmentak".equals(txostenMota)) {
            zutabeak = new String[]{
                    "ID Salmenta", "Data", "Saltzailea", "ID Artikulua", "Artikulua",
                    "Artikuluaren Deskribapena", "Kantitatea", "Prezioa (€)", "Subtotala (€)", "Salmenta Totala (€)"
            };
            datuak = prodDao.lortuSalmentakTxostena(
                    inprimatuPanela.getSalmentakHasiera(),
                    inprimatuPanela.getSalmentakAmaiera()
            );
            totalCol = 8; // Subtotala (€) zutabea batzen da
        } else if ("Mugimenduak".equals(txostenMota)) {
            zutabeak = new String[]{
                    "ID Mugimendua", "ID Artikulua", "Produktua", "Artikuluaren Deskribapena",
                    "Kudeatzailea", "Data", "Kantitatea", "Mota"
            };
            String art = inprimatuPanela.getMugimenduArtikulua();
            String artFiltroa = art.equals("Guztiak") ? "" : art.split(" - ")[0];
            datuak = mugDao.bilaketaAurreratua(
                    artFiltroa,
                    inprimatuPanela.getMugimenduMota(),
                    inprimatuPanela.getMugimenduKudeatzailea(),
                    inprimatuPanela.getMugimenduHasiera(),
                    inprimatuPanela.getMugimenduAmaiera()
            );
        } else if ("Artikuluak".equals(txostenMota)) {
            zutabeak = new String[]{"ID", "Izena", "Deskribapena", "Prezioa (€)", "Stock", "Minimoa", "Mota"};
            datuak = prodDao.lortuProduktuGuztiak();
        }

        if (zutabeak == null || datuak.isEmpty()) {
            return null;
        }

        Object[][] datuMatrizea = new Object[datuak.size()][zutabeak.length];
        for (int i = 0; i < datuak.size(); i++) {
            String[] balioak = datuak.get(i).split(";;", -1);
            for (int j = 0; j < zutabeak.length; j++) {
                datuMatrizea[i][j] = (j < balioak.length) ? balioak[j] : "";
            }
        }
        return new TxostenDatuak(zutabeak, datuMatrizea, totalCol);
    }

    private void esportatuTxostenaExcel(String txostenMota) {
        TxostenDatuak tx = txostenDatuakPrestatu(txostenMota);
        if (tx == null) {
            JOptionPane.showMessageDialog(inprimatuPanela, "Ez dago daturik txosten honetarako.", "Hutsik", JOptionPane.WARNING_MESSAGE);
            return;
        }
        gordeExcelFitxategia(inprimatuPanela, txostenMota, tx.zutabeak, tx.datuMatrizea, tx.totalZutabeIndizea);
    }

    private void esportatuTaulaExcel(Component parent, String izenburua, JTable taula, Integer totalCol) {
        DefaultTableModel model = (DefaultTableModel) taula.getModel();
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, "Ez dago daturik esportatzeko.", "Hutsik", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int colCount = model.getColumnCount();
        String[] zutabeak = new String[colCount];
        for (int c = 0; c < colCount; c++) {
            zutabeak[c] = model.getColumnName(c);
        }
        Object[][] datuak = TxostenEsportatzailea.ateraDatuak(model, colCount);
        gordeExcelFitxategia(parent, izenburua, zutabeak, datuak, totalCol);
    }

    private void gordeExcelFitxategia(Component parent, String izenburua, String[] zutabeak,
                                      Object[][] datuak, Integer totalCol) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Gorde Excel txostena (.xlsx)");
        String fitxategiIzena = izenburua.toLowerCase(Locale.ROOT).replace(" ", "_") + "_" + LocalDate.now() + ".xlsx";
        fc.setSelectedFile(new File(fitxategiIzena));
        fc.setFileFilter(new FileNameExtensionFilter("Excel artxiboak (*.xlsx)", "xlsx"));

        if (fc.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
                file = new File(file.getAbsolutePath() + ".xlsx");
            }
            try {
                TxostenEsportatzailea.esportatuExcel(file, izenburua, zutabeak, datuak, totalCol);
                JOptionPane.showMessageDialog(parent, "Excel txostena ondo gorde da:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parent, "Errorea Excel sortzean: " + ex.getMessage(),
                        "Errorea", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void gordePdfFitxategia(Component parent, String izenburua, String[] zutabeak, Object[][] datuak) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Gorde PDF txostena (.pdf)");
        String fitxategiIzena = izenburua.toLowerCase(Locale.ROOT).replace(" ", "_") + "_" + LocalDate.now() + ".pdf";
        fc.setSelectedFile(new File(fitxategiIzena));
        fc.setFileFilter(new FileNameExtensionFilter("PDF artxiboak (*.pdf)", "pdf"));

        if (fc.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
                file = new File(file.getAbsolutePath() + ".pdf");
            }
            try {
                TxostenEsportatzailea.esportatuPDF(file, izenburua, zutabeak, datuak);
                JOptionPane.showMessageDialog(parent, "PDF txostena ondo gorde da:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parent, "Errorea PDF sortzean: " + ex.getMessage(),
                        "Errorea", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void inprimatuPDF(String txostenMota) {
        TxostenDatuak tx = txostenDatuakPrestatu(txostenMota);
        if (tx == null) {
            JOptionPane.showMessageDialog(inprimatuPanela, "Ez dago daturik txosten honetarako.", "Hutsik", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DefaultTableModel model = new DefaultTableModel(tx.datuMatrizea, tx.zutabeak) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable taula = new JTable(model);
        UiTema.estiloaEmanTaulari(taula, -1, -1, -1);

        JDialog aurrebistaLeihoa = new JDialog((Frame) SwingUtilities.getWindowAncestor(inprimatuPanela),
                txostenMota + " - Txosten Aurrebista", true);
        aurrebistaLeihoa.setSize(1050, 560);
        aurrebistaLeihoa.setLocationRelativeTo(inprimatuPanela);
        aurrebistaLeihoa.setLayout(new BorderLayout());

        aurrebistaLeihoa.add(new JScrollPane(taula), BorderLayout.CENTER);

        JButton btnGordePdf = new JButton("Gorde PDF (.pdf)");
        UiTema.estiloaEmanBotoiari(btnGordePdf, UiTema.NAVY, Color.WHITE);
        btnGordePdf.setPreferredSize(new Dimension(180, 40));
        btnGordePdf.addActionListener(e -> gordePdfFitxategia(aurrebistaLeihoa, txostenMota, tx.zutabeak, tx.datuMatrizea));

        JButton btnGordeExcel = new JButton("Gorde Excel (.xlsx)");
        UiTema.estiloaEmanBotoiari(btnGordeExcel, UiTema.EMERALD_DARK, Color.WHITE);
        btnGordeExcel.setPreferredSize(new Dimension(190, 40));
        btnGordeExcel.addActionListener(e -> gordeExcelFitxategia(aurrebistaLeihoa, txostenMota, tx.zutabeak, tx.datuMatrizea, tx.totalZutabeIndizea));

        JButton btnInprimatu = new JButton("Inprimatu");
        UiTema.estiloaEmanBotoiari(btnInprimatu, UiTema.SKY, Color.WHITE);
        btnInprimatu.setPreferredSize(new Dimension(150, 40));
        btnInprimatu.addActionListener(e -> {
            try {
                java.text.MessageFormat goiburua = new java.text.MessageFormat(txostenMota.toUpperCase() + " TXOSTENA - BERMEOKO UDALA");
                java.text.MessageFormat oina = new java.text.MessageFormat("Orria: {0}");
                if (taula.print(JTable.PrintMode.FIT_WIDTH, goiburua, oina)) {
                    JOptionPane.showMessageDialog(aurrebistaLeihoa, "Txostena ondo prozesatu da.");
                }
            } catch (java.awt.print.PrinterException ex) {
                JOptionPane.showMessageDialog(aurrebistaLeihoa, "Errorea inprimatzean: " + ex.getMessage());
            }
        });

        JPanel panelBotoia = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        panelBotoia.setBackground(Color.WHITE);
        panelBotoia.add(btnGordePdf);
        panelBotoia.add(btnGordeExcel);
        panelBotoia.add(btnInprimatu);
        aurrebistaLeihoa.add(panelBotoia, BorderLayout.SOUTH);

        aurrebistaLeihoa.setVisible(true);
    }

    private void inportatuSalmentaXml() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Hautatu XML artxiboa inportatzeko");
        fileChooser.setFileFilter(new FileNameExtensionFilter("XML artxiboak", "xml"));

        if (fileChooser.showOpenDialog(mugBerriaPanela) == JFileChooser.APPROVE_OPTION) {
            File fileToLoad = fileChooser.getSelectedFile();
            try {
                javax.xml.parsers.DocumentBuilderFactory factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
                javax.xml.parsers.DocumentBuilder builder = factory.newDocumentBuilder();
                org.w3c.dom.Document doc = builder.parse(fileToLoad);
                doc.getDocumentElement().normalize();

                org.w3c.dom.NodeList salmentaNodeList = doc.getElementsByTagName("salmenta");
                if (salmentaNodeList.getLength() == 0) {
                    JOptionPane.showMessageDialog(mugBerriaPanela, "Formatu okerra. Ez da <salmenta> etiketarik aurkitu.", "Errorea", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                org.w3c.dom.Element salmentaElement = (org.w3c.dom.Element) salmentaNodeList.item(0);
                String data = LocalDate.now().toString(); // Data finkoa: gaurko data

                int idSaltzailea = unekoErabiltzailea.getId();
                if (salmentaElement.getElementsByTagName("idSaltzailea").getLength() > 0) {
                    idSaltzailea = Integer.parseInt(salmentaElement.getElementsByTagName("idSaltzailea").item(0).getTextContent().trim());
                }

                List<OrgakoLerroa> lerroak = new ArrayList<>();
                org.w3c.dom.NodeList artikuluak = salmentaElement.getElementsByTagName("artikulua");
                for (int i = 0; i < artikuluak.getLength(); i++) {
                    org.w3c.dom.Element artikulua = (org.w3c.dom.Element) artikuluak.item(i);
                    String idArtikulu = artikulua.getElementsByTagName("id").item(0).getTextContent().trim();
                    int kantitatea = Integer.parseInt(artikulua.getElementsByTagName("kantitatea").item(0).getTextContent().trim());
                    double prezioa = Double.parseDouble(artikulua.getElementsByTagName("prezioa").item(0).getTextContent().trim().replace(",", "."));
                    String izena = artikulua.getElementsByTagName("izena").getLength() > 0
                            ? artikulua.getElementsByTagName("izena").item(0).getTextContent().trim()
                            : idArtikulu;
                    lerroak.add(new OrgakoLerroa(idArtikulu, izena, prezioa, kantitatea));
                }

                int idSalmenta = salmentaDao.erregistratuSalmentaOsoa(idSaltzailea, data, lerroak);
                if (idSalmenta != -1) {
                    JOptionPane.showMessageDialog(mugBerriaPanela, "XML bidezko salmenta ondo inportatu da (ID: " + idSalmenta + ").");
                    mugBerriaPanela.kargatuProduktuAukerak(prodDao.lortuProduktuAukerak());
                    eguneratuAdminDashboard();
                } else {
                    String err = salmentaDao.getAzkenErrorea().isEmpty() ? "Errorea salmenta XML-tik inportatzean." : salmentaDao.getAzkenErrorea();
                    JOptionPane.showMessageDialog(mugBerriaPanela, err, "Errorea", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(mugBerriaPanela, "Errorea XML inportatzean: " + ex.getMessage(), "Errorea", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
