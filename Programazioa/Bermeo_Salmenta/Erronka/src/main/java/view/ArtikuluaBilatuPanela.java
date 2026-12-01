package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class ArtikuluaBilatuPanela extends JPanel {

    private final Color KOLORE_NAGUSIA = UiTema.NAVY;
    private final Color KOLORE_ZURIA = Color.WHITE;
    private final Color KOLORE_BORDEA = UiTema.BORDER_LIGHT;
    private final Color KOLORE_FONDOTXIKIA = UiTema.BG_APP;

    private JTable taulaArtikuluak;
    private DefaultTableModel taulaEredua;
    private JTextField txtBilatu, txtPrezioMin, txtPrezioMax;
    private JComboBox<String> cbMotaBilatu;
    private JButton btnBilatu, btnGarbituFiltroak, btnAtzera, btnEsportatuXML, btnEsportatuExcel;

    public ArtikuluaBilatuPanela() {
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
        JLabel lblTitulo = new JLabel("ARTIKULUAK BILATU");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(KOLORE_NAGUSIA);
        panelTituluak.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel("Bilaketa aurreratua erabiliz produktuak filtratu eta esportatu.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubtitulo.setForeground(UiTema.TEXT_MUTED);
        panelTituluak.add(lblSubtitulo);
        panelGoiburua.add(panelTituluak, BorderLayout.WEST);

        add(panelGoiburua, BorderLayout.NORTH);

        JPanel panelZentroa = new JPanel(new BorderLayout(0, 15));
        panelZentroa.setOpaque(false);

        JPanel panelFiltroak = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        panelFiltroak.setBackground(KOLORE_ZURIA);
        panelFiltroak.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));

        panelFiltroak.add(sortuEtiketa("Izena / ID / Deskr.:"));
        txtBilatu = sortuTestuEremua(13);
        panelFiltroak.add(txtBilatu);

        panelFiltroak.add(sortuEtiketa("Mota:"));
        cbMotaBilatu = new JComboBox<>(new String[]{"Guztiak", "Liburua", "CD", "Sarrera", "Kontserba", "Arropa", "Ticket", "Bestelakoak"});
        cbMotaBilatu.setPreferredSize(new Dimension(130, 32));
        panelFiltroak.add(cbMotaBilatu);

        panelFiltroak.add(sortuEtiketa("Prezio Min (€):"));
        txtPrezioMin = sortuTestuEremua(5);
        panelFiltroak.add(txtPrezioMin);

        panelFiltroak.add(sortuEtiketa("Max (€):"));
        txtPrezioMax = sortuTestuEremua(5);
        panelFiltroak.add(txtPrezioMax);

        btnBilatu = new JButton("BILATU");
        UiTema.estiloaEmanBotoiari(btnBilatu, KOLORE_NAGUSIA, Color.WHITE);
        btnBilatu.setPreferredSize(new Dimension(105, 32));
        panelFiltroak.add(btnBilatu);

        btnGarbituFiltroak = new JButton("GARBITU");
        UiTema.estiloaEmanBotoiari(btnGarbituFiltroak, new Color(100, 116, 139), Color.WHITE);
        btnGarbituFiltroak.setPreferredSize(new Dimension(105, 32));
        panelFiltroak.add(btnGarbituFiltroak);

        panelZentroa.add(panelFiltroak, BorderLayout.NORTH);
        panelZentroa.add(sortuTaulaPanela(), BorderLayout.CENTER);

        add(panelZentroa, BorderLayout.CENTER);

        JPanel panelOina = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panelOina.setOpaque(false);

        btnAtzera = new JButton("Itzuli");
        UiTema.estiloaEmanBotoiari(btnAtzera, new Color(71, 85, 105), Color.WHITE);
        btnAtzera.setPreferredSize(new Dimension(180, 40));
        panelOina.add(btnAtzera);

        btnEsportatuExcel = new JButton("ESPORTATU EXCEL (.xlsx)");
        UiTema.estiloaEmanBotoiari(btnEsportatuExcel, UiTema.EMERALD_DARK, Color.WHITE);
        btnEsportatuExcel.setPreferredSize(new Dimension(210, 40));
        panelOina.add(btnEsportatuExcel);

        btnEsportatuXML = new JButton("ESPORTATU XML");
        UiTema.estiloaEmanBotoiari(btnEsportatuXML, UiTema.SKY, Color.WHITE);
        btnEsportatuXML.setPreferredSize(new Dimension(170, 40));
        panelOina.add(btnEsportatuXML);

        add(panelOina, BorderLayout.SOUTH);
    }

    private JLabel sortuEtiketa(String testua) {
        JLabel l = new JLabel(testua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(UiTema.TEXT_DARK);
        return l;
    }

    private JTextField sortuTestuEremua(int zutabeak) {
        JTextField t = new JTextField(zutabeak);
        t.setPreferredSize(new Dimension(t.getPreferredSize().width, 32));
        t.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));
        return t;
    }

    private JPanel sortuTaulaPanela() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(KOLORE_ZURIA);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        String[] zutabeak = {"ID", "Izena", "Deskribapena", "Prezioa (€)", "Stock", "Mota"};
        taulaEredua = new DefaultTableModel(zutabeak, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taulaArtikuluak = new JTable(taulaEredua);
        UiTema.estiloaEmanTaulari(taulaArtikuluak, 4, -1, -1);

        JScrollPane scrollPane = new JScrollPane(taulaArtikuluak);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(KOLORE_ZURIA);

        p.add(scrollPane, BorderLayout.CENTER);
        return p;
    }

    public void kargatuDatuakTaulan(ArrayList<String> datuak) {
        taulaEredua.setRowCount(0);
        if (datuak != null) {
            for (String lerroa : datuak) {
                String[] zatiak = lerroa.split(";;", -1);
                if (zatiak.length >= 6) {
                    taulaEredua.addRow(new Object[]{
                            zatiak[0], zatiak[1], zatiak[2], zatiak[3], zatiak[4], zatiak[zatiak.length - 1]
                    });
                }
            }
        }
    }

    public JTable getTaulaArtikuluak() { return taulaArtikuluak; }
    public JTextField getTxtBilatu() { return txtBilatu; }
    public JTextField getTxtPrezioMin() { return txtPrezioMin; }
    public JTextField getTxtPrezioMax() { return txtPrezioMax; }
    public JComboBox<String> getCbMotaBilatu() { return cbMotaBilatu; }
    public JButton getBtnBilatu() { return btnBilatu; }
    public JButton getBtnGarbituFiltroak() { return btnGarbituFiltroak; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JButton getBtnEsportatuXML() { return btnEsportatuXML; }
    public JButton getBtnEsportatuExcel() { return btnEsportatuExcel; }
}
