package view;

import model.Erabiltzailea;
import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SalmentaIkuspegia extends JFrame {

    private CardLayout cardLayout;
    private JPanel panelEdukia;
    private JPanel panelMenuHasi;
    private JLabel dashboardTitle;
    private JLabel lblAzpitituluGoiburua;
    private JLabel lblKargatzen;
    private JLabel lblStatusDb;
    private Timer erlojuTimer;
    private JLabel lblLogo;
    private JLabel lblOngiEtorri;
    private JPanel panelAbisuak;
    private JPanel panelOfflineAbisua;
    private SalmentaGrafikoPanela grafikoPanela;
    private String unekoPanela = "MENUA";
    private JLabel lblErabIzenaSidebar;
    private String avatarHizkia = "S";

    private final JLabel[] lblKpiSalmentakGuztira = new JLabel[1];
    private final JLabel[] lblKpiGaurkoSalmentak = new JLabel[1];
    private final JLabel[] lblKpiArtikuluKopurua = new JLabel[1];
    private final JLabel[] lblKpiStockAbisuak = new JLabel[1];

    private JButton btnHasiera, btnSalmentaBerria, btnArtikuluaBilatu, btnMugimenduakIkusi, btnIrten;
    private JButton btnEguneratuDashboard, btnGoiburukoEkintza, btnGaia, btnHizkuntza, btnProfila, btnKomandoak;

    private JComboBox<String> cbDenboraEpea;
    private DefaultListModel<String> salduenakEredua;

    private Runnable onKpiArtikuluakKlik;
    private Runnable onKpiStockAbisuakKlik;

    public SalmentaIkuspegia() {
        UiTema.aplikatuLeihoEstiloa(this);
        btnIrten = new JButton();
        btnIrten.setVisible(false);
        osagaiakHasieratu();
        konfiguratuLasterbideak();
    }

    private void osagaiakHasieratu() {
        setTitle(I18n.t("seller.window.title"));
        setSize(1280, 820);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelNagusia = new JPanel(new BorderLayout());
        panelNagusia.setBackground(UiTema.bgApp());

        panelNagusia.add(sortuSidebar(), BorderLayout.WEST);

        JPanel panelZentroa = new JPanel(new BorderLayout());
        JPanel panelGoikoa = new JPanel(new BorderLayout());
        panelGoikoa.add(sortuGoiburua(), BorderLayout.NORTH);
        panelOfflineAbisua = UiTema.sortuOfflineAbisuaPanela();
        panelGoikoa.add(panelOfflineAbisua, BorderLayout.SOUTH);
        panelZentroa.add(panelGoikoa, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        panelEdukia = new JPanel(cardLayout);
        panelEdukia.setBackground(UiTema.bgApp());

        panelMenuHasi = sortuDashboardPanela();
        panelEdukia.add(panelMenuHasi, "MENUA");

        panelZentroa.add(panelEdukia, BorderLayout.CENTER);

        JLabel[] dbOut = new JLabel[1];
        Timer[] timerOut = new Timer[1];
        panelZentroa.add(UiTema.sortuEgoeraBarra(I18n.t("status.shortcuts.seller"), dbOut, timerOut), BorderLayout.SOUTH);
        lblStatusDb = dbOut[0];
        erlojuTimer = timerOut[0];

        panelNagusia.add(panelZentroa, BorderLayout.CENTER);
        add(panelNagusia);
    }

    private JPanel sortuSidebar() {
        Color sidebarBg = UiTema.sidebarBg();
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(sidebarBg);
        sidebar.setPreferredSize(new Dimension(270, 0));
        sidebar.setMinimumSize(new Dimension(270, 0));
        sidebar.setMaximumSize(new Dimension(270, Integer.MAX_VALUE));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(255, 255, 255, 18)));

        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        logoPanel.setBackground(sidebarBg);
        logoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoPanel.setMaximumSize(new Dimension(270, 118));

        lblLogo = new JLabel();
        lblLogo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblLogo.setToolTipText(I18n.t("admin.logo.tooltip"));
        ImageIcon logo = UiTema.kargatuLogoa(206, 74);
        if (logo != null) {
            lblLogo.setIcon(logo);
        } else {
            lblLogo.setText(I18n.t("login.logo.fallback"));
            lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblLogo.setForeground(UiTema.NAVY);
        }
        logoPanel.add(UiTema.bilduLogoa(lblLogo, true));

        sidebar.add(logoPanel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));

        btnHasiera = sortuSidebarBotoia(I18n.t("admin.menu.home"), UiTema.Ikonoa.HASIERA, "F1");
        btnHasiera.putClientProperty("active", true);
        btnSalmentaBerria = sortuSidebarBotoia(I18n.t("seller.menu.new.sale"), UiTema.Ikonoa.SALMENTA, "F2");
        btnArtikuluaBilatu = sortuSidebarBotoia(I18n.t("admin.menu.search.article"), UiTema.Ikonoa.BILATU, "F3");
        btnMugimenduakIkusi = sortuSidebarBotoia(I18n.t("admin.menu.movements"), UiTema.Ikonoa.MUGIMENDUAK, null);

        sidebar.add(btnHasiera);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));

        gehituKategoriaMenuari(sidebar, I18n.t("seller.menu.cat.sales"));
        sidebar.add(btnSalmentaBerria);

        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        gehituKategoriaMenuari(sidebar, I18n.t("seller.menu.cat.articles"));
        sidebar.add(btnArtikuluaBilatu);

        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        gehituKategoriaMenuari(sidebar, I18n.t("seller.menu.cat.movements"));
        sidebar.add(btnMugimenduakIkusi);

        sidebar.add(Box.createVerticalGlue());

        JPanel userFooter = new JPanel(new BorderLayout(0, 10));
        userFooter.setBackground(sidebarBg);
        userFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(255, 255, 255, 28)),
                new EmptyBorder(14, 16, 16, 16)
        ));
        userFooter.setMinimumSize(new Dimension(270, 118));
        userFooter.setPreferredSize(new Dimension(270, 118));
        userFooter.setMaximumSize(new Dimension(270, 118));
        userFooter.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel userInfo = new JPanel(new BorderLayout(10, 0));
        userInfo.setOpaque(false);

        JLabel avatar = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(56, 189, 248, 55));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(UiTema.SKY);
                g2.fillOval(2, 2, getWidth() - 4, getHeight() - 4);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(avatarHizkia, (getWidth() - fm.stringWidth(avatarHizkia)) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(38, 38));
        userInfo.add(avatar, BorderLayout.WEST);

        lblErabIzenaSidebar = new JLabel("<html><b style='font-size: 13px; color: #f8fafc;'>"
                + I18n.t("role.title.seller") + "</b><br><span style='color: #94a3b8; font-size: 11px;'>TPV</span></html>");
        userInfo.add(lblErabIzenaSidebar, BorderLayout.CENTER);
        userFooter.add(userInfo, BorderLayout.CENTER);

        JPanel footerButtons = new JPanel(new GridLayout(1, 2, 8, 0));
        footerButtons.setOpaque(false);

        btnProfila = new JButton(I18n.t("profile.btn"), UiTema.sortuIkonoa(UiTema.Ikonoa.PROFILA, 13, new Color(224, 242, 254)));
        UiTema.estiloaEmanBotoiari(btnProfila, new Color(30, 58, 95), new Color(224, 242, 254));
        btnProfila.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnProfila.setMargin(new Insets(2, 6, 2, 6));
        btnProfila.setIconTextGap(5);
        btnProfila.setPreferredSize(new Dimension(0, 34));
        btnProfila.setToolTipText(I18n.t("profile.tooltip"));

        JButton btnSaioaItxiIkusgai = new JButton(I18n.t("app.logout"), UiTema.sortuIkonoa(UiTema.Ikonoa.IRTEN, 13, new Color(252, 165, 165)));
        UiTema.estiloaEmanBotoiari(btnSaioaItxiIkusgai, new Color(51, 65, 85), new Color(254, 226, 226));
        btnSaioaItxiIkusgai.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnSaioaItxiIkusgai.setMargin(new Insets(2, 6, 2, 6));
        btnSaioaItxiIkusgai.setIconTextGap(5);
        btnSaioaItxiIkusgai.setPreferredSize(new Dimension(0, 34));
        btnSaioaItxiIkusgai.addActionListener(e -> {
            if (btnIrten != null) {
                btnIrten.doClick();
            }
        });

        footerButtons.add(btnProfila);
        footerButtons.add(btnSaioaItxiIkusgai);
        userFooter.add(footerButtons, BorderLayout.SOUTH);

        sidebar.add(userFooter);
        return sidebar;
    }

    private void gehituKategoriaMenuari(JPanel sidebar, String testua) {
        JLabel label = new JLabel(testua);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(UiTema.SLATE_MUTED);
        label.setBorder(new EmptyBorder(4, 22, 4, 20));

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UiTema.sidebarBg());
        p.setMaximumSize(new Dimension(270, 22));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(label, BorderLayout.WEST);
        sidebar.add(p);
    }

    private JButton sortuSidebarBotoia(String testua, UiTema.Ikonoa ikonoa, String lasterbidea) {
        Icon iconNormal = UiTema.sortuIkonoa(ikonoa, 16, UiTema.SLATE_MUTED);
        Icon iconAktibo = UiTema.sortuIkonoa(ikonoa, 16, UiTema.SKY_BRIGHT);
        Color sidebarBg = UiTema.sidebarBg();
        Color sidebarHover = UiTema.sidebarHover();

        JButton btn = new JButton(testua, iconNormal) {
            @Override
            protected void paintComponent(Graphics g) {
                boolean active = Boolean.TRUE.equals(getClientProperty("active"));
                boolean hover = getModel().isRollover();

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(sidebarBg);
                g2.fillRect(0, 0, getWidth(), getHeight());

                if (active || hover) {
                    g2.setColor(active ? UiTema.SIDEBAR_ACTIVE : sidebarHover);
                    g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 10, 10);
                    if (active) {
                        g2.setColor(UiTema.SKY_BRIGHT);
                        g2.fillRoundRect(10, 8, 3, getHeight() - 16, 3, 3);
                    }
                }

                setIcon((active || hover) ? iconAktibo : iconNormal);
                setForeground(active ? Color.WHITE : new Color(226, 232, 240));
                setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
                g2.dispose();

                super.paintComponent(g);

                if (lasterbidea != null && !lasterbidea.isEmpty()) {
                    Graphics2D gHint = (Graphics2D) g.create();
                    gHint.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    gHint.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    FontMetrics fm = gHint.getFontMetrics();
                    int tw = fm.stringWidth(lasterbidea);
                    gHint.setColor(active ? new Color(125, 211, 252, 200) : new Color(148, 163, 184, 140));
                    gHint.drawString(lasterbidea, getWidth() - tw - 22, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    gHint.dispose();
                }
            }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(sidebarBg);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);
        btn.setBorder(new EmptyBorder(8, 22, 8, 22));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(270, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        return btn;
    }

    private JPanel sortuGoiburua() {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setBackground(UiTema.bgHeader());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTema.borderLight()),
                new EmptyBorder(12, 26, 12, 26)
        ));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        dashboardTitle = new JLabel(I18n.t("seller.header"));
        dashboardTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dashboardTitle.setForeground(UiTema.textPrimary());

        lblAzpitituluGoiburua = new JLabel(I18n.t("seller.breadcrumb.home"));
        lblAzpitituluGoiburua.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAzpitituluGoiburua.setForeground(UiTema.textMuted());

        left.add(dashboardTitle);
        left.add(Box.createRigidArea(new Dimension(0, 2)));
        left.add(lblAzpitituluGoiburua);
        p.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        lblKargatzen = UiTema.sortuTxapaEtiketa(I18n.t("app.loading"), UiTema.skySoft(), UiTema.skyText());
        lblKargatzen.setVisible(false);
        right.add(lblKargatzen);

        btnKomandoak = new JButton(I18n.t("cmd.trigger.label"), UiTema.sortuIkonoa(UiTema.Ikonoa.KOMANDOA, 13, UiTema.textMuted()));
        UiTema.estiloaEmanBotoiSekundarioari(btnKomandoak);
        btnKomandoak.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnKomandoak.setForeground(UiTema.textMuted());
        btnKomandoak.setIconTextGap(6);
        Dimension cmdPref = btnKomandoak.getPreferredSize();
        btnKomandoak.setPreferredSize(new Dimension(Math.max(152, cmdPref.width + 8), 34));
        btnKomandoak.setToolTipText(I18n.t("cmd.trigger.tooltip"));
        btnKomandoak.addActionListener(e -> irekiKomandoPaleta());
        right.add(btnKomandoak);

        JLabel lblDataChip = UiTema.sortuTxapaEtiketa(LocalDate.now().toString(), UiTema.surfaceMuted(), UiTema.textMuted());
        lblDataChip.setIcon(UiTema.sortuIkonoa(UiTema.Ikonoa.EGUTEGIA, 13, UiTema.textMuted()));
        lblDataChip.setIconTextGap(6);
        right.add(lblDataChip);

        btnHizkuntza = UiTema.sortuHizkuntzaBotoia();
        right.add(btnHizkuntza);

        btnGaia = UiTema.sortuGaiaBotoia();
        right.add(btnGaia);

        btnEguneratuDashboard = new JButton(I18n.t("app.refresh"), UiTema.sortuIkonoa(UiTema.Ikonoa.EGUNERATU, 14, UiTema.textPrimary()));
        UiTema.estiloaEmanBotoiSekundarioari(btnEguneratuDashboard);
        btnEguneratuDashboard.setPreferredSize(new Dimension(118, 34));
        btnEguneratuDashboard.setToolTipText(I18n.t("app.refresh.tooltip"));
        right.add(btnEguneratuDashboard);

        btnGoiburukoEkintza = new JButton(I18n.t("seller.cta.new.sale"), UiTema.sortuIkonoa(UiTema.Ikonoa.SALMENTA, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnGoiburukoEkintza, UiTema.EMERALD_DARK, Color.WHITE);
        btnGoiburukoEkintza.setPreferredSize(new Dimension(156, 34));
        btnGoiburukoEkintza.setToolTipText(I18n.t("seller.cta.new.sale.tooltip"));
        right.add(btnGoiburukoEkintza);

        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel sortuDashboardPanela() {
        JPanel dashboard = new JPanel(new BorderLayout());
        dashboard.setBackground(UiTema.bgApp());

        JPanel centerContent = new JPanel();
        centerContent.setLayout(new BoxLayout(centerContent, BoxLayout.Y_AXIS));
        centerContent.setBackground(UiTema.bgApp());
        centerContent.setBorder(new EmptyBorder(22, 34, 24, 34));

        JPanel welcomeRow = new JPanel(new BorderLayout());
        welcomeRow.setOpaque(false);
        welcomeRow.setMaximumSize(new Dimension(1200, 62));
        welcomeRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel welcomeText = new JPanel();
        welcomeText.setLayout(new BoxLayout(welcomeText, BoxLayout.Y_AXIS));
        welcomeText.setOpaque(false);

        lblOngiEtorri = new JLabel(I18n.t("seller.welcome.default"));
        lblOngiEtorri.setFont(new Font("Segoe UI", Font.BOLD, 25));
        lblOngiEtorri.setForeground(UiTema.textPrimary());

        JLabel subtitle = new JLabel(I18n.t("seller.subtitle"));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(UiTema.textMuted());

        welcomeText.add(lblOngiEtorri);
        welcomeText.add(Box.createRigidArea(new Dimension(0, 4)));
        welcomeText.add(subtitle);
        welcomeRow.add(welcomeText, BorderLayout.WEST);

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(1200, 112));
        kpiRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        kpiRow.add(UiTema.sortuKpiTxartela(I18n.t("dash.kpi.sales.total"), "0.00 \u20AC", I18n.t("dash.kpi.sales.total.sub"),
                UiTema.NAVY, UiTema.Ikonoa.SALMENTA, lblKpiSalmentakGuztira, null));
        kpiRow.add(UiTema.sortuKpiTxartela(I18n.t("dash.kpi.sales.today"), "0.00 \u20AC", I18n.t("dash.kpi.sales.today.sub"),
                UiTema.EMERALD, UiTema.Ikonoa.ONDO, lblKpiGaurkoSalmentak, null));
        kpiRow.add(UiTema.sortuKpiTxartela(I18n.t("dash.kpi.articles"), "0", I18n.t("dash.kpi.articles.sub"),
                UiTema.SKY, UiTema.Ikonoa.BILATU, lblKpiArtikuluKopurua, () -> {
                    if (onKpiArtikuluakKlik != null) onKpiArtikuluakKlik.run();
                }));
        kpiRow.add(UiTema.sortuKpiTxartela(I18n.t("dash.kpi.alerts"), "0", I18n.t("dash.kpi.alerts.sub"),
                UiTema.AMBER, UiTema.Ikonoa.KONTUZ, lblKpiStockAbisuak, () -> {
                    if (onKpiStockAbisuakKlik != null) onKpiStockAbisuakKlik.run();
                }));

        // EKINTZA AZKARRAK
        UiTema.TxartelPanela quickActionsCard = new UiTema.TxartelPanela(new BorderLayout(0, 10), 12);
        quickActionsCard.setBorder(new EmptyBorder(14, 18, 16, 18));
        quickActionsCard.setMaximumSize(new Dimension(1200, 108));
        quickActionsCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblEkintzak = new JLabel(I18n.t("dash.quick.title"));
        lblEkintzak.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblEkintzak.setForeground(UiTema.textMuted());
        quickActionsCard.add(lblEkintzak, BorderLayout.NORTH);

        JPanel quickGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        quickGrid.setOpaque(false);

        quickGrid.add(UiTema.sortuEkintzaTxartela(
                I18n.t("dash.quick.new.sale"), I18n.t("seller.menu.cat.sales"),
                UiTema.Ikonoa.SALMENTA, UiTema.EMERALD_DARK, () -> btnSalmentaBerria.doClick()));
        quickGrid.add(UiTema.sortuEkintzaTxartela(
                I18n.t("dash.quick.search"), I18n.t("seller.menu.cat.articles"),
                UiTema.Ikonoa.BILATU, UiTema.NAVY, () -> btnArtikuluaBilatu.doClick()));
        quickGrid.add(UiTema.sortuEkintzaTxartela(
                I18n.t("dash.quick.movements"), I18n.t("seller.menu.cat.movements"),
                UiTema.Ikonoa.MUGIMENDUAK, UiTema.SKY, () -> btnMugimenduakIkusi.doClick()));

        quickActionsCard.add(quickGrid, BorderLayout.CENTER);

        // SALMENTEN BILAKAERA GRAFIKOA (#20A)
        grafikoPanela = new SalmentaGrafikoPanela();

        // BEHEKO BI ZUTABEAK
        JPanel bottomGrid = new JPanel(new GridLayout(1, 2, 20, 0));
        bottomGrid.setOpaque(false);
        bottomGrid.setMaximumSize(new Dimension(1200, 340));
        bottomGrid.setPreferredSize(new Dimension(1000, 290));
        bottomGrid.setAlignmentX(Component.CENTER_ALIGNMENT);

        UiTema.TxartelPanela panelSalduenak = new UiTema.TxartelPanela(new BorderLayout(0, 12), 12);
        panelSalduenak.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel salduenakHeader = new JPanel(new BorderLayout());
        salduenakHeader.setOpaque(false);

        JLabel lblSalduenak = new JLabel(I18n.t("dash.top.title"));
        lblSalduenak.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSalduenak.setForeground(UiTema.textPrimary());
        salduenakHeader.add(lblSalduenak, BorderLayout.WEST);

        cbDenboraEpea = new JComboBox<>(new String[]{
                I18n.t("dash.top.1m"),
                I18n.t("dash.top.6m"),
                I18n.t("dash.top.12m")
        });
        UiTema.estiloaEmanComboari(cbDenboraEpea);
        cbDenboraEpea.setPreferredSize(new Dimension(170, 32));
        salduenakHeader.add(cbDenboraEpea, BorderLayout.EAST);

        panelSalduenak.add(salduenakHeader, BorderLayout.NORTH);

        salduenakEredua = new DefaultListModel<>();
        JList<String> listSalduenak = new JList<>(salduenakEredua);
        listSalduenak.setFixedCellHeight(38);
        listSalduenak.setBackground(UiTema.bgCard());
        listSalduenak.setCellRenderer(UiTema.sortuSalduenakRenderer());

        JScrollPane scrollSalduenak = new JScrollPane(listSalduenak);
        scrollSalduenak.setBorder(BorderFactory.createEmptyBorder());
        scrollSalduenak.getViewport().setBackground(UiTema.bgCard());
        panelSalduenak.add(scrollSalduenak, BorderLayout.CENTER);

        panelAbisuak = new JPanel(new BorderLayout());
        panelAbisuak.setOpaque(false);

        bottomGrid.add(panelSalduenak);
        bottomGrid.add(panelAbisuak);

        centerContent.add(welcomeRow);
        centerContent.add(Box.createRigidArea(new Dimension(0, 16)));
        centerContent.add(kpiRow);
        centerContent.add(Box.createRigidArea(new Dimension(0, 16)));
        centerContent.add(quickActionsCard);
        centerContent.add(Box.createRigidArea(new Dimension(0, 16)));
        centerContent.add(grafikoPanela);
        centerContent.add(Box.createRigidArea(new Dimension(0, 16)));
        centerContent.add(bottomGrid);

        JScrollPane mainScroll = new JScrollPane(centerContent);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        dashboard.add(mainScroll, BorderLayout.CENTER);
        return dashboard;
    }

    private void konfiguratuLasterbideak() {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "hasiera");
        am.put("hasiera", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnHasiera != null) btnHasiera.doClick();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "salmentaBerria");
        am.put("salmentaBerria", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnSalmentaBerria != null) btnSalmentaBerria.doClick();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0), "bilatu");
        am.put("bilatu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnArtikuluaBilatu != null) btnArtikuluaBilatu.doClick();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "eguneratu");
        am.put("eguneratu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (btnEguneratuDashboard != null) btnEguneratuDashboard.doClick();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_K, InputEvent.CTRL_DOWN_MASK), "komandoPaleta");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_K, InputEvent.META_DOWN_MASK), "komandoPaleta");
        am.put("komandoPaleta", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                irekiKomandoPaleta();
            }
        });
    }

    public void irekiKomandoPaleta() {
        List<KomandoPaletaElkarrizketa.KomandoAukera> list = new ArrayList<>();
        String catNav = I18n.t("cmd.cat.nav");
        String catAct = I18n.t("cmd.cat.action");
        String catPrefs = I18n.t("cmd.cat.prefs");

        list.add(new KomandoPaletaElkarrizketa.KomandoAukera(I18n.t("admin.menu.home"), catNav, "F1", UiTema.Ikonoa.HASIERA, () -> btnHasiera.doClick()));
        list.add(new KomandoPaletaElkarrizketa.KomandoAukera(I18n.t("seller.menu.new.sale"), catNav, "F2", UiTema.Ikonoa.SALMENTA, () -> btnSalmentaBerria.doClick()));
        list.add(new KomandoPaletaElkarrizketa.KomandoAukera(I18n.t("admin.menu.search.article"), catNav, "F3", UiTema.Ikonoa.BILATU, () -> btnArtikuluaBilatu.doClick()));
        list.add(new KomandoPaletaElkarrizketa.KomandoAukera(I18n.t("admin.menu.movements"), catNav, "", UiTema.Ikonoa.MUGIMENDUAK, () -> btnMugimenduakIkusi.doClick()));
        list.add(new KomandoPaletaElkarrizketa.KomandoAukera(I18n.t("cmd.act.refresh"), catAct, "F5", UiTema.Ikonoa.EGUNERATU, () -> btnEguneratuDashboard.doClick()));
        list.add(new KomandoPaletaElkarrizketa.KomandoAukera(I18n.t("cmd.act.theme"), catPrefs, "", UiTema.isModuIluna() ? UiTema.Ikonoa.GAIA_ARGIA : UiTema.Ikonoa.GAIA_ILUNA, () -> btnGaia.doClick()));
        list.add(new KomandoPaletaElkarrizketa.KomandoAukera(I18n.t("cmd.act.lang"), catPrefs, "", UiTema.Ikonoa.HIZKUNTZA, () -> btnHizkuntza.doClick()));
        list.add(new KomandoPaletaElkarrizketa.KomandoAukera(I18n.t("cmd.act.profile"), catPrefs, "", UiTema.Ikonoa.PROFILA, () -> btnProfila.doClick()));
        list.add(new KomandoPaletaElkarrizketa.KomandoAukera(I18n.t("cmd.act.logout"), catPrefs, "", UiTema.Ikonoa.IRTEN, () -> btnIrten.doClick()));

        KomandoPaletaElkarrizketa dlg = new KomandoPaletaElkarrizketa(this, list);
        dlg.setVisible(true);
    }

    public void ezarriErabiltzailea(Erabiltzailea erab) {
        if (erab != null && erab.getIzena() != null && !erab.getIzena().trim().isEmpty()) {
            String izenOsoa = erab.getIzena() + (erab.getAbizena() != null ? " " + erab.getAbizena() : "");
            avatarHizkia = erab.getIzena().trim().substring(0, 1).toUpperCase(Locale.ROOT);
            lblErabIzenaSidebar.setText("<html><b style='font-size: 13px; color: #f8fafc;'>"
                    + izenOsoa + "</b><br><span style='color: #94a3b8; font-size: 11px;'>"
                    + I18n.t("role.title.seller") + "</span></html>");
            if (lblOngiEtorri != null) {
                lblOngiEtorri.setText(I18n.tf("admin.welcome.user", erab.getIzena().trim()));
            }
            repaint();
        }
    }

    public void ezarriKonexioEgoera(boolean konektatuta) {
        if (panelOfflineAbisua != null) {
            panelOfflineAbisua.setVisible(!konektatuta);
            panelOfflineAbisua.revalidate();
            panelOfflineAbisua.repaint();
        }
        if (lblStatusDb != null) {
            lblStatusDb.setText(I18n.t(konektatuta ? "status.db.online" : "status.db.offline"));
            lblStatusDb.setForeground(konektatuta ? UiTema.emeraldText() : UiTema.amberText());
            lblStatusDb.setIcon(UiTema.sortuIkonoa(
                    konektatuta ? UiTema.Ikonoa.ONDO : UiTema.Ikonoa.KONTUZ,
                    12,
                    konektatuta ? UiTema.emeraldText() : UiTema.amberText()
            ));
        }
    }

    public void ezarriKargatzen(boolean kargatzen) {
        if (lblKargatzen != null) {
            lblKargatzen.setVisible(kargatzen);
        }
        if (btnEguneratuDashboard != null) {
            btnEguneratuDashboard.setEnabled(!kargatzen);
        }
    }

    public void erakutsiEgoera(String mezua, boolean errorea) {
        UiTema.erakutsiToast(this, mezua, errorea);
    }

    public void eguneratuKpiak(double salmentakGuztira, double gaurkoSalmentak, int artikuluKopurua, int stockAbisuak) {
        lblKpiSalmentakGuztira[0].setText(String.format(Locale.US, "%.2f \u20AC", salmentakGuztira));
        lblKpiGaurkoSalmentak[0].setText(String.format(Locale.US, "%.2f \u20AC", gaurkoSalmentak));
        lblKpiArtikuluKopurua[0].setText(String.valueOf(artikuluKopurua));
        lblKpiStockAbisuak[0].setText(String.valueOf(stockAbisuak));
        lblKpiStockAbisuak[0].setForeground(stockAbisuak > 0 ? UiTema.dangerText() : UiTema.emeraldText());
    }

    public void kargatuProduktuSalduenak(ArrayList<String> datuak) {
        salduenakEredua.clear();
        if (datuak != null && !datuak.isEmpty()) {
            for (int i = 0; i < datuak.size(); i++) {
                salduenakEredua.addElement("#" + (i + 1) + " " + datuak.get(i));
            }
        } else {
            salduenakEredua.addElement(I18n.t("dash.top.empty"));
        }
    }

    public void kargatuAbisuak(ArrayList<String> abisuak) {
        if (panelAbisuak == null) return;
        panelAbisuak.removeAll();

        UiTema.TxartelPanela mainPanel = new UiTema.TxartelPanela(new BorderLayout(0, 12), 12);
        mainPanel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel(I18n.t("dash.alerts.title.seller"));
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(UiTema.textPrimary());
        header.add(title, BorderLayout.WEST);

        int kop = abisuak != null ? abisuak.size() : 0;
        JLabel badgeKop = UiTema.sortuTxapaEtiketa(
                kop == 0 ? I18n.t("dash.alerts.ok.badge") : I18n.tf("dash.alerts.count.badge", kop),
                kop == 0 ? UiTema.emeraldSoft() : UiTema.amberSoft(),
                kop == 0 ? UiTema.emeraldText() : UiTema.amberText()
        );
        header.add(badgeKop, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(UiTema.bgCard());

        if (abisuak == null || abisuak.isEmpty()) {
            JLabel lblOndo = new JLabel(I18n.t("dash.alerts.ok.seller"),
                    UiTema.sortuIkonoa(UiTema.Ikonoa.ONDO, 16, UiTema.emeraldText()), SwingConstants.LEFT);
            lblOndo.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblOndo.setForeground(UiTema.emeraldText());
            lblOndo.setIconTextGap(8);
            lblOndo.setBorder(new EmptyBorder(12, 0, 0, 0));
            listPanel.add(lblOndo);
        } else {
            for (String abisu : abisuak) {
                boolean hutsa = abisu.contains("Stock: 0 ");
                JPanel itemRow = new JPanel(new BorderLayout(10, 0));
                itemRow.setBackground(UiTema.bgCard());
                itemRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                itemRow.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, UiTema.borderLight()),
                        new EmptyBorder(6, 0, 6, 0)
                ));

                JLabel badge = UiTema.sortuTxapaEtiketa(
                        I18n.t(hutsa ? "dash.alerts.out" : "dash.alerts.low"),
                        hutsa ? UiTema.dangerSoft() : UiTema.amberSoft(),
                        hutsa ? UiTema.dangerText() : UiTema.amberText()
                );
                badge.setPreferredSize(new Dimension(82, 24));
                itemRow.add(badge, BorderLayout.WEST);

                JLabel l = new JLabel(abisu);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                l.setForeground(UiTema.textPrimary());
                l.setToolTipText(abisu);
                itemRow.add(l, BorderLayout.CENTER);

                listPanel.add(itemRow);
            }
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UiTema.bgCard());
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        mainPanel.add(scroll, BorderLayout.CENTER);

        panelAbisuak.add(mainPanel, BorderLayout.CENTER);
        panelAbisuak.revalidate();
        panelAbisuak.repaint();
    }

    public void erakutsiPanela(String izena) {
        this.unekoPanela = izena;
        cardLayout.show(panelEdukia, izena);

        if (dashboardTitle != null) {
            String rootName = I18n.t("seller.breadcrumb.root");
            String breadcrumb;
            if ("MENUA".equals(izena)) {
                dashboardTitle.setText(I18n.t("seller.header"));
                breadcrumb = I18n.t("seller.breadcrumb.home");
            } else if ("SALMENTA_BERRIA".equals(izena)) {
                dashboardTitle.setText(I18n.t("seller.menu.new.sale"));
                breadcrumb = I18n.t("seller.breadcrumb.pos");
            } else if ("ARTIKULUA_BILATU".equals(izena)) {
                dashboardTitle.setText(I18n.t("admin.menu.search.article"));
                breadcrumb = I18n.t("seller.breadcrumb.search");
            } else if ("MUGIMENDUAK".equals(izena)) {
                dashboardTitle.setText(I18n.t("admin.menu.movements"));
                breadcrumb = I18n.t("seller.breadcrumb.movements");
            } else {
                dashboardTitle.setText(izena);
                breadcrumb = rootName + "  \u203A  " + izena;
            }
            if (lblAzpitituluGoiburua != null) {
                lblAzpitituluGoiburua.setText(breadcrumb);
            }
        }

        JButton[] buttons = {btnHasiera, btnSalmentaBerria, btnArtikuluaBilatu, btnMugimenduakIkusi};
        for (JButton b : buttons) {
            if (b != null) b.putClientProperty("active", false);
        }

        if ("MENUA".equals(izena) && btnHasiera != null) btnHasiera.putClientProperty("active", true);
        else if ("SALMENTA_BERRIA".equals(izena)) btnSalmentaBerria.putClientProperty("active", true);
        else if ("ARTIKULUA_BILATU".equals(izena)) btnArtikuluaBilatu.putClientProperty("active", true);
        else if ("MUGIMENDUAK".equals(izena)) btnMugimenduakIkusi.putClientProperty("active", true);

        for (JButton b : buttons) {
            if (b != null) b.repaint();
        }
    }

    @Override
    public void dispose() {
        if (erlojuTimer != null) {
            erlojuTimer.stop();
        }
        super.dispose();
    }

    public void gehituPanela(JPanel panela, String izena) {
        panelEdukia.add(panela, izena);
    }

    public void setOnKpiArtikuluakKlik(Runnable onKpiArtikuluakKlik) {
        this.onKpiArtikuluakKlik = onKpiArtikuluakKlik;
    }

    public void setOnKpiStockAbisuakKlik(Runnable onKpiStockAbisuakKlik) {
        this.onKpiStockAbisuakKlik = onKpiStockAbisuakKlik;
    }

    public String getUnekoPanela() { return unekoPanela; }
    public SalmentaGrafikoPanela getGrafikoPanela() { return grafikoPanela; }
    public JLabel getLblLogo() { return lblLogo; }
    public JComboBox<String> getCbDenboraEpea() { return cbDenboraEpea; }
    public JButton getBtnHasiera() { return btnHasiera; }
    public JButton getBtnEguneratu() { return btnEguneratuDashboard; }
    public JButton getBtnGoiburukoEkintza() { return btnGoiburukoEkintza; }
    public JButton getBtnSalmentaBerria() { return btnSalmentaBerria; }
    public JButton getBtnArtikuluaBilatu() { return btnArtikuluaBilatu; }
    public JButton getBtnMugimenduakIkusi() { return btnMugimenduakIkusi; }
    public JButton getBtnIrten() { return btnIrten; }
    public JButton getBtnGaia() { return btnGaia; }
    public JButton getBtnHizkuntza() { return btnHizkuntza; }
    public JButton getBtnProfila() { return btnProfila; }
    public JButton getBtnKomandoak() { return btnKomandoak; }
}
