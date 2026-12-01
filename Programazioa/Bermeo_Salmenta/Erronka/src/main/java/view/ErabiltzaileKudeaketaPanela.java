package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/**
 * Erabiltzaileen kudeaketarako panela.
 */
public class ErabiltzaileKudeaketaPanela extends JPanel {

    private final Color KOLORE_NAGUSIA = UiTema.NAVY;
    private final Color KOLORE_ZURIA = Color.WHITE;
    private final Color KOLORE_TESTUA = UiTema.TEXT_DARK;
    private final Color KOLORE_BORDEA = UiTema.BORDER_LIGHT;
    private final Color KOLORE_FONDOTXIKIA = UiTema.BG_APP;

    private JTable taulaErabiltzaileak;
    private DefaultTableModel taulaEredua;
    private JTextField txtId, txtIzena, txtAbizena, txtErabiltzailea, txtEmaila, txtBilatu;
    private JPasswordField txtPasahitza;
    private JComboBox<String> cbRola;
    private JButton btnGehitu, btnEguneratu, btnEzabatu, btnGarbitu, btnAtzera;

    public ErabiltzaileKudeaketaPanela() {
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setLayout(new BorderLayout(20, 20));
        setBackground(KOLORE_FONDOTXIKIA);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel panelGoiburua = new JPanel(new BorderLayout());
        panelGoiburua.setOpaque(false);

        JPanel panelTituluak = new JPanel(new GridLayout(2, 1));
        panelTituluak.setOpaque(false);
        JLabel lblTitulo = new JLabel("ERABILTZAILEEN KUDEAKETA");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(KOLORE_NAGUSIA);
        panelTituluak.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel("Sistemako erabiltzaileak sortu, editatu eta ezabatu.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubtitulo.setForeground(UiTema.TEXT_MUTED);
        panelTituluak.add(lblSubtitulo);
        panelGoiburua.add(panelTituluak, BorderLayout.WEST);

        JPanel panelBilaketa = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        panelBilaketa.setOpaque(false);
        JLabel lblBilatu = new JLabel("BILATU IZENETIK:");
        lblBilatu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBilatu.setForeground(KOLORE_TESTUA);

        txtBilatu = new JTextField(16);
        txtBilatu.setPreferredSize(new Dimension(210, 35));
        txtBilatu.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        panelBilaketa.add(lblBilatu);
        panelBilaketa.add(txtBilatu);
        panelGoiburua.add(panelBilaketa, BorderLayout.EAST);

        add(panelGoiburua, BorderLayout.NORTH);

        JPanel panelZentroa = new JPanel(new BorderLayout(25, 0));
        panelZentroa.setOpaque(false);
        panelZentroa.add(sortuTaulaPanela(), BorderLayout.CENTER);
        panelZentroa.add(sortuInprimakiPanela(), BorderLayout.EAST);

        add(panelZentroa, BorderLayout.CENTER);

        JPanel panelOina = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelOina.setOpaque(false);

        btnAtzera = new JButton("Itzuli");
        UiTema.estiloaEmanBotoiari(btnAtzera, new Color(71, 85, 105), Color.WHITE);
        btnAtzera.setPreferredSize(new Dimension(180, 40));
        panelOina.add(btnAtzera);

        add(panelOina, BorderLayout.SOUTH);
    }

    private JPanel sortuTaulaPanela() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(KOLORE_ZURIA);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        String[] zutabeak = {"ID", "Izena", "Abizena", "Erabiltzailea", "Rola", "Emaila"};
        taulaEredua = new DefaultTableModel(zutabeak, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taulaErabiltzaileak = new JTable(taulaEredua);
        UiTema.estiloaEmanTaulari(taulaErabiltzaileak, -1, -1, -1);

        JScrollPane scrollPane = new JScrollPane(taulaErabiltzaileak);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(KOLORE_ZURIA);

        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    private JPanel sortuInprimakiPanela() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(KOLORE_ZURIA);
        p.setPreferredSize(new Dimension(370, 0));
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1, true),
                new EmptyBorder(20, 22, 20, 22)
        ));

        JLabel lblDatuak = new JLabel("ERABILTZAILE DATUAK");
        lblDatuak.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblDatuak.setForeground(KOLORE_NAGUSIA);
        lblDatuak.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lblDatuak);
        p.add(Box.createRigidArea(new Dimension(0, 14)));

        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(241, 245, 249));
        p.add(sortuEremua("ID (Sistema)", txtId));

        p.add(sortuEremua("Izena", txtIzena = new JTextField()));
        p.add(sortuEremua("Abizena", txtAbizena = new JTextField()));
        p.add(sortuEremua("Erabiltzailea", txtErabiltzailea = new JTextField()));
        p.add(sortuEremua("Pasahitza", txtPasahitza = new JPasswordField()));
        p.add(sortuEremua("Emaila", txtEmaila = new JTextField()));

        cbRola = new JComboBox<>(new String[]{"administraria", "kudeatzailea", "salmenta_erabiltzailea"});
        p.add(sortuEremua("Rola", cbRola));

        p.add(Box.createVerticalGlue());

        JPanel pBotoiak = new JPanel(new GridLayout(0, 1, 0, 8));
        pBotoiak.setBackground(KOLORE_ZURIA);
        pBotoiak.setMaximumSize(new Dimension(Short.MAX_VALUE, 180));

        btnGehitu = new JButton("GEHITU BERRIA");
        UiTema.estiloaEmanBotoiari(btnGehitu, UiTema.EMERALD_DARK, Color.WHITE);

        btnEguneratu = new JButton("EGUNERATU");
        UiTema.estiloaEmanBotoiari(btnEguneratu, UiTema.SKY, Color.WHITE);
        btnEguneratu.setVisible(false);

        btnGarbitu = new JButton("GARBITU FORMULARIOA");
        UiTema.estiloaEmanBotoiari(btnGarbitu, new Color(100, 116, 139), Color.WHITE);

        btnEzabatu = new JButton("EZABATU HAUTATUTAKOA");
        UiTema.estiloaEmanBotoiari(btnEzabatu, UiTema.DANGER, Color.WHITE);

        pBotoiak.add(btnGehitu);
        pBotoiak.add(btnEguneratu);
        pBotoiak.add(btnGarbitu);
        pBotoiak.add(btnEzabatu);

        p.add(pBotoiak);

        return p;
    }

    private JPanel sortuEremua(String titulua, JComponent campo) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(KOLORE_ZURIA);
        p.setMaximumSize(new Dimension(Short.MAX_VALUE, 58));
        p.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel l = new JLabel(titulua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(KOLORE_TESTUA);
        p.add(l, BorderLayout.NORTH);

        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setForeground(Color.BLACK);

        if (campo instanceof JTextField) {
            ((JTextField) campo).setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(KOLORE_BORDEA, 1),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)
            ));
        }

        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    public void kargatuDatuakTaulan(ArrayList<String> datuak) {
        taulaEredua.setRowCount(0);
        if (datuak != null) {
            for (String lerroa : datuak) {
                String[] zatiak = lerroa.split(";;", -1);
                if (zatiak.length >= 6) {
                    taulaEredua.addRow(new Object[]{zatiak[0], zatiak[1], zatiak[2], zatiak[3], zatiak[4], zatiak[5]});
                }
            }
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
}
