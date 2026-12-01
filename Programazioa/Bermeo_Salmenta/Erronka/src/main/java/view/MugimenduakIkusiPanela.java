package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class MugimenduakIkusiPanela extends JPanel {

    private final Color KOLORE_NAGUSIA = UiTema.NAVY;
    private final Color KOLORE_ZURIA = Color.WHITE;
    private final Color KOLORE_BORDEA = UiTema.BORDER_LIGHT;
    private final Color KOLORE_FONDOTXIKIA = UiTema.BG_APP;

    private JTable taulaMugimenduak;
    private DefaultTableModel taulaEredua;
    private JTextField txtBilatu, txtDataHasiera, txtDataAmaiera;
    private JComboBox<String> cbMotaMugimendua;
    private JButton btnBilatu, btnGarbituFiltroak, btnAtzera, btnEsportatuExcel;

    public MugimenduakIkusiPanela() {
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
        JLabel lblTitulo = new JLabel("STOCK MUGIMENDUAK");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(KOLORE_NAGUSIA);
        panelTituluak.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel("Bilaketa aurreratua erabiliz sarrera eta irteerak filtratu eta Excel-era esportatu.");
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

        panelFiltroak.add(sortuEtiketa("ID / Produktua:"));
        txtBilatu = sortuTestuEremua(12);
        panelFiltroak.add(txtBilatu);

        panelFiltroak.add(sortuEtiketa("Mota:"));
        cbMotaMugimendua = new JComboBox<>(new String[]{"Guztiak", "Sarrera", "Irteera"});
        cbMotaMugimendua.setPreferredSize(new Dimension(115, 32));
        panelFiltroak.add(cbMotaMugimendua);

        panelFiltroak.add(sortuEtiketa("Hasiera:"));
        txtDataHasiera = sortuTestuEremua(8);
        txtDataHasiera.setToolTipText("UUUU-HH-EE");
        panelFiltroak.add(txtDataHasiera);
        JButton btnDataHasiera = new JButton("...");
        btnDataHasiera.addActionListener(e -> new DataAukeratzailea((JFrame) SwingUtilities.getWindowAncestor(this), txtDataHasiera).setVisible(true));
        panelFiltroak.add(btnDataHasiera);

        panelFiltroak.add(sortuEtiketa("Amaiera:"));
        txtDataAmaiera = sortuTestuEremua(8);
        txtDataAmaiera.setToolTipText("UUUU-HH-EE");
        panelFiltroak.add(txtDataAmaiera);
        JButton btnDataAmaiera = new JButton("...");
        btnDataAmaiera.addActionListener(e -> new DataAukeratzailea((JFrame) SwingUtilities.getWindowAncestor(this), txtDataAmaiera).setVisible(true));
        panelFiltroak.add(btnDataAmaiera);

        btnBilatu = new JButton("BILATU");
        UiTema.estiloaEmanBotoiari(btnBilatu, KOLORE_NAGUSIA, Color.WHITE);
        btnBilatu.setPreferredSize(new Dimension(100, 32));
        panelFiltroak.add(btnBilatu);

        btnGarbituFiltroak = new JButton("GARBITU");
        UiTema.estiloaEmanBotoiari(btnGarbituFiltroak, new Color(100, 116, 139), Color.WHITE);
        btnGarbituFiltroak.setPreferredSize(new Dimension(100, 32));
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

        String[] zutabeak = {"ID Mugimendua", "ID Artikulua", "Produktua", "Deskribapena", "Kudeatzailea", "Data", "Kantitatea", "Mota"};
        taulaEredua = new DefaultTableModel(zutabeak, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taulaMugimenduak = new JTable(taulaEredua);
        UiTema.estiloaEmanTaulari(taulaMugimenduak, -1, -1, 7);

        JScrollPane scrollPane = new JScrollPane(taulaMugimenduak);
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
                if (zatiak.length >= 8) {
                    taulaEredua.addRow(new Object[]{
                            zatiak[0], zatiak[1], zatiak[2], zatiak[3], zatiak[4], zatiak[5], zatiak[6], zatiak[7]
                    });
                }
            }
        }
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
}
