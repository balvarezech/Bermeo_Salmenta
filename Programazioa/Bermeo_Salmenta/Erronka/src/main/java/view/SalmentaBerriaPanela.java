package view;

import model.ProduktuAukera;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SalmentaBerriaPanela extends JPanel {

    private final Color KOLORE_NAGUSIA = UiTema.NAVY;
    private final Color KOLORE_ZURIA = Color.WHITE;
    private final Color KOLORE_BORDEA = UiTema.BORDER_LIGHT;
    private final Color KOLORE_FONDOTXIKIA = UiTema.BG_APP;

    private JTextField txtBilatuProduktua;
    private JComboBox<ProduktuAukera> cbProduktua;
    private JSpinner spKantitatea;
    private JTextField txtData;
    private JButton btnGehituOrgara, btnKenduLerroa, btnGarbituOrga, btnBukatuSalmenta, btnAtzera;
    private JLabel lblTotala;
    private JTable taulaOrga;
    private DefaultTableModel taulaEredua;

    private List<ProduktuAukera> produktuGuztiak = new ArrayList<>();

    public SalmentaBerriaPanela() {
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setLayout(new BorderLayout(20, 20));
        setBackground(KOLORE_FONDOTXIKIA);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // --- GOIBURUA ---
        JPanel panelGoiburua = new JPanel(new BorderLayout());
        panelGoiburua.setOpaque(false);

        JPanel panelTituluak = new JPanel(new GridLayout(2, 1));
        panelTituluak.setOpaque(false);
        JLabel lblTitulo = new JLabel("SALMENTA BERRIA");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(KOLORE_NAGUSIA);
        panelTituluak.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel("Bilatu artikulua izen edo ID-aren arabera, hautatu kantitatea eta gehitu orgara.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSubtitulo.setForeground(UiTema.TEXT_MUTED);
        panelTituluak.add(lblSubtitulo);
        panelGoiburua.add(panelTituluak, BorderLayout.WEST);

        // Data finkoa (ezin da aldatu) goiburuko eskuinean
        JPanel panelData = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        panelData.setOpaque(false);
        JLabel lblData = new JLabel("Gaurko data:");
        lblData.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblData.setForeground(UiTema.TEXT_DARK);
        txtData = new JTextField(10);
        txtData.setText(LocalDate.now().toString());
        txtData.setEditable(false);
        txtData.setFocusable(false);
        txtData.setHorizontalAlignment(SwingConstants.CENTER);
        txtData.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtData.setBackground(new Color(226, 232, 240));
        txtData.setForeground(UiTema.SLATE_DARK);
        txtData.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        panelData.add(lblData);
        panelData.add(txtData);
        panelGoiburua.add(panelData, BorderLayout.EAST);

        add(panelGoiburua, BorderLayout.NORTH);

        // --- ERDIKO GUNEA ---
        JPanel panelZentroa = new JPanel(new BorderLayout(0, 15));
        panelZentroa.setOpaque(false);

        JPanel panelFormularioa = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        panelFormularioa.setBackground(KOLORE_ZURIA);
        panelFormularioa.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblBilatu = new JLabel("Bilatu:");
        lblBilatu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panelFormularioa.add(lblBilatu);

        txtBilatuProduktua = new JTextField(12);
        txtBilatuProduktua.setPreferredSize(new Dimension(150, 34));
        txtBilatuProduktua.setToolTipText("Izena edo ID-a idatzi iragazteko");
        txtBilatuProduktua.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        txtBilatuProduktua.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { iragaziProduktuak(); }
            public void removeUpdate(DocumentEvent e) { iragaziProduktuak(); }
            public void changedUpdate(DocumentEvent e) { iragaziProduktuak(); }
        });
        panelFormularioa.add(txtBilatuProduktua);

        JLabel lblProd = new JLabel("Produktua:");
        lblProd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panelFormularioa.add(lblProd);

        cbProduktua = new JComboBox<>();
        cbProduktua.setPreferredSize(new Dimension(380, 34));
        cbProduktua.setBackground(KOLORE_ZURIA);
        panelFormularioa.add(cbProduktua);

        JLabel lblKant = new JLabel("Kantitatea:");
        lblKant.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panelFormularioa.add(lblKant);

        spKantitatea = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        spKantitatea.setPreferredSize(new Dimension(75, 34));
        panelFormularioa.add(spKantitatea);

        btnGehituOrgara = new JButton("GEHITU ORGARA");
        UiTema.estiloaEmanBotoiari(btnGehituOrgara, UiTema.EMERALD_DARK, Color.WHITE);
        btnGehituOrgara.setPreferredSize(new Dimension(155, 34));
        panelFormularioa.add(btnGehituOrgara);

        panelZentroa.add(panelFormularioa, BorderLayout.NORTH);

        // TAULA
        JPanel pTaula = new JPanel(new BorderLayout(0, 10));
        pTaula.setBackground(KOLORE_ZURIA);
        pTaula.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        String[] zutabeak = {"ID Artikulua", "Produktua", "Prezioa (€)", "Kantitatea", "Subtotala (€)"};
        taulaEredua = new DefaultTableModel(zutabeak, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taulaOrga = new JTable(taulaEredua);
        UiTema.estiloaEmanTaulari(taulaOrga, -1, -1, -1);

        JScrollPane scrollPane = new JScrollPane(taulaOrga);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(KOLORE_ZURIA);
        pTaula.add(scrollPane, BorderLayout.CENTER);

        // Beheko barra taularen azpian: kendu/garbitu ezkerrean, TOTALA eskuinean
        JPanel panelTaulaOina = new JPanel(new BorderLayout());
        panelTaulaOina.setBackground(KOLORE_ZURIA);

        JPanel panelOrgaEkintzak = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        panelOrgaEkintzak.setBackground(KOLORE_ZURIA);

        btnKenduLerroa = new JButton("Kendu lerroa");
        UiTema.estiloaEmanBotoiari(btnKenduLerroa, new Color(234, 88, 12), Color.WHITE);
        btnKenduLerroa.setPreferredSize(new Dimension(135, 34));

        btnGarbituOrga = new JButton("Garbitu orga");
        UiTema.estiloaEmanBotoiari(btnGarbituOrga, new Color(100, 116, 139), Color.WHITE);
        btnGarbituOrga.setPreferredSize(new Dimension(135, 34));

        panelOrgaEkintzak.add(btnKenduLerroa);
        panelOrgaEkintzak.add(btnGarbituOrga);
        panelTaulaOina.add(panelOrgaEkintzak, BorderLayout.WEST);

        JPanel panelTotala = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTotala.setBackground(KOLORE_ZURIA);
        lblTotala = new JLabel("TOTALA: 0.00 €");
        lblTotala.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotala.setForeground(UiTema.NAVY);
        panelTotala.add(lblTotala);
        panelTaulaOina.add(panelTotala, BorderLayout.EAST);

        pTaula.add(panelTaulaOina, BorderLayout.SOUTH);
        panelZentroa.add(pTaula, BorderLayout.CENTER);

        add(panelZentroa, BorderLayout.CENTER);

        // --- OINA ---
        JPanel panelOina = new JPanel(new BorderLayout());
        panelOina.setOpaque(false);

        btnAtzera = new JButton("Itzuli");
        UiTema.estiloaEmanBotoiari(btnAtzera, new Color(71, 85, 105), Color.WHITE);
        btnAtzera.setPreferredSize(new Dimension(180, 40));
        panelOina.add(btnAtzera, BorderLayout.WEST);

        btnBukatuSalmenta = new JButton("BUKATU SALMENTA");
        UiTema.estiloaEmanBotoiari(btnBukatuSalmenta, KOLORE_NAGUSIA, Color.WHITE);
        btnBukatuSalmenta.setPreferredSize(new Dimension(210, 42));
        panelOina.add(btnBukatuSalmenta, BorderLayout.EAST);

        add(panelOina, BorderLayout.SOUTH);
    }

    public void berriztatuData() {
        txtData.setText(LocalDate.now().toString());
    }

    public void kargatuProduktuAukerak(List<ProduktuAukera> datuak) {
        this.produktuGuztiak = datuak != null ? new ArrayList<>(datuak) : new ArrayList<>();
        txtBilatuProduktua.setText("");
        iragaziProduktuak();
    }

    private void iragaziProduktuak() {
        String q = txtBilatuProduktua.getText();
        cbProduktua.removeAllItems();
        for (ProduktuAukera p : produktuGuztiak) {
            if (p.batDator(q)) {
                cbProduktua.addItem(p);
            }
        }
    }

    public JComboBox<ProduktuAukera> getCbProduktua() { return cbProduktua; }
    public JTextField getTxtBilatuProduktua() { return txtBilatuProduktua; }
    public JSpinner getSpKantitatea() { return spKantitatea; }
    public JTextField getTxtData() { return txtData; }
    public JButton getBtnGehituOrgara() { return btnGehituOrgara; }
    public JButton getBtnKenduLerroa() { return btnKenduLerroa; }
    public JButton getBtnGarbituOrga() { return btnGarbituOrga; }
    public JButton getBtnBukatuSalmenta() { return btnBukatuSalmenta; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JTable getTaulaOrga() { return taulaOrga; }
    public DefaultTableModel getTaulaEredua() { return taulaEredua; }
    public JLabel getLblTotala() { return lblTotala; }
}
