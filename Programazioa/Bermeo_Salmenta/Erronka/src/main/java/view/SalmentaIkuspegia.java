package view;

import model.Erabiltzailea;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Locale;

public class SalmentaIkuspegia extends JFrame {

    private final Color KOLORE_ATZEKOA = UiTema.BG_APP;
    private final Color SIDEBAR_KOLOREA = UiTema.SLATE_DARK;
    private final Color SIDEBAR_HOVER = UiTema.SLATE_HOVER;
    private final Color KOLORE_TESTUA_SIDEBAR = new Color(226, 232, 240);
    private final Color KOLORE_AZPIMARRATUA = UiTema.SKY_BRIGHT;

    private CardLayout cardLayout;
    private JPanel panelEdukia;
    private JPanel panelMenuHasi;
    private JLabel dashboardTitle;
    private JLabel lblLogo;
    private JLabel lblErabIzenaSidebar;
    private String avatarHizkia = "S";

    private final JLabel[] lblKpiSalmentakGuztira = new JLabel[1];
    private final JLabel[] lblKpiGaurkoSalmentak = new JLabel[1];
    private final JLabel[] lblKpiArtikuluKopurua = new JLabel[1];
    private final JLabel[] lblKpiStockAbisuak = new JLabel[1];

    private JButton btnSalmentaBerria, btnArtikuluaBilatu, btnMugimenduakIkusi, btnIrten;

    private JComboBox<String> cbDenboraEpea;
    private DefaultListModel<String> salduenakEredua;

