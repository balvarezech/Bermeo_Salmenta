package view;

import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Ctrl+K bidez irekitzen den ekintza eta nabigazio azkarreko komando-paleta.
 */
public class KomandoPaletaElkarrizketa extends JDialog {

    public static final class KomandoAukera {
        private final String izena;
        private final String kategoria;
        private final String lasterbidea;
        private final UiTema.Ikonoa ikonoa;
        private final Runnable ekintza;

        public KomandoAukera(String izena, String kategoria, String lasterbidea,
                             UiTema.Ikonoa ikonoa, Runnable ekintza) {
            this.izena = izena != null ? izena : "";
            this.kategoria = kategoria != null ? kategoria : "";
            this.lasterbidea = lasterbidea != null ? lasterbidea : "";
            this.ikonoa = ikonoa != null ? ikonoa : UiTema.Ikonoa.KOMANDOA;
            this.ekintza = ekintza;
        }

        public String getIzena() { return izena; }
        public String getKategoria() { return kategoria; }
        public String getLasterbidea() { return lasterbidea; }
        public UiTema.Ikonoa getIkonoa() { return ikonoa; }
        public Runnable getEkintza() { return ekintza; }

        public boolean batDator(String q) {
            if (q == null || q.trim().isEmpty()) return true;
            String needle = q.trim().toLowerCase(Locale.ROOT);
            return izena.toLowerCase(Locale.ROOT).contains(needle)
                    || kategoria.toLowerCase(Locale.ROOT).contains(needle)
                    || lasterbidea.toLowerCase(Locale.ROOT).contains(needle);
        }
    }

    private final List<KomandoAukera> komandoGuztiak;
    private final DefaultListModel<KomandoAukera> listModel = new DefaultListModel<>();
    private JTextField txtBilatu;
    private JList<KomandoAukera> listKomandoak;
    private JLabel lblHutsik;

    public KomandoPaletaElkarrizketa(Window owner, List<KomandoAukera> komandoak) {
        super(owner, I18n.t("cmd.dialog.title"), ModalityType.APPLICATION_MODAL);
        this.komandoGuztiak = komandoak != null ? new ArrayList<>(komandoak) : new ArrayList<>();
        UiTema.aplikatuLeihoEstiloa(this);
        osagaiakHasieratu();
        iragazi("");
        setSize(540, 410);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void osagaiakHasieratu() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTema.bgApp());

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UiTema.bgApp());
        root.setBorder(new EmptyBorder(14, 16, 12, 16));

        UiTema.TxartelPanela card = new UiTema.TxartelPanela(new BorderLayout(0, 8), 12);
        card.setBorder(new EmptyBorder(12, 14, 10, 14));

        txtBilatu = new JTextField();
        UiTema.estiloaEmanBilatzaileari(txtBilatu, I18n.t("cmd.search.ph"));
        txtBilatu.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtBilatu.setPreferredSize(new Dimension(0, 40));
        txtBilatu.setMinimumSize(new Dimension(0, 40));
        txtBilatu.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { iragazi(txtBilatu.getText()); }
            public void removeUpdate(DocumentEvent e) { iragazi(txtBilatu.getText()); }
            public void changedUpdate(DocumentEvent e) { iragazi(txtBilatu.getText()); }
        });
        txtBilatu.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    mugituHautaketa(1);
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    mugituHautaketa(-1);
                    e.consume();
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    exekutatuHautatua();
                    e.consume();
                }
            }
        });
        card.add(txtBilatu, BorderLayout.NORTH);

        listKomandoak = new JList<>(listModel);
        listKomandoak.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listKomandoak.setFixedCellHeight(44);
        listKomandoak.setBackground(UiTema.bgCard());
        listKomandoak.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setBorder(new EmptyBorder(6, 10, 6, 10));
            row.setBackground(isSelected ? UiTema.selectionBg() : UiTema.bgCard());

            Color iconCol = isSelected ? (UiTema.isModuIluna() ? UiTema.SKY_BRIGHT : UiTema.NAVY) : UiTema.textMuted();
            JLabel lblIk = new JLabel(UiTema.sortuIkonoa(value.getIkonoa(), 16, iconCol));
            lblIk.setPreferredSize(new Dimension(24, 24));
            row.add(lblIk, BorderLayout.WEST);

            JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            center.setOpaque(false);
            JLabel lblName = new JLabel(value.getIzena());
            lblName.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblName.setForeground(isSelected ? UiTema.selectionFg() : UiTema.textPrimary());
            center.add(lblName);

            if (!value.getKategoria().isEmpty()) {
                JLabel lblCat = UiTema.sortuTxapaEtiketa(value.getKategoria(), UiTema.surfaceMuted(), UiTema.textMuted());
                lblCat.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                center.add(lblCat);
            }
            row.add(center, BorderLayout.CENTER);

            if (!value.getLasterbidea().isEmpty()) {
                JLabel lblKey = UiTema.sortuTxapaEtiketa(value.getLasterbidea(), UiTema.skySoft(), UiTema.skyText());
                lblKey.setFont(new Font("Segoe UI", Font.BOLD, 10));
                row.add(lblKey, BorderLayout.EAST);
            }
            return row;
        });

        listKomandoak.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    exekutatuHautatua();
                }
            }
        });
        listKomandoak.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    exekutatuHautatua();
                    e.consume();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(listKomandoak);
        scroll.setBorder(BorderFactory.createLineBorder(UiTema.borderLight()));
        scroll.getViewport().setBackground(UiTema.bgCard());
        card.add(scroll, BorderLayout.CENTER);

        lblHutsik = new JLabel(I18n.t("cmd.empty"), SwingConstants.CENTER);
        lblHutsik.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHutsik.setForeground(UiTema.textMuted());
        lblHutsik.setVisible(false);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(4, 2, 0, 2));
        JLabel lblHint = new JLabel(I18n.t("cmd.hint"));
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHint.setForeground(UiTema.textMuted());
        footer.add(lblHint, BorderLayout.WEST);
        footer.add(lblHutsik, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "itxi");
        getRootPane().getActionMap().put("itxi", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        SwingUtilities.invokeLater(() -> txtBilatu.requestFocusInWindow());
    }

    public void iragazi(String q) {
        listModel.clear();
        for (KomandoAukera k : komandoGuztiak) {
            if (k.batDator(q)) {
                listModel.addElement(k);
            }
        }
        if (listModel.isEmpty()) {
            lblHutsik.setVisible(true);
        } else {
            lblHutsik.setVisible(false);
            listKomandoak.setSelectedIndex(0);
        }
    }

    private void mugituHautaketa(int delta) {
        int size = listModel.getSize();
        if (size == 0) return;
        int cur = listKomandoak.getSelectedIndex();
        int next = cur < 0 ? 0 : Math.max(0, Math.min(size - 1, cur + delta));
        listKomandoak.setSelectedIndex(next);
        listKomandoak.ensureIndexIsVisible(next);
    }

    private void exekutatuHautatua() {
        KomandoAukera sel = listKomandoak.getSelectedValue();
        if (sel == null && !listModel.isEmpty()) {
            sel = listModel.getElementAt(0);
        }
        if (sel != null) {
            Runnable action = sel.getEkintza();
            dispose();
            if (action != null) {
                SwingUtilities.invokeLater(action);
            }
        }
    }

    JTextField getTxtBilatu() { return txtBilatu; }
    DefaultListModel<KomandoAukera> getListModel() { return listModel; }
}
