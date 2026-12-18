package view;

import model.ArtikuluMota;
import model.ProduktuAukera;
import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MugimenduBerriaPanela extends JPanel {

    private JTextField txtBilatuProduktua, txtIdKudeatzailea, txtData;
    private JComboBox<ProduktuAukera> cbProduktua;
    private JSpinner spKantitatea;
    private JToggleButton btnMotaSarrera, btnMotaIrteera;
    private JPanel panelStockAurreikuspena;
    private JLabel lblStockInfo;
    private JButton btnAurkibidea, btnGorde, btnAtzera, btnInportatuXml;

    private List<ProduktuAukera> produktuGuztiak = new ArrayList<>();

    public MugimenduBerriaPanela() {
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTema.bgApp());
        setBorder(new EmptyBorder(20, 26, 20, 26));

        JPanel wrapperZentroa = new JPanel(new GridBagLayout());
        wrapperZentroa.setBackground(UiTema.bgApp());

        UiTema.TxartelPanela card = new UiTema.TxartelPanela();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(28, 36, 28, 36));
        card.setMaximumSize(new Dimension(700, Integer.MAX_VALUE));

        JLabel lblTitulo = new JLabel(I18n.t("mov.new.title"));
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(UiTema.textHeading());
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblTitulo);
        card.add(Box.createRigidArea(new Dimension(0, 4)));

        JLabel lblSubtitulo = new JLabel(I18n.t("mov.new.subtitle"));
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(UiTema.textMuted());
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblSubtitulo);
        card.add(Box.createRigidArea(new Dimension(0, 18)));

        card.add(sortuAtalGoiburua(I18n.t("mov.new.sec.article")));
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        // Bilaketa + Aurkibidea botoia
        JPanel bilaketaRow = new JPanel(new BorderLayout(8, 0));
        bilaketaRow.setOpaque(false);
        txtBilatuProduktua = new JTextField(30);
        UiTema.estiloaEmanBilatzaileari(txtBilatuProduktua, I18n.t("mov.new.search.ph"));
        txtBilatuProduktua.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { iragaziProduktuak(); }
            public void removeUpdate(DocumentEvent e) { iragaziProduktuak(); }
            public void changedUpdate(DocumentEvent e) { iragaziProduktuak(); }
        });

        btnAurkibidea = new JButton(I18n.t("mov.new.index.btn"), UiTema.sortuIkonoa(UiTema.Ikonoa.BILATU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnAurkibidea, UiTema.SKY, Color.WHITE);
        btnAurkibidea.setIconTextGap(6);
        btnAurkibidea.setPreferredSize(new Dimension(145, 36));
        btnAurkibidea.addActionListener(e -> irekiAurkibidea());

        bilaketaRow.add(txtBilatuProduktua, BorderLayout.CENTER);
        bilaketaRow.add(btnAurkibidea, BorderLayout.EAST);
        card.add(sortuEremua(I18n.t("mov.new.search.label"), bilaketaRow));
        card.add(Box.createRigidArea(new Dimension(0, 10)));

        cbProduktua = new JComboBox<>();
        UiTema.estiloaEmanComboari(cbProduktua);
        cbProduktua.addActionListener(e -> eguneratuStockInfo());
        card.add(sortuEremua(I18n.t("mov.new.selected.label"), cbProduktua));
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(sortuAtalGoiburua(I18n.t("mov.new.sec.details")));
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        JPanel motaRow = new JPanel(new GridLayout(1, 2, 12, 0));
        motaRow.setOpaque(false);

        btnMotaSarrera = new JToggleButton(I18n.t("mov.new.in.btn"));
        btnMotaIrteera = new JToggleButton(I18n.t("mov.new.out.btn"));
        ButtonGroup bgMota = new ButtonGroup();
        bgMota.add(btnMotaSarrera);
        bgMota.add(btnMotaIrteera);
        btnMotaSarrera.setSelected(true);
        btnMotaSarrera.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMotaIrteera.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMotaSarrera.setPreferredSize(new Dimension(0, 38));
        btnMotaIrteera.setPreferredSize(new Dimension(0, 38));

        btnMotaSarrera.addActionListener(e -> {
            eguneratuMotaBotoiak();
            eguneratuStockInfo();
        });
        btnMotaIrteera.addActionListener(e -> {
            eguneratuMotaBotoiak();
            eguneratuStockInfo();
        });

        motaRow.add(btnMotaSarrera);
        motaRow.add(btnMotaIrteera);
        JPanel motaPanel = sortuEremua(I18n.t("mov.new.type.label"), motaRow);
        motaPanel.setMaximumSize(new Dimension(640, 68));
        card.add(motaPanel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel filaDoble = new JPanel(new GridLayout(1, 2, 16, 0));
        filaDoble.setOpaque(false);
        filaDoble.setMaximumSize(new Dimension(640, 66));
        filaDoble.setAlignmentX(Component.LEFT_ALIGNMENT);

        spKantitatea = new JSpinner(new SpinnerNumberModel(1, 1, 99999, 1));
        spKantitatea.setFont(new Font("Segoe UI", Font.BOLD, 14));
        spKantitatea.setPreferredSize(new Dimension(0, 36));
        spKantitatea.addChangeListener(e -> eguneratuStockInfo());
        filaDoble.add(sortuEremua(I18n.t("mov.new.qty"), spKantitatea));

        txtData = new JTextField(LocalDate.now().toString());
        txtData.setEditable(false);
        txtData.setFocusable(false);
        UiTema.estiloaEmanTestuEremuari(txtData, null, false);
        txtData.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtData.setBackground(UiTema.bgReadOnlyField());
        filaDoble.add(sortuEremua(I18n.t("mov.new.date.fixed"), txtData));

        card.add(filaDoble);
        card.add(Box.createRigidArea(new Dimension(0, 10)));

        panelStockAurreikuspena = new JPanel(new BorderLayout(8, 0));
        panelStockAurreikuspena.setBackground(UiTema.surfaceMuted());
        panelStockAurreikuspena.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTema.borderLight()),
                new EmptyBorder(10, 14, 10, 14)
        ));
        panelStockAurreikuspena.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelStockAurreikuspena.setMaximumSize(new Dimension(640, 48));

        lblStockInfo = new JLabel(I18n.t("mov.new.preview.empty"));
        lblStockInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStockInfo.setForeground(UiTema.textMuted());
        panelStockAurreikuspena.add(lblStockInfo, BorderLayout.CENTER);
        card.add(panelStockAurreikuspena);
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        txtIdKudeatzailea = new JTextField();
        txtIdKudeatzailea.setEditable(false);
        txtIdKudeatzailea.setFocusable(false);
        UiTema.estiloaEmanTestuEremuari(txtIdKudeatzailea, null, false);
        txtIdKudeatzailea.setBackground(UiTema.bgReadOnlyField());
        card.add(sortuEremua(I18n.t("mov.new.manager"), txtIdKudeatzailea));
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel panelBotoiak = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBotoiak.setOpaque(false);
        panelBotoiak.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelBotoiak.setMaximumSize(new Dimension(640, 44));

        btnInportatuXml = new JButton(I18n.t("mov.new.btn.import"), UiTema.sortuIkonoa(UiTema.Ikonoa.TXOSTENAK, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnInportatuXml, UiTema.SKY, Color.WHITE);
        btnInportatuXml.setIconTextGap(8);
        btnInportatuXml.setPreferredSize(new Dimension(180, 42));

        btnGorde = new JButton(I18n.t("mov.new.btn.save"), UiTema.sortuIkonoa(UiTema.Ikonoa.ONDO, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnGorde, UiTema.primaryActionBg(), Color.WHITE);
        btnGorde.setIconTextGap(8);
        btnGorde.setPreferredSize(new Dimension(215, 42));

        panelBotoiak.add(btnInportatuXml);
        panelBotoiak.add(btnGorde);
        card.add(panelBotoiak);

        wrapperZentroa.add(card, new GridBagConstraints());
        JScrollPane scroll = new JScrollPane(wrapperZentroa);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel panelOina = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelOina.setOpaque(false);

        btnAtzera = new JButton(I18n.t("app.back"), UiTema.sortuIkonoa(UiTema.Ikonoa.ITZULI, 15, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnAtzera);
        btnAtzera.setIconTextGap(8);
        btnAtzera.setPreferredSize(new Dimension(150, 38));
        panelOina.add(btnAtzera);

        add(panelOina, BorderLayout.SOUTH);

        eguneratuMotaBotoiak();
        eguneratuStockInfo();
    }

    private void eguneratuMotaBotoiak() {
        boolean sarrera = btnMotaSarrera.isSelected();
        UiTema.estiloaEmanToggleBotoiari(btnMotaSarrera, sarrera, UiTema.EMERALD_DARK);
        UiTema.estiloaEmanToggleBotoiari(btnMotaIrteera, !sarrera, UiTema.DANGER);
    }

    private JPanel sortuAtalGoiburua(String titulua) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(640, 22));
        JLabel l = new JLabel(titulua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(UiTema.textMuted());
        p.add(l, BorderLayout.WEST);
        JSeparator sep = new JSeparator();
        sep.setForeground(UiTema.borderLight());
        JPanel sepWrap = new JPanel(new GridBagLayout());
        sepWrap.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        sepWrap.add(sep, gbc);
        p.add(sepWrap, BorderLayout.CENTER);
        return p;
    }

    private JPanel sortuEremua(String titulua, JComponent campo) {
        JPanel p = new JPanel();
        p.setLayout(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(640, 64));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l = new JLabel(titulua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTema.textPrimary());
        p.add(l, BorderLayout.NORTH);

        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    public void berriztatuData() {
        txtData.setText(LocalDate.now().toString());
    }

    public String getMugimenduMotaDb() {
        return btnMotaIrteera != null && btnMotaIrteera.isSelected() ? "irten" : "sartu";
    }

    public void ezarriMota(String mota) {
        if ("irten".equalsIgnoreCase(mota) || "irteera".equalsIgnoreCase(mota) || "salida".equalsIgnoreCase(mota)) {
            btnMotaIrteera.setSelected(true);
        } else {
            btnMotaSarrera.setSelected(true);
        }
        eguneratuMotaBotoiak();
        eguneratuStockInfo();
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
            lblStockInfo.setText(I18n.t("mov.new.preview.none"));
            lblStockInfo.setForeground(UiTema.textMuted());
            panelStockAurreikuspena.setBackground(UiTema.surfaceMuted());
            panelStockAurreikuspena.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiTema.borderLight()),
                    new EmptyBorder(10, 14, 10, 14)
            ));
            btnGorde.setEnabled(false);
            return;
        }

        String mota = getMugimenduMotaDb();
        int kant = (int) spKantitatea.getValue();
        int unekoStock = sel.getStock();

        if ("irten".equals(mota)) {
            int ondoren = unekoStock - kant;
            if (kant > unekoStock) {
                lblStockInfo.setText(I18n.tf("mov.new.preview.warn", kant, unekoStock));
                lblStockInfo.setForeground(UiTema.dangerText());
                panelStockAurreikuspena.setBackground(UiTema.dangerSoft());
                panelStockAurreikuspena.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UiTema.dangerText()),
                        new EmptyBorder(10, 14, 10, 14)
                ));
                btnGorde.setEnabled(false);
            } else if (ondoren <= sel.getStockMinimoa()) {
                lblStockInfo.setText(I18n.tf("mov.new.preview.out.low", unekoStock, ondoren, kant, sel.getStockMinimoa()));
                lblStockInfo.setForeground(UiTema.amberText());
                panelStockAurreikuspena.setBackground(UiTema.amberSoft());
                panelStockAurreikuspena.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UiTema.AMBER),
                        new EmptyBorder(10, 14, 10, 14)
                ));
                btnGorde.setEnabled(true);
            } else {
                lblStockInfo.setText(I18n.tf("mov.new.preview.out.ok", unekoStock, ondoren, kant, sel.getStockMinimoa()));
                lblStockInfo.setForeground(UiTema.skyText());
                panelStockAurreikuspena.setBackground(UiTema.skySoft());
                panelStockAurreikuspena.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UiTema.SKY),
                        new EmptyBorder(10, 14, 10, 14)
                ));
                btnGorde.setEnabled(true);
            }
        } else {
            int ondoren = unekoStock + kant;
            lblStockInfo.setText(I18n.tf("mov.new.preview.in.ok", unekoStock, ondoren, kant, sel.getStockMinimoa()));
            lblStockInfo.setForeground(UiTema.emeraldText());
            panelStockAurreikuspena.setBackground(UiTema.emeraldSoft());
            panelStockAurreikuspena.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiTema.EMERALD),
                    new EmptyBorder(10, 14, 10, 14)
            ));
            btnGorde.setEnabled(true);
        }
    }

    private void irekiAurkibidea() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, I18n.t("mov.new.index.title"), Dialog.ModalityType.APPLICATION_MODAL);
        UiTema.aplikatuLeihoEstiloa(dialog);
        dialog.setSize(880, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(UiTema.bgCard());

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(UiTema.bgCard());
        top.setBorder(new EmptyBorder(12, 16, 8, 16));
        JTextField txtModalBilatu = new JTextField();
        UiTema.estiloaEmanBilatzaileari(txtModalBilatu, I18n.t("mov.new.index.ph"));
        top.add(txtModalBilatu, BorderLayout.CENTER);

        JLabel lblAurkibideKop = UiTema.sortuTxapaEtiketa(
                I18n.tf("art.edit.count", produktuGuztiak.size()),
                UiTema.skySoft(),
                UiTema.skyText()
        );
        top.add(lblAurkibideKop, BorderLayout.EAST);
        dialog.add(top, BorderLayout.NORTH);

        String[] cols = {
                I18n.t("col.id"),
                I18n.t("col.name"),
                I18n.t("col.description"),
                I18n.t("col.type"),
                I18n.t("col.price"),
                I18n.t("col.stock"),
                I18n.t("col.reserved"),
                I18n.t("col.stmin.short")
        };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable taula = new JTable(model);
        UiTema.estiloaEmanTaulari(taula, 5, 7, -1, -1, 6);

        Runnable beteTaula = () -> {
            model.setRowCount(0);
            String q = txtModalBilatu.getText();
            for (ProduktuAukera p : produktuGuztiak) {
                if (p.batDator(q)) {
                    model.addRow(new Object[]{
                            p.getId(), p.getIzena(), p.getDeskribapena(),
                            ArtikuluMota.motaBistara(p.getMota()), p.getPrezioa(),
                            p.getStock(), p.getErreserbatuta(), p.getStockMinimoa()
                    });
                }
            }
            lblAurkibideKop.setText(I18n.tf("art.edit.count", model.getRowCount()));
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

        JScrollPane scroll = UiTema.sortuTaulaScroll(taula, I18n.t("table.empty.catalog"));
        scroll.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(0, 16, 0, 16),
                BorderFactory.createLineBorder(UiTema.borderLight())
        ));
        dialog.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottom.setBackground(UiTema.bgCard());
        JButton btnUtzi = new JButton(I18n.t("app.cancel"));
        UiTema.estiloaEmanBotoiSekundarioari(btnUtzi);
        btnUtzi.setPreferredSize(new Dimension(110, 36));
        btnUtzi.addActionListener(e -> dialog.dispose());

        JButton btnHautatu = new JButton(I18n.t("mov.new.index.pick"), UiTema.sortuIkonoa(UiTema.Ikonoa.ONDO, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnHautatu, UiTema.primaryActionBg(), Color.WHITE);
        btnHautatu.setIconTextGap(6);
        btnHautatu.setPreferredSize(new Dimension(185, 36));
        btnHautatu.addActionListener(e -> aukeratu.run());
        bottom.add(btnUtzi);
        bottom.add(btnHautatu);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "itxi");
        dialog.getRootPane().getActionMap().put("itxi", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        dialog.setVisible(true);
    }

    public JTextField getTxtBilatuProduktua() { return txtBilatuProduktua; }
    public JComboBox<ProduktuAukera> getCbProduktua() { return cbProduktua; }
    public JTextField getTxtIdKudeatzailea() { return txtIdKudeatzailea; }
    public JSpinner getSpKantitatea() { return spKantitatea; }
    public JTextField getTxtData() { return txtData; }
    public JToggleButton getBtnMotaSarrera() { return btnMotaSarrera; }
    public JToggleButton getBtnMotaIrteera() { return btnMotaIrteera; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JButton getBtnGorde() { return btnGorde; }
    public JButton getBtnInportatuXml() { return btnInportatuXml; }
    public JLabel getLblStockInfo() { return lblStockInfo; }
}
