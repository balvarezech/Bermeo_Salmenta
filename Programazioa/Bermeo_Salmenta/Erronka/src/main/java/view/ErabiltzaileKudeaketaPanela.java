package view;

import com.formdev.flatlaf.FlatClientProperties;
import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Erabiltzaileen kudeaketarako panela.
 */
public class ErabiltzaileKudeaketaPanela extends JPanel {

    private JTable taulaErabiltzaileak;
    private DefaultTableModel taulaEredua;
    private JTextField txtId, txtIzena, txtAbizena, txtErabiltzailea, txtEmaila, txtBilatu;
    private JPasswordField txtPasahitza;
    private JComboBox<String> cbRola;
    private JLabel lblKopurua, lblModua;
    private JButton btnGehitu, btnEguneratu, btnEzabatu, btnGarbitu, btnAtzera;

    public ErabiltzaileKudeaketaPanela() {
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setLayout(new BorderLayout(18, 18));
        setBackground(UiTema.bgApp());
        setBorder(new EmptyBorder(22, 26, 20, 26));

        JPanel panelGoiburua = new JPanel(new BorderLayout());
        panelGoiburua.setOpaque(false);

        JPanel panelTituluak = new JPanel(new GridLayout(2, 1));
        panelTituluak.setOpaque(false);
        JLabel lblTitulo = new JLabel(I18n.t("users.title"));
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(UiTema.textHeading());
        panelTituluak.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(I18n.t("users.subtitle"));
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(UiTema.textMuted());
        panelTituluak.add(lblSubtitulo);
        panelGoiburua.add(panelTituluak, BorderLayout.WEST);

        JPanel panelBilaketa = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        panelBilaketa.setOpaque(false);
        txtBilatu = new JTextField(18);
        UiTema.estiloaEmanBilatzaileari(txtBilatu, I18n.t("users.search.ph"));
        txtBilatu.setPreferredSize(new Dimension(265, 36));
        panelBilaketa.add(txtBilatu);
        panelGoiburua.add(panelBilaketa, BorderLayout.EAST);

        add(panelGoiburua, BorderLayout.NORTH);

        JPanel panelZentroa = new JPanel(new BorderLayout(20, 0));
        panelZentroa.setOpaque(false);
        panelZentroa.add(sortuTaulaPanela(), BorderLayout.CENTER);
        panelZentroa.add(sortuInprimakiPanela(), BorderLayout.EAST);

        add(panelZentroa, BorderLayout.CENTER);

        JPanel panelOina = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelOina.setOpaque(false);

        btnAtzera = new JButton(I18n.t("app.back"), UiTema.sortuIkonoa(UiTema.Ikonoa.ITZULI, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnAtzera, UiTema.BTN_SECONDARY, Color.WHITE);
        btnAtzera.setIconTextGap(8);
        btnAtzera.setPreferredSize(new Dimension(160, 40));
        panelOina.add(btnAtzera);

        add(panelOina, BorderLayout.SOUTH);
        ezarriEditModua(false, null);
    }

    private JPanel sortuTaulaPanela() {
        UiTema.TxartelPanela p = new UiTema.TxartelPanela(new BorderLayout(0, 10), 12);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblZerrenda = new JLabel(I18n.t("users.list.title"));
        lblZerrenda.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblZerrenda.setForeground(UiTema.textPrimary());
        top.add(lblZerrenda, BorderLayout.WEST);

        lblKopurua = UiTema.sortuTxapaEtiketa(I18n.tf("users.count", 0), UiTema.surfaceMuted(), UiTema.textMuted());
        top.add(lblKopurua, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        String[] zutabeak = {
                I18n.t("col.id"),
                I18n.t("col.name"),
                I18n.t("col.surname"),
                I18n.t("col.username"),
                I18n.t("col.role"),
                I18n.t("col.email")
        };
        taulaEredua = new DefaultTableModel(zutabeak, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taulaErabiltzaileak = new JTable(taulaEredua);
        UiTema.estiloaEmanTaulari(taulaErabiltzaileak, -1, -1, -1);

        JScrollPane scrollPane = new JScrollPane(taulaErabiltzaileak);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTema.borderLight()));
        scrollPane.getViewport().setBackground(UiTema.bgCard());

        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    private JPanel sortuInprimakiPanela() {
        UiTema.TxartelPanela outerCard = new UiTema.TxartelPanela(new BorderLayout(), 12);
        outerCard.setPreferredSize(new Dimension(385, 0));
        outerCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(UiTema.bgCard());

        JLabel lblDatuak = new JLabel(I18n.t("users.form.title"));
        lblDatuak.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblDatuak.setForeground(UiTema.textHeading());
        lblDatuak.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lblDatuak);
        p.add(Box.createRigidArea(new Dimension(0, 8)));

        lblModua = UiTema.sortuTxapaEtiketa(I18n.t("users.mode.create"), UiTema.emeraldSoft(), UiTema.emeraldText());
        lblModua.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblModua.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        p.add(lblModua);
        p.add(Box.createRigidArea(new Dimension(0, 12)));

        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setFocusable(false);
        UiTema.estiloaEmanTestuEremuari(txtId, I18n.t("users.id.auto"), false);
        txtId.setBackground(UiTema.bgReadOnlyField());
        p.add(sortuEremua(I18n.t("users.id.system"), txtId));

        txtIzena = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtIzena, I18n.t("users.field.name.ph"), false);
        p.add(sortuEremua(I18n.t("users.field.name"), txtIzena));

        txtAbizena = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtAbizena, I18n.t("users.field.surname.ph"), false);
        p.add(sortuEremua(I18n.t("users.field.surname"), txtAbizena));

