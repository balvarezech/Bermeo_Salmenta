package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class InprimatuPanela extends JPanel {

    private final Color KOLORE_NAGUSIA = UiTema.SLATE_DARK;
    private final Color KOLORE_BORDEA = UiTema.BORDER_LIGHT;
    private final Color KOLORE_ZURIA = Color.WHITE;

    private JTabbedPane tabbedPane;

    // Salmentak
    private JTextField txtSalmentakHasiera, txtSalmentakAmaiera;
    private JButton btnInprimatuSalmentak;
    private JButton btnEsportatuExcelSalmentak;

    // Sarrera/Irteerak
    private JComboBox<String> cbMugimenduArtikulua;
    private JComboBox<String> cbMugimenduMota;
    private JComboBox<String> cbMugimenduKudeatzailea;
    private JTextField txtMugimenduHasiera, txtMugimenduAmaiera;
    private JButton btnInprimatuMugimenduak;
    private JButton btnEsportatuExcelMugimenduak;

    // Artikuluak
    private JButton btnInprimatuArtikuluak;
    private JButton btnEsportatuExcelArtikuluak;

    private JButton btnAtzera;

    public InprimatuPanela() {
        setLayout(new BorderLayout(0, 15));
        setBackground(UiTema.BG_APP);
        setBorder(new EmptyBorder(25, 35, 25, 35));

        JPanel panelGoiburua = new JPanel(new BorderLayout());
        panelGoiburua.setOpaque(false);

        JLabel lblTitulo = new JLabel("TXOSTENAK ETA ESPORTAZIOA");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(KOLORE_NAGUSIA);

        JLabel lblSubtitulo = new JLabel("Sortu txostenak PDF eta Excel (.xlsx) formatuan, salmenten eta artikuluen xehetasun osoekin.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubtitulo.setForeground(UiTema.TEXT_MUTED);

        JPanel panelTituluak = new JPanel();
        panelTituluak.setLayout(new BoxLayout(panelTituluak, BoxLayout.Y_AXIS));
        panelTituluak.setOpaque(false);
        panelTituluak.add(lblTitulo);
        panelTituluak.add(lblSubtitulo);

        panelGoiburua.add(panelTituluak, BorderLayout.WEST);
        add(panelGoiburua, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(KOLORE_ZURIA);

        tabbedPane.addTab("Salmentak", sortuSalmentakPanela());
        tabbedPane.addTab("Sarrera/Irteerak", sortuSarreraIrteerakPanela());
        tabbedPane.addTab("Artikulu Taula", sortuArtikuluakPanela());

        add(tabbedPane, BorderLayout.CENTER);

        JPanel panelOina = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelOina.setOpaque(false);

        btnAtzera = new JButton("Itzuli");
        UiTema.estiloaEmanBotoiari(btnAtzera, new Color(71, 85, 105), Color.WHITE);
        btnAtzera.setPreferredSize(new Dimension(180, 40));
        panelOina.add(btnAtzera);

        add(panelOina, BorderLayout.SOUTH);
    }

    private JPanel sortuSalmentakPanela() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(KOLORE_ZURIA);
        p.setBorder(new EmptyBorder(24, 24, 24, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel info = new JLabel("Salmenta bakoitzaren ID-a, data, saltzailea, artikuluen ID-a eta deskribapena barne hartzen ditu.");
        info.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        info.setForeground(UiTema.TEXT_MUTED);
        p.add(info, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        p.add(new JLabel("Hasiera Data (UUUU-HH-EE):"), gbc);
        JPanel panelHasiera = new JPanel(new BorderLayout(5, 0));
        panelHasiera.setOpaque(false);
        txtSalmentakHasiera = sortuTestuEremua(11);
        panelHasiera.add(txtSalmentakHasiera, BorderLayout.CENTER);
        JButton btnHasiera = new JButton("...");
        btnHasiera.addActionListener(e -> new DataAukeratzailea((JFrame) SwingUtilities.getWindowAncestor(this), txtSalmentakHasiera).setVisible(true));
        panelHasiera.add(btnHasiera, BorderLayout.EAST);
        gbc.gridx = 1;
        p.add(panelHasiera, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        p.add(new JLabel("Amaiera Data (UUUU-HH-EE):"), gbc);
        JPanel panelAmaiera = new JPanel(new BorderLayout(5, 0));
        panelAmaiera.setOpaque(false);
        txtSalmentakAmaiera = sortuTestuEremua(11);
        panelAmaiera.add(txtSalmentakAmaiera, BorderLayout.CENTER);
        JButton btnAmaiera = new JButton("...");
        btnAmaiera.addActionListener(e -> new DataAukeratzailea((JFrame) SwingUtilities.getWindowAncestor(this), txtSalmentakAmaiera).setVisible(true));
        panelAmaiera.add(btnAmaiera, BorderLayout.EAST);
        gbc.gridx = 1;
        p.add(panelAmaiera, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        botoiak.setBackground(KOLORE_ZURIA);
        btnInprimatuSalmentak = sortuEkintzaBotoia("AURREBISTA / PDF", UiTema.NAVY);
        btnEsportatuExcelSalmentak = sortuEkintzaBotoia("ESPORTATU EXCEL (.xlsx)", UiTema.EMERALD_DARK);
        botoiak.add(btnInprimatuSalmentak);
        botoiak.add(btnEsportatuExcelSalmentak);
        p.add(botoiak, gbc);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(KOLORE_ZURIA);
        mainPanel.add(p, BorderLayout.NORTH);
        return mainPanel;
    }

    private JPanel sortuSarreraIrteerakPanela() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(KOLORE_ZURIA);
        p.setBorder(new EmptyBorder(24, 24, 24, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        p.add(new JLabel("Artikulua / ID:"), gbc);
        cbMugimenduArtikulua = new JComboBox<>(new String[]{"Guztiak"});
        cbMugimenduArtikulua.setEditable(true);
        cbMugimenduArtikulua.setPreferredSize(new Dimension(240, 32));
        cbMugimenduArtikulua.setBackground(KOLORE_ZURIA);
        gbc.gridx = 1;
        p.add(cbMugimenduArtikulua, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        p.add(new JLabel("Mugimendu Mota:"), gbc);
        cbMugimenduMota = new JComboBox<>(new String[]{"Guztiak", "sartu", "irten"});
        cbMugimenduMota.setPreferredSize(new Dimension(240, 32));
        cbMugimenduMota.setBackground(KOLORE_ZURIA);
        gbc.gridx = 1;
        p.add(cbMugimenduMota, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        p.add(new JLabel("Kudeatzailea:"), gbc);
        cbMugimenduKudeatzailea = new JComboBox<>(new String[]{"Guztiak"});
        cbMugimenduKudeatzailea.setPreferredSize(new Dimension(240, 32));
        cbMugimenduKudeatzailea.setBackground(KOLORE_ZURIA);
        gbc.gridx = 1;
        p.add(cbMugimenduKudeatzailea, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        p.add(new JLabel("Hasiera Data (UUUU-HH-EE):"), gbc);
        JPanel panelMugHasiera = new JPanel(new BorderLayout(5, 0));
        panelMugHasiera.setOpaque(false);
        txtMugimenduHasiera = sortuTestuEremua(11);
        panelMugHasiera.add(txtMugimenduHasiera, BorderLayout.CENTER);
        JButton btnMugHasiera = new JButton("...");
        btnMugHasiera.addActionListener(e -> new DataAukeratzailea((JFrame) SwingUtilities.getWindowAncestor(this), txtMugimenduHasiera).setVisible(true));
        panelMugHasiera.add(btnMugHasiera, BorderLayout.EAST);
        gbc.gridx = 1;
        p.add(panelMugHasiera, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        p.add(new JLabel("Amaiera Data (UUUU-HH-EE):"), gbc);
        JPanel panelMugAmaiera = new JPanel(new BorderLayout(5, 0));
        panelMugAmaiera.setOpaque(false);
        txtMugimenduAmaiera = sortuTestuEremua(11);
        panelMugAmaiera.add(txtMugimenduAmaiera, BorderLayout.CENTER);
        JButton btnMugAmaiera = new JButton("...");
        btnMugAmaiera.addActionListener(e -> new DataAukeratzailea((JFrame) SwingUtilities.getWindowAncestor(this), txtMugimenduAmaiera).setVisible(true));
        panelMugAmaiera.add(btnMugAmaiera, BorderLayout.EAST);
        gbc.gridx = 1;
        p.add(panelMugAmaiera, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        botoiak.setBackground(KOLORE_ZURIA);
        btnInprimatuMugimenduak = sortuEkintzaBotoia("AURREBISTA / PDF", UiTema.NAVY);
        btnEsportatuExcelMugimenduak = sortuEkintzaBotoia("ESPORTATU EXCEL (.xlsx)", UiTema.EMERALD_DARK);
        botoiak.add(btnInprimatuMugimenduak);
        botoiak.add(btnEsportatuExcelMugimenduak);
        p.add(botoiak, gbc);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(KOLORE_ZURIA);
        mainPanel.add(p, BorderLayout.NORTH);
        return mainPanel;
    }

    private JPanel sortuArtikuluakPanela() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(KOLORE_ZURIA);
        p.setBorder(new EmptyBorder(40, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 20, 10);
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel lblInfo = new JLabel("Txosten honek sistemako artikulu guztiak, haien ID-ak, deskribapenak eta stock egoera erakusten ditu.");
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        p.add(lblInfo, gbc);

        gbc.gridy = 1;
        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        botoiak.setBackground(KOLORE_ZURIA);
        btnInprimatuArtikuluak = sortuEkintzaBotoia("AURREBISTA / PDF", UiTema.NAVY);
        btnEsportatuExcelArtikuluak = sortuEkintzaBotoia("ESPORTATU EXCEL (.xlsx)", UiTema.EMERALD_DARK);
        botoiak.add(btnInprimatuArtikuluak);
        botoiak.add(btnEsportatuExcelArtikuluak);
        p.add(botoiak, gbc);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(KOLORE_ZURIA);
        mainPanel.add(p, BorderLayout.NORTH);
        return mainPanel;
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

    private JButton sortuEkintzaBotoia(String testua, Color bg) {
        JButton b = new JButton(testua);
        UiTema.estiloaEmanBotoiari(b, bg, Color.WHITE);
        b.setPreferredSize(new Dimension(230, 42));
        return b;
    }

    public JButton getBtnAtzera() { return btnAtzera; }
    public JButton getBtnInprimatuSalmentak() { return btnInprimatuSalmentak; }
    public JButton getBtnEsportatuExcelSalmentak() { return btnEsportatuExcelSalmentak; }
    public JButton getBtnInprimatuMugimenduak() { return btnInprimatuMugimenduak; }
    public JButton getBtnEsportatuExcelMugimenduak() { return btnEsportatuExcelMugimenduak; }
    public JButton getBtnInprimatuArtikuluak() { return btnInprimatuArtikuluak; }
    public JButton getBtnEsportatuExcelArtikuluak() { return btnEsportatuExcelArtikuluak; }

    public String getSalmentakHasiera() { return txtSalmentakHasiera.getText(); }
    public String getSalmentakAmaiera() { return txtSalmentakAmaiera.getText(); }

    public String getMugimenduArtikulua() {
        Object val = cbMugimenduArtikulua.getSelectedItem();
        return val != null ? val.toString() : "Guztiak";
    }

    public String getMugimenduMota() {
        Object val = cbMugimenduMota.getSelectedItem();
        return val != null ? val.toString() : "Guztiak";
    }

    public String getMugimenduKudeatzailea() {
        Object val = cbMugimenduKudeatzailea.getSelectedItem();
        return val != null ? val.toString() : "Guztiak";
    }

    public String getMugimenduHasiera() { return txtMugimenduHasiera.getText(); }
    public String getMugimenduAmaiera() { return txtMugimenduAmaiera.getText(); }

    public void kargatuArtikuluak(java.util.ArrayList<String> datuak) {
        cbMugimenduArtikulua.removeAllItems();
        cbMugimenduArtikulua.addItem("Guztiak");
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
        cbMugimenduKudeatzailea.addItem("Guztiak");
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
