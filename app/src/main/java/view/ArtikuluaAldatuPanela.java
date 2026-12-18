package view;

import model.ArtikuluMota;
import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class ArtikuluaAldatuPanela extends JPanel {

    private JTable taulaArtikuluak;
    private DefaultTableModel taulaEredua;
    private JTextField txtId, txtIzena, txtDeskribapena, txtPrezioa, txtStock, txtStockMinimoa, txtBilatu;
    private JComboBox<String> cbMota;
    private JLabel lblKopurua, lblHautaketaEgoera, lblStockDoikuntzaInfo;
    private JButton btnArtikuluBerria, btnEguneratu, btnEzabatu, btnGarbitu, btnAtzera;
    private String jatorrizkoId = "";
    private int jatorrizkoStock = -1;

    public ArtikuluaAldatuPanela() {
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setLayout(new BorderLayout(18, 18));
        setBackground(UiTema.bgApp());
        setBorder(new EmptyBorder(22, 26, 20, 26));

        JPanel panelGoiburua = new JPanel(new BorderLayout(16, 0));
        panelGoiburua.setOpaque(false);

        JPanel panelTituluak = new JPanel(new GridLayout(2, 1));
        panelTituluak.setOpaque(false);
        JLabel lblTitulo = new JLabel(I18n.t("art.edit.title"));
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(UiTema.textHeading());
        panelTituluak.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(I18n.t("art.edit.subtitle"));
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(UiTema.textMuted());
        panelTituluak.add(lblSubtitulo);
        panelGoiburua.add(panelTituluak, BorderLayout.WEST);

        JPanel panelBilaketa = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        panelBilaketa.setOpaque(false);

        txtBilatu = new JTextField(18);
        UiTema.estiloaEmanBilatzaileari(txtBilatu, I18n.t("art.edit.search.ph"));
        txtBilatu.setPreferredSize(new Dimension(240, 36));
        panelBilaketa.add(txtBilatu);

        btnArtikuluBerria = new JButton(I18n.t("art.edit.btn.new"), UiTema.sortuIkonoa(UiTema.Ikonoa.GEHITU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnArtikuluBerria, UiTema.primaryActionBg(), Color.WHITE);
        btnArtikuluBerria.setIconTextGap(6);
        btnArtikuluBerria.setPreferredSize(new Dimension(156, 36));
        panelBilaketa.add(btnArtikuluBerria);

        panelGoiburua.add(panelBilaketa, BorderLayout.EAST);
        add(panelGoiburua, BorderLayout.NORTH);

        JSplitPane splitZentroa = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sortuTaulaPanela(), sortuInprimakiPanela());
        splitZentroa.setResizeWeight(0.68);
        splitZentroa.setDividerSize(10);
        splitZentroa.setBorder(null);
        splitZentroa.setOpaque(false);
        splitZentroa.setContinuousLayout(true);

        add(splitZentroa, BorderLayout.CENTER);

        JPanel panelOina = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelOina.setOpaque(false);

        btnAtzera = new JButton(I18n.t("app.back"), UiTema.sortuIkonoa(UiTema.Ikonoa.ITZULI, 15, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnAtzera);
        btnAtzera.setIconTextGap(8);
        btnAtzera.setPreferredSize(new Dimension(150, 38));
        panelOina.add(btnAtzera);

        add(panelOina, BorderLayout.SOUTH);
        ezarriHautaketaEgoera(null);
    }

    private JPanel sortuTaulaPanela() {
        UiTema.TxartelPanela p = new UiTema.TxartelPanela(new BorderLayout(0, 10), 12);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblKat = new JLabel(I18n.t("art.edit.list.title"));
        lblKat.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblKat.setForeground(UiTema.textPrimary());
        top.add(lblKat, BorderLayout.WEST);

        lblKopurua = UiTema.sortuTxapaEtiketa(I18n.tf("art.edit.count", 0), UiTema.surfaceMuted(), UiTema.textMuted());
        top.add(lblKopurua, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        String[] zutabeak = {
                I18n.t("col.id"),
                I18n.t("col.name"),
                I18n.t("col.description"),
                I18n.t("col.price"),
                I18n.t("col.stock"),
                I18n.t("col.stmin.short"),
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

        JScrollPane scrollPane = UiTema.sortuTaulaScroll(taulaArtikuluak, I18n.t("table.empty.articles"));

        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    private JPanel sortuInprimakiPanela() {
        UiTema.TxartelPanela outerCard = new UiTema.TxartelPanela(new BorderLayout(), 12);
        outerCard.setPreferredSize(new Dimension(390, 0));
        outerCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(UiTema.bgCard());

        JPanel headerRow = new JPanel(new BorderLayout(8, 0));
        headerRow.setOpaque(false);
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JLabel lblDatuak = new JLabel(I18n.t("art.edit.form.title"));
        lblDatuak.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblDatuak.setForeground(UiTema.textHeading());
        headerRow.add(lblDatuak, BorderLayout.WEST);

        lblHautaketaEgoera = UiTema.sortuTxapaEtiketa(I18n.t("art.edit.select.prompt"), UiTema.surfaceMuted(), UiTema.textMuted());
        headerRow.add(lblHautaketaEgoera, BorderLayout.EAST);
        p.add(headerRow);
        p.add(Box.createRigidArea(new Dimension(0, 12)));

        txtId = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtId, I18n.t("art.new.id.ph"), false);
        txtId.setFont(new Font("Segoe UI", Font.BOLD, 13));
        p.add(sortuEremua(I18n.t("art.edit.id.label"), txtId));

        txtIzena = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtIzena, I18n.t("col.name"), false);
        p.add(sortuEremua(I18n.t("col.name"), txtIzena));

        txtDeskribapena = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtDeskribapena, I18n.t("col.description"), false);
        p.add(sortuEremua(I18n.t("col.description"), txtDeskribapena));

        txtPrezioa = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtPrezioa, "0.00", false);
        p.add(sortuEremua(I18n.t("col.price"), txtPrezioa));

        JPanel panelStock = new JPanel(new GridLayout(1, 2, 10, 0));
        panelStock.setOpaque(false);
        panelStock.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelStock.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        txtStock = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtStock, "0", false);
        txtStock.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { eguneratuStockDoikuntzaEtiketa(); }
            public void removeUpdate(DocumentEvent e) { eguneratuStockDoikuntzaEtiketa(); }
            public void changedUpdate(DocumentEvent e) { eguneratuStockDoikuntzaEtiketa(); }
        });

        txtStockMinimoa = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtStockMinimoa, "5", false);
        panelStock.add(sortuEremua(I18n.t("art.edit.stock.label"), txtStock));
        panelStock.add(sortuEremua(I18n.t("art.edit.stmin.label"), txtStockMinimoa));
        p.add(panelStock);

        lblStockDoikuntzaInfo = new JLabel(" ");
        lblStockDoikuntzaInfo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblStockDoikuntzaInfo.setForeground(UiTema.textMuted());
        lblStockDoikuntzaInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblStockDoikuntzaInfo.setBorder(new EmptyBorder(0, 2, 8, 2));
        p.add(lblStockDoikuntzaInfo);

        cbMota = new JComboBox<>(ArtikuluMota.motaAukerak(false));
        UiTema.estiloaEmanComboari(cbMota);
        p.add(sortuEremua(I18n.t("col.type"), cbMota));

        p.add(Box.createRigidArea(new Dimension(0, 8)));

        JPanel pBotoiak = new JPanel(new GridLayout(3, 1, 0, 8));
        pBotoiak.setOpaque(false);
        pBotoiak.setAlignmentX(Component.LEFT_ALIGNMENT);
        pBotoiak.setMaximumSize(new Dimension(Integer.MAX_VALUE, 128));

        btnEguneratu = new JButton(I18n.t("art.edit.btn.update"), UiTema.sortuIkonoa(UiTema.Ikonoa.ONDO, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnEguneratu, UiTema.SKY, Color.WHITE);
        btnEguneratu.setIconTextGap(8);

        btnGarbitu = new JButton(I18n.t("art.edit.btn.clear"), UiTema.sortuIkonoa(UiTema.Ikonoa.GARBITU, 13, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnGarbitu);
        btnGarbitu.setIconTextGap(8);

        btnEzabatu = new JButton(I18n.t("art.edit.btn.delete"), UiTema.sortuIkonoa(UiTema.Ikonoa.KENDU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnEzabatu, UiTema.DANGER, Color.WHITE);
        btnEzabatu.setIconTextGap(8);

        pBotoiak.add(btnEguneratu);
        pBotoiak.add(btnGarbitu);
        pBotoiak.add(btnEzabatu);

        p.add(pBotoiak);

        JScrollPane formScroll = new JScrollPane(p);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(UiTema.bgCard());
        formScroll.getVerticalScrollBar().setUnitIncrement(14);
        outerCard.add(formScroll, BorderLayout.CENTER);
        return outerCard;
    }

    private JPanel sortuEremua(String titulua, JComponent campo) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        p.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel l = new JLabel(titulua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTema.textPrimary());
        p.add(l, BorderLayout.NORTH);

        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    private void eguneratuStockDoikuntzaEtiketa() {
        if (lblStockDoikuntzaInfo == null) return;
        if (jatorrizkoStock < 0 || jatorrizkoId.isEmpty()) {
            lblStockDoikuntzaInfo.setText(I18n.t("art.edit.trace.idle"));
            lblStockDoikuntzaInfo.setForeground(UiTema.textMuted());
            return;
        }
        String raw = txtStock.getText().trim();
        if (raw.isEmpty()) {
            lblStockDoikuntzaInfo.setText(I18n.t("art.edit.trace.idle"));
            lblStockDoikuntzaInfo.setForeground(UiTema.textMuted());
            return;
        }
        try {
            int berria = Integer.parseInt(raw);
            if (berria < 0) {
                lblStockDoikuntzaInfo.setText(I18n.t("art.edit.trace.invalid"));
                lblStockDoikuntzaInfo.setForeground(UiTema.dangerText());
                return;
            }
            int delta = berria - jatorrizkoStock;
            if (delta == 0) {
                lblStockDoikuntzaInfo.setText(I18n.t("art.edit.trace.idle"));
                lblStockDoikuntzaInfo.setForeground(UiTema.textMuted());
            } else if (delta > 0) {
                lblStockDoikuntzaInfo.setText(I18n.tf("art.edit.trace.in", delta));
                lblStockDoikuntzaInfo.setForeground(UiTema.emeraldText());
            } else {
                lblStockDoikuntzaInfo.setText(I18n.tf("art.edit.trace.out", Math.abs(delta)));
                lblStockDoikuntzaInfo.setForeground(UiTema.amberText());
            }
        } catch (NumberFormatException ignored) {
            lblStockDoikuntzaInfo.setText(I18n.t("art.edit.trace.idle"));
            lblStockDoikuntzaInfo.setForeground(UiTema.textMuted());
        }
    }

    public void ezarriHautaketaEgoera(String id) {
        boolean hautatuta = id != null && !id.trim().isEmpty();
        if (!hautatuta) {
            jatorrizkoStock = -1;
        }
        if (lblHautaketaEgoera != null) {
            if (hautatuta) {
                lblHautaketaEgoera.setText(I18n.tf("art.edit.editing", id.trim()));
                lblHautaketaEgoera.setBackground(UiTema.skySoft());
                lblHautaketaEgoera.setForeground(UiTema.skyText());
            } else {
                lblHautaketaEgoera.setText(I18n.t("art.edit.select.prompt"));
                lblHautaketaEgoera.setBackground(UiTema.surfaceMuted());
                lblHautaketaEgoera.setForeground(UiTema.textMuted());
            }
        }
        JComponent[] eremuak = {txtId, txtIzena, txtDeskribapena, txtPrezioa, txtStock, txtStockMinimoa, cbMota};
        for (JComponent c : eremuak) {
            if (c != null) c.setEnabled(hautatuta);
        }
        if (btnEguneratu != null) btnEguneratu.setEnabled(hautatuta);
        if (btnEzabatu != null) btnEzabatu.setEnabled(hautatuta);
        eguneratuStockDoikuntzaEtiketa();
    }

    public void ezarriMota(String mota) {
        if (mota == null || cbMota == null) return;
        String bistakoa = ArtikuluMota.motaBistara(mota);
        for (int i = 0; i < cbMota.getItemCount(); i++) {
            if (cbMota.getItemAt(i).equalsIgnoreCase(bistakoa)) {
                cbMota.setSelectedIndex(i);
                return;
            }
        }
        cbMota.setSelectedItem(ArtikuluMota.BESTELAKOAK.getBistakoIzena());
    }

    public boolean hautatuArtikuluaIdtik(String id) {
        if (id == null || id.trim().isEmpty()) return false;
        for (int i = 0; i < taulaEredua.getRowCount(); i++) {
            if (id.equalsIgnoreCase(String.valueOf(taulaEredua.getValueAt(i, 0)))) {
                int viewRow = taulaArtikuluak.convertRowIndexToView(i);
                if (viewRow >= 0) {
                    taulaArtikuluak.setRowSelectionInterval(viewRow, viewRow);
                    taulaArtikuluak.scrollRectToVisible(taulaArtikuluak.getCellRect(viewRow, 0, true));
                    return true;
                }
            }
        }
        return false;
    }

    public void kargatuDatuakTaulan(ArrayList<String> datuak) {
        taulaEredua.setRowCount(0);
        if (datuak != null) {
            for (String lerroa : datuak) {
                String[] zatiak = lerroa.split(";;", -1);
                if (zatiak.length >= 7) {
                    String erreserbatuta = (zatiak.length >= 8 && !zatiak[7].isEmpty()) ? zatiak[7] : "0";
                    taulaEredua.addRow(new Object[]{
                            zatiak[0], zatiak[1], zatiak[2], zatiak[3], zatiak[4], zatiak[5],
                            erreserbatuta, ArtikuluMota.motaBistara(zatiak[6])
                    });
                }
            }
        }
        if (lblKopurua != null) {
            lblKopurua.setText(I18n.tf("art.edit.count", taulaEredua.getRowCount()));
        }
    }

    public String getJatorrizkoId() { return jatorrizkoId; }
    public void setJatorrizkoId(String jatorrizkoId) { this.jatorrizkoId = jatorrizkoId != null ? jatorrizkoId : ""; }

    public int getJatorrizkoStock() { return jatorrizkoStock; }
    public void setJatorrizkoStock(int jatorrizkoStock) {
        this.jatorrizkoStock = jatorrizkoStock;
        eguneratuStockDoikuntzaEtiketa();
    }

    public JTable getTaulaArtikuluak() { return taulaArtikuluak; }
    public JTextField getTxtId() { return txtId; }
    public JTextField getTxtIzena() { return txtIzena; }
    public JTextField getTxtDeskribapena() { return txtDeskribapena; }
    public JTextField getTxtPrezioa() { return txtPrezioa; }
    public JTextField getTxtStock() { return txtStock; }
    public JTextField getTxtStockMinimoa() { return txtStockMinimoa; }
    public JTextField getTxtBilatu() { return txtBilatu; }
    public JComboBox<String> getCbMota() { return cbMota; }
    public JButton getBtnArtikuluBerria() { return btnArtikuluBerria; }
    public JButton getBtnEguneratu() { return btnEguneratu; }
    public JButton getBtnEzabatu() { return btnEzabatu; }
    public JButton getBtnGarbitu() { return btnGarbitu; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JLabel getLblKopurua() { return lblKopurua; }
    public JLabel getLblHautaketaEgoera() { return lblHautaketaEgoera; }
    public JLabel getLblStockDoikuntzaInfo() { return lblStockDoikuntzaInfo; }
}
