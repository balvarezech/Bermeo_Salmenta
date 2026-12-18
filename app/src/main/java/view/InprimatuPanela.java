package view;

import com.formdev.flatlaf.FlatClientProperties;
import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.function.Consumer;

public class InprimatuPanela extends JPanel {

    private JTabbedPane tabbedPane;

    // Salmentak
    private JTextField txtSalmentakHasiera, txtSalmentakAmaiera;
    private JTable taulaAurrebistaSalmentak;
    private JLabel lblSalmentakLaburpena;
    private JButton btnAurrebistaSalmentak, btnGordePdfSalmentak, btnEsportatuExcelSalmentak, btnInprimatuSalmentak;

    // Sarrera/Irteerak
    private JComboBox<String> cbMugimenduArtikulua;
    private JComboBox<String> cbMugimenduMota;
    private JComboBox<String> cbMugimenduKudeatzailea;
    private JTextField txtMugimenduHasiera, txtMugimenduAmaiera;
    private JTable taulaAurrebistaMugimenduak;
    private JLabel lblMugimenduakLaburpena;
    private JButton btnAurrebistaMugimenduak, btnGordePdfMugimenduak, btnEsportatuExcelMugimenduak, btnInprimatuMugimenduak;

    // Artikuluak
    private JTable taulaAurrebistaArtikuluak;
    private JLabel lblArtikuluakLaburpena;
    private JButton btnAurrebistaArtikuluak, btnGordePdfArtikuluak, btnEsportatuExcelArtikuluak, btnInprimatuArtikuluak;

    private JButton btnAtzera;
    private Consumer<String> onFiltroaAldatu;

