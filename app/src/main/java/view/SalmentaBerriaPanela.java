package view;

import model.ArtikuluMota;
import model.OrgakoLerroa;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SalmentaBerriaPanela extends JPanel {

    private JTextField txtBilatuProduktua;
    private JComboBox<String> cbMotaFiltroa;
    private JCheckBox chkStockDutenak;
    private JTable taulaKatalogoa;
    private DefaultTableModel katalogoEredua;
    private JLabel lblHautatuaInfo;

    private JSpinner spKantitatea;
    private JTextField txtData;
    private JButton btnGehituOrgara, btnHanditu, btnGutxitu, btnKenduLerroa, btnGarbituOrga,
            btnUtziItxaronean, btnItxaronekoak, btnBukatuSalmenta, btnAtzera, btnEskudiruZehatza;
    private JLabel lblTotala, lblOrgaKopurua, lblItzultzekoa, lblItxaronekoTxapa;
    private JTextField txtJasotakoa;
    private JTable taulaOrga;
    private DefaultTableModel taulaEredua;

    private List<ProduktuAukera> produktuGuztiak = new ArrayList<>();
    private final Map<String, ProduktuAukera> produktuMap = new LinkedHashMap<>();
    private final Map<String, Integer> itxaronekoJatorrizkoKantitateak = new LinkedHashMap<>();
    private double unekoaTotala = 0.0;
    private Integer unekoItxaronekoId = null;

    public SalmentaBerriaPanela() {
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UiTema.bgApp());
        setBorder(new EmptyBorder(14, 18, 12, 18));

        // --- GOIBURUA ---
        JPanel panelGoiburua = new JPanel(new BorderLayout());
        panelGoiburua.setOpaque(false);

        JPanel panelTituluak = new JPanel(new GridLayout(2, 1));
        panelTituluak.setOpaque(false);
        JLabel lblTitulo = new JLabel(I18n.t("pos.title"));
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(UiTema.textHeading());
        panelTituluak.add(lblTitulo);

        JLabel lblSubtitulo = new JLabel(I18n.t("pos.subtitle"));
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(UiTema.textMuted());
        panelTituluak.add(lblSubtitulo);
        panelGoiburua.add(panelTituluak, BorderLayout.WEST);

        // Itxaronekoen botoia + Data finkoa (ezin da aldatu) goiburuko eskuinean
        JPanel panelData = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        panelData.setOpaque(false);

        btnItxaronekoak = new JButton(
                I18n.tf("pos.hold.btn.list", 0),
                UiTema.sortuIkonoa(UiTema.Ikonoa.ITXARONEAN, 14, UiTema.textPrimary())
        );
        UiTema.estiloaEmanBotoiSekundarioari(btnItxaronekoak);
        btnItxaronekoak.setIconTextGap(6);
        doituBotoiZabalera(btnItxaronekoak, 170, 36);
        btnItxaronekoak.setToolTipText(I18n.t("pos.hold.btn.list.tooltip"));
        panelData.add(btnItxaronekoak);

        JLabel lblData = new JLabel(I18n.t("pos.date.label"));
        lblData.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblData.setForeground(UiTema.textPrimary());

        txtData = new JTextField(10);
        txtData.setText(LocalDate.now().toString());
        txtData.setEditable(false);
        txtData.setFocusable(false);
        txtData.setHorizontalAlignment(SwingConstants.CENTER);
        txtData.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtData.setBackground(UiTema.bgReadOnlyField());
        txtData.setForeground(UiTema.textPrimary());
        txtData.setPreferredSize(new Dimension(115, 34));
        panelData.add(lblData);
        panelData.add(txtData);
        panelGoiburua.add(panelData, BorderLayout.EAST);

        add(panelGoiburua, BorderLayout.NORTH);

        // --- ERDIKO BI ZUTABEKO GUNEA ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sortuKatalogoPanela(), sortuOrgaPanela());
        splitPane.setResizeWeight(0.54);
        splitPane.setDividerSize(10);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setContinuousLayout(true);

        add(splitPane, BorderLayout.CENTER);

        // --- OINA ---
        JPanel panelOina = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelOina.setOpaque(false);

        btnAtzera = new JButton(I18n.t("app.back"), UiTema.sortuIkonoa(UiTema.Ikonoa.ITZULI, 15, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnAtzera);
        btnAtzera.setIconTextGap(8);
        doituBotoiZabalera(btnAtzera, 140, 38);
        panelOina.add(btnAtzera);

        add(panelOina, BorderLayout.SOUTH);

        eguneratuBotoienEgoerak();
    }

    private JPanel sortuKatalogoPanela() {
        UiTema.TxartelPanela card = new UiTema.TxartelPanela(new BorderLayout(0, 10), 12);
        card.setBorder(new EmptyBorder(12, 14, 12, 14));
        card.setMinimumSize(new Dimension(420, 300));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel lblKat = new JLabel(I18n.t("pos.catalog.title"));
        lblKat.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblKat.setForeground(UiTema.textPrimary());
        titleRow.add(lblKat, BorderLayout.WEST);

        chkStockDutenak = new JCheckBox(I18n.t("pos.catalog.in.stock"));
        chkStockDutenak.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkStockDutenak.setForeground(UiTema.textMuted());
        chkStockDutenak.setOpaque(false);
        chkStockDutenak.addActionListener(e -> iragaziProduktuak());
        titleRow.add(chkStockDutenak, BorderLayout.EAST);
        top.add(titleRow);
        top.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel filterRow = new JPanel(new BorderLayout(8, 0));
        filterRow.setOpaque(false);

        txtBilatuProduktua = new JTextField();
        UiTema.estiloaEmanBilatzaileari(txtBilatuProduktua, I18n.t("pos.catalog.search.ph"));
        txtBilatuProduktua.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { iragaziProduktuak(); }
            public void removeUpdate(DocumentEvent e) { iragaziProduktuak(); }
            public void changedUpdate(DocumentEvent e) { iragaziProduktuak(); }
        });
        txtBilatuProduktua.addActionListener(e -> {
            if (taulaKatalogoa.getRowCount() > 0) {
                if (taulaKatalogoa.getSelectedRow() == -1) {
                    taulaKatalogoa.setRowSelectionInterval(0, 0);
                }
                if (btnGehituOrgara.isEnabled()) {
                    btnGehituOrgara.doClick();
                }
            }
        });
        filterRow.add(txtBilatuProduktua, BorderLayout.CENTER);

        cbMotaFiltroa = new JComboBox<>(ArtikuluMota.motaAukerak(true));
        UiTema.estiloaEmanComboari(cbMotaFiltroa);
        cbMotaFiltroa.setPreferredSize(new Dimension(148, 36));
        cbMotaFiltroa.addActionListener(e -> iragaziProduktuak());
        filterRow.add(cbMotaFiltroa, BorderLayout.EAST);

        top.add(filterRow);
        card.add(top, BorderLayout.NORTH);

        String[] zutabeak = {
                I18n.t("col.id"),
                I18n.t("col.article"),
                I18n.t("col.type"),
                I18n.t("col.price"),
                I18n.t("col.stock"),
                I18n.t("col.reserved"),
                I18n.t("col.stmin.short")
        };
        katalogoEredua = new DefaultTableModel(zutabeak, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taulaKatalogoa = sortuZabaleraEgokikoTaula(katalogoEredua);
        UiTema.estiloaEmanTaulari(taulaKatalogoa, 4, 6, -1, -1, 5);
        ezarriZutabeZabalera(taulaKatalogoa, 0, 64, 74);
        ezarriZutabeZabalera(taulaKatalogoa, 1, 145, 195);
        ezarriZutabeZabalera(taulaKatalogoa, 2, 76, 86);
        ezarriZutabeZabalera(taulaKatalogoa, 3, 84, 92);
        ezarriZutabeZabalera(taulaKatalogoa, 4, 56, 64);
        ezarriZutabeZabalera(taulaKatalogoa, 5, 98, 108);
        ezarriZutabeZabalera(taulaKatalogoa, 6, 56, 64);

        taulaKatalogoa.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                eguneratuHautatuaInfo();
                eguneratuBotoienEgoerak();
            }
        });

        taulaKatalogoa.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && taulaKatalogoa.getSelectedRow() != -1 && btnGehituOrgara.isEnabled()) {
                    btnGehituOrgara.doClick();
                }
            }
        });

        taulaKatalogoa.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "gehitu");
        taulaKatalogoa.getActionMap().put("gehitu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (taulaKatalogoa.getSelectedRow() != -1 && btnGehituOrgara.isEnabled()) {
                    btnGehituOrgara.doClick();
                }
            }
        });

        JScrollPane scrollKat = UiTema.sortuTaulaScroll(taulaKatalogoa, I18n.t("table.empty.catalog"));
        scrollKat.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        card.add(scrollKat, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(10, 8));
        bottom.setOpaque(false);

        lblHautatuaInfo = new JLabel(I18n.t("pos.catalog.selected.none"));
        lblHautatuaInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHautatuaInfo.setForeground(UiTema.textMuted());
        bottom.add(lblHautatuaInfo, BorderLayout.NORTH);

        JPanel addRow = new JPanel(new UiTema.WrapLayout(FlowLayout.RIGHT, 10, 4));
        addRow.setOpaque(false);

        JLabel lblKant = new JLabel(I18n.t("pos.catalog.qty.label"));
        lblKant.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKant.setForeground(UiTema.textPrimary());
        addRow.add(lblKant);

        spKantitatea = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        spKantitatea.setFont(new Font("Segoe UI", Font.BOLD, 13));
        spKantitatea.setPreferredSize(new Dimension(86, 38));
        spKantitatea.setMinimumSize(new Dimension(86, 38));
        addRow.add(spKantitatea);

        btnGehituOrgara = new JButton(I18n.t("pos.catalog.add"), UiTema.sortuIkonoa(UiTema.Ikonoa.GEHITU, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnGehituOrgara, UiTema.EMERALD_DARK, Color.WHITE);
        btnGehituOrgara.setIconTextGap(8);
        doituBotoiZabalera(btnGehituOrgara, 200, 38);
        addRow.add(btnGehituOrgara);

        bottom.add(addRow, BorderLayout.SOUTH);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private JPanel sortuOrgaPanela() {
        UiTema.TxartelPanela card = new UiTema.TxartelPanela(new BorderLayout(0, 10), 12);
        card.setBorder(new EmptyBorder(12, 14, 12, 14));
        card.setMinimumSize(new Dimension(410, 300));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);

        JLabel lblOrga = new JLabel(I18n.t("pos.cart.title"), UiTema.sortuIkonoa(UiTema.Ikonoa.SALMENTA, 17, UiTema.textHeading()), SwingConstants.LEFT);
        lblOrga.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblOrga.setForeground(UiTema.textHeading());
        lblOrga.setIconTextGap(8);
        header.add(lblOrga, BorderLayout.WEST);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        badges.setOpaque(false);
        lblItxaronekoTxapa = UiTema.sortuTxapaEtiketa("", UiTema.amberSoft(), UiTema.amberText());
        lblItxaronekoTxapa.setVisible(false);
        badges.add(lblItxaronekoTxapa);

        lblOrgaKopurua = UiTema.sortuTxapaEtiketa(I18n.t("pos.cart.items.zero"), UiTema.skySoft(), UiTema.skyText());
        badges.add(lblOrgaKopurua);
        header.add(badges, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        String[] zutabeak = {
                I18n.t("col.article.id"),
                I18n.t("col.product"),
                I18n.t("col.price"),
                I18n.t("col.qty.short"),
                I18n.t("col.subtotal")
        };
        taulaEredua = new DefaultTableModel(zutabeak, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taulaOrga = sortuZabaleraEgokikoTaula(taulaEredua);
        UiTema.estiloaEmanTaulari(taulaOrga, -1, -1, -1);
        ezarriZutabeZabalera(taulaOrga, 0, 64, 74);
        ezarriZutabeZabalera(taulaOrga, 1, 135, 190);
        ezarriZutabeZabalera(taulaOrga, 2, 82, 90);
        ezarriZutabeZabalera(taulaOrga, 3, 52, 60);
        ezarriZutabeZabalera(taulaOrga, 4, 90, 100);
        taulaOrga.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                eguneratuBotoienEgoerak();
            }
        });
        taulaEredua.addTableModelListener(e -> {
            eguneratuHautatuaInfo();
            eguneratuBotoienEgoerak();
        });

        JScrollPane scrollOrga = UiTema.sortuTaulaScroll(taulaOrga, I18n.t("table.empty.cart"));
        scrollOrga.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        card.add(scrollOrga, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);

        JPanel actionsRow = new JPanel(new UiTema.WrapLayout(FlowLayout.LEFT, 8, 4));
        actionsRow.setOpaque(false);
        actionsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnGutxitu = new JButton("-1");
        UiTema.estiloaEmanBotoiSekundarioari(btnGutxitu);
        doituBotoiZabalera(btnGutxitu, 56, 34);
        btnGutxitu.setToolTipText(I18n.t("pos.cart.btn.dec.tooltip"));

        btnHanditu = new JButton("+1");
        UiTema.estiloaEmanBotoiSekundarioari(btnHanditu);
        doituBotoiZabalera(btnHanditu, 56, 34);
        btnHanditu.setToolTipText(I18n.t("pos.cart.btn.inc.tooltip"));

        btnKenduLerroa = new JButton(I18n.t("pos.cart.btn.remove"), UiTema.sortuIkonoa(UiTema.Ikonoa.KENDU, 13, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnKenduLerroa, new Color(234, 88, 12), Color.WHITE);
        btnKenduLerroa.setIconTextGap(5);
        doituBotoiZabalera(btnKenduLerroa, 108, 34);

        btnGarbituOrga = new JButton(I18n.t("pos.cart.btn.clear"), UiTema.sortuIkonoa(UiTema.Ikonoa.GARBITU, 12, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnGarbituOrga, UiTema.BTN_NEUTRAL, Color.WHITE);
        btnGarbituOrga.setIconTextGap(6);
        doituBotoiZabalera(btnGarbituOrga, 148, 34);

        actionsRow.add(btnGutxitu);
        actionsRow.add(btnHanditu);
        actionsRow.add(btnKenduLerroa);
        actionsRow.add(btnGarbituOrga);
        bottom.add(actionsRow);
        bottom.add(Box.createRigidArea(new Dimension(0, 8)));

        // Kobrantza / Totala kutxa (bi lerrotan, elementurik estutu gabe)
        JPanel summaryBox = new JPanel();
        summaryBox.setLayout(new BoxLayout(summaryBox, BoxLayout.Y_AXIS));
        summaryBox.setBackground(UiTema.surfaceMuted());
        summaryBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTema.borderLight()),
                new EmptyBorder(10, 14, 10, 14)
        ));
        summaryBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel totalRow = new JPanel(new BorderLayout(10, 0));
        totalRow.setOpaque(false);
        totalRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        totalRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        lblItzultzekoa = new JLabel(I18n.t("pos.cart.change.empty"));
        lblItzultzekoa.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblItzultzekoa.setForeground(UiTema.textMuted());
        totalRow.add(lblItzultzekoa, BorderLayout.WEST);

        lblTotala = new JLabel(I18n.tf("pos.cart.total", 0.0), SwingConstants.RIGHT);
        lblTotala.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotala.setForeground(UiTema.textHeading());
        totalRow.add(lblTotala, BorderLayout.EAST);

        summaryBox.add(totalRow);
        summaryBox.add(Box.createRigidArea(new Dimension(0, 6)));

        JSeparator summarySep = new JSeparator(SwingConstants.HORIZONTAL);
        summarySep.setForeground(UiTema.borderLight());
        summarySep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        summarySep.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryBox.add(summarySep);
        summaryBox.add(Box.createRigidArea(new Dimension(0, 6)));

        JPanel cashRow = new JPanel(new UiTema.WrapLayout(FlowLayout.LEFT, 8, 4));
        cashRow.setOpaque(false);
        cashRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblJasota = new JLabel(I18n.t("pos.cart.cash.label"));
        lblJasota.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblJasota.setForeground(UiTema.textPrimary());
        txtJasotakoa = new JTextField(8);
        UiTema.estiloaEmanTestuEremuari(txtJasotakoa, I18n.t("pos.cart.cash.ph"), true);
        txtJasotakoa.setPreferredSize(new Dimension(112, 32));
        txtJasotakoa.setMinimumSize(new Dimension(112, 32));
        txtJasotakoa.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { kalkulatuItzultzekoa(); }
            public void removeUpdate(DocumentEvent e) { kalkulatuItzultzekoa(); }
            public void changedUpdate(DocumentEvent e) { kalkulatuItzultzekoa(); }
        });
        cashRow.add(lblJasota);
        cashRow.add(txtJasotakoa);

        btnEskudiruZehatza = sortuEskudiruTxipa(I18n.t("pos.cash.exact"), () -> {
            txtJasotakoa.setText(String.format(Locale.US, "%.2f", Math.max(0.0, unekoaTotala)));
        });
        cashRow.add(btnEskudiruZehatza);
        cashRow.add(sortuEskudiruTxipa("+5\u20AC", () -> gehituEskudirua(5.0)));
        cashRow.add(sortuEskudiruTxipa("+10\u20AC", () -> gehituEskudirua(10.0)));
        cashRow.add(sortuEskudiruTxipa("+20\u20AC", () -> gehituEskudirua(20.0)));
        cashRow.add(sortuEskudiruTxipa("+50\u20AC", () -> gehituEskudirua(50.0)));

        summaryBox.add(cashRow);

        bottom.add(summaryBox);
        bottom.add(Box.createRigidArea(new Dimension(0, 10)));

        btnUtziItxaronean = new JButton(I18n.t("pos.hold.btn.park"), UiTema.sortuIkonoa(UiTema.Ikonoa.ITXARONEAN, 15, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnUtziItxaronean, UiTema.AMBER_TEXT, Color.WHITE);
        btnUtziItxaronean.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnUtziItxaronean.setIconTextGap(6);
        doituBotoiZabalera(btnUtziItxaronean, 168, 44);
        btnUtziItxaronean.setToolTipText(I18n.t("pos.hold.btn.park.tooltip"));

        btnBukatuSalmenta = new JButton(I18n.t("pos.cart.finish"), UiTema.sortuIkonoa(UiTema.Ikonoa.ONDO, 16, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnBukatuSalmenta, UiTema.primaryActionBg(), Color.WHITE);
        btnBukatuSalmenta.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnBukatuSalmenta.setIconTextGap(8);
        doituBotoiZabalera(btnBukatuSalmenta, 195, 44);

        JPanel finishWrap = new JPanel(new BorderLayout(10, 0));
        finishWrap.setOpaque(false);
        finishWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        finishWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        finishWrap.add(btnUtziItxaronean, BorderLayout.WEST);
        finishWrap.add(btnBukatuSalmenta, BorderLayout.CENTER);
        bottom.add(finishWrap);

        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    public void berriztatuData() {
        txtData.setText(LocalDate.now().toString());
    }

    public void kargatuProduktuAukerak(List<ProduktuAukera> datuak) {
        this.produktuGuztiak = datuak != null ? new ArrayList<>(datuak) : new ArrayList<>();
        this.produktuMap.clear();
        for (ProduktuAukera p : this.produktuGuztiak) {
            if (p.getId() != null) {
                this.produktuMap.put(p.getId(), p);
            }
        }
        txtBilatuProduktua.setText("");
        cbMotaFiltroa.setSelectedIndex(0);
        chkStockDutenak.setSelected(false);
        iragaziProduktuak();
        eguneratuBotoienEgoerak();
    }

    private void iragaziProduktuak() {
        String q = txtBilatuProduktua.getText();
        String motaFiltroUi = cbMotaFiltroa != null && cbMotaFiltroa.getSelectedItem() != null
                ? cbMotaFiltroa.getSelectedItem().toString()
                : "Guztiak";
        String motaKanonikoa = ArtikuluMota.motaDatuBasera(motaFiltroUi);
        boolean stockSoil = chkStockDutenak != null && chkStockDutenak.isSelected();

        String hautatutaZegoenId = null;
        ProduktuAukera unekoa = getHautatutakoProduktua();
        if (unekoa != null) {
            hautatutaZegoenId = unekoa.getId();
        }

        katalogoEredua.setRowCount(0);
        for (ProduktuAukera p : produktuGuztiak) {
            if (!p.batDator(q)) {
                continue;
            }
            if (!"Guztiak".equalsIgnoreCase(motaKanonikoa) && !p.getMota().equalsIgnoreCase(motaKanonikoa)) {
                continue;
            }
            if (stockSoil && p.getStock() <= 0) {
                continue;
            }
            katalogoEredua.addRow(new Object[]{
                    p.getId(),
                    p.getIzena(),
                    ArtikuluMota.motaBistara(p.getMota()),
                    String.format(Locale.US, "%.2f", p.getPrezioa()),
                    p.getStock(),
                    p.getErreserbatuta(),
                    p.getStockMinimoa()
            });
        }

        boolean hautatuaAurkituta = hautatutaZegoenId != null && hautatuProduktuaKatalogoan(hautatutaZegoenId);
        if (!hautatuaAurkituta && taulaKatalogoa.getRowCount() > 0) {
            taulaKatalogoa.setRowSelectionInterval(0, 0);
        }
        eguneratuHautatuaInfo();
        eguneratuBotoienEgoerak();
    }

    public boolean hautatuProduktuaKatalogoan(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        for (int i = 0; i < katalogoEredua.getRowCount(); i++) {
            if (id.equalsIgnoreCase(String.valueOf(katalogoEredua.getValueAt(i, 0)))) {
                int viewRow = taulaKatalogoa.convertRowIndexToView(i);
                if (viewRow >= 0) {
                    taulaKatalogoa.setRowSelectionInterval(viewRow, viewRow);
                    taulaKatalogoa.scrollRectToVisible(taulaKatalogoa.getCellRect(viewRow, 0, true));
                    eguneratuHautatuaInfo();
                    eguneratuBotoienEgoerak();
                    return true;
                }
            }
        }
        return false;
    }

    public ProduktuAukera getHautatutakoProduktua() {
        int viewRow = taulaKatalogoa.getSelectedRow();
        if (viewRow == -1) {
            return null;
        }
        int modelRow = taulaKatalogoa.convertRowIndexToModel(viewRow);
        String id = String.valueOf(katalogoEredua.getValueAt(modelRow, 0));
        return produktuMap.get(id);
    }

    public ProduktuAukera lortuProduktuaIdtik(String id) {
        return id != null ? produktuMap.get(id) : null;
    }

    private int getOrgakoKantitatea(String idProduktua) {
        if (idProduktua == null) return 0;
        for (int i = 0; i < taulaEredua.getRowCount(); i++) {
            if (idProduktua.equals(String.valueOf(taulaEredua.getValueAt(i, 0)))) {
                try {
                    return Integer.parseInt(String.valueOf(taulaEredua.getValueAt(i, 3)));
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }

    private void eguneratuHautatuaInfo() {
        ProduktuAukera p = getHautatutakoProduktua();
        if (p == null) {
            String none = I18n.t("pos.catalog.selected.none");
            lblHautatuaInfo.setText(none);
            lblHautatuaInfo.setToolTipText(null);
            lblHautatuaInfo.setForeground(UiTema.textMuted());
            return;
        }
        int organ = getOrgakoKantitatea(p.getId());
        int besteErr = lortuBesteErreserbatuta(p);
        int erabilgarriFisiko = Math.max(0, p.getStock() - organ);
        int erabilgarriLibre = Math.max(0, p.getStock() - besteErr - organ);
        String deskr = p.getDeskribapena().isEmpty() ? "" : ("  |  " + p.getDeskribapena());
        String resPart = besteErr > 0 ? I18n.tf("pos.catalog.reserved.part", besteErr) : "";

        String testua;
        Color kolorea;
        if (p.getStock() <= 0) {
            testua = I18n.tf("pos.catalog.out.of.stock", p.getId(), p.getIzena(), resPart + deskr);
            kolorea = UiTema.dangerText();
        } else if (erabilgarriFisiko <= 0) {
            testua = I18n.tf("pos.catalog.all.in.cart", p.getId(), p.getIzena(), organ, p.getStock()) + resPart;
            kolorea = UiTema.amberText();
        } else if (besteErr > 0 && erabilgarriLibre <= 0) {
            testua = I18n.tf("pos.catalog.reserved.only", p.getId(), p.getStock(), besteErr);
            kolorea = UiTema.amberText();
        } else {
            String cartPart = organ > 0 ? I18n.tf("pos.catalog.in.cart.part", organ) : "";
            testua = I18n.tf("pos.catalog.available", p.getId(), erabilgarriLibre, cartPart + resPart, deskr);
            kolorea = (besteErr > 0 && erabilgarriLibre <= p.getStockMinimoa())
                    ? UiTema.amberText()
                    : UiTema.emeraldText();
        }
        lblHautatuaInfo.setText("<html>" + eskapaHtml(testua) + "</html>");
        lblHautatuaInfo.setToolTipText(testua);
        lblHautatuaInfo.setForeground(kolorea);
    }

    private static String eskapaHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void eguneratuBotoienEgoerak() {
        ProduktuAukera selKat = getHautatutakoProduktua();
        boolean gehituAhal = selKat != null && (selKat.getStock() - getOrgakoKantitatea(selKat.getId())) > 0;
        btnGehituOrgara.setEnabled(gehituAhal);

        boolean orgaHutsik = taulaEredua.getRowCount() == 0;
        boolean orgaLerroaHautatuta = taulaOrga.getSelectedRow() != -1;
        btnGutxitu.setEnabled(orgaLerroaHautatuta);
        btnHanditu.setEnabled(orgaLerroaHautatuta);
        btnKenduLerroa.setEnabled(orgaLerroaHautatuta);
        btnGarbituOrga.setEnabled(!orgaHutsik);
        btnUtziItxaronean.setEnabled(!orgaHutsik);
        btnBukatuSalmenta.setEnabled(!orgaHutsik);
    }

    public void eguneratuOrgaLaburpena(double totala, int unitateGuztira) {
        this.unekoaTotala = totala;
        lblTotala.setText(I18n.tf("pos.cart.total", totala));
        int lerroKop = taulaEredua.getRowCount();
        lblOrgaKopurua.setText(lerroKop == 0
                ? I18n.t("pos.cart.items.zero")
                : I18n.tf("pos.cart.items.count", unitateGuztira, lerroKop));
        if (lerroKop == 0 && txtJasotakoa != null && !txtJasotakoa.getText().isEmpty()) {
            txtJasotakoa.setText("");
        }
        kalkulatuItzultzekoa();
        eguneratuHautatuaInfo();
        eguneratuBotoienEgoerak();
    }

    public Integer getUnekoItxaronekoId() {
        return unekoItxaronekoId;
    }

    public void ezarriUnekoItxaronekoId(Integer id) {
        this.unekoItxaronekoId = id;
        if (id == null || id <= 0) {
            itxaronekoJatorrizkoKantitateak.clear();
        }
        if (lblItxaronekoTxapa != null) {
            if (id != null && id > 0) {
                lblItxaronekoTxapa.setText(I18n.tf("pos.hold.badge.editing", id));
                lblItxaronekoTxapa.setVisible(true);
            } else {
                lblItxaronekoTxapa.setVisible(false);
            }
        }
        eguneratuHautatuaInfo();
    }

    public void ezarriItxaronekoJatorrizkoLerroak(List<OrgakoLerroa> lerroak) {
        itxaronekoJatorrizkoKantitateak.clear();
        if (lerroak != null) {
            for (OrgakoLerroa l : lerroak) {
                if (l.getIdProduktua() != null && l.getKantitatea() > 0) {
                    itxaronekoJatorrizkoKantitateak.merge(l.getIdProduktua(), l.getKantitatea(), Integer::sum);
                }
            }
        }
        eguneratuHautatuaInfo();
    }

    public Map<String, Integer> getItxaronekoJatorrizkoKantitateak() {
        return new LinkedHashMap<>(itxaronekoJatorrizkoKantitateak);
    }

    public void ezarriItxaronekoJatorrizkoKantitateak(Map<String, Integer> map) {
        itxaronekoJatorrizkoKantitateak.clear();
        if (map != null) {
            itxaronekoJatorrizkoKantitateak.putAll(map);
        }
        eguneratuHautatuaInfo();
    }

    public int lortuBesteErreserbatuta(ProduktuAukera p) {
        if (p == null) {
            return 0;
        }
        int jatorrizkoa = p.getId() != null ? itxaronekoJatorrizkoKantitateak.getOrDefault(p.getId(), 0) : 0;
        return Math.max(0, p.getErreserbatuta() - jatorrizkoa);
    }

    public int lortuErreserbarikGabeEskuragarri(ProduktuAukera p) {
        if (p == null) {
            return 0;
        }
        return Math.max(0, p.getStock() - lortuBesteErreserbatuta(p));
    }

    public void eguneratuItxaronekoKopurua(int kop) {
        if (btnItxaronekoak == null) return;
        btnItxaronekoak.setText(I18n.tf("pos.hold.btn.list", Math.max(0, kop)));
        if (kop > 0) {
            UiTema.estiloaEmanBotoiari(btnItxaronekoak, UiTema.AMBER_TEXT, Color.WHITE);
            btnItxaronekoak.setIcon(UiTema.sortuIkonoa(UiTema.Ikonoa.ITXARONEAN, 14, Color.WHITE));
        } else {
            UiTema.estiloaEmanBotoiSekundarioari(btnItxaronekoak);
            btnItxaronekoak.setIcon(UiTema.sortuIkonoa(UiTema.Ikonoa.ITXARONEAN, 14, UiTema.textPrimary()));
        }
        doituBotoiZabalera(btnItxaronekoak, 170, 36);
        btnItxaronekoak.revalidate();
    }

    public List<OrgakoLerroa> lortuOrgakoLerroak() {
        List<OrgakoLerroa> lerroak = new ArrayList<>();
        for (int i = 0; i < taulaEredua.getRowCount(); i++) {
            String id = String.valueOf(taulaEredua.getValueAt(i, 0));
            String izena = String.valueOf(taulaEredua.getValueAt(i, 1));
            double prezioa = Double.parseDouble(String.valueOf(taulaEredua.getValueAt(i, 2)));
            int kant = Integer.parseInt(String.valueOf(taulaEredua.getValueAt(i, 3)));
            lerroak.add(new OrgakoLerroa(id, izena, prezioa, kant));
        }
        return lerroak;
    }

    public void kargatuOrgakoLerroak(List<OrgakoLerroa> lerroak) {
        taulaEredua.setRowCount(0);
        double totala = 0.0;
        int unitateak = 0;
        if (lerroak != null) {
            for (OrgakoLerroa l : lerroak) {
                double sub = l.getPrezioa() * l.getKantitatea();
                taulaEredua.addRow(new Object[]{
                        l.getIdProduktua(),
                        l.getIzena(),
                        String.format(Locale.US, "%.2f", l.getPrezioa()),
                        l.getKantitatea(),
                        String.format(Locale.US, "%.2f", sub)
                });
                totala += sub;
                unitateak += l.getKantitatea();
            }
        }
        eguneratuOrgaLaburpena(totala, unitateak);
    }

    private static JTable sortuZabaleraEgokikoTaula(DefaultTableModel model) {
        return new JTable(model) {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                Container parent = getParent();
                return parent == null || getPreferredSize().width < parent.getWidth();
            }
        };
    }

    private static void ezarriZutabeZabalera(JTable taula, int colIndex, int minWidth, int prefWidth) {
        var col = taula.getColumnModel().getColumn(colIndex);
        col.setMinWidth(minWidth);
        col.setPreferredWidth(prefWidth);
    }

    private static void doituBotoiZabalera(JButton btn, int minWidth, int height) {
        if (btn == null) return;
        btn.setPreferredSize(null);
        Dimension pref = btn.getPreferredSize();
        int width = Math.max(minWidth, pref.width + 16);
        Dimension size = new Dimension(width, height);
        btn.setPreferredSize(size);
        btn.setMinimumSize(size);
    }

    private JButton sortuEskudiruTxipa(String testua, Runnable ekintza) {
        JButton b = new JButton(testua);
        UiTema.estiloaEmanTxipBotoiari(b);
        b.addActionListener(e -> ekintza.run());
        return b;
    }

    private void gehituEskudirua(double gehikuntza) {
        double unekoa = 0.0;
        if (txtJasotakoa != null) {
            String raw = txtJasotakoa.getText().trim().replace("\u20AC", "").replace(",", ".");
            if (!raw.isEmpty()) {
                try {
                    unekoa = Math.max(0.0, Double.parseDouble(raw));
                } catch (NumberFormatException ignored) {
                    unekoa = 0.0;
                }
            }
            txtJasotakoa.setText(String.format(Locale.US, "%.2f", unekoa + gehikuntza));
        }
    }

    private void kalkulatuItzultzekoa() {
        if (txtJasotakoa == null || lblItzultzekoa == null) return;
        String raw = txtJasotakoa.getText().trim().replace("\u20AC", "").replace(",", ".");
        if (raw.isEmpty()) {
            lblItzultzekoa.setText(I18n.t("pos.cart.change.empty"));
            lblItzultzekoa.setForeground(UiTema.textMuted());
            return;
        }
        try {
            double jasotakoa = Double.parseDouble(raw);
            double diff = jasotakoa - unekoaTotala;
            if (diff >= -0.001) {
                lblItzultzekoa.setText(I18n.tf("pos.cart.change.ok", Math.max(0.0, diff)));
                lblItzultzekoa.setForeground(UiTema.emeraldText());
            } else {
                lblItzultzekoa.setText(I18n.tf("pos.cart.change.missing", Math.abs(diff)));
                lblItzultzekoa.setForeground(UiTema.dangerText());
            }
        } catch (NumberFormatException ex) {
            lblItzultzekoa.setText(I18n.t("pos.cart.change.invalid"));
            lblItzultzekoa.setForeground(UiTema.amberText());
        }
    }

    public JTable getTaulaKatalogoa() { return taulaKatalogoa; }
    public JTextField getTxtBilatuProduktua() { return txtBilatuProduktua; }
    public JComboBox<String> getCbMotaFiltroa() { return cbMotaFiltroa; }
    public JCheckBox getChkStockDutenak() { return chkStockDutenak; }
    public JSpinner getSpKantitatea() { return spKantitatea; }
    public JTextField getTxtData() { return txtData; }
    public JButton getBtnGehituOrgara() { return btnGehituOrgara; }
    public JButton getBtnHanditu() { return btnHanditu; }
    public JButton getBtnGutxitu() { return btnGutxitu; }
    public JButton getBtnKenduLerroa() { return btnKenduLerroa; }
    public JButton getBtnGarbituOrga() { return btnGarbituOrga; }
    public JButton getBtnUtziItxaronean() { return btnUtziItxaronean; }
    public JButton getBtnItxaronekoak() { return btnItxaronekoak; }
    public JButton getBtnBukatuSalmenta() { return btnBukatuSalmenta; }
    public JButton getBtnAtzera() { return btnAtzera; }
    public JTable getTaulaOrga() { return taulaOrga; }
    public DefaultTableModel getTaulaEredua() { return taulaEredua; }
    public JLabel getLblTotala() { return lblTotala; }
    public JLabel getLblOrgaKopurua() { return lblOrgaKopurua; }
    public JTextField getTxtJasotakoa() { return txtJasotakoa; }
    public JLabel getLblItzultzekoa() { return lblItzultzekoa; }
    JButton getBtnEskudiruZehatza() { return btnEskudiruZehatza; }
}
