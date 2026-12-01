package view;

import dao.Konexioa;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Properties;

public class LoginIkuspegia extends JFrame {

    private JTextField testuErabiltzailea;
    private JPasswordField testuPasahitza;
    private JButton botoiaSartu;
    private JButton botoiaKonfig;
    private JLabel etiketaLogoa;
    private JLabel lblDbEgoera;

    private final Color KOLORE_NAGUSIA = UiTema.NAVY;
    private final Color KOLORE_ZURIA = Color.WHITE;
    private final Color KOLORE_TESTUA = UiTema.TEXT_DARK;

    public LoginIkuspegia() {
        osagaiakHasieratu();
    }

    private void osagaiakHasieratu() {
        setTitle("Bermeoko Udala - Kudeaketa Sistema");
        setSize(460, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panelEdukia = new JPanel(new BorderLayout());
        panelEdukia.setBackground(KOLORE_ZURIA);
        panelEdukia.setBorder(new EmptyBorder(30, 40, 20, 40));

        JPanel panelFormularioa = new JPanel(new GridBagLayout());
        panelFormularioa.setBackground(KOLORE_ZURIA);

        ImageIcon logo = UiTema.kargatuLogoa(280, 110);
        if (logo != null) {
            etiketaLogoa = new JLabel(logo);
        } else {
            etiketaLogoa = new JLabel("BERMEOKO UDALA", SwingConstants.CENTER);
            etiketaLogoa.setFont(new Font("Segoe UI", Font.BOLD, 28));
            etiketaLogoa.setForeground(KOLORE_NAGUSIA);
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        gbc.fill = GridBagConstraints.CENTER;
        panelFormularioa.add(etiketaLogoa, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 28, 0);
        JLabel lblAzpititulu = new JLabel("Salmenta eta Stock Kudeaketa");
        lblAzpititulu.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblAzpititulu.setForeground(UiTema.TEXT_MUTED);
        panelFormularioa.add(lblAzpititulu, gbc);

        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JLabel lbUser = new JLabel("Erabiltzaile izena");
        lbUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbUser.setForeground(KOLORE_TESTUA);
        panelFormularioa.add(lbUser, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 18, 0);
        testuErabiltzailea = new JTextField();
        testuErabiltzailea.setPreferredSize(new Dimension(0, 42));
        testuErabiltzailea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        testuErabiltzailea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        panelFormularioa.add(testuErabiltzailea, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lbPass = new JLabel("Pasahitza");
        lbPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbPass.setForeground(KOLORE_TESTUA);
        panelFormularioa.add(lbPass, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 26, 0);
        testuPasahitza = new JPasswordField();
        testuPasahitza.setPreferredSize(new Dimension(0, 42));
        testuPasahitza.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        testuPasahitza.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        panelFormularioa.add(testuPasahitza, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 12, 0);
        botoiaSartu = new JButton("SAIOA HASI");
        botoiaSartu.setPreferredSize(new Dimension(0, 46));
        UiTema.estiloaEmanBotoiari(botoiaSartu, KOLORE_NAGUSIA, Color.WHITE);
        botoiaSartu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panelFormularioa.add(botoiaSartu, gbc);

        panelEdukia.add(panelFormularioa, BorderLayout.CENTER);

        // Beheko barra: konexio-egoera + DB ezarpenak
        JPanel panelOina = new JPanel(new BorderLayout());
        panelOina.setBackground(KOLORE_ZURIA);
        panelOina.setBorder(new EmptyBorder(10, 0, 0, 0));

        lblDbEgoera = new JLabel("Konexioa egiaztatzen...");
        lblDbEgoera.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDbEgoera.setForeground(UiTema.TEXT_MUTED);
        panelOina.add(lblDbEgoera, BorderLayout.WEST);

        botoiaKonfig = new JButton("Datu-basearen ezarpenak");
        botoiaKonfig.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        botoiaKonfig.setForeground(UiTema.SKY);
        botoiaKonfig.setBackground(KOLORE_ZURIA);
        botoiaKonfig.setBorderPainted(false);
        botoiaKonfig.setContentAreaFilled(false);
        botoiaKonfig.setFocusPainted(false);
        botoiaKonfig.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botoiaKonfig.addActionListener(e -> irekiKonfigElkarrizketa());
        panelOina.add(botoiaKonfig, BorderLayout.EAST);

        panelEdukia.add(panelOina, BorderLayout.SOUTH);
        add(panelEdukia);

        getContentPane().setBackground(KOLORE_ZURIA);
        getRootPane().setDefaultButton(botoiaSartu);

        egiaztatuDbEgoeraAsinkrono();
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
                        lblDbEgoera.setText("\u25CF Datu-basea konektatuta");
                        lblDbEgoera.setForeground(UiTema.EMERALD_DARK);
                    } else {
                        lblDbEgoera.setText("\u25CF Datu-baserik ez (lineaz kanpoko modua)");
                        lblDbEgoera.setForeground(UiTema.AMBER.darker());
                    }
                } catch (Exception ignored) {
                }
            }
        };
        worker.execute();
    }

    private void irekiKonfigElkarrizketa() {
        Properties cfg = Konexioa.getConfig();
        JDialog dialog = new JDialog(this, "Datu-basearen Konfigurazioa", true);
        dialog.setSize(400, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JTextField txtHost = new JTextField(cfg.getProperty("db.host", "localhost"));
        JTextField txtPort = new JTextField(cfg.getProperty("db.port", "3306"));
        JTextField txtName = new JTextField(cfg.getProperty("db.name", "salmentak_bermeo"));
        JTextField txtUser = new JTextField(cfg.getProperty("db.user", "root"));
        JPasswordField txtPass = new JPasswordField(cfg.getProperty("db.password", "rootpassword"));

        String[] etiketak = {"Ostalaria (Host):", "Portua:", "Datu-basea:", "Erabiltzailea:", "Pasahitza:"};
        JComponent[] eremuak = {txtHost, txtPort, txtName, txtUser, txtPass};

        for (int i = 0; i < etiketak.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0.35;
            JLabel lbl = new JLabel(etiketak[i]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            panel.add(lbl, gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.65;
            eremuak[i].setPreferredSize(new Dimension(180, 32));
            panel.add(eremuak[i], gbc);
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(new EmptyBorder(14, 0, 0, 0));

        JButton btnProbatu = new JButton("Probatu");
        UiTema.estiloaEmanBotoiari(btnProbatu, UiTema.SKY, Color.WHITE);
        btnProbatu.setPreferredSize(new Dimension(100, 34));
        btnProbatu.addActionListener(e -> {
            String err = Konexioa.testKonexioa(
                    txtHost.getText(), txtPort.getText(), txtName.getText(),
                    txtUser.getText(), new String(txtPass.getPassword())
            );
            if (err == null) {
                JOptionPane.showMessageDialog(dialog, "Konexioa ondo ezarri da!", "Arrakasta", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dialog, "Ezin izan da konektatu:\n" + err, "Errorea", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnGorde = new JButton("Gorde");
        UiTema.estiloaEmanBotoiari(btnGorde, UiTema.NAVY, Color.WHITE);
        btnGorde.setPreferredSize(new Dimension(100, 34));
        btnGorde.addActionListener(e -> {
            try {
                Konexioa.saveConfig(
                        txtHost.getText(), txtPort.getText(), txtName.getText(),
                        txtUser.getText(), new String(txtPass.getPassword())
                );
                egiaztatuDbEgoeraAsinkrono();
                JOptionPane.showMessageDialog(dialog, "Konfigurazioa gorde da (config.properties).");
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Errorea gordetzean: " + ex.getMessage(), "Errorea", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnProbatu);
        btnPanel.add(btnGorde);

        gbc.gridx = 0;
        gbc.gridy = etiketak.length;
        gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    public String getErabiltzaileTestua() { return testuErabiltzailea.getText().trim(); }
    public String getPasahitzaTestua() { return new String(testuPasahitza.getPassword()); }
    public JButton getBotoiaSartu() { return botoiaSartu; }

    public void erroreaErakutsi(String mezua) {
        JOptionPane.showMessageDialog(this, mezua, "Errorea", JOptionPane.ERROR_MESSAGE);
    }
}