    public InprimatuPanela() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTema.bgApp());
        setBorder(new EmptyBorder(22, 26, 20, 26));

        JPanel panelGoiburua = new JPanel(new BorderLayout());
        panelGoiburua.setOpaque(false);

        JLabel lblTitulo = new JLabel(I18n.t("rep.title"));
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(UiTema.textHeading());

        JLabel lblSubtitulo = new JLabel(I18n.t("rep.subtitle"));
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(UiTema.textMuted());

        JPanel panelTituluak = new JPanel();
        panelTituluak.setLayout(new BoxLayout(panelTituluak, BoxLayout.Y_AXIS));
        panelTituluak.setOpaque(false);
        panelTituluak.add(lblTitulo);
        panelTituluak.add(lblSubtitulo);

        panelGoiburua.add(panelTituluak, BorderLayout.WEST);
        add(panelGoiburua, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(UiTema.bgCard());
        tabbedPane.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_TYPE,
                FlatClientProperties.TABBED_PANE_TAB_TYPE_UNDERLINED);

        tabbedPane.addTab(I18n.t("rep.tab.sales"), sortuSalmentakPanela());
        tabbedPane.addTab(I18n.t("rep.tab.movements"), sortuSarreraIrteerakPanela());
        tabbedPane.addTab(I18n.t("rep.tab.articles"), sortuArtikuluakPanela());

        add(tabbedPane, BorderLayout.CENTER);

        JPanel panelOina = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelOina.setOpaque(false);

        btnAtzera = new JButton(I18n.t("app.back"), UiTema.sortuIkonoa(UiTema.Ikonoa.ITZULI, 15, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnAtzera);
        btnAtzera.setIconTextGap(8);
        btnAtzera.setPreferredSize(new Dimension(150, 38));
        panelOina.add(btnAtzera);

        add(panelOina, BorderLayout.SOUTH);
    }

    private JPanel sortuSalmentakPanela() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBackground(UiTema.bgCard());
        mainPanel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel filterCard = new JPanel(new BorderLayout(0, 6));
        filterCard.setBackground(UiTema.surfaceMuted());
        filterCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTema.borderLight()),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JPanel row1 = new JPanel(new UiTema.WrapLayout(FlowLayout.LEFT, 10, 6));
        row1.setOpaque(false);
        row1.add(sortuEtiketa(I18n.t("rep.start.date")));
        txtSalmentakHasiera = new JTextField(9);
        UiTema.estiloaEmanTestuEremuari(txtSalmentakHasiera, I18n.t("mov.view.date.ph"), false);
        txtSalmentakHasiera.setPreferredSize(new Dimension(110, 34));
        row1.add(txtSalmentakHasiera);
        row1.add(sortuDataBotoia(txtSalmentakHasiera));

        row1.add(sortuEtiketa(I18n.t("rep.end.date")));
        txtSalmentakAmaiera = new JTextField(9);
        UiTema.estiloaEmanTestuEremuari(txtSalmentakAmaiera, I18n.t("mov.view.date.ph"), false);
        txtSalmentakAmaiera.setPreferredSize(new Dimension(110, 34));
        row1.add(txtSalmentakAmaiera);
        row1.add(sortuDataBotoia(txtSalmentakAmaiera));

        btnAurrebistaSalmentak = new JButton(I18n.t("app.refresh"), UiTema.sortuIkonoa(UiTema.Ikonoa.EGUNERATU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnAurrebistaSalmentak, UiTema.SKY, Color.WHITE);
        btnAurrebistaSalmentak.setIconTextGap(6);
        btnAurrebistaSalmentak.setPreferredSize(new Dimension(125, 34));
        row1.add(btnAurrebistaSalmentak);

        JPanel rowPresets = sortuDataPresetBarra("Salmentak", txtSalmentakHasiera, txtSalmentakAmaiera);
        filterCard.add(row1, BorderLayout.NORTH);
        filterCard.add(rowPresets, BorderLayout.SOUTH);
        mainPanel.add(filterCard, BorderLayout.NORTH);

        JPanel tableWrap = new JPanel(new BorderLayout(0, 8));
        tableWrap.setOpaque(false);
        lblSalmentakLaburpena = new JLabel(I18n.tf("rep.summary.sales", 0, 0.0));
        lblSalmentakLaburpena.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSalmentakLaburpena.setForeground(UiTema.textHeading());
        tableWrap.add(lblSalmentakLaburpena, BorderLayout.NORTH);

        taulaAurrebistaSalmentak = new JTable();
        JScrollPane scroll = UiTema.sortuTaulaScroll(taulaAurrebistaSalmentak, I18n.t("table.empty.reports"));
        tableWrap.add(scroll, BorderLayout.CENTER);
        mainPanel.add(tableWrap, BorderLayout.CENTER);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        botoiak.setOpaque(false);
        btnGordePdfSalmentak = sortuEkintzaBotoia(I18n.t("rep.btn.pdf"), UiTema.primaryActionBg(), UiTema.Ikonoa.PDF);
        btnEsportatuExcelSalmentak = sortuEkintzaBotoia(I18n.t("rep.btn.excel"), UiTema.EMERALD_DARK, UiTema.Ikonoa.EXCEL);
        btnInprimatuSalmentak = new JButton(I18n.t("rep.btn.print"), UiTema.sortuIkonoa(UiTema.Ikonoa.INPRIMATU, 15, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnInprimatuSalmentak);
        btnInprimatuSalmentak.setIconTextGap(6);
        btnInprimatuSalmentak.setPreferredSize(new Dimension(145, 40));

        botoiak.add(btnInprimatuSalmentak);
        botoiak.add(btnGordePdfSalmentak);
        botoiak.add(btnEsportatuExcelSalmentak);
        mainPanel.add(botoiak, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel sortuSarreraIrteerakPanela() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBackground(UiTema.bgCard());
        mainPanel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel filterCard = new JPanel(new BorderLayout(0, 6));
        filterCard.setBackground(UiTema.surfaceMuted());
        filterCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTema.borderLight()),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JPanel row1 = new JPanel(new UiTema.WrapLayout(FlowLayout.LEFT, 10, 6));
        row1.setOpaque(false);
        row1.add(sortuEtiketa(I18n.t("col.article") + ":"));
        cbMugimenduArtikulua = new JComboBox<>(new String[]{I18n.t("cat.all")});
        cbMugimenduArtikulua.setEditable(true);
        UiTema.estiloaEmanComboari(cbMugimenduArtikulua);
        cbMugimenduArtikulua.setPreferredSize(new Dimension(190, 34));
        row1.add(cbMugimenduArtikulua);

        row1.add(sortuEtiketa(I18n.t("mov.view.type")));
        cbMugimenduMota = new JComboBox<>(new String[]{
                I18n.t("mov.view.type.all"),
                I18n.t("mov.view.type.in"),
                I18n.t("mov.view.type.out")
        });
        UiTema.estiloaEmanComboari(cbMugimenduMota);
        cbMugimenduMota.setPreferredSize(new Dimension(115, 34));
        row1.add(cbMugimenduMota);

        row1.add(sortuEtiketa(I18n.t("col.manager") + ":"));
        cbMugimenduKudeatzailea = new JComboBox<>(new String[]{I18n.t("cat.all")});
        UiTema.estiloaEmanComboari(cbMugimenduKudeatzailea);
        cbMugimenduKudeatzailea.setPreferredSize(new Dimension(160, 34));
        row1.add(cbMugimenduKudeatzailea);

        row1.add(sortuEtiketa(I18n.t("mov.view.start")));
        txtMugimenduHasiera = new JTextField(8);
        UiTema.estiloaEmanTestuEremuari(txtMugimenduHasiera, I18n.t("mov.view.date.ph"), false);
        txtMugimenduHasiera.setPreferredSize(new Dimension(102, 34));
        row1.add(txtMugimenduHasiera);
        row1.add(sortuDataBotoia(txtMugimenduHasiera));

        row1.add(sortuEtiketa(I18n.t("mov.view.end")));
        txtMugimenduAmaiera = new JTextField(8);
        UiTema.estiloaEmanTestuEremuari(txtMugimenduAmaiera, I18n.t("mov.view.date.ph"), false);
        txtMugimenduAmaiera.setPreferredSize(new Dimension(102, 34));
        row1.add(txtMugimenduAmaiera);
        row1.add(sortuDataBotoia(txtMugimenduAmaiera));

        btnAurrebistaMugimenduak = new JButton(I18n.t("app.refresh"), UiTema.sortuIkonoa(UiTema.Ikonoa.EGUNERATU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnAurrebistaMugimenduak, UiTema.SKY, Color.WHITE);
        btnAurrebistaMugimenduak.setIconTextGap(6);
        btnAurrebistaMugimenduak.setPreferredSize(new Dimension(125, 34));
        row1.add(btnAurrebistaMugimenduak);

        JPanel rowPresets = sortuDataPresetBarra("Mugimenduak", txtMugimenduHasiera, txtMugimenduAmaiera);
        filterCard.add(row1, BorderLayout.NORTH);
        filterCard.add(rowPresets, BorderLayout.SOUTH);
        mainPanel.add(filterCard, BorderLayout.NORTH);

        JPanel tableWrap = new JPanel(new BorderLayout(0, 8));
        tableWrap.setOpaque(false);
        lblMugimenduakLaburpena = new JLabel(I18n.tf("rep.summary.movs", 0));
        lblMugimenduakLaburpena.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMugimenduakLaburpena.setForeground(UiTema.textHeading());
        tableWrap.add(lblMugimenduakLaburpena, BorderLayout.NORTH);

        taulaAurrebistaMugimenduak = new JTable();
        JScrollPane scroll = UiTema.sortuTaulaScroll(taulaAurrebistaMugimenduak, I18n.t("table.empty.reports"));
        tableWrap.add(scroll, BorderLayout.CENTER);
        mainPanel.add(tableWrap, BorderLayout.CENTER);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        botoiak.setOpaque(false);
        btnGordePdfMugimenduak = sortuEkintzaBotoia(I18n.t("rep.btn.pdf"), UiTema.primaryActionBg(), UiTema.Ikonoa.PDF);
        btnEsportatuExcelMugimenduak = sortuEkintzaBotoia(I18n.t("rep.btn.excel"), UiTema.EMERALD_DARK, UiTema.Ikonoa.EXCEL);
        btnInprimatuMugimenduak = new JButton(I18n.t("rep.btn.print"), UiTema.sortuIkonoa(UiTema.Ikonoa.INPRIMATU, 15, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnInprimatuMugimenduak);
        btnInprimatuMugimenduak.setIconTextGap(6);
        btnInprimatuMugimenduak.setPreferredSize(new Dimension(145, 40));

        botoiak.add(btnInprimatuMugimenduak);
        botoiak.add(btnGordePdfMugimenduak);
        botoiak.add(btnEsportatuExcelMugimenduak);
        mainPanel.add(botoiak, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel sortuArtikuluakPanela() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBackground(UiTema.bgCard());
        mainPanel.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UiTema.surfaceMuted());
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTema.borderLight()),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JLabel lblInfo = new JLabel(I18n.t("rep.articles.info"));
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblInfo.setForeground(UiTema.textPrimary());
        topBar.add(lblInfo, BorderLayout.WEST);

        btnAurrebistaArtikuluak = new JButton(I18n.t("app.refresh"), UiTema.sortuIkonoa(UiTema.Ikonoa.EGUNERATU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnAurrebistaArtikuluak, UiTema.SKY, Color.WHITE);
        btnAurrebistaArtikuluak.setIconTextGap(6);
        btnAurrebistaArtikuluak.setPreferredSize(new Dimension(125, 34));
        topBar.add(btnAurrebistaArtikuluak, BorderLayout.EAST);
        mainPanel.add(topBar, BorderLayout.NORTH);

        JPanel tableWrap = new JPanel(new BorderLayout(0, 8));
        tableWrap.setOpaque(false);
        lblArtikuluakLaburpena = new JLabel(I18n.tf("rep.summary.arts", 0));
        lblArtikuluakLaburpena.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblArtikuluakLaburpena.setForeground(UiTema.textHeading());
        tableWrap.add(lblArtikuluakLaburpena, BorderLayout.NORTH);

        taulaAurrebistaArtikuluak = new JTable();
        JScrollPane scroll = UiTema.sortuTaulaScroll(taulaAurrebistaArtikuluak, I18n.t("table.empty.reports"));
        tableWrap.add(scroll, BorderLayout.CENTER);
        mainPanel.add(tableWrap, BorderLayout.CENTER);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        botoiak.setOpaque(false);
        btnGordePdfArtikuluak = sortuEkintzaBotoia(I18n.t("rep.btn.pdf"), UiTema.primaryActionBg(), UiTema.Ikonoa.PDF);
        btnEsportatuExcelArtikuluak = sortuEkintzaBotoia(I18n.t("rep.btn.excel"), UiTema.EMERALD_DARK, UiTema.Ikonoa.EXCEL);
        btnInprimatuArtikuluak = new JButton(I18n.t("rep.btn.print"), UiTema.sortuIkonoa(UiTema.Ikonoa.INPRIMATU, 15, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnInprimatuArtikuluak);
        btnInprimatuArtikuluak.setIconTextGap(6);
        btnInprimatuArtikuluak.setPreferredSize(new Dimension(145, 40));

        botoiak.add(btnInprimatuArtikuluak);
        botoiak.add(btnGordePdfArtikuluak);
        botoiak.add(btnEsportatuExcelArtikuluak);
        mainPanel.add(botoiak, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel sortuDataPresetBarra(String mota, JTextField txtHasi, JTextField txtAma) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        JLabel lbl = new JLabel(I18n.t("mov.view.presets"));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(UiTema.textMuted());
        p.add(lbl);

        java.util.List<JButton> taldea = new java.util.ArrayList<>();
        p.add(sortuPresetBotoia(I18n.t("mov.view.preset.today"), taldea, false, () -> aplikatuPreset(mota, txtHasi, txtAma, LocalDate.now(), LocalDate.now())));
        p.add(sortuPresetBotoia(I18n.t("mov.view.preset.7d"), taldea, false, () -> aplikatuPreset(mota, txtHasi, txtAma, LocalDate.now().minusDays(7), LocalDate.now())));
        p.add(sortuPresetBotoia(I18n.t("mov.view.preset.month"), taldea, false, () -> aplikatuPreset(mota, txtHasi, txtAma, LocalDate.now().withDayOfMonth(1), LocalDate.now())));
        p.add(sortuPresetBotoia(I18n.t("mov.view.preset.year"), taldea, false, () -> aplikatuPreset(mota, txtHasi, txtAma, LocalDate.now().withDayOfYear(1), LocalDate.now())));
        p.add(sortuPresetBotoia(I18n.t("mov.view.preset.all"), taldea, true, () -> aplikatuPreset(mota, txtHasi, txtAma, null, null)));
        return p;
    }

    private JButton sortuPresetBotoia(String testua, java.util.List<JButton> taldea, boolean aktibo, Runnable ekintza) {
        JButton b = new JButton(testua);
        UiTema.estiloaEmanTxipBotoiari(b, aktibo);
        taldea.add(b);
        b.addActionListener(e -> {
            for (JButton item : taldea) {
                UiTema.estiloaEmanTxipBotoiari(item, item == b);
            }
            ekintza.run();
        });
        return b;
    }

    private void aplikatuPreset(String mota, JTextField txtHasi, JTextField txtAma, LocalDate h, LocalDate a) {
        txtHasi.setText(h != null ? h.toString() : "");
        txtAma.setText(a != null ? a.toString() : "");
        if (onFiltroaAldatu != null) {
            onFiltroaAldatu.accept(mota);
        }
    }

    private JButton sortuDataBotoia(JTextField targetField) {
        JButton b = new JButton(UiTema.sortuIkonoa(UiTema.Ikonoa.EGUTEGIA, 14, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(b);
        b.setPreferredSize(new Dimension(34, 34));
        b.setToolTipText(I18n.t("rep.date.pick.tooltip"));
        b.addActionListener(e -> new DataAukeratzailea(SwingUtilities.getWindowAncestor(this), targetField).setVisible(true));
        return b;
    }

    private JLabel sortuEtiketa(String testua) {
        JLabel l = new JLabel(testua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTema.textPrimary());
        return l;
    }

    private JButton sortuEkintzaBotoia(String testua, Color bg, UiTema.Ikonoa ikonoa) {
        JButton b = new JButton(testua, UiTema.sortuIkonoa(ikonoa, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(b, bg, Color.WHITE);
        b.setIconTextGap(8);
        b.setPreferredSize(new Dimension(195, 40));
        return b;
    }

    public void kargatuAurrebista(String txostenMota, String[] zutabeak, Object[][] datuak, String laburpena) {
        DefaultTableModel model = new DefaultTableModel(datuak != null ? datuak : new Object[0][0], zutabeak) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if ("Salmentak".equals(txostenMota)) {
            taulaAurrebistaSalmentak.setModel(model);
            UiTema.estiloaEmanTaulari(taulaAurrebistaSalmentak, -1, -1, -1);
            lblSalmentakLaburpena.setText(laburpena);
        } else if ("Mugimenduak".equals(txostenMota)) {
            taulaAurrebistaMugimenduak.setModel(model);
            UiTema.estiloaEmanTaulari(taulaAurrebistaMugimenduak, -1, -1, 7);
            lblMugimenduakLaburpena.setText(laburpena);
        } else if ("Artikuluak".equals(txostenMota)) {
            taulaAurrebistaArtikuluak.setModel(model);
            UiTema.estiloaEmanTaulari(taulaAurrebistaArtikuluak, 4, 5, -1, -1, 6);
            lblArtikuluakLaburpena.setText(laburpena);
        }
    }

    public JTable getTaulaAurrebista(String txostenMota) {
        if ("Salmentak".equals(txostenMota)) return taulaAurrebistaSalmentak;
        if ("Mugimenduak".equals(txostenMota)) return taulaAurrebistaMugimenduak;
        if ("Artikuluak".equals(txostenMota)) return taulaAurrebistaArtikuluak;
        return null;
    }

    public void setOnFiltroaAldatu(Consumer<String> onFiltroaAldatu) {
        this.onFiltroaAldatu = onFiltroaAldatu;
    }

    public JTabbedPane getTabbedPane() { return tabbedPane; }
    public JButton getBtnAtzera() { return btnAtzera; }

    public JButton getBtnAurrebistaSalmentak() { return btnAurrebistaSalmentak; }
    public JButton getBtnGordePdfSalmentak() { return btnGordePdfSalmentak; }
    public JButton getBtnEsportatuExcelSalmentak() { return btnEsportatuExcelSalmentak; }
    public JButton getBtnInprimatuSalmentak() { return btnInprimatuSalmentak; }

    public JButton getBtnAurrebistaMugimenduak() { return btnAurrebistaMugimenduak; }
    public JButton getBtnGordePdfMugimenduak() { return btnGordePdfMugimenduak; }
    public JButton getBtnEsportatuExcelMugimenduak() { return btnEsportatuExcelMugimenduak; }
    public JButton getBtnInprimatuMugimenduak() { return btnInprimatuMugimenduak; }

    public JButton getBtnAurrebistaArtikuluak() { return btnAurrebistaArtikuluak; }
    public JButton getBtnGordePdfArtikuluak() { return btnGordePdfArtikuluak; }
    public JButton getBtnEsportatuExcelArtikuluak() { return btnEsportatuExcelArtikuluak; }
    public JButton getBtnInprimatuArtikuluak() { return btnInprimatuArtikuluak; }

    public String getSalmentakHasiera() { return txtSalmentakHasiera.getText(); }
    public String getSalmentakAmaiera() { return txtSalmentakAmaiera.getText(); }

    public String getMugimenduArtikulua() {
        Object val = cbMugimenduArtikulua.getSelectedItem();
        return val != null ? val.toString() : I18n.t("cat.all");
    }

    public String getMugimenduMota() {
        Object val = cbMugimenduMota.getSelectedItem();
        return val != null ? val.toString() : I18n.t("mov.view.type.all");
    }

    public String getMugimenduKudeatzailea() {
        Object val = cbMugimenduKudeatzailea.getSelectedItem();
        return val != null ? val.toString() : I18n.t("cat.all");
    }

    public String getMugimenduHasiera() { return txtMugimenduHasiera.getText(); }
    public String getMugimenduAmaiera() { return txtMugimenduAmaiera.getText(); }

    public void kargatuArtikuluak(java.util.ArrayList<String> datuak) {
        cbMugimenduArtikulua.removeAllItems();
        cbMugimenduArtikulua.addItem(I18n.t("cat.all"));
        if (datuak != null) {
            for (String lerroa : datuak) {
                String[] zatiak = lerroa.split(";;", -1);
                if (zatiak.length >= 2) {
                    cbMugimenduArtikulua.addItem(zatiak[0] + " - " + zatiak[1]);
                }
            }
        }
    }

    public void kargatuKudeatzaileak(java.util.ArrayList<String> datuak) {
        cbMugimenduKudeatzailea.removeAllItems();
        cbMugimenduKudeatzailea.addItem(I18n.t("cat.all"));
        if (datuak != null) {
            for (String lerroa : datuak) {
                String[] zatiak = lerroa.split(";;", -1);
                if (zatiak.length >= 4) {
                    cbMugimenduKudeatzailea.addItem(zatiak[0] + " - " + zatiak[1]);
                }
            }
        }
    }
}
