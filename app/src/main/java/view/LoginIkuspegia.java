package view;

import dao.Konexioa;
import util.I18n;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.Properties;

public class LoginIkuspegia extends JFrame {

    private JTextField testuErabiltzailea;
    private JPasswordField testuPasahitza;
    private JButton botoiaSartu;
    private JButton botoiaKonfig;
    private JButton btnGaia;
    private JButton btnHizkuntza;
    private JLabel etiketaLogoa;
    private JLabel lblDbEgoera;
    private JLabel lblErrorea;

    public LoginIkuspegia() {
        UiTema.aplikatuLeihoEstiloa(this);
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setTitle(I18n.t("login.window.title"));
        setSize(520, 690);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel rootBg = new JPanel(new BorderLayout());
        rootBg.setBackground(UiTema.bgApp());
        rootBg.setBorder(new EmptyBorder(20, 24, 20, 24));

        UiTema.TxartelPanela card = new UiTema.TxartelPanela(new BorderLayout(), 16);
        card.setBackground(UiTema.bgCard());
        card.setBorder(new EmptyBorder(18, 34, 22, 34));

        // Goiko tresna-barra txikia: Hizkuntza + Gaia
        JPanel topToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topToolbar.setOpaque(false);
        topToolbar.setBorder(new EmptyBorder(0, 0, 8, 0));
        btnHizkuntza = UiTema.sortuHizkuntzaBotoia();
        btnGaia = UiTema.sortuGaiaBotoia();
        topToolbar.add(btnHizkuntza);
        topToolbar.add(btnGaia);
        card.add(topToolbar, BorderLayout.NORTH);

        JPanel panelFormularioa = new JPanel(new GridBagLayout());
        panelFormularioa.setOpaque(false);

        ImageIcon logo = UiTema.kargatuLogoa(240, 92);
        if (logo != null) {
            etiketaLogoa = new JLabel(logo);
        } else {
            etiketaLogoa = new JLabel(I18n.t("login.logo.fallback"), SwingConstants.CENTER);
            etiketaLogoa.setFont(new Font("Segoe UI", Font.BOLD, 24));
            etiketaLogoa.setForeground(UiTema.textHeading());
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 10, 0);
        gbc.fill = GridBagConstraints.CENTER;
        panelFormularioa.add(UiTema.bilduLogoa(etiketaLogoa), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        JLabel lblAzpititulu = new JLabel(I18n.t("app.subtitle"));
        lblAzpititulu.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblAzpititulu.setForeground(UiTema.textMuted());
        panelFormularioa.add(lblAzpititulu, gbc);

        // Errore mezua lerroan bertan (inline)
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 14, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        lblErrorea = new JLabel("", UiTema.sortuIkonoa(UiTema.Ikonoa.KONTUZ, 16, UiTema.dangerText()), SwingConstants.LEFT);
        lblErrorea.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblErrorea.setForeground(UiTema.dangerText());
        lblErrorea.setBackground(UiTema.dangerSoft());
        lblErrorea.setOpaque(true);
        lblErrorea.setIconTextGap(8);
        lblErrorea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTema.dangerText(), 1),
                new EmptyBorder(9, 12, 9, 12)
        ));
        lblErrorea.setVisible(false);
        panelFormularioa.add(lblErrorea, gbc);

        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = 3;
        JLabel lbUser = new JLabel(I18n.t("login.user.label"));
        lbUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbUser.setForeground(UiTema.textPrimary());
        panelFormularioa.add(lbUser, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 16, 0);
        testuErabiltzailea = new JTextField();
        UiTema.estiloaEmanTestuEremuari(testuErabiltzailea, I18n.t("login.user.placeholder"), true);
        testuErabiltzailea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        testuErabiltzailea.setPreferredSize(new Dimension(0, 42));
        testuErabiltzailea.setMinimumSize(new Dimension(0, 42));
        panelFormularioa.add(testuErabiltzailea, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lbPass = new JLabel(I18n.t("login.pass.label"));
        lbPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbPass.setForeground(UiTema.textPrimary());
        panelFormularioa.add(lbPass, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 22, 0);
        testuPasahitza = new JPasswordField();
        UiTema.estiloaEmanPasahitzari(testuPasahitza, I18n.t("login.pass.placeholder"));
        testuPasahitza.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        testuPasahitza.setPreferredSize(new Dimension(0, 42));
        testuPasahitza.setMinimumSize(new Dimension(0, 42));
        panelFormularioa.add(testuPasahitza, gbc);

        DocumentListener garbituErroreaListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { garbituErrorea(); }
            @Override
            public void removeUpdate(DocumentEvent e) { garbituErrorea(); }
            @Override
            public void changedUpdate(DocumentEvent e) { garbituErrorea(); }
        };
        testuErabiltzailea.getDocument().addDocumentListener(garbituErroreaListener);
        testuPasahitza.getDocument().addDocumentListener(garbituErroreaListener);

        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 8, 0);
        botoiaSartu = new JButton(I18n.t("login.submit"));
        botoiaSartu.setPreferredSize(new Dimension(0, 46));
        botoiaSartu.setMinimumSize(new Dimension(0, 46));
        UiTema.estiloaEmanBotoiari(botoiaSartu, UiTema.primaryActionBg(), Color.WHITE);
        botoiaSartu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        botoiaSartu.setIcon(UiTema.sortuIkonoa(UiTema.Ikonoa.ONDO, 16, Color.WHITE));
        botoiaSartu.setIconTextGap(8);
        panelFormularioa.add(botoiaSartu, gbc);

        card.add(panelFormularioa, BorderLayout.CENTER);

        // Beheko barra: konexio-egoera + DB ezarpenak
        JPanel panelOina = new JPanel(new BorderLayout(8, 0));
        panelOina.setOpaque(false);
        panelOina.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTema.borderLight()),
                new EmptyBorder(12, 0, 0, 0)
        ));

        lblDbEgoera = new JLabel(I18n.t("login.db.checking"));
        lblDbEgoera.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblDbEgoera.setForeground(UiTema.textMuted());
        panelOina.add(lblDbEgoera, BorderLayout.WEST);

        botoiaKonfig = new JButton(I18n.t("login.db.settings"),
                UiTema.sortuIkonoa(UiTema.Ikonoa.EZARPENAK, 13, UiTema.isModuIluna() ? UiTema.SKY_BRIGHT : UiTema.SKY));
        botoiaKonfig.setFont(new Font("Segoe UI", Font.BOLD, 11));
        botoiaKonfig.setForeground(UiTema.isModuIluna() ? UiTema.SKY_BRIGHT : UiTema.SKY);
        botoiaKonfig.setBackground(UiTema.bgCard());
        botoiaKonfig.setBorderPainted(false);
        botoiaKonfig.setContentAreaFilled(false);
        botoiaKonfig.setFocusPainted(false);
        botoiaKonfig.setIconTextGap(5);
        botoiaKonfig.setToolTipText(I18n.t("login.db.settings.tooltip"));
        botoiaKonfig.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botoiaKonfig.addActionListener(e -> irekiKonfigElkarrizketa());
        panelOina.add(botoiaKonfig, BorderLayout.EAST);

        card.add(panelOina, BorderLayout.SOUTH);
        rootBg.add(card, BorderLayout.CENTER);
        add(rootBg);

        getContentPane().setBackground(UiTema.bgApp());
        getRootPane().setDefaultButton(botoiaSartu);

        egiaztatuDbEgoeraAsinkrono();
    }

    private void garbituErrorea() {
        if (lblErrorea != null && lblErrorea.isVisible()) {
            lblErrorea.setVisible(false);
            lblErrorea.setText("");
        }
    }

    private void egiaztatuDbEgoeraAsinkrono() {
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return Konexioa.isConnected();
            }

            @Override
            protected void done() {
                try {
                    boolean ok = get();
                    if (ok) {
                        lblDbEgoera.setText(I18n.t("login.db.connected"));
                        lblDbEgoera.setForeground(UiTema.emeraldText());
                    } else {
                        lblDbEgoera.setText(I18n.t("login.db.offline"));
                        lblDbEgoera.setForeground(UiTema.amberText());
                    }
                } catch (Exception ignored) {
                }
            }
        };
        worker.execute();
    }

    private void irekiKonfigElkarrizketa() {
        Properties cfg = Konexioa.getConfig();
        JDialog dialog = new JDialog(this, I18n.t("login.db.dialog.title"), true);
        UiTema.aplikatuLeihoEstiloa(dialog);
        dialog.setSize(450, 415);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UiTema.bgCard());
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JTextField txtHost = new JTextField(cfg.getProperty("db.host", "localhost"));
        JTextField txtPort = new JTextField(cfg.getProperty("db.port", "3306"));
        JTextField txtName = new JTextField(cfg.getProperty("db.name", "salmentak_bermeo"));
        JTextField txtUser = new JTextField(cfg.getProperty("db.user", "root"));
        JPasswordField txtPass = new JPasswordField(cfg.getProperty("db.password", ""));

        UiTema.estiloaEmanTestuEremuari(txtHost, "localhost", false);
        UiTema.estiloaEmanTestuEremuari(txtPort, "3306", false);
        UiTema.estiloaEmanTestuEremuari(txtName, "salmentak_bermeo", false);
        UiTema.estiloaEmanTestuEremuari(txtUser, "root", false);
        UiTema.estiloaEmanPasahitzari(txtPass, I18n.t("login.pass.label"));

        String[] etiketak = {
                I18n.t("login.db.host"),
                I18n.t("login.db.port"),
                I18n.t("login.db.name"),
                I18n.t("login.db.user"),
                I18n.t("login.db.pass")
        };
        JComponent[] eremuak = {txtHost, txtPort, txtName, txtUser, txtPass};

        for (int i = 0; i < etiketak.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0.35;
            JLabel lbl = new JLabel(etiketak[i]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(UiTema.textPrimary());
            panel.add(lbl, gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.65;
            eremuak[i].setPreferredSize(new Dimension(210, 36));
            eremuak[i].setMinimumSize(new Dimension(210, 36));
            panel.add(eremuak[i], gbc);
        }

        JLabel lblProbaEgoera = new JLabel(" ");
        lblProbaEgoera.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = etiketak.length;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 4, 2, 4);
        panel.add(lblProbaEgoera, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(UiTema.bgCard());
        btnPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton btnProbatu = new JButton(I18n.t("login.db.test"));
        UiTema.estiloaEmanBotoiSekundarioari(btnProbatu);
        btnProbatu.setPreferredSize(new Dimension(110, 36));
        btnProbatu.addActionListener(e -> {
            String err = Konexioa.testKonexioa(
                    txtHost.getText(), txtPort.getText(), txtName.getText(),
                    txtUser.getText(), new String(txtPass.getPassword())
            );
            if (err == null) {
                lblProbaEgoera.setText(I18n.t("login.db.test.ok"));
                lblProbaEgoera.setForeground(UiTema.emeraldText());
            } else {
                lblProbaEgoera.setText(I18n.tf("login.db.test.err", err));
                lblProbaEgoera.setForeground(UiTema.dangerText());
            }
        });

        JButton btnGorde = new JButton(I18n.t("app.save"));
        UiTema.estiloaEmanBotoiari(btnGorde, UiTema.primaryActionBg(), Color.WHITE);
        btnGorde.setPreferredSize(new Dimension(110, 36));
        btnGorde.addActionListener(e -> {
            try {
                Konexioa.saveConfig(
                        txtHost.getText(), txtPort.getText(), txtName.getText(),
                        txtUser.getText(), new String(txtPass.getPassword())
                );
                egiaztatuDbEgoeraAsinkrono();
                JOptionPane.showMessageDialog(dialog, I18n.t("login.db.saved"));
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, I18n.tf("login.db.save.err", ex.getMessage()),
                        I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnProbatu);
        btnPanel.add(btnGorde);

        gbc.gridy = etiketak.length + 1;
        gbc.insets = new Insets(6, 4, 0, 4);
        panel.add(btnPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    public void ezarriKargatzen(boolean kargatzen) {
        botoiaSartu.setEnabled(!kargatzen);
        botoiaSartu.setText(kargatzen ? I18n.t("login.checking") : I18n.t("login.submit"));
        testuErabiltzailea.setEnabled(!kargatzen);
        testuPasahitza.setEnabled(!kargatzen);
    }

    public String getErabiltzaileTestua() { return testuErabiltzailea.getText().trim(); }
    public void setErabiltzaileTestua(String testua) { testuErabiltzailea.setText(testua != null ? testua : ""); }
    public String getPasahitzaTestua() { return new String(testuPasahitza.getPassword()); }
    public JButton getBotoiaSartu() { return botoiaSartu; }
    public JButton getBtnGaia() { return btnGaia; }
    public JButton getBtnHizkuntza() { return btnHizkuntza; }

    JTextField getTestuErabiltzailea() { return testuErabiltzailea; }
    JPasswordField getTestuPasahitza() { return testuPasahitza; }

    public void erroreaErakutsi(String mezua) {
        if (lblErrorea != null) {
            lblErrorea.setText("<html>" + mezua + "</html>");
            lblErrorea.setVisible(true);
            revalidate();
            repaint();
            testuPasahitza.requestFocusInWindow();
        } else {
            JOptionPane.showMessageDialog(this, mezua, I18n.t("app.error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }
}
