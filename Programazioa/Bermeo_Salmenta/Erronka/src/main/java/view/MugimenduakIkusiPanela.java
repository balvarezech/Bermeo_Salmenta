package view;

import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;

public class MugimenduakIkusiPanela extends JPanel {

    private JTable taulaMugimenduak;
    private DefaultTableModel taulaEredua;
    private JTextField txtBilatu, txtDataHasiera, txtDataAmaiera;
    private JComboBox<String> cbMotaMugimendua;
    private JLabel lblLaburpena;
    private JButton btnBilatu, btnGarbituFiltroak, btnAtzera, btnEsportatuExcel;
    private Runnable onFiltroaAldatu;

    public MugimenduakIkusiPanela() {
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UiTema.bgApp());
        setBorder(new EmptyBorder(22, 26, 20, 26));

        JPanel panelGoiburua = new JPanel(new BorderLayout());
        panelGoiburua.setOpaque(false);

        JPanel panelTituluak = new JPanel(new GridLayout(2, 1));
        panelTituluak.setOpaque(false);
        JLabel lblTitulo = new JLabel(I18n.t("mov.view.title"));
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(UiTema.textHeading());
        panelTituluak.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(I18n.t("mov.view.subtitle"));
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(UiTema.textMuted());
        panelTituluak.add(lblSubtitulo);
        panelGoiburua.add(panelTituluak, BorderLayout.WEST);

        add(panelGoiburua, BorderLayout.NORTH);

        JPanel panelZentroa = new JPanel(new BorderLayout(0, 14));
        panelZentroa.setOpaque(false);

        UiTema.TxartelPanela panelFiltroak = new UiTema.TxartelPanela(new BorderLayout(0, 6), 12);
        panelFiltroak.setBorder(new EmptyBorder(8, 12, 8, 12));

        JPanel rowMain = new JPanel(new UiTema.WrapLayout(FlowLayout.LEFT, 10, 6));
        rowMain.setOpaque(false);

        txtBilatu = new JTextField(14);
        UiTema.estiloaEmanBilatzaileari(txtBilatu, I18n.t("mov.view.search.ph"));
        txtBilatu.setPreferredSize(new Dimension(215, 36));
        rowMain.add(txtBilatu);

        rowMain.add(sortuEtiketa(I18n.t("mov.view.type")));
        cbMotaMugimendua = new JComboBox<>(new String[]{
                I18n.t("mov.view.type.all"),
                I18n.t("mov.view.type.in"),
                I18n.t("mov.view.type.out")
        });
        UiTema.estiloaEmanComboari(cbMotaMugimendua);
        cbMotaMugimendua.setPreferredSize(new Dimension(115, 36));
        rowMain.add(cbMotaMugimendua);

