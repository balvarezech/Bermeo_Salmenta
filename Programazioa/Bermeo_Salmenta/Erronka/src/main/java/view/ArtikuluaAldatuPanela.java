package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class ArtikuluaAldatuPanela extends JPanel {

    private final Color KOLORE_NAGUSIA = UiTema.NAVY;
    private final Color KOLORE_ZURIA = Color.WHITE;
    private final Color KOLORE_TESTUA = UiTema.TEXT_DARK;
    private final Color KOLORE_BORDEA = UiTema.BORDER_LIGHT;
    private final Color KOLORE_FONDOTXIKIA = UiTema.BG_APP;

    private JTable taulaArtikuluak;
    private DefaultTableModel taulaEredua;
    private JTextField txtId, txtIzena, txtDeskribapena, txtPrezioa, txtStock, txtStockMinimoa, txtBilatu;
    private JComboBox<String> cbMota;
    private JButton btnEguneratu, btnEzabatu, btnGarbitu, btnAtzera;
    private String jatorrizkoId = "";

    public ArtikuluaAldatuPanela() {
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
        JLabel lblTitulo = new JLabel("ARTIKULUEN ALDAKETA");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(KOLORE_NAGUSIA);
        panelTituluak.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel("Artikuluen ID-a, deskribapena, prezioa eta stock-a editatu edo ezabatu.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubtitulo.setForeground(UiTema.TEXT_MUTED);
        panelTituluak.add(lblSubtitulo);
        panelGoiburua.add(panelTituluak, BorderLayout.WEST);

        JPanel panelBilaketa = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        panelBilaketa.setOpaque(false);
        JLabel lblBilatu = new JLabel("BILATU IZENETIK / ID:");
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

        String[] zutabeak = {"ID", "Izena", "Deskribapena", "Prezioa (€)", "Stock", "St.Min", "Mota"};
        taulaEredua = new DefaultTableModel(zutabeak, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taulaArtikuluak = new JTable(taulaEredua);
        UiTema.estiloaEmanTaulari(taulaArtikuluak, 4, 5, -1);

        JScrollPane scrollPane = new JScrollPane(taulaArtikuluak);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(KOLORE_ZURIA);

        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    private JPanel sortuInprimakiPanela() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(KOLORE_ZURIA);
        p.setPreferredSize(new Dimension(380, 0));
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1, true),
                new EmptyBorder(20, 22, 20, 22)
        ));

        JLabel lblDatuak = new JLabel("ARTIKULU DATUAK");
        lblDatuak.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblDatuak.setForeground(KOLORE_NAGUSIA);
        lblDatuak.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lblDatuak);
        p.add(Box.createRigidArea(new Dimension(0, 14)));

        txtId = new JTextField();
        txtId.setEditable(true);
        txtId.setFont(new Font("Segoe UI", Font.BOLD, 13));
        p.add(sortuEremua("ID (Editagarria, adib. LI-001)", txtId));

        p.add(sortuEremua("Izena", txtIzena = new JTextField()));
        p.add(sortuEremua("Deskribapena", txtDeskribapena = new JTextField()));
        p.add(sortuEremua("Prezioa (€)", txtPrezioa = new JTextField()));

        JPanel panelStock = new JPanel(new GridLayout(1, 2, 10, 0));
        panelStock.setBackground(KOLORE_ZURIA);
        panelStock.setMaximumSize(new Dimension(Short.MAX_VALUE, 60));
        panelStock.add(sortuEremua("Stock-a", txtStock = new JTextField()));
        panelStock.add(sortuEremua("St. Minimoa", txtStockMinimoa = new JTextField()));
        p.add(panelStock);

        cbMota = new JComboBox<>(new String[]{"liburua", "cd", "sarrera", "kontserba", "arropa", "ticket", "bestelakoak"});
        p.add(sortuEremua("Mota", cbMota));

        p.add(Box.createVerticalGlue());

        JPanel pBotoiak = new JPanel(new GridLayout(3, 1, 0, 10));
        pBotoiak.setBackground(KOLORE_ZURIA);
        pBotoiak.setMaximumSize(new Dimension(Short.MAX_VALUE, 142));

        btnEguneratu = new JButton("EGUNERATU ARTIKULUA");
        UiTema.estiloaEmanBotoiari(btnEguneratu, UiTema.SKY, Color.WHITE);

        btnGarbitu = new JButton("GARBITU FORMULARIOA");
        UiTema.estiloaEmanBotoiari(btnGarbitu, new Color(100, 116, 139), Color.WHITE);

        btnEzabatu = new JButton("EZABATU HAUTATUTAKOA");
        UiTema.estiloaEmanBotoiari(btnEzabatu, UiTema.DANGER, Color.WHITE);

        pBotoiak.add(btnEguneratu);
        pBotoiak.add(btnGarbitu);
        pBotoiak.add(btnEzabatu);

        p.add(pBotoiak);

        return p;
    }

    private JPanel sortuEremua(String titulua, JComponent campo) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(KOLORE_ZURIA);
        p.setMaximumSize(new Dimension(Short.MAX_VALUE, 60));
        p.setBorder(new EmptyBorder(0, 0, 10, 0));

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
        } else if (campo instanceof JComboBox) {
            campo.setBackground(KOLORE_ZURIA);
        }

        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    public void kargatuDatuakTaulan(ArrayList<String> datuak) {
        taulaEredua.setRowCount(0);
        if (datuak != null) {
            for (String lerroa : datuak) {
                String[] zatiak = lerroa.split(";;", -1);
                if (zatiak.length >= 7) {
                    taulaEredua.addRow(new Object[]{
                            zatiak[0], zatiak[1], zatiak[2], zatiak[3], zatiak[4], zatiak[5], zatiak[6]
                    });
                }
            }
        }
    }

    public String getJatorrizkoId() { return jatorrizkoId; }
    public void setJatorrizkoId(String jatorrizkoId) { this.jatorrizkoId = jatorrizkoId != null ? jatorrizkoId : ""; }

    public JTable getTaulaArtikuluak() { return taulaArtikuluak; }
    public JTextField getTxtId() { return txtId; }
    public JTextField getTxtIzena() { return txtIzena; }
    public JTextField getTxtDeskribapena() { return txtDeskribapena; }
    public JTextField getTxtPrezioa() { return txtPrezioa; }
    public JTextField getTxtStock() { return txtStock; }
    public JTextField getTxtStockMinimoa() { return txtStockMinimoa; }
    public JTextField getTxtBilatu() { return txtBilatu; }
    public JComboBox<String> getCbMota() { return cbMota; }
    public JButton getBtnEguneratu() { return btnEguneratu; }
    public JButton getBtnEzabatu() { return btnEzabatu; }
    public JButton getBtnGarbitu() { return btnGarbitu; }
    public JButton getBtnAtzera() { return btnAtzera; }
}
