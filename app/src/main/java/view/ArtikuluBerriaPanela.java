package view;

import com.formdev.flatlaf.FlatClientProperties;
import dao.ProduktuaDAO;
import model.ArtikuluMota;
import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class ArtikuluBerriaPanela extends JPanel {

    private JTextField txtId, txtIzena, txtPrezioa, txtStock, txtStockMinimoa, txtDeskribapena;
    private JComboBox<String> cbMota;
    private JLabel lblIdBalidazioa;
    private JButton btnSortuId, btnGarbitu, btnGorde, btnAtzera;
    private boolean idEskuzEditatua = false;

    public ArtikuluBerriaPanela() {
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
        card.setMaximumSize(new Dimension(680, Integer.MAX_VALUE));

        JLabel lblTitulo = new JLabel(I18n.t("art.new.title"));
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(UiTema.textHeading());
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblTitulo);
        card.add(Box.createRigidArea(new Dimension(0, 4)));

        JLabel lblSubtitulo = new JLabel(I18n.t("art.new.subtitle"));
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(UiTema.textMuted());
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblSubtitulo);
        card.add(Box.createRigidArea(new Dimension(0, 18)));

        card.add(sortuAtalGoiburua(I18n.t("art.new.sec.id")));
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        cbMota = new JComboBox<>(ArtikuluMota.motaAukerak(false));
        UiTema.estiloaEmanComboari(cbMota);
        card.add(sortuEremua(I18n.t("art.new.type"), cbMota));
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        JPanel idPanel = new JPanel(new BorderLayout(8, 0));
        idPanel.setOpaque(false);
        txtId = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtId, I18n.t("art.new.id.ph"), false);
        txtId.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtId.setToolTipText(I18n.t("art.new.id.tooltip"));
        txtId.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { balidatuIdEremua(); }
            public void removeUpdate(DocumentEvent e) { balidatuIdEremua(); }
            public void changedUpdate(DocumentEvent e) { balidatuIdEremua(); }
        });

        btnSortuId = new JButton(I18n.t("art.new.id.btn"), UiTema.sortuIkonoa(UiTema.Ikonoa.EGUNERATU, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnSortuId, UiTema.SKY, Color.WHITE);
        btnSortuId.setIconTextGap(6);
        btnSortuId.setPreferredSize(new Dimension(132, 36));
        btnSortuId.setToolTipText(I18n.t("art.new.id.btn.tooltip"));

        idPanel.add(txtId, BorderLayout.CENTER);
        idPanel.add(btnSortuId, BorderLayout.EAST);

        JPanel idContainer = sortuEremua(I18n.t("art.new.id.label"), idPanel);
        idContainer.setMaximumSize(new Dimension(620, 68));
        card.add(idContainer);

        lblIdBalidazioa = new JLabel(" ");
        lblIdBalidazioa.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblIdBalidazioa.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblIdBalidazioa.setBorder(new EmptyBorder(3, 2, 10, 0));
        card.add(lblIdBalidazioa);

        txtIzena = new JTextField(36);
        UiTema.estiloaEmanTestuEremuari(txtIzena, I18n.t("art.new.name.ph"), true);
        card.add(sortuEremua(I18n.t("art.new.name"), txtIzena));
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        txtDeskribapena = new JTextField(36);
        UiTema.estiloaEmanTestuEremuari(txtDeskribapena, I18n.t("art.new.desc.ph"), true);
        card.add(sortuEremua(I18n.t("art.new.desc"), txtDeskribapena));
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(sortuAtalGoiburua(I18n.t("art.new.sec.pricing")));
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        JPanel filaHirukoitza = new JPanel(new GridLayout(1, 3, 14, 0));
        filaHirukoitza.setOpaque(false);
        filaHirukoitza.setMaximumSize(new Dimension(620, 68));
        filaHirukoitza.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPrezioa = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtPrezioa, "0.00", false);
        txtStock = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtStock, "0", false);
        txtStockMinimoa = new JTextField();
        UiTema.estiloaEmanTestuEremuari(txtStockMinimoa, "5", false);

        filaHirukoitza.add(sortuEremua(I18n.t("art.new.price"), txtPrezioa));
        filaHirukoitza.add(sortuEremua(I18n.t("art.new.stock"), txtStock));
        filaHirukoitza.add(sortuEremua(I18n.t("art.new.stmin"), txtStockMinimoa));
        card.add(filaHirukoitza);
        card.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel lblLaguntza = new JLabel(I18n.t("art.new.help"));
        lblLaguntza.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblLaguntza.setForeground(UiTema.textMuted());
        lblLaguntza.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblLaguntza);
        card.add(Box.createRigidArea(new Dimension(0, 22)));

        JPanel panelBotoiak = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBotoiak.setOpaque(false);
        panelBotoiak.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelBotoiak.setMaximumSize(new Dimension(620, 44));

        btnGarbitu = new JButton(I18n.t("app.clear"), UiTema.sortuIkonoa(UiTema.Ikonoa.GARBITU, 13, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnGarbitu);
        btnGarbitu.setIconTextGap(6);
        btnGarbitu.setPreferredSize(new Dimension(130, 42));

        btnGorde = new JButton(I18n.t("art.new.save"), UiTema.sortuIkonoa(UiTema.Ikonoa.ONDO, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnGorde, UiTema.primaryActionBg(), Color.WHITE);
        btnGorde.setIconTextGap(8);
        btnGorde.setPreferredSize(new Dimension(205, 42));

        panelBotoiak.add(btnGarbitu);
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
        balidatuIdEremua();
    }

    private void balidatuIdEremua() {
        if (txtId == null || lblIdBalidazioa == null) return;
        String txt = txtId.getText().trim();
        if (txt.isEmpty()) {
            lblIdBalidazioa.setText(I18n.t("art.new.id.help"));
            lblIdBalidazioa.setForeground(UiTema.textMuted());
            txtId.putClientProperty(FlatClientProperties.OUTLINE, null);
        } else if (ProduktuaDAO.baliozkoIdDa(txt)) {
            lblIdBalidazioa.setText(I18n.t("art.new.id.ok"));
            lblIdBalidazioa.setForeground(UiTema.emeraldText());
            txtId.putClientProperty(FlatClientProperties.OUTLINE, null);
        } else {
            lblIdBalidazioa.setText(I18n.t("art.new.id.bad"));
            lblIdBalidazioa.setForeground(UiTema.dangerText());
            txtId.putClientProperty(FlatClientProperties.OUTLINE, FlatClientProperties.OUTLINE_ERROR);
        }
    }

    public void garbituFormularioa() {
        txtIzena.setText("");
        txtDeskribapena.setText("");
        txtPrezioa.setText("");
        txtStock.setText("");
        txtStockMinimoa.setText("");
        idEskuzEditatua = false;
    }

    private JPanel sortuEremua(String titulua, JComponent campo) {
        JPanel p = new JPanel();
        p.setLayout(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(620, 64));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l = new JLabel(titulua);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTema.textPrimary());
        p.add(l, BorderLayout.NORTH);

        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    private JPanel sortuAtalGoiburua(String titulua) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(620, 22));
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
    public JButton getBtnGarbitu() { return btnGarbitu; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JButton getBtnGorde() { return btnGorde; }
    public JLabel getLblIdBalidazioa() { return lblIdBalidazioa; }
}