        rowMain.add(sortuEtiketa(I18n.t("mov.view.start")));
        txtDataHasiera = new JTextField(8);
        UiTema.estiloaEmanTestuEremuari(txtDataHasiera, I18n.t("mov.view.date.ph"), false);
        txtDataHasiera.setPreferredSize(new Dimension(105, 36));
        rowMain.add(txtDataHasiera);
        JButton btnDataHasiera = new JButton(UiTema.sortuIkonoa(UiTema.Ikonoa.EGUTEGIA, 14, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnDataHasiera);
        btnDataHasiera.setPreferredSize(new Dimension(36, 36));
        btnDataHasiera.setToolTipText(I18n.t("mov.view.start.tooltip"));
        btnDataHasiera.addActionListener(e ->
                new DataAukeratzailea(SwingUtilities.getWindowAncestor(this), txtDataHasiera).setVisible(true));
        rowMain.add(btnDataHasiera);

        rowMain.add(sortuEtiketa(I18n.t("mov.view.end")));
        txtDataAmaiera = new JTextField(8);
        UiTema.estiloaEmanTestuEremuari(txtDataAmaiera, I18n.t("mov.view.date.ph"), false);
        txtDataAmaiera.setPreferredSize(new Dimension(105, 36));
        rowMain.add(txtDataAmaiera);
        JButton btnDataAmaiera = new JButton(UiTema.sortuIkonoa(UiTema.Ikonoa.EGUTEGIA, 14, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnDataAmaiera);
        btnDataAmaiera.setPreferredSize(new Dimension(36, 36));
        btnDataAmaiera.setToolTipText(I18n.t("mov.view.end.tooltip"));
        btnDataAmaiera.addActionListener(e ->
                new DataAukeratzailea(SwingUtilities.getWindowAncestor(this), txtDataAmaiera).setVisible(true));
        rowMain.add(btnDataAmaiera);

        btnBilatu = new JButton(I18n.t("app.search"), UiTema.sortuIkonoa(UiTema.Ikonoa.BILATU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnBilatu, UiTema.primaryActionBg(), Color.WHITE);
        btnBilatu.setIconTextGap(6);
        btnBilatu.setPreferredSize(new Dimension(108, 36));
        rowMain.add(btnBilatu);

        btnGarbituFiltroak = new JButton(I18n.t("app.clear"), UiTema.sortuIkonoa(UiTema.Ikonoa.GARBITU, 12, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnGarbituFiltroak);
        btnGarbituFiltroak.setIconTextGap(5);
        btnGarbituFiltroak.setPreferredSize(new Dimension(100, 36));
        rowMain.add(btnGarbituFiltroak);

        JPanel rowPresets = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        rowPresets.setOpaque(false);
        JLabel lblPreset = new JLabel(I18n.t("mov.view.presets"));
        lblPreset.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblPreset.setForeground(UiTema.textMuted());
        rowPresets.add(lblPreset);

        java.util.List<JButton> presetBotoiak = new ArrayList<>();
        JButton pToday = sortuPresetBotoia(I18n.t("mov.view.preset.today"), presetBotoiak, () -> ezarriDataPreset(LocalDate.now(), LocalDate.now()));
        JButton p7d = sortuPresetBotoia(I18n.t("mov.view.preset.7d"), presetBotoiak, () -> ezarriDataPreset(LocalDate.now().minusDays(7), LocalDate.now()));
        JButton pMonth = sortuPresetBotoia(I18n.t("mov.view.preset.month"), presetBotoiak, () -> ezarriDataPreset(LocalDate.now().withDayOfMonth(1), LocalDate.now()));
        JButton pAll = sortuPresetBotoia(I18n.t("mov.view.preset.all"), presetBotoiak, () -> ezarriDataPreset(null, null));
        UiTema.estiloaEmanTxipBotoiari(pAll, true);
        rowPresets.add(pToday);
        rowPresets.add(p7d);
        rowPresets.add(pMonth);
        rowPresets.add(pAll);

        panelFiltroak.add(rowMain, BorderLayout.NORTH);
        panelFiltroak.add(rowPresets, BorderLayout.SOUTH);

        panelZentroa.add(panelFiltroak, BorderLayout.NORTH);
        panelZentroa.add(sortuTaulaPanela(), BorderLayout.CENTER);

        add(panelZentroa, BorderLayout.CENTER);

        JPanel panelOina = new JPanel(new BorderLayout(12, 0));
        panelOina.setOpaque(false);

        btnAtzera = new JButton(I18n.t("app.back"), UiTema.sortuIkonoa(UiTema.Ikonoa.ITZULI, 15, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnAtzera);
        btnAtzera.setIconTextGap(8);
        btnAtzera.setPreferredSize(new Dimension(150, 38));
        panelOina.add(btnAtzera, BorderLayout.WEST);

        btnEsportatuExcel = new JButton(I18n.t("art.search.btn.excel"), UiTema.sortuIkonoa(UiTema.Ikonoa.EXCEL, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnEsportatuExcel, UiTema.EMERALD_DARK, Color.WHITE);
        btnEsportatuExcel.setIconTextGap(8);
        btnEsportatuExcel.setPreferredSize(new Dimension(220, 40));
        panelOina.add(btnEsportatuExcel, BorderLayout.EAST);

        add(panelOina, BorderLayout.SOUTH);
    }

    private JButton sortuPresetBotoia(String testua, java.util.List<JButton> taldea, Runnable ekintza) {
        JButton b = new JButton(testua);
        UiTema.estiloaEmanTxipBotoiari(b, false);
        taldea.add(b);
        b.addActionListener(e -> {
            for (JButton item : taldea) {
                UiTema.estiloaEmanTxipBotoiari(item, item == b);
            }
            ekintza.run();
        });
        return b;
    }

    private void ezarriDataPreset(LocalDate hasiera, LocalDate amaiera) {
        txtDataHasiera.setText(hasiera != null ? hasiera.toString() : "");
        txtDataAmaiera.setText(amaiera != null ? amaiera.toString() : "");
        if (onFiltroaAldatu != null) {
            onFiltroaAldatu.run();
        }
    }

    private JLabel sortuEtiketa(String testua) {
        JLabel l = new JLabel(testua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTema.textPrimary());
        return l;
    }

    private JPanel sortuTaulaPanela() {
        UiTema.TxartelPanela p = new UiTema.TxartelPanela(new BorderLayout(0, 10), 12);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));

        lblLaburpena = new JLabel(I18n.tf("mov.view.summary", 0, 0, 0));
        lblLaburpena.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblLaburpena.setForeground(UiTema.textMuted());
        p.add(lblLaburpena, BorderLayout.NORTH);

        String[] zutabeak = {
                I18n.t("col.mov.id"),
                I18n.t("col.article.id"),
                I18n.t("col.product"),
                I18n.t("col.description"),
                I18n.t("col.manager"),
                I18n.t("col.date"),
                I18n.t("col.qty"),
                I18n.t("col.type")
        };
        taulaEredua = new DefaultTableModel(zutabeak, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taulaMugimenduak = new JTable(taulaEredua);
        UiTema.estiloaEmanTaulari(taulaMugimenduak, -1, -1, 7);

        JScrollPane scrollPane = UiTema.sortuTaulaScroll(taulaMugimenduak, I18n.t("table.empty.movements"));

        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    public void kargatuDatuakTaulan(ArrayList<String> datuak) {
        taulaEredua.setRowCount(0);
        int sarrerak = 0;
        int irteerak = 0;
        if (datuak != null) {
            for (String lerroa : datuak) {
                String[] zatiak = lerroa.split(";;", -1);
                if (zatiak.length >= 8) {
                    taulaEredua.addRow(new Object[]{
                            zatiak[0], zatiak[1], zatiak[2], zatiak[3], zatiak[4], zatiak[5], zatiak[6], zatiak[7]
                    });
                    int kant = 0;
                    try {
                        kant = Integer.parseInt(zatiak[6].trim());
                    } catch (NumberFormatException ignored) {
                    }
                    String mota = zatiak[7].trim().toLowerCase(Locale.ROOT);
                    if ("sartu".equals(mota) || "sarrera".equals(mota) || "entrada".equals(mota)) {
                        sarrerak += kant;
                    } else if ("irten".equals(mota) || "irteera".equals(mota) || "salida".equals(mota)) {
                        irteerak += kant;
                    }
                }
            }
        }
        if (lblLaburpena != null) {
            lblLaburpena.setText(I18n.tf("mov.view.summary", taulaEredua.getRowCount(), sarrerak, irteerak));
        }
    }

    public void setOnFiltroaAldatu(Runnable onFiltroaAldatu) {
        this.onFiltroaAldatu = onFiltroaAldatu;
    }

    public JTable getTaulaMugimenduak() { return taulaMugimenduak; }
    public JTextField getTxtBilatu() { return txtBilatu; }
    public JTextField getTxtDataHasiera() { return txtDataHasiera; }
    public JTextField getTxtDataAmaiera() { return txtDataAmaiera; }
    public JComboBox<String> getCbMotaMugimendua() { return cbMotaMugimendua; }
    public JButton getBtnBilatu() { return btnBilatu; }
    public JButton getBtnGarbituFiltroak() { return btnGarbituFiltroak; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JButton getBtnEsportatuExcel() { return btnEsportatuExcel; }
    public JLabel getLblLaburpena() { return lblLaburpena; }
}
