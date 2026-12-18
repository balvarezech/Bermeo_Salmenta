package view;

import model.ArtikuluMota;
import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class ArtikuluaBilatuPanela extends JPanel {

    private JTable taulaArtikuluak;
    private DefaultTableModel taulaEredua;
    private JTextField txtBilatu, txtPrezioMin, txtPrezioMax;
    private JComboBox<String> cbMotaBilatu, cbStockEgoera;
    private JLabel lblLaburpena;
    private JButton btnBilatu, btnGarbituFiltroak, btnAtzera, btnEsportatuXML, btnEsportatuExcel;
    private JButton btnEditatuHautatua, btnMugimenduaHautatua, btnSalduHautatua;

    private boolean adminModua = false;
    private ArrayList<String> azkenDatuak = new ArrayList<>();

    public ArtikuluaBilatuPanela() {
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
        JLabel lblTitulo = new JLabel(I18n.t("art.search.title"));
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(UiTema.textHeading());
        panelTituluak.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(I18n.t("art.search.subtitle"));
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(UiTema.textMuted());
        panelTituluak.add(lblSubtitulo);
        panelGoiburua.add(panelTituluak, BorderLayout.WEST);

        add(panelGoiburua, BorderLayout.NORTH);

        JPanel panelZentroa = new JPanel(new BorderLayout(0, 14));
        panelZentroa.setOpaque(false);

        UiTema.TxartelPanela panelFiltroak = new UiTema.TxartelPanela(new UiTema.WrapLayout(FlowLayout.LEFT, 10, 6), 12);
        panelFiltroak.setBorder(new EmptyBorder(6, 10, 6, 10));

        txtBilatu = sortuTestuEremua(16);
        UiTema.estiloaEmanBilatzaileari(txtBilatu, I18n.t("art.search.ph"));
        txtBilatu.setPreferredSize(new Dimension(220, 36));
        panelFiltroak.add(txtBilatu);

        panelFiltroak.add(sortuEtiketa(I18n.t("art.search.type")));
        cbMotaBilatu = new JComboBox<>(ArtikuluMota.motaAukerak(true));
        UiTema.estiloaEmanComboari(cbMotaBilatu);
        cbMotaBilatu.setPreferredSize(new Dimension(125, 36));
        panelFiltroak.add(cbMotaBilatu);

        panelFiltroak.add(sortuEtiketa(I18n.t("art.search.stock")));
        cbStockEgoera = new JComboBox<>(new String[]{
                I18n.t("art.search.stock.all"),
                I18n.t("art.search.stock.ok"),
                I18n.t("art.search.stock.low"),
                I18n.t("art.search.stock.empty"),
                I18n.t("art.search.stock.reserved")
        });
        UiTema.estiloaEmanComboari(cbStockEgoera);
        cbStockEgoera.setPreferredSize(new Dimension(165, 36));
        cbStockEgoera.addActionListener(e -> aplikatuStockFiltroa());
        panelFiltroak.add(cbStockEgoera);

        panelFiltroak.add(sortuEtiketa(I18n.t("art.search.price")));
        txtPrezioMin = sortuTestuEremua(5);
        UiTema.estiloaEmanTestuEremuari(txtPrezioMin, I18n.t("art.search.price.min"), false);
        txtPrezioMin.setPreferredSize(new Dimension(68, 36));
        panelFiltroak.add(txtPrezioMin);

        panelFiltroak.add(new JLabel("-"));
        txtPrezioMax = sortuTestuEremua(5);
        UiTema.estiloaEmanTestuEremuari(txtPrezioMax, I18n.t("art.search.price.max"), false);
        txtPrezioMax.setPreferredSize(new Dimension(68, 36));
        panelFiltroak.add(txtPrezioMax);

        btnBilatu = new JButton(I18n.t("app.search"), UiTema.sortuIkonoa(UiTema.Ikonoa.BILATU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnBilatu, UiTema.primaryActionBg(), Color.WHITE);
        btnBilatu.setIconTextGap(6);
        btnBilatu.setPreferredSize(new Dimension(108, 36));
        panelFiltroak.add(btnBilatu);

        btnGarbituFiltroak = new JButton(I18n.t("app.clear"), UiTema.sortuIkonoa(UiTema.Ikonoa.GARBITU, 12, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnGarbituFiltroak);
        btnGarbituFiltroak.setIconTextGap(5);
        btnGarbituFiltroak.setPreferredSize(new Dimension(102, 36));
        panelFiltroak.add(btnGarbituFiltroak);

        panelZentroa.add(panelFiltroak, BorderLayout.NORTH);
        panelZentroa.add(sortuTaulaPanela(), BorderLayout.CENTER);

        add(panelZentroa, BorderLayout.CENTER);

        // Oina: Itzuli + Testuinguru-ekintzak + Esportazioak
        JPanel panelOina = new JPanel(new BorderLayout(12, 0));
        panelOina.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftActions.setOpaque(false);

        btnAtzera = new JButton(I18n.t("app.back"), UiTema.sortuIkonoa(UiTema.Ikonoa.ITZULI, 15, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnAtzera);
        btnAtzera.setIconTextGap(8);
        btnAtzera.setPreferredSize(new Dimension(150, 38));
        leftActions.add(btnAtzera);

        btnEditatuHautatua = new JButton(I18n.t("art.search.btn.edit"), UiTema.sortuIkonoa(UiTema.Ikonoa.EDITATU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnEditatuHautatua, UiTema.primaryActionBg(), Color.WHITE);
        btnEditatuHautatua.setIconTextGap(6);
        btnEditatuHautatua.setPreferredSize(new Dimension(125, 40));
        btnEditatuHautatua.setEnabled(false);

        btnMugimenduaHautatua = new JButton(I18n.t("art.search.btn.mov"), UiTema.sortuIkonoa(UiTema.Ikonoa.MUGIMENDU_BERRIA, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnMugimenduaHautatua, UiTema.SKY, Color.WHITE);
        btnMugimenduaHautatua.setIconTextGap(6);
        btnMugimenduaHautatua.setPreferredSize(new Dimension(185, 40));
        btnMugimenduaHautatua.setEnabled(false);

        btnSalduHautatua = new JButton(I18n.t("art.search.btn.sell"), UiTema.sortuIkonoa(UiTema.Ikonoa.SALMENTA, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnSalduHautatua, UiTema.EMERALD_DARK, Color.WHITE);
        btnSalduHautatua.setIconTextGap(6);
        btnSalduHautatua.setPreferredSize(new Dimension(140, 40));
        btnSalduHautatua.setEnabled(false);

        leftActions.add(btnEditatuHautatua);
        leftActions.add(btnMugimenduaHautatua);
        leftActions.add(btnSalduHautatua);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setOpaque(false);

        btnEsportatuExcel = new JButton(I18n.t("art.search.btn.excel"), UiTema.sortuIkonoa(UiTema.Ikonoa.EXCEL, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnEsportatuExcel, UiTema.EMERALD_DARK, Color.WHITE);
        btnEsportatuExcel.setIconTextGap(8);
        btnEsportatuExcel.setPreferredSize(new Dimension(220, 40));
        rightActions.add(btnEsportatuExcel);

        btnEsportatuXML = new JButton(I18n.t("art.search.btn.xml"), UiTema.sortuIkonoa(UiTema.Ikonoa.TXOSTENAK, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnEsportatuXML, UiTema.SKY, Color.WHITE);
        btnEsportatuXML.setIconTextGap(8);
        btnEsportatuXML.setPreferredSize(new Dimension(175, 40));
        rightActions.add(btnEsportatuXML);

        panelOina.add(leftActions, BorderLayout.WEST);
        panelOina.add(rightActions, BorderLayout.EAST);
        add(panelOina, BorderLayout.SOUTH);

        setAdminModua(false);
    }

    private JLabel sortuEtiketa(String testua) {
        JLabel l = new JLabel(testua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTema.textPrimary());
        return l;
    }

    private JTextField sortuTestuEremua(int zutabeak) {
        return new JTextField(zutabeak);
    }

    private JPanel sortuTaulaPanela() {
        UiTema.TxartelPanela p = new UiTema.TxartelPanela(new BorderLayout(0, 10), 12);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        lblLaburpena = new JLabel(I18n.tf("art.search.summary", 0, 0, 0));
        lblLaburpena.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblLaburpena.setForeground(UiTema.textMuted());
        top.add(lblLaburpena, BorderLayout.WEST);
        p.add(top, BorderLayout.NORTH);

        String[] zutabeak = {
                I18n.t("col.id"),
                I18n.t("col.name"),
                I18n.t("col.description"),
                I18n.t("col.price"),
                I18n.t("col.stock"),
                I18n.t("col.stmin"),
                I18n.t("col.reserved"),
                I18n.t("col.type")
        };
        taulaEredua = new DefaultTableModel(zutabeak, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taulaArtikuluak = new JTable(taulaEredua);
        UiTema.estiloaEmanTaulari(taulaArtikuluak, 4, 5, -1, -1, 6);
        taulaArtikuluak.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                eguneratuTestuinguruBotoiak();
            }
        });

        JScrollPane scrollPane = UiTema.sortuTaulaScroll(taulaArtikuluak, I18n.t("table.empty.articles"));

        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    public void setAdminModua(boolean adminModua) {
        this.adminModua = adminModua;
        if (btnEditatuHautatua != null) btnEditatuHautatua.setVisible(adminModua);
        if (btnMugimenduaHautatua != null) btnMugimenduaHautatua.setVisible(adminModua);
        if (btnSalduHautatua != null) btnSalduHautatua.setVisible(!adminModua);
        eguneratuTestuinguruBotoiak();
    }

    private void eguneratuTestuinguruBotoiak() {
        boolean badago = taulaArtikuluak != null && taulaArtikuluak.getSelectedRow() != -1;
        if (btnEditatuHautatua != null) btnEditatuHautatua.setEnabled(adminModua && badago);
        if (btnMugimenduaHautatua != null) btnMugimenduaHautatua.setEnabled(adminModua && badago);
        if (btnSalduHautatua != null) btnSalduHautatua.setEnabled(!adminModua && badago);
    }

    public void kargatuDatuakTaulan(ArrayList<String> datuak) {
        this.azkenDatuak = datuak != null ? new ArrayList<>(datuak) : new ArrayList<>();
        aplikatuStockFiltroa();
    }

    public void aplikatuStockFiltroa() {
        taulaEredua.setRowCount(0);
        int stockFiltroIdx = cbStockEgoera != null ? cbStockEgoera.getSelectedIndex() : 0;

        int baxuKop = 0;
        int erreserbatutaGuztira = 0;
        for (String lerroa : azkenDatuak) {
            String[] zatiak = lerroa.split(";;", -1);
            if (zatiak.length < 6) {
                continue;
            }
            String id = zatiak[0];
            String izena = zatiak[1];
            String deskribapena = zatiak[2];
            String prezioa = zatiak[3];
            String stockStr = zatiak[4];
            String stockMinStr = zatiak.length >= 7 ? zatiak[5] : "0";
            String mota = zatiak.length >= 7 ? zatiak[6] : zatiak[zatiak.length - 1];
            String erreserbatutaStr = zatiak.length >= 8 ? zatiak[7] : "0";

            int stock = parseIntSafe(stockStr, 0);
            int stockMin = parseIntSafe(stockMinStr, 0);
            int erreserbatuta = parseIntSafe(erreserbatutaStr, 0);

            if (stockFiltroIdx == 1 && stock <= stockMin) {
                continue;
            } else if (stockFiltroIdx == 2 && stock > stockMin) {
                continue;
            } else if (stockFiltroIdx == 3 && stock != 0) {
                continue;
            } else if (stockFiltroIdx == 4 && erreserbatuta <= 0) {
                continue;
            }

            if (stock <= stockMin) {
                baxuKop++;
            }
            erreserbatutaGuztira += erreserbatuta;
            taulaEredua.addRow(new Object[]{
                    id, izena, deskribapena, prezioa, stockStr, stockMinStr, erreserbatuta, ArtikuluMota.motaBistara(mota)
            });
        }

        if (lblLaburpena != null) {
            lblLaburpena.setText(I18n.tf("art.search.summary", taulaEredua.getRowCount(), baxuKop, erreserbatutaGuztira));
        }
        eguneratuTestuinguruBotoiak();
    }

    private int parseIntSafe(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    public String getHautatutakoArtikuluId() {
        if (taulaArtikuluak == null) return null;
        int viewRow = taulaArtikuluak.getSelectedRow();
        if (viewRow == -1) return null;
        int modelRow = taulaArtikuluak.convertRowIndexToModel(viewRow);
        Object val = taulaEredua.getValueAt(modelRow, 0);
        return val != null ? val.toString() : null;
    }

    public JTable getTaulaArtikuluak() { return taulaArtikuluak; }
    public JTextField getTxtBilatu() { return txtBilatu; }
    public JTextField getTxtPrezioMin() { return txtPrezioMin; }
    public JTextField getTxtPrezioMax() { return txtPrezioMax; }
    public JComboBox<String> getCbMotaBilatu() { return cbMotaBilatu; }
    public JComboBox<String> getCbStockEgoera() { return cbStockEgoera; }
    public JButton getBtnBilatu() { return btnBilatu; }
    public JButton getBtnGarbituFiltroak() { return btnGarbituFiltroak; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JButton getBtnEsportatuXML() { return btnEsportatuXML; }
    public JButton getBtnEsportatuExcel() { return btnEsportatuExcel; }
    public JButton getBtnEditatuHautatua() { return btnEditatuHautatua; }
    public JButton getBtnMugimenduaHautatua() { return btnMugimenduaHautatua; }
    public JButton getBtnSalduHautatua() { return btnSalduHautatua; }
}
