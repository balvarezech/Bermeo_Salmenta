package view;

import model.ProduktuAukera;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MugimenduBerriaPanela extends JPanel {

    private final Color KOLORE_NAGUSIA = UiTema.NAVY;
    private final Color KOLORE_ZURIA = Color.WHITE;
    private final Color KOLORE_TESTUA = UiTema.TEXT_DARK;
    private final Color KOLORE_BORDEA = UiTema.BORDER_LIGHT;
    private final Color KOLORE_FONDOTXIKIA = UiTema.BG_APP;

    private JTextField txtBilatuProduktua, txtIdKudeatzailea, txtData;
    private JComboBox<ProduktuAukera> cbProduktua;
    private JSpinner spKantitatea;
    private JComboBox<String> cbMota;
    private JLabel lblStockInfo;
    private JButton btnAurkibidea, btnGorde, btnAtzera, btnInportatuXml;

    private List<ProduktuAukera> produktuGuztiak = new ArrayList<>();

    public MugimenduBerriaPanela() {
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setLayout(new BorderLayout());
        setBackground(KOLORE_FONDOTXIKIA);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel wrapperZentroa = new JPanel(new GridBagLayout());
        wrapperZentroa.setBackground(KOLORE_FONDOTXIKIA);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(KOLORE_ZURIA);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1, true),
                new EmptyBorder(28, 36, 28, 36)
        ));
        card.setPreferredSize(new Dimension(680, 610));

        JLabel lblTitulo = new JLabel("STOCK MUGIMENDU BERRIA");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(KOLORE_NAGUSIA);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblTitulo);
        card.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel lblSubtitulo = new JLabel("Bilatu artikulua izen edo ID-aren arabera, edo ireki aurkibidea sarrera/irteera erregistratzeko.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(UiTema.TEXT_MUTED);
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblSubtitulo);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        // Bilaketa + Aurkibidea botoia
        JPanel bilaketaRow = new JPanel(new BorderLayout(8, 0));
        bilaketaRow.setBackground(KOLORE_ZURIA);
        txtBilatuProduktua = new JTextField();
        txtBilatuProduktua.setToolTipText("Idatzi artikuluaren izena, ID-a edo deskribapena");
        txtBilatuProduktua.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { iragaziProduktuak(); }
            public void removeUpdate(DocumentEvent e) { iragaziProduktuak(); }
            public void changedUpdate(DocumentEvent e) { iragaziProduktuak(); }
        });
        btnAurkibidea = new JButton("Aurkibidea...");
        UiTema.estiloaEmanBotoiari(btnAurkibidea, UiTema.SKY, Color.WHITE);
        btnAurkibidea.setPreferredSize(new Dimension(130, 36));
        btnAurkibidea.addActionListener(e -> irekiAurkibidea());

        bilaketaRow.add(txtBilatuProduktua, BorderLayout.CENTER);
        bilaketaRow.add(btnAurkibidea, BorderLayout.EAST);
        card.add(sortuEremua("Bilatu Artikulua (Izena edo ID-a)", bilaketaRow));
        card.add(Box.createRigidArea(new Dimension(0, 10)));

        // Artikulu hautatzailea
        cbProduktua = new JComboBox<>();
        cbProduktua.addActionListener(e -> eguneratuStockInfo());
        card.add(sortuEremua("Hautatutako Artikulua (Aurkibidea)", cbProduktua));

        lblStockInfo = new JLabel("Aukeratu artikulu bat stock egoera ikusteko.");
        lblStockInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStockInfo.setForeground(UiTema.TEXT_MUTED);
        lblStockInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblStockInfo.setBorder(new EmptyBorder(4, 2, 12, 0));
        card.add(lblStockInfo);

        // Kudeatzailea (irakurtzeko soilik)
        txtIdKudeatzailea = new JTextField();
        txtIdKudeatzailea.setEditable(false);
        txtIdKudeatzailea.setBackground(new Color(241, 245, 249));
        card.add(sortuEremua("Kudeatzailea", txtIdKudeatzailea));
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        // Kantitatea (JSpinner >= 1) + Data finkoa (irakurtzeko soilik)
        JPanel filaDoble = new JPanel(new GridLayout(1, 2, 20, 0));
        filaDoble.setBackground(KOLORE_ZURIA);
        filaDoble.setMaximumSize(new Dimension(Short.MAX_VALUE, 70));
        filaDoble.setAlignmentX(Component.LEFT_ALIGNMENT);

        spKantitatea = new JSpinner(new SpinnerNumberModel(1, 1, 99999, 1));
        spKantitatea.addChangeListener(e -> eguneratuStockInfo());
        filaDoble.add(sortuEremua("Kantitatea", spKantitatea));

        txtData = new JTextField(LocalDate.now().toString());
        txtData.setEditable(false);
        txtData.setFocusable(false);
        txtData.setBackground(new Color(241, 245, 249));
        filaDoble.add(sortuEremua("Data (Gaur)", txtData));

        card.add(filaDoble);
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        String[] motak = {"sartu", "irten"};
        cbMota = new JComboBox<>(motak);
        cbMota.addActionListener(e -> eguneratuStockInfo());
        card.add(sortuEremua("Mugimendu Mota", cbMota));
        card.add(Box.createRigidArea(new Dimension(0, 26)));

        JPanel panelBotoiak = new JPanel();
        panelBotoiak.setLayout(new BoxLayout(panelBotoiak, BoxLayout.X_AXIS));
        panelBotoiak.setBackground(KOLORE_ZURIA);
        panelBotoiak.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnInportatuXml = new JButton("INPORTATU XML");
        UiTema.estiloaEmanBotoiari(btnInportatuXml, UiTema.EMERALD_DARK, Color.WHITE);
        btnInportatuXml.setPreferredSize(new Dimension(170, 40));

        btnGorde = new JButton("GORDE MUGIMENDUA");
        UiTema.estiloaEmanBotoiari(btnGorde, KOLORE_NAGUSIA, Color.WHITE);
        btnGorde.setPreferredSize(new Dimension(200, 40));

        panelBotoiak.add(Box.createHorizontalGlue());
        panelBotoiak.add(btnInportatuXml);
        panelBotoiak.add(Box.createHorizontalStrut(10));
        panelBotoiak.add(btnGorde);
        card.add(panelBotoiak);

        wrapperZentroa.add(card, new GridBagConstraints());
        JScrollPane scroll = new JScrollPane(wrapperZentroa);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel panelOina = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelOina.setOpaque(false);

        btnAtzera = new JButton("Itzuli");
        UiTema.estiloaEmanBotoiari(btnAtzera, new Color(71, 85, 105), Color.WHITE);
        btnAtzera.setPreferredSize(new Dimension(180, 40));
        panelOina.add(btnAtzera);

        add(panelOina, BorderLayout.SOUTH);
    }

    private JPanel sortuEremua(String titulua, JComponent campo) {
        JPanel p = new JPanel();
        p.setLayout(new BorderLayout(0, 5));
        p.setBackground(KOLORE_ZURIA);
        p.setMaximumSize(new Dimension(Short.MAX_VALUE, 68));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l = new JLabel(titulua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(KOLORE_TESTUA);
        p.add(l, BorderLayout.NORTH);

        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        if (campo instanceof JTextField) {
            campo.setPreferredSize(new Dimension(0, 36));
            ((JTextField) campo).setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(KOLORE_BORDEA, 1),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)
            ));
        } else if (campo instanceof JComboBox || campo instanceof JSpinner) {
            campo.setPreferredSize(new Dimension(0, 36));
            campo.setBackground(KOLORE_ZURIA);
        }

        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    public void berriztatuData() {
        txtData.setText(LocalDate.now().toString());
    }

    public void kargatuProduktuAukerak(List<ProduktuAukera> datuak) {
        String hautatutakoId = null;
        ProduktuAukera unekoa = (ProduktuAukera) cbProduktua.getSelectedItem();
        if (unekoa != null) {
            hautatutakoId = unekoa.getId();
        }
        this.produktuGuztiak = datuak != null ? new ArrayList<>(datuak) : new ArrayList<>();
        iragaziProduktuak();
        if (hautatutakoId != null) {
            hautatuProduktuaIdtik(hautatutakoId);
        }
    }

    public void hautatuProduktuaIdtik(String id) {
        if (id == null) return;
        for (int i = 0; i < cbProduktua.getItemCount(); i++) {
            ProduktuAukera item = cbProduktua.getItemAt(i);
            if (id.equalsIgnoreCase(item.getId())) {
                cbProduktua.setSelectedIndex(i);
                return;
            }
        }
    }

    private void iragaziProduktuak() {
        String q = txtBilatuProduktua.getText();
        cbProduktua.removeAllItems();
        for (ProduktuAukera p : produktuGuztiak) {
            if (p.batDator(q)) {
                cbProduktua.addItem(p);
            }
        }
        eguneratuStockInfo();
    }

    private void eguneratuStockInfo() {
        ProduktuAukera sel = (ProduktuAukera) cbProduktua.getSelectedItem();
        if (sel == null) {
            lblStockInfo.setText("Ez da artikulurik aurkitu bilaketa honekin.");
            lblStockInfo.setForeground(UiTema.TEXT_MUTED);
            return;
        }
        String mota = (String) cbMota.getSelectedItem();
        int kant = (int) spKantitatea.getValue();
        if ("irten".equalsIgnoreCase(mota) && kant > sel.getStock()) {
            lblStockInfo.setText("KONTUZ: Uneko stock-a (" + sel.getStock() + ") eskatutako irteera (" + kant + ") baino txikiagoa da!");
            lblStockInfo.setForeground(UiTema.DANGER);
        } else if (sel.getStock() <= sel.getStockMinimoa()) {
            lblStockInfo.setText("Uneko stock-a: " + sel.getStock() + " (Minimoa: " + sel.getStockMinimoa() + " - Stock baxua)");
            lblStockInfo.setForeground(new Color(180, 83, 9));
        } else {
            lblStockInfo.setText("Uneko stock-a: " + sel.getStock() + " | Stock minimoa: " + sel.getStockMinimoa() + " | Mota: " + sel.getMota());
            lblStockInfo.setForeground(UiTema.EMERALD_DARK);
        }
    }

    private void irekiAurkibidea() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Artikuluen Aurkibidea", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(760, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(Color.WHITE);
        top.setBorder(new EmptyBorder(12, 14, 8, 14));
        top.add(new JLabel("Bilatu aurkibidean:"), BorderLayout.WEST);
        JTextField txtModalBilatu = new JTextField();
        top.add(txtModalBilatu, BorderLayout.CENTER);
        dialog.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Izena", "Deskribapena", "Mota", "Prezioa (€)", "Stock"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable taula = new JTable(model);
        UiTema.estiloaEmanTaulari(taula, 5, -1, -1);

        Runnable beteTaula = () -> {
            model.setRowCount(0);
            String q = txtModalBilatu.getText();
            for (ProduktuAukera p : produktuGuztiak) {
                if (p.batDator(q)) {
                    model.addRow(new Object[]{p.getId(), p.getIzena(), p.getDeskribapena(), p.getMota(), p.getPrezioa(), p.getStock()});
                }
            }
        };
        beteTaula.run();

        txtModalBilatu.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { beteTaula.run(); }
            public void removeUpdate(DocumentEvent e) { beteTaula.run(); }
            public void changedUpdate(DocumentEvent e) { beteTaula.run(); }
        });

        Runnable aukeratu = () -> {
            int viewRow = taula.getSelectedRow();
            if (viewRow != -1) {
                int modelRow = taula.convertRowIndexToModel(viewRow);
                String id = model.getValueAt(modelRow, 0).toString();
                txtBilatuProduktua.setText("");
                hautatuProduktuaIdtik(id);
                dialog.dispose();
            }
        };

        taula.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    aukeratu.run();
                }
            }
        });

        dialog.add(new JScrollPane(taula), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottom.setBackground(Color.WHITE);
        JButton btnHautatu = new JButton("Hautatu Artikulua");
        UiTema.estiloaEmanBotoiari(btnHautatu, KOLORE_NAGUSIA, Color.WHITE);
        btnHautatu.setPreferredSize(new Dimension(170, 36));
        btnHautatu.addActionListener(e -> aukeratu.run());
        bottom.add(btnHautatu);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    public JTextField getTxtBilatuProduktua() { return txtBilatuProduktua; }
    public JComboBox<ProduktuAukera> getCbProduktua() { return cbProduktua; }
    public JTextField getTxtIdKudeatzailea() { return txtIdKudeatzailea; }
    public JSpinner getSpKantitatea() { return spKantitatea; }
    public JTextField getTxtData() { return txtData; }
    public JComboBox<String> getCbMota() { return cbMota; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JButton getBtnGorde() { return btnGorde; }
    public JButton getBtnInportatuXml() { return btnInportatuXml; }
}