    public SalmentaIkuspegia() {
        btnIrten = new JButton();
        btnIrten.setVisible(false);
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setTitle("Salmenta Panela - Bermeoko Udala");
        setSize(1280, 820);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelNagusia = new JPanel(new BorderLayout());
        panelNagusia.setBackground(KOLORE_ATZEKOA);

        panelNagusia.add(sortuSidebar(), BorderLayout.WEST);

        JPanel panelZentroa = new JPanel(new BorderLayout());
        panelZentroa.add(sortuGoiburua(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        panelEdukia = new JPanel(cardLayout);
        panelEdukia.setBackground(KOLORE_ATZEKOA);

        panelMenuHasi = sortuDashboardPanela();
        panelEdukia.add(panelMenuHasi, "MENUA");

        panelZentroa.add(panelEdukia, BorderLayout.CENTER);
        panelNagusia.add(panelZentroa, BorderLayout.CENTER);

        add(panelNagusia);
    }

    private JPanel sortuSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_KOLOREA);
        sidebar.setPreferredSize(new Dimension(270, 0));
        sidebar.setMinimumSize(new Dimension(270, 0));
        sidebar.setMaximumSize(new Dimension(270, Integer.MAX_VALUE));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0, 0, 0, 50)));

        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        logoPanel.setBackground(SIDEBAR_KOLOREA);
        logoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblLogo = new JLabel();
        lblLogo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        ImageIcon logo = UiTema.kargatuLogoa(225, 85);
        if (logo != null) {
            lblLogo.setIcon(logo);
        } else {
            lblLogo.setText("BERMEOKO UDALA");
            lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
            lblLogo.setForeground(Color.WHITE);
        }
        logoPanel.add(lblLogo);

        sidebar.add(logoPanel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        btnSalmentaBerria = sortuSidebarBotoia("Salmenta Berria");
        btnArtikuluaBilatu = sortuSidebarBotoia("Bilatu");
        btnMugimenduakIkusi = sortuSidebarBotoia("Mugimenduak");

        gehituKategoriaMenuari(sidebar, "SALMENTAK");
        sidebar.add(btnSalmentaBerria);

        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        gehituKategoriaMenuari(sidebar, "ARTIKULUAK");
        sidebar.add(btnArtikuluaBilatu);

        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        gehituKategoriaMenuari(sidebar, "MUGIMENDUAK");
        sidebar.add(btnMugimenduakIkusi);

        sidebar.add(Box.createVerticalGlue());

        JPanel userPanel = new JPanel(new BorderLayout(10, 0));
        userPanel.setBackground(SIDEBAR_KOLOREA);
        userPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(255, 255, 255, 30)),
                new EmptyBorder(15, 20, 15, 20)
        ));
        userPanel.setMinimumSize(new Dimension(270, 75));
        userPanel.setPreferredSize(new Dimension(270, 75));
        userPanel.setMaximumSize(new Dimension(270, 75));
        userPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        userPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel avatar = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiTema.SKY_BRIGHT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(avatarHizkia, (getWidth() - fm.stringWidth(avatarHizkia)) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(40, 40));
        userPanel.add(avatar, BorderLayout.WEST);

        lblErabIzenaSidebar = new JLabel("<html><b style='font-size: 13px; color: #f8fafc;'>Saltzailea</b><br><span style='color: #94a3b8; font-size: 11px;'>Konektatuta \u25BC</span></html>");
        userPanel.add(lblErabIzenaSidebar, BorderLayout.CENTER);

        JPopupMenu popupMenu = new JPopupMenu();
        popupMenu.setBackground(Color.WHITE);
        popupMenu.setBorder(BorderFactory.createLineBorder(UiTema.BORDER_LIGHT));

        JMenuItem itemIrten = new JMenuItem("Saioa Itxi");
        itemIrten.setFont(new Font("Segoe UI", Font.BOLD, 13));
        itemIrten.setBackground(Color.WHITE);
        itemIrten.setForeground(UiTema.DANGER);
        itemIrten.setBorder(new EmptyBorder(10, 25, 10, 25));
        itemIrten.setCursor(new Cursor(Cursor.HAND_CURSOR));
        itemIrten.addActionListener(e -> {
            if (btnIrten != null) {
                btnIrten.doClick();
            }
        });
        popupMenu.add(itemIrten);

        userPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                popupMenu.show(userPanel, 15, -popupMenu.getPreferredSize().height);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                userPanel.setBackground(SIDEBAR_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                userPanel.setBackground(SIDEBAR_KOLOREA);
            }
        });

        sidebar.add(userPanel);
        return sidebar;
    }

    private void gehituKategoriaMenuari(JPanel sidebar, String testua) {
        JLabel label = new JLabel(testua);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(new Color(148, 163, 184));
        label.setBorder(new EmptyBorder(5, 25, 5, 20));

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(SIDEBAR_KOLOREA);
        p.setMaximumSize(new Dimension(270, 25));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(label, BorderLayout.WEST);
        sidebar.add(p);
    }

    private JButton sortuSidebarBotoia(String testua) {
        JButton btn = new JButton(testua) {
            @Override
            protected void paintComponent(Graphics g) {
                boolean active = Boolean.TRUE.equals(getClientProperty("active"));
                g.setColor((getModel().isRollover() || active) ? SIDEBAR_HOVER : SIDEBAR_KOLOREA);
                g.fillRect(0, 0, getWidth(), getHeight());

                if (getModel().isRollover() || active) {
                    g.setColor(KOLORE_AZPIMARRATUA);
                    g.fillRect(0, 0, 4, getHeight());
                }

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor((getModel().isRollover() || active) ? KOLORE_AZPIMARRATUA : new Color(100, 116, 139));
                g2.fillOval(22, getHeight() / 2 - 4, 8, 8);
                g2.dispose();

                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(KOLORE_TESTUA_SIDEBAR);
        btn.setBackground(SIDEBAR_KOLOREA);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 45, 12, 20));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(270, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        return btn;
    }

    private JPanel sortuGoiburua() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTema.BORDER_LIGHT),
                new EmptyBorder(18, 30, 18, 30)
        ));

        dashboardTitle = new JLabel("Bermeoko Udala - Salmenta Arloa");
        dashboardTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dashboardTitle.setForeground(UiTema.TEXT_DARK);
        p.add(dashboardTitle, BorderLayout.WEST);

        return p;
    }

    private JPanel sortuDashboardPanela() {
        JPanel dashboard = new JPanel(new BorderLayout());
        dashboard.setBackground(KOLORE_ATZEKOA);

        JPanel centerContent = new JPanel();
        centerContent.setLayout(new BoxLayout(centerContent, BoxLayout.Y_AXIS));
        centerContent.setBackground(KOLORE_ATZEKOA);
        centerContent.setBorder(new EmptyBorder(32, 45, 32, 45));

        JLabel welcomeTitle = new JLabel("Ongi Etorri Salmenta Sistemara");
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeTitle.setForeground(UiTema.SLATE_DARK);
        welcomeTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Nabigatu ezkerreko menuko aukerak erabiliz zure ekintzak burutzeko.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(UiTema.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 18, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(1100, 96));
        kpiRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        kpiRow.add(UiTema.sortuKpiTxartela("SALMENTAK GUZTIRA", "0.00 €", UiTema.NAVY, lblKpiSalmentakGuztira));
        kpiRow.add(UiTema.sortuKpiTxartela("GAURKO SALMENTAK", "0.00 €", UiTema.EMERALD, lblKpiGaurkoSalmentak));
        kpiRow.add(UiTema.sortuKpiTxartela("ARTIKULUAK KOP.", "0", UiTema.SKY, lblKpiArtikuluKopurua));
        kpiRow.add(UiTema.sortuKpiTxartela("STOCK ABISUAK", "0", UiTema.AMBER, lblKpiStockAbisuak));

        JPanel panelSalduenak = new JPanel(new BorderLayout());
        panelSalduenak.setBackground(Color.WHITE);
        panelSalduenak.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTema.BORDER_LIGHT),
                new EmptyBorder(20, 22, 20, 22)
        ));
        panelSalduenak.setMaximumSize(new Dimension(1100, 260));
        panelSalduenak.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel salduenakHeader = new JPanel(new BorderLayout());
        salduenakHeader.setOpaque(false);

        JLabel lblSalduenak = new JLabel("Produktu Salduenak");
        lblSalduenak.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSalduenak.setForeground(UiTema.TEXT_DARK);
        salduenakHeader.add(lblSalduenak, BorderLayout.WEST);

        cbDenboraEpea = new JComboBox<>(new String[]{"Azken hilabetea", "Azken 6 hilabeteak", "Azken urtea"});
        cbDenboraEpea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbDenboraEpea.setBackground(Color.WHITE);
        salduenakHeader.add(cbDenboraEpea, BorderLayout.EAST);

        panelSalduenak.add(salduenakHeader, BorderLayout.NORTH);

        salduenakEredua = new DefaultListModel<>();
        JList<String> listSalduenak = new JList<>(salduenakEredua);
        listSalduenak.setFont(new Font("Segoe UI", Font.BOLD, 14));
        listSalduenak.setForeground(UiTema.SLATE_DARK);
        listSalduenak.setSelectionBackground(Color.WHITE);
        listSalduenak.setSelectionForeground(UiTema.SLATE_DARK);
        listSalduenak.setFixedCellHeight(30);

        JScrollPane scrollSalduenak = new JScrollPane(listSalduenak);
        scrollSalduenak.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        scrollSalduenak.getViewport().setBackground(Color.WHITE);
        panelSalduenak.add(scrollSalduenak, BorderLayout.CENTER);

        centerContent.add(welcomeTitle);
        centerContent.add(Box.createRigidArea(new Dimension(0, 6)));
        centerContent.add(subtitle);
        centerContent.add(Box.createRigidArea(new Dimension(0, 24)));
        centerContent.add(kpiRow);
        centerContent.add(Box.createRigidArea(new Dimension(0, 24)));
        centerContent.add(panelSalduenak);

        dashboard.add(centerContent, BorderLayout.CENTER);
        return dashboard;
    }

    public void ezarriErabiltzailea(Erabiltzailea erab) {
        if (erab != null && erab.getIzena() != null && !erab.getIzena().trim().isEmpty()) {
            String izenOsoa = erab.getIzena() + (erab.getAbizena() != null ? " " + erab.getAbizena() : "");
            avatarHizkia = erab.getIzena().trim().substring(0, 1).toUpperCase(Locale.ROOT);
            lblErabIzenaSidebar.setText("<html><b style='font-size: 13px; color: #f8fafc;'>"
                    + izenOsoa + "</b><br><span style='color: #94a3b8; font-size: 11px;'>Saltzailea \u25BC</span></html>");
            repaint();
        }
    }

    public void eguneratuKpiak(double salmentakGuztira, double gaurkoSalmentak, int artikuluKopurua, int stockAbisuak) {
        lblKpiSalmentakGuztira[0].setText(String.format(Locale.US, "%.2f €", salmentakGuztira));
        lblKpiGaurkoSalmentak[0].setText(String.format(Locale.US, "%.2f €", gaurkoSalmentak));
        lblKpiArtikuluKopurua[0].setText(String.valueOf(artikuluKopurua));
        lblKpiStockAbisuak[0].setText(String.valueOf(stockAbisuak));
        lblKpiStockAbisuak[0].setForeground(stockAbisuak > 0 ? UiTema.DANGER : UiTema.EMERALD_DARK);
    }

    public void kargatuProduktuSalduenak(ArrayList<String> datuak) {
        salduenakEredua.clear();
        if (datuak != null && !datuak.isEmpty()) {
            for (int i = 0; i < datuak.size(); i++) {
                salduenakEredua.addElement((i + 1) + ". " + datuak.get(i));
            }
        } else {
            salduenakEredua.addElement("Ez dago salmentarik epe honetan.");
        }
    }

    public void erakutsiPanela(String izena) {
        cardLayout.show(panelEdukia, izena);

        if (dashboardTitle != null) {
            if ("MENUA".equals(izena)) dashboardTitle.setText("Bermeoko Udala - Salmenta Arloa");
            else if ("SALMENTA_BERRIA".equals(izena)) dashboardTitle.setText("Salmenta: Salmenta Berria");
            else if ("ARTIKULUA_BILATU".equals(izena)) dashboardTitle.setText("Salmenta: Artikuluak Bilatu");
            else if ("MUGIMENDUAK".equals(izena)) dashboardTitle.setText("Salmenta: Stock Mugimenduak");
            else dashboardTitle.setText("Salmenta: " + izena);
        }

        JButton[] buttons = {btnSalmentaBerria, btnArtikuluaBilatu, btnMugimenduakIkusi};
        for (JButton b : buttons) {
            if (b != null) b.putClientProperty("active", false);
        }

        if ("SALMENTA_BERRIA".equals(izena)) btnSalmentaBerria.putClientProperty("active", true);
        else if ("ARTIKULUA_BILATU".equals(izena)) btnArtikuluaBilatu.putClientProperty("active", true);
        else if ("MUGIMENDUAK".equals(izena)) btnMugimenduakIkusi.putClientProperty("active", true);

        for (JButton b : buttons) {
            if (b != null) b.repaint();
        }
    }

    public void gehituPanela(JPanel panela, String izena) {
        panelEdukia.add(panela, izena);
    }

    public JLabel getLblLogo() { return lblLogo; }
    public JComboBox<String> getCbDenboraEpea() { return cbDenboraEpea; }
    public JButton getBtnSalmentaBerria() { return btnSalmentaBerria; }
    public JButton getBtnArtikuluaBilatu() { return btnArtikuluaBilatu; }
    public JButton getBtnMugimenduakIkusi() { return btnMugimenduakIkusi; }
    public JButton getBtnIrten() { return btnIrten; }
}
