package controller;

import dao.ErabiltzaileaDAO;
import dao.Konexioa;
import dao.ProduktuaDAO;
import dao.SalmentaDAO;
import dao.StockMugimenduaDAO;
import model.Administraria;
import model.ArtikuluMota;
import model.Erabiltzailea;
import model.OrgakoLerroa;
import model.ProduktuAukera;
import model.SalmentaItxaronean;
import model.Salmentaerabiltzailea;
import util.AplikazioHobespenak;
import util.I18n;
import util.LanAsinkronoa;
import util.TxostenEsportatzailea;
import view.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * MVC patroiaren kontroladorea, ikuspegien eta datu-baseko DAOen arteko komunikazioa
 * eta atzeko planoko lan asinkronoak kudeatzen dituena.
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

    private boolean garbitzenBilatuFiltroak = false;
    private boolean garbitzenMugimenduFiltroak = false;

    private Timer artBilatuDebounce;
    private Timer artAldatuDebounce;
    private Timer mugBilatuDebounce;
    private Timer erabBilatuDebounce;

    public Kontroladorea(LoginIkuspegia ikuspegia, ErabiltzaileaDAO dao) {
        this.loginIkuspegia = ikuspegia;
        this.dao = dao;
        this.prodDao = new ProduktuaDAO();
        this.salmentaDao = new SalmentaDAO();
        this.mugDao = new StockMugimenduaDAO();

        this.loginIkuspegia.getBotoiaSartu().addActionListener(e -> saioaEgiaztatu());
        if (this.loginIkuspegia.getBtnGaia() != null) {
            this.loginIkuspegia.getBtnGaia().addActionListener(e -> aldatuGaiaLoginean());
        }
        if (this.loginIkuspegia.getBtnHizkuntza() != null) {
            this.loginIkuspegia.getBtnHizkuntza().addActionListener(e -> aldatuHizkuntzaLoginean());
        }
    }

    private void aldatuGaiaLoginean() {
        boolean berria = !AplikazioHobespenak.isModuIluna();
        AplikazioHobespenak.setModuIluna(berria);
        UiTema.aplikatuGaia(berria);
        berreraikiLogin();
    }

    private void aldatuHizkuntzaLoginean() {
        String hurrengoa = I18n.ES.equals(I18n.getHizkuntza()) ? I18n.EU : I18n.ES;
        AplikazioHobespenak.setHizkuntza(hurrengoa);
        I18n.setHizkuntza(hurrengoa);
        berreraikiLogin();
    }

    private void berreraikiLogin() {
        String erabiltzaileTestua = loginIkuspegia.getErabiltzaileTestua();
        loginIkuspegia.dispose();
        LoginIkuspegia berria = new LoginIkuspegia();
        berria.setErabiltzaileTestua(erabiltzaileTestua);
        new Kontroladorea(berria, dao);
        berria.setVisible(true);
    }

    private void saioaEgiaztatu() {
        String erabiltzaileIzena = loginIkuspegia.getErabiltzaileTestua();
        String pasahitza = loginIkuspegia.getPasahitzaTestua();

        if (erabiltzaileIzena.isEmpty() || pasahitza.isEmpty()) {
            loginIkuspegia.erroreaErakutsi(I18n.t("login.err.empty"));
            return;
        }

        loginIkuspegia.ezarriKargatzen(true);
        LanAsinkronoa.exekutatu(
                "login",
                () -> dao.saioaHasi(erabiltzaileIzena, pasahitza),
                user -> {
                    if (user != null) {
                        unekoErabiltzailea = user;
                        loginIkuspegia.dispose();
                        if (unekoErabiltzailea instanceof Administraria) {
                            hasiAdminPanela("MENUA");
                        } else if (unekoErabiltzailea instanceof Salmentaerabiltzailea) {
                            hasiSalmentaPanela("MENUA", null, null, null);
                        }
                    } else {
                        if (loginIkuspegia.isDisplayable()) {
                            loginIkuspegia.ezarriKargatzen(false);
                            loginIkuspegia.erroreaErakutsi(I18n.t("login.err.invalid"));
                        }
                    }
                },
                ex -> {
                    if (loginIkuspegia.isDisplayable()) {
                        loginIkuspegia.ezarriKargatzen(false);
                        loginIkuspegia.erroreaErakutsi(I18n.t("login.err.invalid"));
                    }
                }
        );
    }

    private void hasiAdminPanela(String hasierakoPanela) {
        adminIkuspegia = new AdminIkuspegia();
        adminIkuspegia.ezarriErabiltzailea(unekoErabiltzailea);

        artikuluBerriaPanela = new ArtikuluBerriaPanela();
        erabKudPanela = new ErabiltzaileKudeaketaPanela();
        artBilatuPanela = new ArtikuluaBilatuPanela();
        artBilatuPanela.setAdminModua(true);
        artAldatuPanela = new ArtikuluaAldatuPanela();
        mugIkusiPanela = new MugimenduakIkusiPanela();
        mugBerriaPanela = new MugimenduBerriaPanela();
        inprimatuPanela = new InprimatuPanela();

        mugBerriaPanela.getTxtIdKudeatzailea().setText(
                unekoErabiltzailea.getId() + " - " + unekoErabiltzailea.getIzena()
        );

        adminIkuspegia.gehituPanela(artikuluBerriaPanela, "ARTIKULU_BERRIA");
        if (unekoErabiltzailea.isAdministraria()) {
            adminIkuspegia.gehituPanela(erabKudPanela, "ERABILTZAILEAK");
        }
        adminIkuspegia.gehituPanela(artBilatuPanela, "ARTIKULUA_BILATU");
        adminIkuspegia.gehituPanela(artAldatuPanela, "ALDAKETA");
        adminIkuspegia.gehituPanela(mugIkusiPanela, "MUGIMENDUAK");
        adminIkuspegia.gehituPanela(mugBerriaPanela, "MUGIMENDU_BERRIA");
        adminIkuspegia.gehituPanela(inprimatuPanela, "TXOSTENAK");

        hasieratuErabiltzaileKudeaketaGertaerak();
        hasieratuArtikuluGertaerak();
        hasieratuMugimenduGertaerak();
        hasieratuTxostenGertaerak();

        adminIkuspegia.getBtnHasiera().addActionListener(e -> itzuliAdminMenura());
        adminIkuspegia.getBtnEguneratu().addActionListener(e -> {
            eguneratuAdminDashboardAsync(true);
            berriztatuPanelaDatuak(adminIkuspegia.getUnekoPanela());
        });
        adminIkuspegia.getBtnGoiburukoEkintza().addActionListener(e -> adminIkuspegia.getBtnArtikuluBerria().doClick());

        adminIkuspegia.getBtnGaia().addActionListener(e -> {
            boolean berria = !AplikazioHobespenak.isModuIluna();
            AplikazioHobespenak.setModuIluna(berria);
            UiTema.aplikatuGaia(berria);
            berreraikiAdminPanela();
        });

        adminIkuspegia.getBtnHizkuntza().addActionListener(e -> {
            String hurrengoa = I18n.ES.equals(I18n.getHizkuntza()) ? I18n.EU : I18n.ES;
            AplikazioHobespenak.setHizkuntza(hurrengoa);
            I18n.setHizkuntza(hurrengoa);
            berreraikiAdminPanela();
        });

        adminIkuspegia.getBtnProfila().addActionListener(e -> irekiProfila(adminIkuspegia, true));

        adminIkuspegia.setOnKpiArtikuluakKlik(() -> adminIkuspegia.getBtnArtikuluaBilatu().doClick());
        adminIkuspegia.setOnKpiStockAbisuakKlik(() -> irekiBilatuStockBaxuarekin(true));
        adminIkuspegia.setOnBerrituStockKlik(this::irekiMugimenduBerriaProduktuarekin);

        adminIkuspegia.getBtnArtikuluBerria().addActionListener(e -> {
            artikuluBerriaPanela.setIdEskuzEditatua(false);
            proposatuIdBerriaAsync();
            adminIkuspegia.erakutsiPanela("ARTIKULU_BERRIA");
        });

        adminIkuspegia.getBtnErabiltzaileak().addActionListener(e -> {
            if (!unekoErabiltzailea.isAdministraria()) {
                JOptionPane.showMessageDialog(adminIkuspegia, I18n.t("role.denied.admin"),
                        I18n.t("app.warning.title"), JOptionPane.WARNING_MESSAGE);
                return;
            }
            erabKudPanela.getBtnGarbitu().doClick();
            datuakEguneratu();
            adminIkuspegia.erakutsiPanela("ERABILTZAILEAK");
        });

        adminIkuspegia.getBtnArtikuluaBilatu().addActionListener(e -> {
            artBilatuPanela.getBtnGarbituFiltroak().doClick();
            adminIkuspegia.erakutsiPanela("ARTIKULUA_BILATU");
        });

        adminIkuspegia.getBtnAldaketa().addActionListener(e -> {
            garbituArtikuluFormularioa();
            artikuluDatuakEguneratuAldatu();
            adminIkuspegia.erakutsiPanela("ALDAKETA");
        });

        adminIkuspegia.getBtnMugimenduakIkusi().addActionListener(e -> {
            mugIkusiPanela.getBtnGarbituFiltroak().doClick();
            adminIkuspegia.erakutsiPanela("MUGIMENDUAK");
        });

        adminIkuspegia.getBtnMugimenduBerria().addActionListener(e -> {
            mugBerriaPanela.berriztatuData();
            mugBerriaPanela.getTxtBilatuProduktua().setText("");
            kargatuProduktuAukerakMugimenduraAsync(null);
            adminIkuspegia.erakutsiPanela("MUGIMENDU_BERRIA");
        });

        adminIkuspegia.getBtnInprimatu().addActionListener(e -> {
            kargatuTxostenKatalogoakEtaAurrebistaAsync();
            adminIkuspegia.erakutsiPanela("TXOSTENAK");
        });

        artikuluBerriaPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        erabKudPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        artBilatuPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        artAldatuPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        mugIkusiPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        mugBerriaPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());
        inprimatuPanela.getBtnAtzera().addActionListener(e -> itzuliAdminMenura());

        adminIkuspegia.getLblLogo().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                itzuliAdminMenura();
            }
        });

        adminIkuspegia.getBtnIrten().addActionListener(e -> {
            int konf = JOptionPane.showConfirmDialog(adminIkuspegia,
                    I18n.t("app.logout.confirm"),
                    I18n.t("app.logout.confirm.title"), JOptionPane.YES_NO_OPTION);
            if (konf == JOptionPane.YES_OPTION) {
                geldituTenporizadoreak();
                adminIkuspegia.dispose();
                new Kontroladorea(new LoginIkuspegia(), new ErabiltzaileaDAO()).loginIkuspegia.setVisible(true);
            }
        });

        adminIkuspegia.getCbDenboraEpea().addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                eguneratuProduktuSalduenakAdminAsync();
            }
        });

        if (adminIkuspegia.getGrafikoPanela() != null) {
            adminIkuspegia.getGrafikoPanela().setOnEgunakAldatu(egunak -> eguneratuGrafikoaAdminAsync(egunak));
        }

        eguneratuAdminDashboardAsync(false);
        if (hasierakoPanela != null && !"MENUA".equals(hasierakoPanela)) {
            if ("ERABILTZAILEAK".equals(hasierakoPanela) && !unekoErabiltzailea.isAdministraria()) {
                adminIkuspegia.erakutsiPanela("MENUA");
            } else {
                aktibatuAdminPanelaHasieran(hasierakoPanela);
            }
        }
        adminIkuspegia.setVisible(true);
    }

    private void aktibatuAdminPanelaHasieran(String panela) {
        switch (panela) {
            case "ARTIKULU_BERRIA":
                adminIkuspegia.getBtnArtikuluBerria().doClick();
                break;
            case "ERABILTZAILEAK":
                adminIkuspegia.getBtnErabiltzaileak().doClick();
                break;
            case "ARTIKULUA_BILATU":
                adminIkuspegia.getBtnArtikuluaBilatu().doClick();
                break;
            case "ALDAKETA":
                adminIkuspegia.getBtnAldaketa().doClick();
                break;
            case "MUGIMENDUAK":
                adminIkuspegia.getBtnMugimenduakIkusi().doClick();
                break;
            case "MUGIMENDU_BERRIA":
                adminIkuspegia.getBtnMugimenduBerria().doClick();
                break;
            case "TXOSTENAK":
                adminIkuspegia.getBtnInprimatu().doClick();
                break;
            default:
                adminIkuspegia.erakutsiPanela("MENUA");
                break;
        }
    }

    private void berreraikiAdminPanela() {
        String azkenPanela = adminIkuspegia.getUnekoPanela();
        geldituTenporizadoreak();
        adminIkuspegia.dispose();
        adminIkuspegia = null;
        hasiAdminPanela(azkenPanela);
    }

    private void itzuliAdminMenura() {
        eguneratuAdminDashboardAsync(false);
        adminIkuspegia.erakutsiPanela("MENUA");
    }

    private void eguneratuAdminDashboardAsync(boolean erakutsiToast) {
        if (adminIkuspegia == null) return;
        final AdminIkuspegia view = adminIkuspegia;
        final int topHilabeteak = lortuHilabeteKop(view.getCbDenboraEpea().getSelectedIndex());
        final int grafikoEgunak = view.getGrafikoPanela() != null ? view.getGrafikoPanela().getEgunakHautatuta() : 7;

        view.ezarriKargatzen(true);
        LanAsinkronoa.exekutatu(
                "adminDashboard",
                () -> kargatuDashboardDatuak(topHilabeteak, grafikoEgunak),
                datuak -> {
                    if (!view.isDisplayable()) return;
                    view.ezarriKargatzen(false);
                    view.ezarriKonexioEgoera(datuak.konektatuta);
                    if (datuak.konektatuta) {
                        view.kargatuProduktuSalduenak(datuak.salduenak);
                        view.kargatuAbisuak(datuak.abisuak);
                        view.eguneratuKpiak(datuak.salmentakGuztira, datuak.gaurkoSalmentak, datuak.artikuluKop, datuak.stockBaxuKop);
                        if (view.getGrafikoPanela() != null) {
                            view.getGrafikoPanela().eguneratuDatuak(datuak.egunekoSalmentak);
                        }
                        if (erakutsiToast) {
                            view.erakutsiEgoera(I18n.t("app.status.refreshed"), false);
                        }
                    } else if (erakutsiToast) {
                        view.erakutsiEgoera(I18n.t("app.status.nodb"), true);
                    }
                },
                ex -> {
                    if (view.isDisplayable()) {
                        view.ezarriKargatzen(false);
                        if (erakutsiToast) {
                            view.erakutsiEgoera(I18n.t("app.status.nodb"), true);
                        }
                    }
                }
        );
    }

    private void hasiSalmentaPanela(String hasierakoPanela, List<OrgakoLerroa> gordetakoOrga,
                                     Integer gordetakoItxaronekoId,
                                     Map<String, Integer> jatorrizkoErreserbak) {
        salmentaIkuspegia = new SalmentaIkuspegia();
        salmentaIkuspegia.ezarriErabiltzailea(unekoErabiltzailea);

        artBilatuPanela = new ArtikuluaBilatuPanela();
        artBilatuPanela.setAdminModua(false);
        mugIkusiPanela = new MugimenduakIkusiPanela();
        salmentaBerriaPanela = new SalmentaBerriaPanela();

        if (gordetakoOrga != null && !gordetakoOrga.isEmpty()) {
            salmentaBerriaPanela.kargatuOrgakoLerroak(gordetakoOrga);
        }
        if (gordetakoItxaronekoId != null) {
            salmentaBerriaPanela.ezarriUnekoItxaronekoId(gordetakoItxaronekoId);
        }
        if (jatorrizkoErreserbak != null && !jatorrizkoErreserbak.isEmpty()) {
            salmentaBerriaPanela.ezarriItxaronekoJatorrizkoKantitateak(jatorrizkoErreserbak);
        }

        salmentaIkuspegia.gehituPanela(salmentaBerriaPanela, "SALMENTA_BERRIA");
        salmentaIkuspegia.gehituPanela(artBilatuPanela, "ARTIKULUA_BILATU");
        salmentaIkuspegia.gehituPanela(mugIkusiPanela, "MUGIMENDUAK");
        hasieratuArtikuluBilaketaGertaerakBakarrik();
        hasieratuMugimenduGertaerak();

        salmentaIkuspegia.getBtnHasiera().addActionListener(e -> itzuliSalmentaMenura());
        salmentaIkuspegia.getBtnEguneratu().addActionListener(e -> {
            eguneratuSalmentaDashboardAsync(true);
            berriztatuPanelaDatuak(salmentaIkuspegia.getUnekoPanela());
        });
        salmentaIkuspegia.getBtnGoiburukoEkintza().addActionListener(e -> salmentaIkuspegia.getBtnSalmentaBerria().doClick());

        salmentaIkuspegia.getBtnGaia().addActionListener(e -> {
            boolean berria = !AplikazioHobespenak.isModuIluna();
            AplikazioHobespenak.setModuIluna(berria);
            UiTema.aplikatuGaia(berria);
            berreraikiSalmentaPanela();
        });

        salmentaIkuspegia.getBtnHizkuntza().addActionListener(e -> {
            String hurrengoa = I18n.ES.equals(I18n.getHizkuntza()) ? I18n.EU : I18n.ES;
            AplikazioHobespenak.setHizkuntza(hurrengoa);
            I18n.setHizkuntza(hurrengoa);
            berreraikiSalmentaPanela();
        });

        salmentaIkuspegia.getBtnProfila().addActionListener(e -> irekiProfila(salmentaIkuspegia, false));

        salmentaIkuspegia.setOnKpiArtikuluakKlik(() -> salmentaIkuspegia.getBtnArtikuluaBilatu().doClick());
        salmentaIkuspegia.setOnKpiStockAbisuakKlik(() -> irekiBilatuStockBaxuarekin(false));

        salmentaIkuspegia.getBtnSalmentaBerria().addActionListener(e -> {
            salmentaBerriaPanela.berriztatuData();
            kargatuSalmentaBerriaDatuakAsync(null);
            salmentaIkuspegia.erakutsiPanela("SALMENTA_BERRIA");
        });
        salmentaIkuspegia.getBtnArtikuluaBilatu().addActionListener(e -> {
            artBilatuPanela.getBtnGarbituFiltroak().doClick();
            salmentaIkuspegia.erakutsiPanela("ARTIKULUA_BILATU");
        });
        salmentaIkuspegia.getBtnMugimenduakIkusi().addActionListener(e -> {
            mugIkusiPanela.getBtnGarbituFiltroak().doClick();
            salmentaIkuspegia.erakutsiPanela("MUGIMENDUAK");
        });

        salmentaBerriaPanela.getBtnAtzera().addActionListener(e -> itzuliSalmentaMenura());
        salmentaBerriaPanela.getBtnGehituOrgara().addActionListener(e -> gehituOrgara());
        salmentaBerriaPanela.getBtnHanditu().addActionListener(e -> aldatuOrgakoKantitatea(1));
        salmentaBerriaPanela.getBtnGutxitu().addActionListener(e -> aldatuOrgakoKantitatea(-1));
        salmentaBerriaPanela.getBtnKenduLerroa().addActionListener(e -> kenduOrgakoLerroa());
        salmentaBerriaPanela.getBtnGarbituOrga().addActionListener(e -> garbituOrga());
        salmentaBerriaPanela.getBtnUtziItxaronean().addActionListener(e -> utziSalmentaItxaronean());
        salmentaBerriaPanela.getBtnItxaronekoak().addActionListener(e -> irekiItxaronekoSalmentakElkarrizketa());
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
            boolean orgaZerbait = salmentaBerriaPanela != null && salmentaBerriaPanela.getTaulaEredua().getRowCount() > 0;
            String galdera = I18n.t(orgaZerbait ? "app.logout.cart.confirm" : "app.logout.confirm");
            int konf = JOptionPane.showConfirmDialog(salmentaIkuspegia, galdera, I18n.t("app.logout.confirm.title"), JOptionPane.YES_NO_OPTION);
            if (konf == JOptionPane.YES_OPTION) {
                geldituTenporizadoreak();
                salmentaIkuspegia.dispose();
                new Kontroladorea(new LoginIkuspegia(), new ErabiltzaileaDAO()).loginIkuspegia.setVisible(true);
            }
        });

        salmentaIkuspegia.getCbDenboraEpea().addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                eguneratuProduktuSalduenakSalmentaAsync();
            }
        });

        if (salmentaIkuspegia.getGrafikoPanela() != null) {
            salmentaIkuspegia.getGrafikoPanela().setOnEgunakAldatu(egunak -> eguneratuGrafikoaSalmentaAsync(egunak));
        }

        eguneratuSalmentaDashboardAsync(false);
        eguneratuItxaronekoKopuruaAsync();

        if (hasierakoPanela != null && !"MENUA".equals(hasierakoPanela)) {
            if ("SALMENTA_BERRIA".equals(hasierakoPanela)) {
                salmentaIkuspegia.getBtnSalmentaBerria().doClick();
            } else if ("ARTIKULUA_BILATU".equals(hasierakoPanela)) {
                salmentaIkuspegia.getBtnArtikuluaBilatu().doClick();
            } else if ("MUGIMENDUAK".equals(hasierakoPanela)) {
                salmentaIkuspegia.getBtnMugimenduakIkusi().doClick();
            }
        }
        salmentaIkuspegia.setVisible(true);
    }

    private void berreraikiSalmentaPanela() {
        String azkenPanela = salmentaIkuspegia.getUnekoPanela();
        List<OrgakoLerroa> lerroak = salmentaBerriaPanela != null ? salmentaBerriaPanela.lortuOrgakoLerroak() : null;
        Integer itxaronekoId = salmentaBerriaPanela != null ? salmentaBerriaPanela.getUnekoItxaronekoId() : null;
        Map<String, Integer> jatorrizkoErreserbak = salmentaBerriaPanela != null
                ? salmentaBerriaPanela.getItxaronekoJatorrizkoKantitateak()
                : null;
        geldituTenporizadoreak();
        salmentaIkuspegia.dispose();
        salmentaIkuspegia = null;
        hasiSalmentaPanela(azkenPanela, lerroak, itxaronekoId, jatorrizkoErreserbak);
    }

    private void irekiProfila(JFrame owner, boolean isAdminFrame) {
        if (owner == null || unekoErabiltzailea == null) return;
        ProfilaElkarrizketa dlg = new ProfilaElkarrizketa(owner, unekoErabiltzailea, dao, () -> {
            if (isAdminFrame && adminIkuspegia != null) {
                adminIkuspegia.erakutsiEgoera(I18n.t("profile.status.updated"), false);
            } else if (!isAdminFrame && salmentaIkuspegia != null) {
                salmentaIkuspegia.erakutsiEgoera(I18n.t("profile.status.updated"), false);
            }
        });
        dlg.setVisible(true);
    }

    private void irekiBilatuStockBaxuarekin(boolean isAdmin) {
        if (artBilatuPanela == null) return;
        if (artBilatuDebounce != null) artBilatuDebounce.stop();
        garbitzenBilatuFiltroak = true;
        try {
            artBilatuPanela.getTxtBilatu().setText("");
            artBilatuPanela.getCbMotaBilatu().setSelectedIndex(0);
            artBilatuPanela.getTxtPrezioMin().setText("");
            artBilatuPanela.getTxtPrezioMax().setText("");
            artBilatuPanela.getCbStockEgoera().setSelectedIndex(2); // Stock baxua (<= Min)
        } finally {
            garbitzenBilatuFiltroak = false;
        }
        artikuluDatuakEguneratuBilatu();
        if (isAdmin && adminIkuspegia != null) {
            adminIkuspegia.erakutsiPanela("ARTIKULUA_BILATU");
        } else if (!isAdmin && salmentaIkuspegia != null) {
            salmentaIkuspegia.erakutsiPanela("ARTIKULUA_BILATU");
        }
    }

    private void irekiMugimenduBerriaProduktuarekin(String idProduktua) {
        if (adminIkuspegia == null || mugBerriaPanela == null) return;
        mugBerriaPanela.berriztatuData();
        mugBerriaPanela.getTxtBilatuProduktua().setText("");
        mugBerriaPanela.ezarriMota("sartu");
        kargatuProduktuAukerakMugimenduraAsync(idProduktua);
        adminIkuspegia.erakutsiPanela("MUGIMENDU_BERRIA");
    }

    private void itzuliSalmentaMenura() {
        eguneratuSalmentaDashboardAsync(false);
        salmentaIkuspegia.erakutsiPanela("MENUA");
    }

    private void eguneratuSalmentaDashboardAsync(boolean erakutsiToast) {
        if (salmentaIkuspegia == null) return;
        final SalmentaIkuspegia view = salmentaIkuspegia;
        final int topHilabeteak = lortuHilabeteKop(view.getCbDenboraEpea().getSelectedIndex());
        final int grafikoEgunak = view.getGrafikoPanela() != null ? view.getGrafikoPanela().getEgunakHautatuta() : 7;

        view.ezarriKargatzen(true);
        LanAsinkronoa.exekutatu(
                "salmentaDashboard",
                () -> kargatuDashboardDatuak(topHilabeteak, grafikoEgunak),
                datuak -> {
                    if (!view.isDisplayable()) return;
                    view.ezarriKargatzen(false);
                    view.ezarriKonexioEgoera(datuak.konektatuta);
                    if (datuak.konektatuta) {
                        view.kargatuProduktuSalduenak(datuak.salduenak);
                        view.kargatuAbisuak(datuak.abisuak);
                        view.eguneratuKpiak(datuak.salmentakGuztira, datuak.gaurkoSalmentak, datuak.artikuluKop, datuak.stockBaxuKop);
                        if (view.getGrafikoPanela() != null) {
                            view.getGrafikoPanela().eguneratuDatuak(datuak.egunekoSalmentak);
                        }
                        if (erakutsiToast) {
                            view.erakutsiEgoera(I18n.t("app.status.refreshed"), false);
                        }
                    } else if (erakutsiToast) {
                        view.erakutsiEgoera(I18n.t("app.status.nodb"), true);
                    }
                },
                ex -> {
                    if (view.isDisplayable()) {
                        view.ezarriKargatzen(false);
                        if (erakutsiToast) {
                            view.erakutsiEgoera(I18n.t("app.status.nodb"), true);
                        }
                    }
                }
        );
    }

    private DashboardDatuak kargatuDashboardDatuak(int topHilabeteak, int grafikoEgunak) {
        boolean konektatuta = Konexioa.isConnected();
        if (!konektatuta) {
            return new DashboardDatuak(false, 0.0, 0.0, 0, 0,
                    new ArrayList<>(), new ArrayList<>(), new LinkedHashMap<>());
        }
        return new DashboardDatuak(
                true,
                prodDao.lortuSalmentaTotalaGuztira(),
                prodDao.lortuGaurkoSalmentak(),
                prodDao.lortuProduktuKopurua(),
                prodDao.lortuStockBaxukoKopurua(),
                prodDao.lortuProduktuSalduenak(topHilabeteak),
                prodDao.lortuProduktuAbisuak(),
                prodDao.lortuEgunekoSalmentak(grafikoEgunak)
        );
    }

    private void berriztatuPanelaDatuak(String panelIzena) {
        if (panelIzena == null) return;
        switch (panelIzena) {
            case "SALMENTA_BERRIA":
                if (salmentaBerriaPanela != null) {
                    salmentaBerriaPanela.berriztatuData();
                    kargatuSalmentaBerriaDatuakAsync(null);
                    eguneratuItxaronekoKopuruaAsync();
                }
                break;
            case "ARTIKULUA_BILATU":
                exekutatuArtikuluBilaketa();
                break;
            case "MUGIMENDUAK":
                exekutatuMugimenduBilaketa();
                break;
            case "ALDAKETA":
                artikuluDatuakEguneratuAldatu();
                break;
            case "MUGIMENDU_BERRIA":
                if (mugBerriaPanela != null) {
                    mugBerriaPanela.berriztatuData();
                    kargatuProduktuAukerakMugimenduraAsync(null);
                }
                break;
            case "ERABILTZAILEAK":
                if (unekoErabiltzailea != null && unekoErabiltzailea.isAdministraria()) {
                    datuakEguneratu();
                }
                break;
            case "TXOSTENAK":
                if (inprimatuPanela != null) {
                    kargatuTxostenKatalogoakEtaAurrebistaAsync();
                }
                break;
            default:
                break;
        }
    }

    private int lortuHilabeteKop(int index) {
        return (index == 1) ? 6 : (index == 2 ? 12 : 1);
    }

    private void eguneratuProduktuSalduenakAdminAsync() {
        if (adminIkuspegia == null) return;
        final AdminIkuspegia view = adminIkuspegia;
        final int hilabeteak = lortuHilabeteKop(view.getCbDenboraEpea().getSelectedIndex());
        LanAsinkronoa.exekutatu(
                "adminSalduenak",
                () -> prodDao.lortuProduktuSalduenak(hilabeteak),
                list -> {
                    if (view.isDisplayable()) {
                        view.kargatuProduktuSalduenak(list);
                    }
                },
                null
        );
    }

    private void eguneratuProduktuSalduenakSalmentaAsync() {
        if (salmentaIkuspegia == null) return;
        final SalmentaIkuspegia view = salmentaIkuspegia;
        final int hilabeteak = lortuHilabeteKop(view.getCbDenboraEpea().getSelectedIndex());
        LanAsinkronoa.exekutatu(
                "salmentaSalduenak",
                () -> prodDao.lortuProduktuSalduenak(hilabeteak),
                list -> {
                    if (view.isDisplayable()) {
                        view.kargatuProduktuSalduenak(list);
                    }
                },
                null
        );
    }

    private void eguneratuGrafikoaAdminAsync(int egunak) {
        if (adminIkuspegia == null || adminIkuspegia.getGrafikoPanela() == null) return;
        final AdminIkuspegia view = adminIkuspegia;
        LanAsinkronoa.exekutatu(
                "adminGrafikoa",
                () -> prodDao.lortuEgunekoSalmentak(egunak),
                seriea -> {
                    if (view.isDisplayable() && view.getGrafikoPanela() != null) {
                        view.getGrafikoPanela().eguneratuDatuak(seriea);
                    }
                },
                null
        );
    }

    private void eguneratuGrafikoaSalmentaAsync(int egunak) {
        if (salmentaIkuspegia == null || salmentaIkuspegia.getGrafikoPanela() == null) return;
        final SalmentaIkuspegia view = salmentaIkuspegia;
        LanAsinkronoa.exekutatu(
                "salmentaGrafikoa",
                () -> prodDao.lortuEgunekoSalmentak(egunak),
                seriea -> {
                    if (view.isDisplayable() && view.getGrafikoPanela() != null) {
                        view.getGrafikoPanela().eguneratuDatuak(seriea);
                    }
                },
                null
        );
    }

    private void kargatuSalmentaBerriaDatuakAsync(String hautatuId) {
        if (salmentaBerriaPanela == null) return;
        final SalmentaBerriaPanela view = salmentaBerriaPanela;
        LanAsinkronoa.exekutatu(
                "posKatalogoa",
                prodDao::lortuProduktuAukerak,
                aukerak -> {
                    if (!view.isDisplayable()) return;
                    view.kargatuProduktuAukerak(aukerak);
                    if (hautatuId != null && !hautatuId.isEmpty()) {
                        view.hautatuProduktuaKatalogoan(hautatuId);
                    }
                    eguneratuTotala();
                },
                null
        );
    }

    private void kargatuProduktuAukerakMugimenduraAsync(String hautatuId) {
        if (mugBerriaPanela == null) return;
        final MugimenduBerriaPanela view = mugBerriaPanela;
        LanAsinkronoa.exekutatu(
                "mugKatalogoa",
                prodDao::lortuProduktuAukerak,
                aukerak -> {
                    if (!view.isDisplayable()) return;
                    view.kargatuProduktuAukerak(aukerak);
                    if (hautatuId != null && !hautatuId.isEmpty()) {
                        view.hautatuProduktuaIdtik(hautatuId);
                    }
                },
                null
        );
    }

    private void eguneratuItxaronekoKopuruaAsync() {
        if (salmentaBerriaPanela == null || unekoErabiltzailea == null) return;
        final SalmentaBerriaPanela view = salmentaBerriaPanela;
        final int idSaltz = unekoErabiltzailea.getId();
        LanAsinkronoa.exekutatu(
                "itxaronekoKop",
                () -> salmentaDao.lortuItxaronekoSalmentak(idSaltz).size(),
                kop -> {
                    if (view.isDisplayable() && kop != null) {
                        view.eguneratuItxaronekoKopurua(kop);
                    }
                },
                null
        );
    }

    private void hasieratuErabiltzaileKudeaketaGertaerak() {
        erabKudPanela.getBtnGehitu().addActionListener(e -> gehituErabiltzailea());
        erabKudPanela.getBtnEzabatu().addActionListener(e -> ezabatuErabiltzailea());
        erabKudPanela.getBtnGarbitu().addActionListener(e -> garbituErabiltzaileFormularioa());

        if (erabKudPanela.getBtnEguneratu() != null) {
            erabKudPanela.getBtnEguneratu().addActionListener(e -> eguneratuErabiltzailea());
        }

        erabBilatuDebounce = LanAsinkronoa.sortuDebounceTimer(180, () -> {
            if (erabKudPanela == null) return;
            final ErabiltzaileKudeaketaPanela view = erabKudPanela;
            final String testua = view.getTxtBilatu().getText();
            LanAsinkronoa.exekutatu(
                    "erabBilatu",
                    () -> dao.lortuErabiltzaileakIzenetik(testua),
                    list -> {
                        if (view.isDisplayable()) {
                            view.kargatuDatuakTaulan(list);
                        }
                    },
                    null
            );
        });

        erabKudPanela.getTxtBilatu().getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { erabBilatuDebounce.restart(); }
            public void removeUpdate(DocumentEvent e) { erabBilatuDebounce.restart(); }
            public void changedUpdate(DocumentEvent e) { erabBilatuDebounce.restart(); }
        });

        erabKudPanela.getTaulaErabiltzaileak().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                beteErabiltzaileFormularioaHautatutakoarekin();
            }
        });
    }

    private void hasieratuArtikuluGertaerak() {
        hasieratuArtikuluBilaketaGertaerakBakarrik();

        if (artikuluBerriaPanela != null) {
            artikuluBerriaPanela.getBtnGorde().addActionListener(e -> gehituArtikuluBerria());
            artikuluBerriaPanela.getBtnGarbitu().addActionListener(e -> {
                artikuluBerriaPanela.garbituFormularioa();
                proposatuIdBerriaAsync();
            });
            artikuluBerriaPanela.getBtnSortuId().addActionListener(e -> {
                artikuluBerriaPanela.setIdEskuzEditatua(false);
                proposatuIdBerriaAsync();
            });
            artikuluBerriaPanela.getTxtId().addKeyListener(new KeyAdapter() {
                @Override
                public void keyTyped(KeyEvent e) {
                    artikuluBerriaPanela.setIdEskuzEditatua(true);
                }
            });
            artikuluBerriaPanela.getCbMota().addItemListener(e -> {
                if (e.getStateChange() == ItemEvent.SELECTED && !artikuluBerriaPanela.isIdEskuzEditatua()) {
                    proposatuIdBerriaAsync();
                }
            });
            artikuluBerriaPanela.getTxtIzena().getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { eguneratuIdIzenarekin(); }
                public void removeUpdate(DocumentEvent e) { eguneratuIdIzenarekin(); }
                public void changedUpdate(DocumentEvent e) { eguneratuIdIzenarekin(); }
                private void eguneratuIdIzenarekin() {
                    if (!artikuluBerriaPanela.isIdEskuzEditatua()) {
                        String mota = (String) artikuluBerriaPanela.getCbMota().getSelectedItem();
                        if ("bestelakoak".equalsIgnoreCase(ArtikuluMota.motaDatuBasera(mota))) {
                            proposatuIdBerriaAsync();
                        }
                    }
                }
            });
        }

        if (artAldatuPanela != null) {
            artAldatuPanela.getBtnArtikuluBerria().addActionListener(e -> {
                if (adminIkuspegia != null) {
                    adminIkuspegia.getBtnArtikuluBerria().doClick();
                }
            });
            artAldatuPanela.getBtnEguneratu().addActionListener(e -> eguneratuProduktua());
            artAldatuPanela.getBtnEzabatu().addActionListener(e -> ezabatuProduktua());
            artAldatuPanela.getBtnGarbitu().addActionListener(e -> garbituArtikuluFormularioa());

            artAldatuDebounce = LanAsinkronoa.sortuDebounceTimer(180, () -> {
                if (artAldatuPanela == null) return;
                final ArtikuluaAldatuPanela view = artAldatuPanela;
                final String testua = view.getTxtBilatu().getText();
                LanAsinkronoa.exekutatu(
                        "aldatuBilatu",
                        () -> prodDao.lortuProduktuakIzenetik(testua),
                        list -> {
                            if (view.isDisplayable()) {
                                view.kargatuDatuakTaulan(list);
                            }
                        },
                        null
                );
            });

            artAldatuPanela.getTxtBilatu().getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { artAldatuDebounce.restart(); }
                public void removeUpdate(DocumentEvent e) { artAldatuDebounce.restart(); }
                public void changedUpdate(DocumentEvent e) { artAldatuDebounce.restart(); }
            });

            artAldatuPanela.getTaulaArtikuluak().getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    beteArtikuluFormularioaHautatutakoarekin();
                }
            });
        }
    }

    private void beteArtikuluFormularioaHautatutakoarekin() {
        if (artAldatuPanela == null) return;
        JTable t = artAldatuPanela.getTaulaArtikuluak();
        int viewRow = t.getSelectedRow();
        if (viewRow == -1) {
            artAldatuPanela.ezarriHautaketaEgoera(null);
            return;
        }
        int fila = t.convertRowIndexToModel(viewRow);
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        String id = m.getValueAt(fila, 0).toString();
        String stockStr = m.getValueAt(fila, 4).toString();
        int jatorrizkoStock = -1;
        try {
            jatorrizkoStock = Integer.parseInt(stockStr.trim());
        } catch (NumberFormatException ignored) {
        }

        artAldatuPanela.setJatorrizkoId(id);
        artAldatuPanela.setJatorrizkoStock(jatorrizkoStock);
        artAldatuPanela.getTxtId().setText(id);
        artAldatuPanela.getTxtIzena().setText(m.getValueAt(fila, 1).toString());
        artAldatuPanela.getTxtDeskribapena().setText(m.getValueAt(fila, 2).toString());
        artAldatuPanela.getTxtPrezioa().setText(m.getValueAt(fila, 3).toString());
        artAldatuPanela.getTxtStock().setText(stockStr);
        artAldatuPanela.getTxtStockMinimoa().setText(m.getValueAt(fila, 5).toString());
        artAldatuPanela.ezarriMota(m.getValueAt(fila, 7).toString());
        artAldatuPanela.ezarriHautaketaEgoera(id);
        artAldatuPanela.kargatuExistitzenDenIrudia(null, null);
        LanAsinkronoa.exekutatu(
                "irudiaKargatu",
                () -> prodDao.lortuProduktuIrudia(id),
                datuak -> {
                    if (artAldatuPanela.isDisplayable() && id.equals(artAldatuPanela.getJatorrizkoId())) {
                        artAldatuPanela.kargatuExistitzenDenIrudia(
                                datuak != null ? datuak.getBytes() : null,
                                datuak != null ? datuak.getMimeType() : null
                        );
                    }
                },
                null
        );
    }

    private void proposatuIdBerriaAsync() {
        if (artikuluBerriaPanela == null) return;
        final ArtikuluBerriaPanela view = artikuluBerriaPanela;
        String mota = (String) view.getCbMota().getSelectedItem();
        String izena = view.getTxtIzena().getText();
        String aurrizkia = ArtikuluMota.aurrizkiaLortu(mota, izena);
        LanAsinkronoa.exekutatu(
                "proposatuId",
                () -> prodDao.proposatuHurrengoId(aurrizkia),
                id -> {
                    if (view.isDisplayable() && !view.isIdEskuzEditatua()) {
                        view.getTxtId().setText(id);
                    }
                },
                null
        );
    }

    private void hasieratuArtikuluBilaketaGertaerakBakarrik() {
        if (artBilatuPanela != null) {
            artBilatuDebounce = LanAsinkronoa.sortuDebounceTimer(180, this::exekutatuArtikuluBilaketa);

            artBilatuPanela.getBtnBilatu().addActionListener(e -> exekutatuArtikuluBilaketa());

            artBilatuPanela.getTxtBilatu().getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { if (!garbitzenBilatuFiltroak) artBilatuDebounce.restart(); }
                public void removeUpdate(DocumentEvent e) { if (!garbitzenBilatuFiltroak) artBilatuDebounce.restart(); }
                public void changedUpdate(DocumentEvent e) { if (!garbitzenBilatuFiltroak) artBilatuDebounce.restart(); }
            });

            artBilatuPanela.getCbMotaBilatu().addItemListener(e -> {
                if (e.getStateChange() == ItemEvent.SELECTED && !garbitzenBilatuFiltroak) {
                    exekutatuArtikuluBilaketa();
                }
            });

            artBilatuPanela.getTxtPrezioMin().addActionListener(e -> exekutatuArtikuluBilaketa());
            artBilatuPanela.getTxtPrezioMax().addActionListener(e -> exekutatuArtikuluBilaketa());

            artBilatuPanela.getBtnGarbituFiltroak().addActionListener(e -> {
                if (artBilatuDebounce != null) artBilatuDebounce.stop();
                garbitzenBilatuFiltroak = true;
                try {
                    artBilatuPanela.getTxtBilatu().setText("");
                    artBilatuPanela.getCbMotaBilatu().setSelectedIndex(0);
                    artBilatuPanela.getCbStockEgoera().setSelectedIndex(0);
                    artBilatuPanela.getTxtPrezioMin().setText("");
                    artBilatuPanela.getTxtPrezioMax().setText("");
                } finally {
                    garbitzenBilatuFiltroak = false;
                }
                artikuluDatuakEguneratuBilatu();
            });

            artBilatuPanela.getBtnEditatuHautatua().addActionListener(e -> {
                String id = artBilatuPanela.getHautatutakoArtikuluId();
                if (id != null && adminIkuspegia != null && artAldatuPanela != null) {
                    garbituArtikuluFormularioa();
                    artikuluDatuakEguneratuAldatuEtaHautatu(id);
                    adminIkuspegia.erakutsiPanela("ALDAKETA");
                }
            });

            artBilatuPanela.getBtnMugimenduaHautatua().addActionListener(e -> {
                String id = artBilatuPanela.getHautatutakoArtikuluId();
                if (id != null) {
                    irekiMugimenduBerriaProduktuarekin(id);
                }
            });

            artBilatuPanela.getBtnSalduHautatua().addActionListener(e -> {
                String id = artBilatuPanela.getHautatutakoArtikuluId();
                if (id != null && salmentaIkuspegia != null && salmentaBerriaPanela != null) {
                    salmentaBerriaPanela.berriztatuData();
                    kargatuSalmentaBerriaDatuakAsync(id);
                    salmentaIkuspegia.erakutsiPanela("SALMENTA_BERRIA");
                }
            });

            artBilatuPanela.getBtnEsportatuXML().addActionListener(e -> esportatuArtikuluakXML());
            artBilatuPanela.getBtnEsportatuExcel().addActionListener(e ->
                    esportatuTaulaExcel(artBilatuPanela, I18n.t("rep.tab.articles"), artBilatuPanela.getTaulaArtikuluak(), null));
        }
    }

    private void exekutatuArtikuluBilaketa() {
        if (garbitzenBilatuFiltroak || artBilatuPanela == null) return;
        final ArtikuluaBilatuPanela view = artBilatuPanela;
        final String testua = view.getTxtBilatu().getText();
        final String mota = ArtikuluMota.motaDatuBasera((String) view.getCbMotaBilatu().getSelectedItem());
        final String pMin = view.getTxtPrezioMin().getText();
        final String pMax = view.getTxtPrezioMax().getText();
        LanAsinkronoa.exekutatu(
                "bilatuArtikuluak",
                () -> prodDao.bilaketaAurreratua(testua, mota, pMin, pMax),
                list -> {
                    if (view.isDisplayable()) {
                        view.kargatuDatuakTaulan(list);
                    }
                },
                null
        );
    }

    private void esportatuArtikuluakXML() {
        if (artBilatuPanela == null) return;
        DefaultTableModel eredua = (DefaultTableModel) artBilatuPanela.getTaulaArtikuluak().getModel();
        if (eredua.getRowCount() == 0) {
            JOptionPane.showMessageDialog(artBilatuPanela, I18n.t("art.search.xml.empty"));
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(I18n.t("art.search.xml.save.title"));
        fileChooser.setSelectedFile(new File("artikuluak_" + LocalDate.now() + ".xml"));
        fileChooser.setFileFilter(new FileNameExtensionFilter(I18n.t("art.search.xml.filter"), "xml"));

        if (fileChooser.showSaveDialog(artBilatuPanela) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase(Locale.ROOT).endsWith(".xml")) {
                filePath += ".xml";
            }

            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, java.nio.charset.StandardCharsets.UTF_8))) {
                writer.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
                writer.println("<artikuluak>");
                for (int i = 0; i < eredua.getRowCount(); i++) {
                    String motaDb = ArtikuluMota.motaDatuBasera(String.valueOf(eredua.getValueAt(i, 7)));
                    writer.println("    <artikulua>");
                    writer.println("        <id><![CDATA[" + eredua.getValueAt(i, 0) + "]]></id>");
                    writer.println("        <izena><![CDATA[" + eredua.getValueAt(i, 1) + "]]></izena>");
                    writer.println("        <deskribapena><![CDATA[" + eredua.getValueAt(i, 2) + "]]></deskribapena>");
                    writer.println("        <prezioa>" + eredua.getValueAt(i, 3) + "</prezioa>");
                    writer.println("        <stock>" + eredua.getValueAt(i, 4) + "</stock>");
                    writer.println("        <mota><![CDATA[" + motaDb + "]]></mota>");
                    writer.println("    </artikulua>");
                }
                writer.println("</artikuluak>");
                JOptionPane.showMessageDialog(artBilatuPanela, I18n.t("art.search.xml.ok"));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(artBilatuPanela, I18n.tf("art.search.xml.err", ex.getMessage()),
                        I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void hasieratuMugimenduGertaerak() {
        if (mugIkusiPanela != null) {
            mugBilatuDebounce = LanAsinkronoa.sortuDebounceTimer(180, this::exekutatuMugimenduBilaketa);

            mugIkusiPanela.getBtnBilatu().addActionListener(e -> exekutatuMugimenduBilaketa());

            mugIkusiPanela.getTxtBilatu().getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { if (!garbitzenMugimenduFiltroak) mugBilatuDebounce.restart(); }
                public void removeUpdate(DocumentEvent e) { if (!garbitzenMugimenduFiltroak) mugBilatuDebounce.restart(); }
                public void changedUpdate(DocumentEvent e) { if (!garbitzenMugimenduFiltroak) mugBilatuDebounce.restart(); }
            });

            mugIkusiPanela.getCbMotaMugimendua().addItemListener(e -> {
                if (e.getStateChange() == ItemEvent.SELECTED && !garbitzenMugimenduFiltroak) {
                    exekutatuMugimenduBilaketa();
                }
            });

            mugIkusiPanela.getTxtDataHasiera().addActionListener(e -> exekutatuMugimenduBilaketa());
            mugIkusiPanela.getTxtDataAmaiera().addActionListener(e -> exekutatuMugimenduBilaketa());
            mugIkusiPanela.setOnFiltroaAldatu(this::exekutatuMugimenduBilaketa);

            mugIkusiPanela.getBtnGarbituFiltroak().addActionListener(e -> {
                if (mugBilatuDebounce != null) mugBilatuDebounce.stop();
                garbitzenMugimenduFiltroak = true;
                try {
                    mugIkusiPanela.getTxtBilatu().setText("");
                    mugIkusiPanela.getCbMotaMugimendua().setSelectedIndex(0);
                    mugIkusiPanela.getTxtDataHasiera().setText("");
                    mugIkusiPanela.getTxtDataAmaiera().setText("");
                } finally {
                    garbitzenMugimenduFiltroak = false;
                }
                mugimenduDatuakEguneratu();
            });

            mugIkusiPanela.getBtnEsportatuExcel().addActionListener(e ->
                    esportatuTaulaExcel(mugIkusiPanela, I18n.t("admin.menu.movements"), mugIkusiPanela.getTaulaMugimenduak(), null));
        }

        if (mugBerriaPanela != null) {
            mugBerriaPanela.getBtnGorde().addActionListener(e -> gehituMugimenduBerria());
            if (mugBerriaPanela.getBtnInportatuXml() != null) {
                mugBerriaPanela.getBtnInportatuXml().addActionListener(e -> inportatuSalmentaXml());
            }
        }
    }

    private void exekutatuMugimenduBilaketa() {
        if (garbitzenMugimenduFiltroak || mugIkusiPanela == null) return;
        final MugimenduakIkusiPanela view = mugIkusiPanela;
        final String testua = view.getTxtBilatu().getText();
        final String mota = (String) view.getCbMotaMugimendua().getSelectedItem();
        final String dHasiera = view.getTxtDataHasiera().getText();
        final String dAmaiera = view.getTxtDataAmaiera().getText();
        LanAsinkronoa.exekutatu(
                "bilatuMugimenduak",
                () -> mugDao.bilaketaAurreratua(testua, mota, "Guztiak", dHasiera, dAmaiera),
                list -> {
                    if (view.isDisplayable()) {
                        view.kargatuDatuakTaulan(list);
                    }
                },
                null
        );
    }

    private void hasieratuTxostenGertaerak() {
        if (inprimatuPanela == null) return;

        inprimatuPanela.setOnFiltroaAldatu(this::eguneratuTxostenAurrebistaAsync);
        inprimatuPanela.getTabbedPane().addChangeListener(e -> eguneratuAktiboaDenTxostenAurrebistaAsync());

        inprimatuPanela.getBtnAurrebistaSalmentak().addActionListener(e -> eguneratuTxostenAurrebistaAsync("Salmentak"));
        inprimatuPanela.getBtnAurrebistaMugimenduak().addActionListener(e -> eguneratuTxostenAurrebistaAsync("Mugimenduak"));
        inprimatuPanela.getBtnAurrebistaArtikuluak().addActionListener(e -> eguneratuTxostenAurrebistaAsync("Artikuluak"));

        inprimatuPanela.getBtnGordePdfSalmentak().addActionListener(e -> esportatuTxostenaPdf("Salmentak"));
        inprimatuPanela.getBtnGordePdfMugimenduak().addActionListener(e -> esportatuTxostenaPdf("Mugimenduak"));
        inprimatuPanela.getBtnGordePdfArtikuluak().addActionListener(e -> esportatuTxostenaPdf("Artikuluak"));

        inprimatuPanela.getBtnEsportatuExcelSalmentak().addActionListener(e -> esportatuTxostenaExcel("Salmentak"));
        inprimatuPanela.getBtnEsportatuExcelMugimenduak().addActionListener(e -> esportatuTxostenaExcel("Mugimenduak"));
        inprimatuPanela.getBtnEsportatuExcelArtikuluak().addActionListener(e -> esportatuTxostenaExcel("Artikuluak"));

        inprimatuPanela.getBtnInprimatuSalmentak().addActionListener(e -> inprimatuTaulaZuzenean("Salmentak"));
        inprimatuPanela.getBtnInprimatuMugimenduak().addActionListener(e -> inprimatuTaulaZuzenean("Mugimenduak"));
        inprimatuPanela.getBtnInprimatuArtikuluak().addActionListener(e -> inprimatuTaulaZuzenean("Artikuluak"));
    }

    private void kargatuTxostenKatalogoakEtaAurrebistaAsync() {
        if (inprimatuPanela == null) return;
        final InprimatuPanela view = inprimatuPanela;
        LanAsinkronoa.exekutatu(
                "txostenKatalogoak",
                () -> new Object[]{prodDao.lortuProduktuGuztiak(), dao.lortuErabiltzaileGuztiak()},
                res -> {
                    if (!view.isDisplayable()) return;
                    @SuppressWarnings("unchecked")
                    ArrayList<String> artikuluak = (ArrayList<String>) res[0];
                    @SuppressWarnings("unchecked")
                    ArrayList<String> erabiltzaileak = (ArrayList<String>) res[1];
                    view.kargatuArtikuluak(artikuluak);
                    view.kargatuKudeatzaileak(erabiltzaileak);
                    eguneratuAktiboaDenTxostenAurrebistaAsync();
                },
                null
        );
    }

    private void eguneratuAktiboaDenTxostenAurrebistaAsync() {
        if (inprimatuPanela == null) return;
        int idx = inprimatuPanela.getTabbedPane().getSelectedIndex();
        if (idx == 0) eguneratuTxostenAurrebistaAsync("Salmentak");
        else if (idx == 1) eguneratuTxostenAurrebistaAsync("Mugimenduak");
        else eguneratuTxostenAurrebistaAsync("Artikuluak");
    }

    private void eguneratuTxostenAurrebistaAsync(String txostenMota) {
        if (inprimatuPanela == null) return;
        final InprimatuPanela view = inprimatuPanela;
        final TxostenIragazkiak irag = ateraTxostenIragazkiak();
        LanAsinkronoa.exekutatu(
                "txostena_" + txostenMota,
                () -> txostenDatuakPrestatu(txostenMota, irag),
                tx -> {
                    if (view.isDisplayable()) {
                        aplikatuTxostenAurrebista(view, txostenMota, tx);
                    }
                },
                null
        );
    }

    private void eguneratuTxostenAurrebistaSync(String txostenMota) {
        if (inprimatuPanela == null) return;
        TxostenDatuak tx = txostenDatuakPrestatu(txostenMota, ateraTxostenIragazkiak());
        aplikatuTxostenAurrebista(inprimatuPanela, txostenMota, tx);
    }

    private void aplikatuTxostenAurrebista(InprimatuPanela view, String txostenMota, TxostenDatuak tx) {
        if (tx == null) {
            view.kargatuAurrebista(
                    txostenMota,
                    zutabeakTxostenarako(txostenMota),
                    new Object[0][0],
                    I18n.t("rep.preview.empty")
            );
            return;
        }

        String laburpena;
        if ("Salmentak".equals(txostenMota)) {
            double totala = 0.0;
            for (Object[] row : tx.datuMatrizea) {
                try {
                    totala += Double.parseDouble(String.valueOf(row[8]).replace(",", "."));
                } catch (Exception ignored) {
                }
            }
            laburpena = I18n.tf("rep.summary.sales", tx.datuMatrizea.length, totala);
        } else if ("Mugimenduak".equals(txostenMota)) {
            laburpena = I18n.tf("rep.summary.movs", tx.datuMatrizea.length);
        } else {
            laburpena = I18n.tf("rep.summary.arts", tx.datuMatrizea.length);
        }
        view.kargatuAurrebista(txostenMota, tx.zutabeak, tx.datuMatrizea, laburpena);
    }

    public void datuakEguneratu() {
        if (erabKudPanela == null) return;
        final ErabiltzaileKudeaketaPanela view = erabKudPanela;
        LanAsinkronoa.exekutatu(
                "erabGuztiak",
                dao::lortuErabiltzaileGuztiak,
                list -> {
                    if (view.isDisplayable()) {
                        view.kargatuDatuakTaulan(list);
                    }
                },
                null
        );
    }

    public void artikuluDatuakEguneratuBilatu() {
        if (artBilatuPanela == null) return;
        final ArtikuluaBilatuPanela view = artBilatuPanela;
        LanAsinkronoa.exekutatu(
                "bilatuArtikuluak",
                prodDao::lortuProduktuGuztiak,
                list -> {
                    if (view.isDisplayable()) {
                        view.kargatuDatuakTaulan(list);
                    }
                },
                null
        );
    }

    public void artikuluDatuakEguneratuAldatu() {
        artikuluDatuakEguneratuAldatuEtaHautatu(null);
    }

    private void artikuluDatuakEguneratuAldatuEtaHautatu(String hautatuId) {
        if (artAldatuPanela == null) return;
        final ArtikuluaAldatuPanela view = artAldatuPanela;
        LanAsinkronoa.exekutatu(
                "aldatuArtikuluak",
                prodDao::lortuProduktuGuztiak,
                list -> {
                    if (view.isDisplayable()) {
                        view.kargatuDatuakTaulan(list);
                        if (hautatuId != null && !hautatuId.isEmpty()) {
                            view.hautatuArtikuluaIdtik(hautatuId);
                        }
                    }
                },
                null
        );
    }

    public void mugimenduDatuakEguneratu() {
        if (mugIkusiPanela == null) return;
        final MugimenduakIkusiPanela view = mugIkusiPanela;
        LanAsinkronoa.exekutatu(
                "bilatuMugimenduak",
                mugDao::lortuMugimenduGuztiak,
                list -> {
                    if (view.isDisplayable()) {
                        view.kargatuDatuakTaulan(list);
                    }
                },
                null
        );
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
                JOptionPane.showMessageDialog(artikuluBerriaPanela, I18n.t("art.new.msg.required"));
                return;
            }

            double prezioa = Double.parseDouble(prezioaStr);
            int stock = Integer.parseInt(stockStr);
            int stockMinimoa = Integer.parseInt(stockMinimoaStr);
            String mota = ArtikuluMota.motaDatuBasera((String) artikuluBerriaPanela.getCbMota().getSelectedItem());

            if (prezioa < 0 || stock < 0 || stockMinimoa < 0) {
                JOptionPane.showMessageDialog(artikuluBerriaPanela,
                        I18n.t("art.new.msg.negative"),
                        I18n.t("art.new.msg.bad.title"), JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (prodDao.gehituProduktua(id, izena, deskribapena, prezioa, stock, stockMinimoa, mota,
                    artikuluBerriaPanela.getIrudiaBytes(), artikuluBerriaPanela.getIrudiaMota())) {
                JOptionPane.showMessageDialog(artikuluBerriaPanela, I18n.tf("art.new.msg.ok", id));
                artikuluBerriaPanela.garbituFormularioa();
                proposatuIdBerriaAsync();
                eguneratuAdminDashboardAsync(false);
                if (adminIkuspegia != null) {
                    adminIkuspegia.erakutsiEgoera(I18n.tf("art.new.msg.status", id), false);
                }
            } else {
                String err = prodDao.getAzkenErrorea().isEmpty() ? I18n.t("art.new.msg.err") : prodDao.getAzkenErrorea();
                JOptionPane.showMessageDialog(artikuluBerriaPanela, err, I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(artikuluBerriaPanela, I18n.t("art.new.msg.bad.num"));
        }
    }

    private void gehituMugimenduBerria() {
        ProduktuAukera hautatua = (ProduktuAukera) mugBerriaPanela.getCbProduktua().getSelectedItem();
        if (hautatua == null) {
            JOptionPane.showMessageDialog(mugBerriaPanela, I18n.t("mov.new.msg.select"));
            return;
        }

        int kantitatea = (int) mugBerriaPanela.getSpKantitatea().getValue();
        String mota = mugBerriaPanela.getMugimenduMotaDb();
        String data = LocalDate.now().toString(); // Data finkoa: gaurko data
        mugBerriaPanela.berriztatuData();

        if ("irten".equalsIgnoreCase(mota) && kantitatea > hautatua.getStock()) {
            JOptionPane.showMessageDialog(mugBerriaPanela,
                    I18n.tf("mov.new.msg.nostock", hautatua.getStock(), kantitatea),
                    I18n.t("pos.msg.not.enough.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (mugDao.gehituMugimendua(hautatua.getId(), unekoErabiltzailea.getId(), kantitatea, data, mota)) {
            JOptionPane.showMessageDialog(mugBerriaPanela, I18n.tf("mov.new.msg.ok", hautatua.getId(), hautatua.getIzena()));
            mugBerriaPanela.getSpKantitatea().setValue(1);
            kargatuProduktuAukerakMugimenduraAsync(hautatua.getId());
            eguneratuAdminDashboardAsync(false);
            if (adminIkuspegia != null) {
                adminIkuspegia.erakutsiEgoera(I18n.tf("mov.new.msg.status", hautatua.getId()), false);
            }
        } else {
            String err = mugDao.getAzkenErrorea().isEmpty() ? I18n.t("mov.new.msg.err") : mugDao.getAzkenErrorea();
            JOptionPane.showMessageDialog(mugBerriaPanela, err, I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eguneratuProduktua() {
        String jatorrizkoId = artAldatuPanela.getJatorrizkoId();
        String idBerria = artAldatuPanela.getTxtId().getText().trim();
        if (jatorrizkoId.isEmpty() || idBerria.isEmpty()) {
            JOptionPane.showMessageDialog(artAldatuPanela, I18n.t("art.edit.msg.select"));
            return;
        }
        try {
            String izena = artAldatuPanela.getTxtIzena().getText().trim();
            String deskribapena = artAldatuPanela.getTxtDeskribapena().getText().trim();
            double prezioa = Double.parseDouble(artAldatuPanela.getTxtPrezioa().getText().trim().replace(",", "."));
            int stock = Integer.parseInt(artAldatuPanela.getTxtStock().getText().trim());
            int stockMinimoa = Integer.parseInt(artAldatuPanela.getTxtStockMinimoa().getText().trim());
            String mota = ArtikuluMota.motaDatuBasera((String) artAldatuPanela.getCbMota().getSelectedItem());

            if (prezioa < 0 || stock < 0 || stockMinimoa < 0) {
                JOptionPane.showMessageDialog(artAldatuPanela,
                        I18n.t("art.new.msg.negative"),
                        I18n.t("art.new.msg.bad.title"), JOptionPane.WARNING_MESSAGE);
                return;
            }

            Integer idKud = unekoErabiltzailea != null ? unekoErabiltzailea.getId() : null;
            if (prodDao.eguneratuProduktua(jatorrizkoId, idBerria, izena, deskribapena, prezioa, stock, stockMinimoa, mota,
                    idKud, artAldatuPanela.isIrudiaAldatuta(), artAldatuPanela.getIrudiaBytes(), artAldatuPanela.getIrudiaMota())) {
                int delta = prodDao.getAzkenStockDoikuntza();
                String msg = delta != 0 ? I18n.tf("art.edit.msg.ok.adj", delta) : I18n.t("art.edit.msg.ok");
                JOptionPane.showMessageDialog(artAldatuPanela, msg);
                artikuluDatuakEguneratuAldatu();
                garbituArtikuluFormularioa();
                eguneratuAdminDashboardAsync(false);
                if (adminIkuspegia != null) {
                    String status = delta != 0
                            ? I18n.tf("art.edit.msg.status.adj", idBerria, delta)
                            : I18n.tf("art.edit.msg.status", idBerria);
                    adminIkuspegia.erakutsiEgoera(status, false);
                }
            } else {
                String err = prodDao.getAzkenErrorea().isEmpty() ? I18n.t("art.edit.msg.err") : prodDao.getAzkenErrorea();
                JOptionPane.showMessageDialog(artAldatuPanela, err, I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(artAldatuPanela, I18n.t("art.new.msg.bad.num"));
        }
    }

    private void ezabatuProduktua() {
        String id = artAldatuPanela.getJatorrizkoId();
        if (id.isEmpty()) {
            id = artAldatuPanela.getTxtId().getText().trim();
        }
        if (id.isEmpty()) return;

        int konf = JOptionPane.showConfirmDialog(artAldatuPanela,
                I18n.tf("art.edit.del.confirm", id), I18n.t("app.warning.title"), JOptionPane.YES_NO_OPTION);
        if (konf == JOptionPane.YES_OPTION) {
            if (prodDao.ezabatuProduktua(id)) {
                artikuluDatuakEguneratuAldatu();
                garbituArtikuluFormularioa();
                JOptionPane.showMessageDialog(artAldatuPanela, I18n.t("art.edit.del.ok"));
                eguneratuAdminDashboardAsync(false);
                if (adminIkuspegia != null) {
                    adminIkuspegia.erakutsiEgoera(I18n.tf("art.edit.del.status", id), false);
                }
            } else {
                JOptionPane.showMessageDialog(artAldatuPanela, I18n.t("art.edit.del.err"));
            }
        }
    }

    private void garbituArtikuluFormularioa() {
        artAldatuPanela.setJatorrizkoId("");
        artAldatuPanela.setJatorrizkoStock(-1);
        artAldatuPanela.getTxtId().setText("");
        artAldatuPanela.getTxtIzena().setText("");
        artAldatuPanela.getTxtDeskribapena().setText("");
        artAldatuPanela.getTxtPrezioa().setText("");
        artAldatuPanela.getTxtStock().setText("");
        artAldatuPanela.getTxtStockMinimoa().setText("");
        artAldatuPanela.getTxtBilatu().setText("");
        artAldatuPanela.getTaulaArtikuluak().clearSelection();
        artAldatuPanela.garbituIrudia();
        artAldatuPanela.ezarriHautaketaEgoera(null);
    }

    private void gehituErabiltzailea() {
        if (unekoErabiltzailea == null || !unekoErabiltzailea.isAdministraria()) {
            JOptionPane.showMessageDialog(erabKudPanela, I18n.t("role.denied.admin"),
                    I18n.t("app.warning.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        String izena = erabKudPanela.getTxtIzena().getText().trim();
        String abizena = erabKudPanela.getTxtAbizena().getText().trim();
        String erab = erabKudPanela.getTxtErabiltzailea().getText().trim();
        String pass = new String(erabKudPanela.getTxtPasahitza().getPassword());
        String email = erabKudPanela.getTxtEmaila().getText().trim();
        String rola = erabKudPanela.getHautatutakoRolaDb();

        if (izena.isEmpty() || erab.isEmpty() || pass.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(erabKudPanela, I18n.t("users.msg.required"));
            return;
        }

        if (dao.gehituErabiltzailea(izena, abizena, erab, pass, rola, email)) {
            JOptionPane.showMessageDialog(erabKudPanela, I18n.t("users.msg.add.ok"));
            datuakEguneratu();
            garbituErabiltzaileFormularioa();
            if (adminIkuspegia != null) {
                adminIkuspegia.erakutsiEgoera(I18n.tf("users.msg.add.status", erab), false);
            }
        } else {
            String err = dao.getAzkenErrorea().isEmpty()
                    ? I18n.t("users.msg.add.err")
                    : dao.getAzkenErrorea();
            JOptionPane.showMessageDialog(erabKudPanela, err, I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eguneratuErabiltzailea() {
        if (unekoErabiltzailea == null || !unekoErabiltzailea.isAdministraria()) {
            JOptionPane.showMessageDialog(erabKudPanela, I18n.t("role.denied.admin"),
                    I18n.t("app.warning.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idStr = erabKudPanela.getTxtId().getText();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(erabKudPanela, I18n.t("users.msg.select"));
            return;
        }

        int id = Integer.parseInt(idStr);
        String izena = erabKudPanela.getTxtIzena().getText().trim();
        String abizena = erabKudPanela.getTxtAbizena().getText().trim();
        String erab = erabKudPanela.getTxtErabiltzailea().getText().trim();
        String pass = new String(erabKudPanela.getTxtPasahitza().getPassword());
        String email = erabKudPanela.getTxtEmaila().getText().trim();
        String rola = erabKudPanela.getHautatutakoRolaDb();

        if (izena.isEmpty() || erab.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(erabKudPanela, I18n.t("users.msg.required.edit"));
            return;
        }

        if (dao.eguneratuErabiltzailea(id, izena, abizena, erab, pass, rola, email)) {
            JOptionPane.showMessageDialog(erabKudPanela, I18n.t("users.msg.upd.ok"));
            datuakEguneratu();
            garbituErabiltzaileFormularioa();
            if (adminIkuspegia != null) {
                adminIkuspegia.erakutsiEgoera(I18n.tf("users.msg.upd.status", erab), false);
            }
        } else {
            String err = dao.getAzkenErrorea().isEmpty()
                    ? I18n.t("users.msg.upd.err")
                    : dao.getAzkenErrorea();
            JOptionPane.showMessageDialog(erabKudPanela, err, I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ezabatuErabiltzailea() {
        if (unekoErabiltzailea == null || !unekoErabiltzailea.isAdministraria()) {
            JOptionPane.showMessageDialog(erabKudPanela, I18n.t("role.denied.admin"),
                    I18n.t("app.warning.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idStr = erabKudPanela.getTxtId().getText();
        if (idStr.isEmpty()) return;

        int id = Integer.parseInt(idStr);
        if (id == unekoErabiltzailea.getId()) {
            JOptionPane.showMessageDialog(erabKudPanela,
                    I18n.t("users.msg.self.delete"),
                    I18n.t("app.warning.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konf = JOptionPane.showConfirmDialog(erabKudPanela, I18n.t("users.msg.del.confirm"),
                I18n.t("app.warning.title"), JOptionPane.YES_NO_OPTION);
        if (konf == JOptionPane.YES_OPTION) {
            if (dao.ezabatuErabiltzailea(id)) {
                datuakEguneratu();
                garbituErabiltzaileFormularioa();
                if (adminIkuspegia != null) {
                    adminIkuspegia.erakutsiEgoera(I18n.t("users.msg.del.status"), false);
                }
            } else {
                String err = dao.getAzkenErrorea().isEmpty()
                        ? I18n.t("users.msg.del.err")
                        : dao.getAzkenErrorea();
                JOptionPane.showMessageDialog(erabKudPanela, err, I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void beteErabiltzaileFormularioaHautatutakoarekin() {
        JTable t = erabKudPanela.getTaulaErabiltzaileak();
        int viewRow = t.getSelectedRow();
        if (viewRow != -1) {
            int fila = t.convertRowIndexToModel(viewRow);
            DefaultTableModel m = (DefaultTableModel) t.getModel();
            String id = m.getValueAt(fila, 0).toString();
            String izena = m.getValueAt(fila, 1).toString();
            erabKudPanela.getTxtId().setText(id);
            erabKudPanela.getTxtIzena().setText(izena);
            erabKudPanela.getTxtAbizena().setText(m.getValueAt(fila, 2).toString());
            erabKudPanela.getTxtErabiltzailea().setText(m.getValueAt(fila, 3).toString());
            erabKudPanela.ezarriRolaDb(m.getValueAt(fila, 4).toString());
            erabKudPanela.getTxtEmaila().setText(m.getValueAt(fila, 5).toString());
            erabKudPanela.getTxtPasahitza().setText("");
            erabKudPanela.ezarriEditModua(true, "#" + id + " - " + izena);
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
        erabKudPanela.getTaulaErabiltzaileak().clearSelection();
        erabKudPanela.ezarriEditModua(false, null);
    }

    private void gehituOrgara() {
        ProduktuAukera hautatua = salmentaBerriaPanela.getHautatutakoProduktua();
        if (hautatua == null) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela, I18n.t("pos.msg.select.product"));
            return;
        }

        int kantitatea = (int) salmentaBerriaPanela.getSpKantitatea().getValue();
        if (kantitatea <= 0) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela, I18n.t("pos.msg.qty.invalid"));
            return;
        }
        if (hautatua.getStock() <= 0) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela,
                    I18n.tf("pos.msg.sold.out", hautatua.getIzena()),
                    I18n.t("pos.msg.no.stock.title"), JOptionPane.WARNING_MESSAGE);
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
        if (!egiaztatuStockEtaErreserba(hautatua, guztiraEskatuta, lehendikKantitatea)) {
            return;
        }

        double subtotalBerria = hautatua.getPrezioa() * guztiraEskatuta;
        if (existitzenDaLerroa != -1) {
            eredua.setValueAt(guztiraEskatuta, existitzenDaLerroa, 3);
            eredua.setValueAt(String.format(Locale.US, "%.2f", subtotalBerria), existitzenDaLerroa, 4);
        } else {
            eredua.addRow(new Object[]{
                    hautatua.getId(),
                    hautatua.getIzena(),
                    String.format(Locale.US, "%.2f", hautatua.getPrezioa()),
                    kantitatea,
                    String.format(Locale.US, "%.2f", subtotalBerria)
            });
        }

        eguneratuTotala();
        salmentaBerriaPanela.getSpKantitatea().setValue(1);
    }

    private void aldatuOrgakoKantitatea(int delta) {
        JTable t = salmentaBerriaPanela.getTaulaOrga();
        int viewRow = t.getSelectedRow();
        if (viewRow == -1) return;

        int modelRow = t.convertRowIndexToModel(viewRow);
        DefaultTableModel eredua = salmentaBerriaPanela.getTaulaEredua();
        String id = eredua.getValueAt(modelRow, 0).toString();
        double prezioa = Double.parseDouble(eredua.getValueAt(modelRow, 2).toString());
        int unekoKant = Integer.parseInt(eredua.getValueAt(modelRow, 3).toString());
        int kantBerria = unekoKant + delta;

        if (kantBerria <= 0) {
            eredua.removeRow(modelRow);
            eguneratuTotala();
            return;
        }

        ProduktuAukera p = salmentaBerriaPanela.lortuProduktuaIdtik(id);
        if (delta > 0 && p != null && !egiaztatuStockEtaErreserba(p, kantBerria, unekoKant)) {
            return;
        }

        eredua.setValueAt(kantBerria, modelRow, 3);
        eredua.setValueAt(String.format(Locale.US, "%.2f", prezioa * kantBerria), modelRow, 4);
        eguneratuTotala();
    }

    private boolean egiaztatuStockEtaErreserba(ProduktuAukera p, int guztiraEskatuta, int lehendikKantitatea) {
        if (p == null) {
            return true;
        }
        int besteErr = salmentaBerriaPanela.lortuBesteErreserbatuta(p);
        int libre = Math.max(0, p.getStock() - besteErr);

        if (guztiraEskatuta > p.getStock()) {
            String extra = (lehendikKantitatea > 0 ? I18n.tf("pos.msg.already.in.cart", lehendikKantitatea) : "")
                    + (besteErr > 0 ? I18n.tf("pos.msg.reserved.extra", besteErr) : "");
            JOptionPane.showMessageDialog(salmentaBerriaPanela,
                    I18n.tf("pos.msg.not.enough.stock", p.getStock(), extra),
                    I18n.t("pos.msg.not.enough.title"), JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (besteErr > 0 && guztiraEskatuta > libre) {
            String msg = I18n.tf("pos.msg.reserved.warn.body",
                    p.getIzena(), besteErr, p.getStock(), besteErr, libre, guztiraEskatuta);
            int konf = JOptionPane.showConfirmDialog(salmentaBerriaPanela,
                    msg,
                    I18n.t("pos.msg.reserved.warn.title"),
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            return konf == JOptionPane.YES_OPTION;
        }
        return true;
    }

    private void kenduOrgakoLerroa() {
        JTable t = salmentaBerriaPanela.getTaulaOrga();
        int viewRow = t.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela, I18n.t("pos.msg.select.line"));
            return;
        }
        int modelRow = t.convertRowIndexToModel(viewRow);
        salmentaBerriaPanela.getTaulaEredua().removeRow(modelRow);
        eguneratuTotala();
    }

    private void garbituOrga() {
        DefaultTableModel eredua = salmentaBerriaPanela.getTaulaEredua();
        if (eredua.getRowCount() == 0) return;
        int konf = JOptionPane.showConfirmDialog(salmentaBerriaPanela,
                I18n.t("pos.msg.clear.confirm"),
                I18n.t("pos.msg.clear.title"), JOptionPane.YES_NO_OPTION);
        if (konf == JOptionPane.YES_OPTION) {
            eredua.setRowCount(0);
            salmentaBerriaPanela.ezarriUnekoItxaronekoId(null);
            eguneratuTotala();
        }
    }

    private void eguneratuTotala() {
        double totala = 0;
        int unitateGuztira = 0;
        DefaultTableModel eredua = salmentaBerriaPanela.getTaulaEredua();
        for (int i = 0; i < eredua.getRowCount(); i++) {
            totala += Double.parseDouble(eredua.getValueAt(i, 4).toString());
            unitateGuztira += Integer.parseInt(eredua.getValueAt(i, 3).toString());
        }
        salmentaBerriaPanela.eguneratuOrgaLaburpena(totala, unitateGuztira);
    }

    private void utziSalmentaItxaronean() {
        List<OrgakoLerroa> lerroak = salmentaBerriaPanela.lortuOrgakoLerroak();
        if (lerroak.isEmpty()) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela, I18n.t("pos.msg.empty.cart"));
            return;
        }
        String data = LocalDate.now().toString();
        salmentaBerriaPanela.berriztatuData();

        int idGordea = salmentaDao.gordeItxaronean(
                salmentaBerriaPanela.getUnekoItxaronekoId(),
                unekoErabiltzailea.getId(),
                data,
                lerroak
        );

        if (idGordea != -1) {
            salmentaBerriaPanela.getTaulaEredua().setRowCount(0);
            salmentaBerriaPanela.ezarriUnekoItxaronekoId(null);
            eguneratuTotala();
            eguneratuItxaronekoKopuruaAsync();
            kargatuSalmentaBerriaDatuakAsync(null);
            JOptionPane.showMessageDialog(salmentaBerriaPanela, I18n.tf("pos.hold.parked.ok", idGordea));
            if (salmentaIkuspegia != null) {
                salmentaIkuspegia.erakutsiEgoera(I18n.tf("pos.hold.parked.status", idGordea), false);
            }
        } else {
            String err = salmentaDao.getAzkenErrorea().isEmpty() ? I18n.t("pos.hold.parked.err") : salmentaDao.getAzkenErrorea();
            JOptionPane.showMessageDialog(salmentaBerriaPanela, err, I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void irekiItxaronekoSalmentakElkarrizketa() {
        Window owner = SwingUtilities.getWindowAncestor(salmentaBerriaPanela);
        JDialog dialog = new JDialog(owner, I18n.t("pos.hold.dialog.title"), Dialog.ModalityType.APPLICATION_MODAL);
        UiTema.aplikatuLeihoEstiloa(dialog);
        dialog.setSize(760, 520);
        dialog.setLocationRelativeTo(salmentaBerriaPanela);
        dialog.setLayout(new BorderLayout(12, 12));
        dialog.getContentPane().setBackground(UiTema.bgApp());

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UiTema.bgApp());
        root.setBorder(new EmptyBorder(16, 18, 14, 18));

        JLabel lblSub = new JLabel(I18n.t("pos.hold.dialog.subtitle"));
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(UiTema.textMuted());
        root.add(lblSub, BorderLayout.NORTH);

        String[] cols = {
                I18n.t("col.sale.id"),
                I18n.t("col.date"),
                I18n.t("pos.hold.col.lines"),
                I18n.t("pos.hold.col.units"),
                I18n.t("col.total")
        };
        DefaultTableModel listModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable taula = new JTable(listModel);
        UiTema.estiloaEmanTaulari(taula, -1, -1, -1);

        UiTema.TxartelPanela centerCard = new UiTema.TxartelPanela(new BorderLayout(0, 10), 12);
        centerCard.setBorder(new EmptyBorder(12, 14, 12, 14));

        JScrollPane scrollTable = new JScrollPane(taula);
        scrollTable.setBorder(BorderFactory.createLineBorder(UiTema.borderLight()));
        scrollTable.getViewport().setBackground(UiTema.bgCard());
        scrollTable.setPreferredSize(new Dimension(0, 210));
        centerCard.add(scrollTable, BorderLayout.CENTER);

        JPanel previewBox = new JPanel(new BorderLayout(0, 6));
        previewBox.setBackground(UiTema.surfaceMuted());
        previewBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTema.borderLight()),
                new EmptyBorder(10, 12, 10, 12)
        ));
        JLabel lblPreviewTitle = new JLabel(I18n.t("pos.hold.preview.empty"));
        lblPreviewTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPreviewTitle.setForeground(UiTema.textPrimary());
        JTextArea txtPreview = new JTextArea(4, 40);
        txtPreview.setEditable(false);
        txtPreview.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtPreview.setBackground(UiTema.surfaceMuted());
        txtPreview.setForeground(UiTema.textMuted());
        JScrollPane previewScroll = new JScrollPane(txtPreview);
        previewScroll.setBorder(null);
        previewBox.add(lblPreviewTitle, BorderLayout.NORTH);
        previewBox.add(previewScroll, BorderLayout.CENTER);
        centerCard.add(previewBox, BorderLayout.SOUTH);

        root.add(centerCard, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new BorderLayout());
        btnPanel.setOpaque(false);

        JButton btnEzabatu = new JButton(I18n.t("pos.hold.btn.delete"), UiTema.sortuIkonoa(UiTema.Ikonoa.KENDU, 13, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnEzabatu, UiTema.DANGER, Color.WHITE);
        btnEzabatu.setIconTextGap(6);
        btnEzabatu.setPreferredSize(new Dimension(145, 38));
        btnEzabatu.setEnabled(false);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setOpaque(false);
        JButton btnItxi = new JButton(I18n.t("app.close"));
        UiTema.estiloaEmanBotoiSekundarioari(btnItxi);
        btnItxi.setPreferredSize(new Dimension(115, 38));
        btnItxi.addActionListener(e -> dialog.dispose());

        JButton btnBerreskuratu = new JButton(I18n.t("pos.hold.btn.resume"), UiTema.sortuIkonoa(UiTema.Ikonoa.SALMENTA, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnBerreskuratu, UiTema.EMERALD_DARK, Color.WHITE);
        btnBerreskuratu.setIconTextGap(6);
        btnBerreskuratu.setPreferredSize(new Dimension(195, 38));
        btnBerreskuratu.setEnabled(false);

        rightBtns.add(btnItxi);
        rightBtns.add(btnBerreskuratu);
        btnPanel.add(btnEzabatu, BorderLayout.WEST);
        btnPanel.add(rightBtns, BorderLayout.EAST);
        root.add(btnPanel, BorderLayout.SOUTH);

        dialog.add(root, BorderLayout.CENTER);

        Runnable kargatuZerrenda = () -> {
            final int idSaltz = unekoErabiltzailea.getId();
            LanAsinkronoa.exekutatu(
                    "itxaronekoLista",
                    () -> salmentaDao.lortuItxaronekoSalmentak(idSaltz),
                    lista -> {
                        if (!dialog.isDisplayable()) return;
                        listModel.setRowCount(0);
                        for (SalmentaItxaronean s : lista) {
                            listModel.addRow(new Object[]{
                                    s.getIdSalmenta(),
                                    s.getData(),
                                    s.getLerroKopurua(),
                                    s.getUnitateGuztira(),
                                    String.format(Locale.US, "%.2f", s.getTotala())
                            });
                        }
                        if (salmentaBerriaPanela != null) {
                            salmentaBerriaPanela.eguneratuItxaronekoKopurua(lista.size());
                        }
                        if (lista.isEmpty()) {
                            lblPreviewTitle.setText(I18n.t("pos.hold.empty"));
                            txtPreview.setText("");
                        } else {
                            taula.setRowSelectionInterval(0, 0);
                        }
                    },
                    null
            );
        };

        taula.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = taula.getSelectedRow();
            boolean badago = row != -1;
            btnEzabatu.setEnabled(badago);
            btnBerreskuratu.setEnabled(badago);
            if (!badago) {
                lblPreviewTitle.setText(I18n.t("pos.hold.preview.empty"));
                txtPreview.setText("");
                return;
            }
            int modelRow = taula.convertRowIndexToModel(row);
            int idSalmenta = Integer.parseInt(listModel.getValueAt(modelRow, 0).toString());
            LanAsinkronoa.exekutatu(
                    "itxaronekoAurrebista",
                    () -> salmentaDao.lortuSalmentarenLerroak(idSalmenta),
                    lerroak -> {
                        if (!dialog.isDisplayable()) return;
                        lblPreviewTitle.setText(I18n.tf("pos.hold.preview.header", idSalmenta, lerroak.size()));
                        StringBuilder sb = new StringBuilder();
                        for (OrgakoLerroa l : lerroak) {
                            sb.append("• [").append(l.getIdProduktua()).append("] ")
                                    .append(l.getIzena())
                                    .append("  ×").append(l.getKantitatea())
                                    .append(String.format(Locale.US, "  (%.2f €)\n", l.getSubtotala()));
                        }
                        txtPreview.setText(sb.toString());
                    },
                    null
            );
        });

        btnBerreskuratu.addActionListener(e -> {
            int row = taula.getSelectedRow();
            if (row == -1) return;
            if (salmentaBerriaPanela.getTaulaEredua().getRowCount() > 0) {
                int konf = JOptionPane.showConfirmDialog(dialog, I18n.t("pos.hold.confirm.replace"),
                        I18n.t("app.warning.title"), JOptionPane.YES_NO_OPTION);
                if (konf != JOptionPane.YES_OPTION) return;
            }
            int modelRow = taula.convertRowIndexToModel(row);
            int idSalmenta = Integer.parseInt(listModel.getValueAt(modelRow, 0).toString());

            List<OrgakoLerroa> gordeak = salmentaDao.lortuSalmentarenLerroak(idSalmenta);
            List<ProduktuAukera> katalogoa = prodDao.lortuProduktuAukerak();
            Map<String, ProduktuAukera> katMap = new LinkedHashMap<>();
            for (ProduktuAukera p : katalogoa) {
                katMap.put(p.getId(), p);
            }

            List<OrgakoLerroa> baliozkoak = new ArrayList<>();
            StringBuilder abisuak = new StringBuilder();
            for (OrgakoLerroa l : gordeak) {
                ProduktuAukera p = katMap.get(l.getIdProduktua());
                if (p == null || p.getStock() <= 0) {
                    abisuak.append("• ").append(l.getIdProduktua()).append(" (").append(l.getIzena()).append("): Stock: 0\n");
                } else if (l.getKantitatea() > p.getStock()) {
                    baliozkoak.add(new OrgakoLerroa(p.getId(), p.getIzena(), p.getPrezioa(), p.getStock()));
                    abisuak.append("• ").append(p.getId()).append(": ").append(l.getKantitatea()).append(" \u2192 ").append(p.getStock()).append("\n");
                } else {
                    baliozkoak.add(new OrgakoLerroa(p.getId(), p.getIzena(), p.getPrezioa(), l.getKantitatea()));
                }
            }

            salmentaBerriaPanela.kargatuProduktuAukerak(katalogoa);
            salmentaBerriaPanela.kargatuOrgakoLerroak(baliozkoak);
            salmentaBerriaPanela.ezarriUnekoItxaronekoId(baliozkoak.isEmpty() ? null : idSalmenta);
            if (!baliozkoak.isEmpty()) {
                salmentaBerriaPanela.ezarriItxaronekoJatorrizkoLerroak(gordeak);
            }
            eguneratuTotala();
            dialog.dispose();

            if (salmentaIkuspegia != null) {
                salmentaIkuspegia.erakutsiEgoera(I18n.tf("pos.hold.resumed.status", idSalmenta), false);
            }
            if (abisuak.length() > 0) {
                JOptionPane.showMessageDialog(salmentaBerriaPanela,
                        I18n.tf("pos.hold.stock.adjusted", abisuak.toString()),
                        I18n.t("app.warning.title"), JOptionPane.WARNING_MESSAGE);
            }
        });

        btnEzabatu.addActionListener(e -> {
            int row = taula.getSelectedRow();
            if (row == -1) return;
            int modelRow = taula.convertRowIndexToModel(row);
            int idSalmenta = Integer.parseInt(listModel.getValueAt(modelRow, 0).toString());
            int konf = JOptionPane.showConfirmDialog(dialog, I18n.tf("pos.hold.confirm.delete", idSalmenta),
                    I18n.t("app.warning.title"), JOptionPane.YES_NO_OPTION);
            if (konf != JOptionPane.YES_OPTION) return;

            if (salmentaDao.ezabatuItxaronekoSalmenta(idSalmenta)) {
                if (Integer.valueOf(idSalmenta).equals(salmentaBerriaPanela.getUnekoItxaronekoId())) {
                    salmentaBerriaPanela.ezarriUnekoItxaronekoId(null);
                }
                kargatuZerrenda.run();
                kargatuSalmentaBerriaDatuakAsync(null);
                if (salmentaIkuspegia != null) {
                    salmentaIkuspegia.erakutsiEgoera(I18n.t("pos.hold.deleted.ok"), false);
                }
            }
        });

        kargatuZerrenda.run();
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "itxi");
        dialog.getRootPane().getActionMap().put("itxi", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        dialog.setVisible(true);
    }

    private void bukatuSalmenta() {
        DefaultTableModel eredua = salmentaBerriaPanela.getTaulaEredua();
        if (eredua.getRowCount() == 0) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela, I18n.t("pos.msg.empty.cart"));
            return;
        }

        String data = LocalDate.now().toString(); // Data finkoa: gaurko data
        salmentaBerriaPanela.berriztatuData();

        List<OrgakoLerroa> lerroak = salmentaBerriaPanela.lortuOrgakoLerroak();
        int idSalmenta = salmentaDao.erregistratuSalmentaOsoa(
                salmentaBerriaPanela.getUnekoItxaronekoId(),
                unekoErabiltzailea.getId(),
                data,
                lerroak
        );
        if (idSalmenta != -1) {
            JOptionPane.showMessageDialog(salmentaBerriaPanela, I18n.tf("pos.msg.sale.ok", idSalmenta));
            eredua.setRowCount(0);
            salmentaBerriaPanela.ezarriUnekoItxaronekoId(null);
            eguneratuTotala();
            salmentaBerriaPanela.getSpKantitatea().setValue(1);
            kargatuSalmentaBerriaDatuakAsync(null);
            eguneratuSalmentaDashboardAsync(false);
            eguneratuItxaronekoKopuruaAsync();
            if (salmentaIkuspegia != null) {
                salmentaIkuspegia.erakutsiEgoera(I18n.tf("pos.msg.sale.status", idSalmenta), false);
            }
        } else {
            String err = salmentaDao.getAzkenErrorea().isEmpty() ? I18n.t("pos.msg.sale.err") : salmentaDao.getAzkenErrorea();
            JOptionPane.showMessageDialog(salmentaBerriaPanela, err, I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
            kargatuSalmentaBerriaDatuakAsync(null);
        }
    }

    private void geldituTenporizadoreak() {
        Timer[] timers = {artBilatuDebounce, artAldatuDebounce, mugBilatuDebounce, erabBilatuDebounce};
        for (Timer t : timers) {
            if (t != null) t.stop();
        }
    }

    private static class DashboardDatuak {
        final boolean konektatuta;
        final double salmentakGuztira;
        final double gaurkoSalmentak;
        final int artikuluKop;
        final int stockBaxuKop;
        final ArrayList<String> salduenak;
        final ArrayList<String> abisuak;
        final Map<LocalDate, Double> egunekoSalmentak;

        DashboardDatuak(boolean konektatuta, double salmentakGuztira, double gaurkoSalmentak,
                        int artikuluKop, int stockBaxuKop, ArrayList<String> salduenak,
                        ArrayList<String> abisuak, Map<LocalDate, Double> egunekoSalmentak) {
            this.konektatuta = konektatuta;
            this.salmentakGuztira = salmentakGuztira;
            this.gaurkoSalmentak = gaurkoSalmentak;
            this.artikuluKop = artikuluKop;
            this.stockBaxuKop = stockBaxuKop;
            this.salduenak = salduenak;
            this.abisuak = abisuak;
            this.egunekoSalmentak = egunekoSalmentak;
        }
    }

    private static class TxostenIragazkiak {
        final String salmentakHasiera;
        final String salmentakAmaiera;
        final String mugArtikulua;
        final String mugMota;
        final String mugKudeatzailea;
        final String mugHasiera;
        final String mugAmaiera;

        TxostenIragazkiak(String salmentakHasiera, String salmentakAmaiera, String mugArtikulua,
                          String mugMota, String mugKudeatzailea, String mugHasiera, String mugAmaiera) {
            this.salmentakHasiera = salmentakHasiera;
            this.salmentakAmaiera = salmentakAmaiera;
            this.mugArtikulua = mugArtikulua;
            this.mugMota = mugMota;
            this.mugKudeatzailea = mugKudeatzailea;
            this.mugHasiera = mugHasiera;
            this.mugAmaiera = mugAmaiera;
        }
    }

    private TxostenIragazkiak ateraTxostenIragazkiak() {
        return new TxostenIragazkiak(
                inprimatuPanela.getSalmentakHasiera(),
                inprimatuPanela.getSalmentakAmaiera(),
                inprimatuPanela.getMugimenduArtikulua(),
                inprimatuPanela.getMugimenduMota(),
                inprimatuPanela.getMugimenduKudeatzailea(),
                inprimatuPanela.getMugimenduHasiera(),
                inprimatuPanela.getMugimenduAmaiera()
        );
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

    private String[] zutabeakTxostenarako(String txostenMota) {
        if ("Salmentak".equals(txostenMota)) {
            return new String[]{
                    I18n.t("col.sale.id"), I18n.t("col.date"), I18n.t("col.seller"),
                    I18n.t("col.article.id"), I18n.t("col.article"), I18n.t("col.art.description"),
                    I18n.t("col.qty"), I18n.t("col.price"), I18n.t("col.subtotal"), I18n.t("col.sale.total")
            };
        } else if ("Mugimenduak".equals(txostenMota)) {
            return new String[]{
                    I18n.t("col.mov.id"), I18n.t("col.article.id"), I18n.t("col.product"),
                    I18n.t("col.art.description"), I18n.t("col.manager"), I18n.t("col.date"),
                    I18n.t("col.qty"), I18n.t("col.type")
            };
        } else {
            return new String[]{
                    I18n.t("col.id"), I18n.t("col.name"), I18n.t("col.description"),
                    I18n.t("col.price"), I18n.t("col.stock"), I18n.t("col.min"),
                    I18n.t("col.reserved"), I18n.t("col.type")
            };
        }
    }

    private TxostenDatuak txostenDatuakPrestatu(String txostenMota, TxostenIragazkiak irag) {
        String[] zutabeak = zutabeakTxostenarako(txostenMota);
        ArrayList<String> datuak = new ArrayList<>();
        Integer totalCol = null;

        if ("Salmentak".equals(txostenMota)) {
            datuak = prodDao.lortuSalmentakTxostena(irag.salmentakHasiera, irag.salmentakAmaiera);
            totalCol = 8;
        } else if ("Mugimenduak".equals(txostenMota)) {
            String art = irag.mugArtikulua;
            String artFiltroa = ("Guztiak".equalsIgnoreCase(art) || "Todos".equalsIgnoreCase(art))
                    ? ""
                    : art.split(" - ")[0];
            datuak = mugDao.bilaketaAurreratua(
                    artFiltroa, irag.mugMota, irag.mugKudeatzailea, irag.mugHasiera, irag.mugAmaiera
            );
        } else if ("Artikuluak".equals(txostenMota)) {
            datuak = prodDao.lortuProduktuGuztiak();
        }

        if (datuak.isEmpty()) {
            return null;
        }

        Object[][] datuMatrizea = new Object[datuak.size()][zutabeak.length];
        for (int i = 0; i < datuak.size(); i++) {
            String[] balioak = datuak.get(i).split(";;", -1);
            if ("Artikuluak".equals(txostenMota)) {
                for (int j = 0; j < Math.min(6, zutabeak.length); j++) {
                    datuMatrizea[i][j] = (j < balioak.length) ? balioak[j] : "";
                }
                if (zutabeak.length > 6) {
                    datuMatrizea[i][6] = (balioak.length > 7 && !balioak[7].isEmpty()) ? balioak[7] : "0";
                }
                if (zutabeak.length > 7) {
                    datuMatrizea[i][7] = (balioak.length > 6) ? ArtikuluMota.motaBistara(balioak[6]) : "";
                }
            } else {
                for (int j = 0; j < zutabeak.length; j++) {
                    datuMatrizea[i][j] = (j < balioak.length) ? balioak[j] : "";
                }
            }
        }
        return new TxostenDatuak(zutabeak, datuMatrizea, totalCol);
    }

    private String txostenTituluaBistara(String txostenMota) {
        if ("Salmentak".equals(txostenMota)) return I18n.t("rep.tab.sales");
        if ("Mugimenduak".equals(txostenMota)) return I18n.t("rep.tab.movements");
        return I18n.t("rep.tab.articles");
    }

    private void esportatuTxostenaExcel(String txostenMota) {
        eguneratuTxostenAurrebistaSync(txostenMota);
        TxostenDatuak tx = txostenDatuakPrestatu(txostenMota, ateraTxostenIragazkiak());
        if (tx == null) {
            JOptionPane.showMessageDialog(inprimatuPanela, I18n.t("rep.msg.no.data.report"),
                    I18n.t("rep.msg.empty.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        gordeExcelFitxategia(inprimatuPanela, txostenTituluaBistara(txostenMota), tx.zutabeak, tx.datuMatrizea, tx.totalZutabeIndizea);
    }

    private void esportatuTxostenaPdf(String txostenMota) {
        eguneratuTxostenAurrebistaSync(txostenMota);
        TxostenDatuak tx = txostenDatuakPrestatu(txostenMota, ateraTxostenIragazkiak());
        if (tx == null) {
            JOptionPane.showMessageDialog(inprimatuPanela, I18n.t("rep.msg.no.data.report"),
                    I18n.t("rep.msg.empty.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        gordePdfFitxategia(inprimatuPanela, txostenTituluaBistara(txostenMota), tx.zutabeak, tx.datuMatrizea);
    }

    private void inprimatuTaulaZuzenean(String txostenMota) {
        eguneratuTxostenAurrebistaSync(txostenMota);
        JTable taula = inprimatuPanela.getTaulaAurrebista(txostenMota);
        if (taula == null || taula.getRowCount() == 0) {
            JOptionPane.showMessageDialog(inprimatuPanela, I18n.t("rep.msg.no.data.print"),
                    I18n.t("rep.msg.empty.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            java.text.MessageFormat goiburua = new java.text.MessageFormat(
                    I18n.tf("rep.print.header", txostenTituluaBistara(txostenMota).toUpperCase(Locale.ROOT)));
            java.text.MessageFormat oina = new java.text.MessageFormat(I18n.t("rep.print.footer"));
            if (taula.print(JTable.PrintMode.FIT_WIDTH, goiburua, oina)) {
                JOptionPane.showMessageDialog(inprimatuPanela, I18n.t("rep.print.ok"));
            }
        } catch (java.awt.print.PrinterException ex) {
            JOptionPane.showMessageDialog(inprimatuPanela, I18n.tf("rep.print.err", ex.getMessage()));
        }
    }

    private void esportatuTaulaExcel(Component parent, String izenburua, JTable taula, Integer totalCol) {
        DefaultTableModel model = (DefaultTableModel) taula.getModel();
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, I18n.t("rep.msg.no.data.export"),
                    I18n.t("rep.msg.empty.title"), JOptionPane.WARNING_MESSAGE);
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
        fc.setDialogTitle(I18n.t("rep.excel.save.title"));
        String fitxategiIzena = izenburua.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_") + "_" + LocalDate.now() + ".xlsx";
        fc.setSelectedFile(new File(fitxategiIzena));
        fc.setFileFilter(new FileNameExtensionFilter(I18n.t("rep.excel.filter"), "xlsx"));

        if (fc.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
                file = new File(file.getAbsolutePath() + ".xlsx");
            }
            try {
                TxostenEsportatzailea.esportatuExcel(file, izenburua, zutabeak, datuak, totalCol);
                JOptionPane.showMessageDialog(parent, I18n.tf("rep.excel.ok", file.getAbsolutePath()));
                if (adminIkuspegia != null) {
                    adminIkuspegia.erakutsiEgoera(I18n.tf("rep.excel.status", file.getName()), false);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parent, I18n.tf("rep.excel.err", ex.getMessage()),
                        I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void gordePdfFitxategia(Component parent, String izenburua, String[] zutabeak, Object[][] datuak) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle(I18n.t("rep.pdf.save.title"));
        String fitxategiIzena = izenburua.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_") + "_" + LocalDate.now() + ".pdf";
        fc.setSelectedFile(new File(fitxategiIzena));
        fc.setFileFilter(new FileNameExtensionFilter(I18n.t("rep.pdf.filter"), "pdf"));

        if (fc.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
                file = new File(file.getAbsolutePath() + ".pdf");
            }
            try {
                TxostenEsportatzailea.esportatuPDF(file, izenburua, zutabeak, datuak);
                JOptionPane.showMessageDialog(parent, I18n.tf("rep.pdf.ok", file.getAbsolutePath()));
                if (adminIkuspegia != null) {
                    adminIkuspegia.erakutsiEgoera(I18n.tf("rep.pdf.status", file.getName()), false);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(parent, I18n.tf("rep.pdf.err", ex.getMessage()),
                        I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void inportatuSalmentaXml() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(I18n.t("mov.new.xml.title"));
        fileChooser.setFileFilter(new FileNameExtensionFilter(I18n.t("art.search.xml.filter"), "xml"));

        if (fileChooser.showOpenDialog(mugBerriaPanela) == JFileChooser.APPROVE_OPTION) {
            File fileToLoad = fileChooser.getSelectedFile();
            try {
                javax.xml.parsers.DocumentBuilderFactory factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
                javax.xml.parsers.DocumentBuilder builder = factory.newDocumentBuilder();
                org.w3c.dom.Document doc = builder.parse(fileToLoad);
                doc.getDocumentElement().normalize();

                org.w3c.dom.NodeList salmentaNodeList = doc.getElementsByTagName("salmenta");
                if (salmentaNodeList.getLength() == 0) {
                    JOptionPane.showMessageDialog(mugBerriaPanela, I18n.t("mov.new.xml.bad"),
                            I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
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
                    JOptionPane.showMessageDialog(mugBerriaPanela, I18n.tf("mov.new.xml.ok", idSalmenta));
                    kargatuProduktuAukerakMugimenduraAsync(null);
                    eguneratuAdminDashboardAsync(false);
                    if (adminIkuspegia != null) {
                        adminIkuspegia.erakutsiEgoera(I18n.tf("mov.new.xml.status", idSalmenta), false);
                    }
                } else {
                    String err = salmentaDao.getAzkenErrorea().isEmpty() ? I18n.t("mov.new.xml.err") : salmentaDao.getAzkenErrorea();
                    JOptionPane.showMessageDialog(mugBerriaPanela, err, I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(mugBerriaPanela, I18n.tf("mov.new.xml.parse.err", ex.getMessage()),
                        I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