        txtErabiltzailea = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtErabiltzailea, I18n.t("users.field.username.ph"), false);
        p.add(sortuEremua(I18n.t("users.field.username"), txtErabiltzailea));

        txtPasahitza = new JPasswordField();
        UiTema.estiloaEmanPasahitzari(txtPasahitza, I18n.t("users.field.password.req"));
        p.add(sortuEremua(I18n.t("users.field.password"), txtPasahitza));

        txtEmaila = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtEmaila, I18n.t("users.field.email.ph"), false);
        p.add(sortuEremua(I18n.t("users.field.email"), txtEmaila));

        cbRola = new JComboBox<>(new String[]{
                I18n.t("role.administraria"),
                I18n.t("role.kudeatzailea"),
                I18n.t("role.saltzailea")
        });
        UiTema.estiloaEmanComboari(cbRola);
        p.add(sortuEremua(I18n.t("users.field.role"), cbRola));

        p.add(Box.createRigidArea(new Dimension(0, 8)));

        JPanel pBotoiak = new JPanel(new GridLayout(0, 1, 0, 8));
        pBotoiak.setOpaque(false);
        pBotoiak.setAlignmentX(Component.LEFT_ALIGNMENT);
        pBotoiak.setMaximumSize(new Dimension(Integer.MAX_VALUE, 134));

        btnGehitu = new JButton(I18n.t("users.btn.add"), UiTema.sortuIkonoa(UiTema.Ikonoa.GEHITU, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnGehitu, UiTema.EMERALD_DARK, Color.WHITE);
        btnGehitu.setIconTextGap(8);

        btnEguneratu = new JButton(I18n.t("users.btn.update"), UiTema.sortuIkonoa(UiTema.Ikonoa.ONDO, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnEguneratu, UiTema.SKY, Color.WHITE);
        btnEguneratu.setIconTextGap(8);
        btnEguneratu.setVisible(false);

        btnGarbitu = new JButton(I18n.t("users.btn.clear"), UiTema.sortuIkonoa(UiTema.Ikonoa.GARBITU, 13, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnGarbitu);
        btnGarbitu.setIconTextGap(8);

        btnEzabatu = new JButton(I18n.t("users.btn.delete"), UiTema.sortuIkonoa(UiTema.Ikonoa.KENDU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnEzabatu, UiTema.DANGER, Color.WHITE);
        btnEzabatu.setIconTextGap(8);

        pBotoiak.add(btnGehitu);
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
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        p.setBorder(new EmptyBorder(0, 0, 6, 0));

        JLabel l = new JLabel(titulua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTema.textPrimary());
        p.add(l, BorderLayout.NORTH);

        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    public void ezarriEditModua(boolean editatzen, String deskribapena) {
        if (editatzen) {
            String text = (deskribapena != null && !deskribapena.isEmpty())
                    ? I18n.tf("users.mode.edit", deskribapena)
                    : I18n.tf("users.mode.edit", "");
            lblModua.setText(text);
            lblModua.setBackground(UiTema.skySoft());
            lblModua.setForeground(UiTema.skyText());
            btnGehitu.setVisible(false);
            btnEguneratu.setVisible(true);
            btnEzabatu.setEnabled(true);
            txtPasahitza.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, I18n.t("users.field.password.keep"));
        } else {
            lblModua.setText(I18n.t("users.mode.create"));
            lblModua.setBackground(UiTema.emeraldSoft());
            lblModua.setForeground(UiTema.emeraldText());
            btnGehitu.setVisible(true);
            btnEguneratu.setVisible(false);
            btnEzabatu.setEnabled(false);
            txtPasahitza.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, I18n.t("users.field.password.req"));
        }
    }

    public static String rolaBistara(String dbRola) {
        if (dbRola == null) return I18n.t("role.saltzailea");
        String r = rolaDatuBasera(dbRola);
        if ("administraria".equals(r)) return I18n.t("role.administraria");
        if ("kudeatzailea".equals(r)) return I18n.t("role.kudeatzailea");
        if ("salmenta_erabiltzailea".equals(r)) return I18n.t("role.saltzailea");
        return dbRola.trim();
    }

    public static String rolaDatuBasera(String uiRola) {
        if (uiRola == null) return "salmenta_erabiltzailea";
        String r = uiRola.trim().toLowerCase(Locale.ROOT);
        if ("administraria".equals(r) || r.startsWith("administrador")) return "administraria";
        if ("kudeatzailea".equals(r) || r.startsWith("gestor")) return "kudeatzailea";
        if ("saltzailea".equals(r) || "salmenta_erabiltzailea".equals(r) || r.startsWith("vendedor")) {
            return "salmenta_erabiltzailea";
        }
        return r;
    }

    public String getHautatutakoRolaDb() {
        Object sel = cbRola.getSelectedItem();
        return rolaDatuBasera(sel != null ? sel.toString() : null);
    }

    public void ezarriRolaDb(String dbRola) {
        String bistakoa = rolaBistara(dbRola);
        cbRola.setSelectedItem(bistakoa);
    }

    public void kargatuDatuakTaulan(ArrayList<String> datuak) {
        taulaEredua.setRowCount(0);
        if (datuak != null) {
            for (String lerroa : datuak) {
                String[] zatiak = lerroa.split(";;", -1);
                if (zatiak.length >= 6) {
                    taulaEredua.addRow(new Object[]{
                            zatiak[0], zatiak[1], zatiak[2], zatiak[3], rolaBistara(zatiak[4]), zatiak[5]
                    });
                }
            }
        }
        if (lblKopurua != null) {
            lblKopurua.setText(I18n.tf("users.count", taulaEredua.getRowCount()));
        }
    }

    public JTable getTaulaErabiltzaileak() { return taulaErabiltzaileak; }
    public JTextField getTxtId() { return txtId; }
    public JTextField getTxtIzena() { return txtIzena; }
    public JTextField getTxtAbizena() { return txtAbizena; }
    public JTextField getTxtErabiltzailea() { return txtErabiltzailea; }
    public JPasswordField getTxtPasahitza() { return txtPasahitza; }
    public JTextField getTxtEmaila() { return txtEmaila; }
    public JTextField getTxtBilatu() { return txtBilatu; }
    public JComboBox<String> getCbRola() { return cbRola; }
    public JButton getBtnGehitu() { return btnGehitu; }
    public JButton getBtnEguneratu() { return btnEguneratu; }
    public JButton getBtnEzabatu() { return btnEzabatu; }
    public JButton getBtnGarbitu() { return btnGarbitu; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JLabel getLblModua() { return lblModua; }
}
