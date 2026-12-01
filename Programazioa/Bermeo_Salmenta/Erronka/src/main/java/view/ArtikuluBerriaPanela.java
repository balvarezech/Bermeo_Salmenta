package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class ArtikuluBerriaPanela extends JPanel {

    private final Color KOLORE_NAGUSIA = UiTema.NAVY;
    private final Color KOLORE_ZURIA = Color.WHITE;
    private final Color KOLORE_TESTUA = UiTema.TEXT_DARK;
    private final Color KOLORE_BORDEA = UiTema.BORDER_LIGHT;
    private final Color KOLORE_FONDOTXIKIA = UiTema.BG_APP;

    private JTextField txtId, txtIzena, txtPrezioa, txtStock, txtStockMinimoa, txtDeskribapena;
    private JComboBox<String> cbMota;
    private JButton btnSortuId, btnGorde, btnAtzera;
    private boolean idEskuzEditatua = false;

    public ArtikuluBerriaPanela() {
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
                new EmptyBorder(26, 36, 26, 36)
        ));
        card.setPreferredSize(new Dimension(640, 680));

        JLabel lblTitulo = new JLabel("ARTIKULU BERRIA ERREGISTRATU");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(KOLORE_NAGUSIA);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblTitulo);
        card.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel lblSubtitulo = new JLabel("Sortu ID pertsonalizatua (adib. LI-001, CD-001, SA-001...) edo erabili proposamena.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(UiTema.TEXT_MUTED);
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblSubtitulo);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        // Artikulu mota goian jartzen dugu ID proposamena errazteko
        String[] motak = {"Liburua", "CD", "Sarrera", "Kontserba", "Arropa", "Ticket", "Bestelakoak"};
        cbMota = new JComboBox<>(motak);
        card.add(sortuEremua("Artikulu Mota", cbMota));
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        // ID pertsonalizatua + Sortu ID botoia
        JPanel idPanel = new JPanel(new BorderLayout(8, 0));
        idPanel.setBackground(KOLORE_ZURIA);
        txtId = new JTextField();
        txtId.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtId.setPreferredSize(new Dimension(0, 36));
        txtId.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(KOLORE_BORDEA, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        txtId.setToolTipText("Adibidez: LI-001, CD-001, SA-001 edo kode pertsonalizatua");

        btnSortuId = new JButton("Sortu ID");
        UiTema.estiloaEmanBotoiari(btnSortuId, UiTema.SKY, Color.WHITE);
        btnSortuId.setPreferredSize(new Dimension(115, 36));

        idPanel.add(txtId, BorderLayout.CENTER);
        idPanel.add(btnSortuId, BorderLayout.EAST);

        JPanel idContainer = sortuEremua("Artikuluaren ID-a (LI = Liburua, CD = CDa, SA = Sarrera...)", idPanel);
        idContainer.setMaximumSize(new Dimension(Short.MAX_VALUE, 72));
        card.add(idContainer);
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        card.add(sortuEremua("Artikuluaren Izena", txtIzena = new JTextField()));
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        card.add(sortuEremua("Deskribapena", txtDeskribapena = new JTextField()));
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        JPanel filaDoble = new JPanel(new GridLayout(1, 2, 20, 0));
        filaDoble.setBackground(KOLORE_ZURIA);
        filaDoble.setMaximumSize(new Dimension(Short.MAX_VALUE, 72));
        filaDoble.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaDoble.add(sortuEremua("Prezioa (€)", txtPrezioa = new JTextField()));
        filaDoble.add(sortuEremua("Hasierako Stock-a", txtStock = new JTextField()));
        card.add(filaDoble);
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        card.add(sortuEremua("Stock Minimoa (Abisua)", txtStockMinimoa = new JTextField()));
        card.add(Box.createRigidArea(new Dimension(0, 22)));

        JPanel panelBotoiak = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelBotoiak.setBackground(KOLORE_ZURIA);
        panelBotoiak.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnGorde = new JButton("GORDE ARTIKULUA");
        UiTema.estiloaEmanBotoiari(btnGorde, KOLORE_NAGUSIA, Color.WHITE);
        btnGorde.setPreferredSize(new Dimension(190, 42));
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
        } else if (campo instanceof JComboBox) {
            campo.setPreferredSize(new Dimension(0, 36));
            campo.setBackground(KOLORE_ZURIA);
        }

        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    public boolean isIdEskuzEditatua() { return idEskuzEditatua; }
    public void setIdEskuzEditatua(boolean idEskuzEditatua) { this.idEskuzEditatua = idEskuzEditatua; }

    public JTextField getTxtId() { return txtId; }
    public JButton getBtnSortuId() { return btnSortuId; }
    public JTextField getTxtIzena() { return txtIzena; }
    public JTextField getTxtPrezioa() { return txtPrezioa; }
    public JTextField getTxtStock() { return txtStock; }
    public JTextField getTxtStockMinimoa() { return txtStockMinimoa; }
    public JTextField getTxtDeskribapena() { return txtDeskribapena; }
    public JComboBox<String> getCbMota() { return cbMota; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JButton getBtnGorde() { return btnGorde; }
}
