package view;

import dao.ErabiltzaileaDAO;
import model.Erabiltzailea;
import util.I18n;
import util.LanAsinkronoa;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Locale;

/**
 * Saioa hasita duen erabiltzailearen profila erakusten duen eta pasahitza aldatzeko
 * aukera ematen duen elkarrizketa-koadroa.
 */
public class ProfilaElkarrizketa extends JDialog {

    private final Erabiltzailea erabiltzailea;
    private final ErabiltzaileaDAO dao;
    private final Runnable onAldaketaOndo;

    private JPasswordField txtUnekoa;
    private JPasswordField txtBerria;
    private JPasswordField txtBerretsi;
    private JLabel lblErrorea;
    private JButton btnAldatu;
    private JButton btnUtzi;

    public ProfilaElkarrizketa(Window owner, Erabiltzailea erabiltzailea, ErabiltzaileaDAO dao, Runnable onAldaketaOndo) {
        super(owner, I18n.t("profile.dialog.title"), ModalityType.APPLICATION_MODAL);
        UiTema.aplikatuLeihoEstiloa(this);
        this.erabiltzailea = erabiltzailea;
        this.dao = dao;
        this.onAldaketaOndo = onAldaketaOndo;

        osagaiakHasieratu();
        setSize(470, 500);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void osagaiakHasieratu() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTema.bgApp());

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(UiTema.bgApp());
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Erabiltzaile datuen txartela
        UiTema.TxartelPanela infoCard = new UiTema.TxartelPanela(new BorderLayout(14, 0), 12);
        infoCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        String izenOsoa = lortuIzenOsoa();
        final String hizkia = izenOsoa.isEmpty() ? "U" : izenOsoa.substring(0, 1).toUpperCase(Locale.ROOT);
        JLabel avatar = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiTema.SKY);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(hizkia, (getWidth() - fm.stringWidth(hizkia)) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(50, 50));
        JPanel avatarWrap = new JPanel(new GridBagLayout());
        avatarWrap.setOpaque(false);
        avatarWrap.add(avatar);
        infoCard.add(avatarWrap, BorderLayout.WEST);

        JPanel userMeta = new JPanel();
        userMeta.setLayout(new BoxLayout(userMeta, BoxLayout.Y_AXIS));
        userMeta.setOpaque(false);

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameRow.setOpaque(false);
        nameRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblIzena = new JLabel(izenOsoa);
        lblIzena.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblIzena.setForeground(UiTema.textPrimary());
        nameRow.add(lblIzena);

        String rolaTestua = ErabiltzaileKudeaketaPanela.rolaBistara(erabiltzailea != null ? erabiltzailea.getRola() : "");
        JLabel lblRola = UiTema.sortuTxapaEtiketa(rolaTestua, UiTema.skySoft(), UiTema.skyText());
        nameRow.add(lblRola);

        String userHandle = erabiltzailea != null && erabiltzailea.getErabiltzailea() != null
                ? "@" + erabiltzailea.getErabiltzailea() : "";
        String email = erabiltzailea != null && erabiltzailea.getEmaila() != null
                ? erabiltzailea.getEmaila() : "";
        JLabel lblDetails = new JLabel(userHandle + (email.isEmpty() ? "" : "   \u00B7   " + email));
        lblDetails.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDetails.setForeground(UiTema.textMuted());
        lblDetails.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblDetails.setBorder(new EmptyBorder(4, 4, 0, 0));

        userMeta.add(nameRow);
        userMeta.add(lblDetails);
        infoCard.add(userMeta, BorderLayout.CENTER);

        root.add(infoCard);
        root.add(Box.createRigidArea(new Dimension(0, 14)));

        // Pasahitza aldatzeko txartela
        UiTema.TxartelPanela passCard = new UiTema.TxartelPanela();
        passCard.setLayout(new BoxLayout(passCard, BoxLayout.Y_AXIS));
        passCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        passCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSection = new JLabel(I18n.t("profile.section.password"));
        lblSection.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblSection.setForeground(UiTema.textHeading());
        lblSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        passCard.add(lblSection);
        passCard.add(Box.createRigidArea(new Dimension(0, 12)));

        lblErrorea = new JLabel("", UiTema.sortuIkonoa(UiTema.Ikonoa.KONTUZ, 15, UiTema.dangerText()), SwingConstants.LEFT);
        lblErrorea.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblErrorea.setForeground(UiTema.dangerText());
        lblErrorea.setBackground(UiTema.dangerSoft());
        lblErrorea.setOpaque(true);
        lblErrorea.setIconTextGap(8);
        lblErrorea.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblErrorea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        lblErrorea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTema.dangerText(), 1),
                new EmptyBorder(7, 10, 7, 10)
        ));
        lblErrorea.setVisible(false);
        passCard.add(lblErrorea);

        txtUnekoa = new JPasswordField();
        UiTema.estiloaEmanPasahitzari(txtUnekoa, I18n.t("profile.pass.current.ph"));
        passCard.add(sortuEremua(I18n.t("profile.pass.current"), txtUnekoa));

        txtBerria = new JPasswordField();
        UiTema.estiloaEmanPasahitzari(txtBerria, I18n.t("profile.pass.new.ph"));
        passCard.add(sortuEremua(I18n.t("profile.pass.new"), txtBerria));

        txtBerretsi = new JPasswordField();
        UiTema.estiloaEmanPasahitzari(txtBerretsi, I18n.t("profile.pass.confirm.ph"));
        passCard.add(sortuEremua(I18n.t("profile.pass.confirm"), txtBerretsi));

        passCard.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        btnUtzi = new JButton(I18n.t("app.cancel"));
        UiTema.estiloaEmanBotoiSekundarioari(btnUtzi);
        btnUtzi.setPreferredSize(new Dimension(115, 38));
        btnUtzi.addActionListener(e -> dispose());

        btnAldatu = new JButton(I18n.t("profile.pass.submit"), UiTema.sortuIkonoa(UiTema.Ikonoa.ONDO, 14, Color.WHITE));
        UiTema.estiloaEmanBotoiari(btnAldatu, UiTema.primaryActionBg(), Color.WHITE);
        btnAldatu.setIconTextGap(8);
        btnAldatu.setPreferredSize(new Dimension(185, 38));
        btnAldatu.addActionListener(e -> gordePasahitzBerria());

        btnRow.add(btnUtzi);
        btnRow.add(btnAldatu);
        passCard.add(btnRow);

        root.add(passCard);
        add(root, BorderLayout.CENTER);

        getRootPane().setDefaultButton(btnAldatu);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "itxi");
        getRootPane().getActionMap().put("itxi", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private String lortuIzenOsoa() {
        if (erabiltzailea == null) {
            return "";
        }
        String iz = erabiltzailea.getIzena() != null ? erabiltzailea.getIzena().trim() : "";
        String ab = erabiltzailea.getAbizena() != null ? erabiltzailea.getAbizena().trim() : "";
        return (iz + " " + ab).trim();
    }

    private JPanel sortuEremua(String etiketa, JComponent campo) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        p.setBorder(new EmptyBorder(4, 0, 6, 0));

        JLabel l = new JLabel(etiketa);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(UiTema.textPrimary());
        p.add(l, BorderLayout.NORTH);
        p.add(campo, BorderLayout.CENTER);
        return p;
    }

    private void erakutsiErrorea(String mezua) {
        lblErrorea.setText("<html>" + mezua + "</html>");
        lblErrorea.setVisible(true);
    }

    private void gordePasahitzBerria() {
        lblErrorea.setVisible(false);
        if (erabiltzailea == null || dao == null) {
            return;
        }
        String unekoa = new String(txtUnekoa.getPassword());
        String berria = new String(txtBerria.getPassword());
        String berretsi = new String(txtBerretsi.getPassword());

        if (unekoa.isEmpty() || berria.isEmpty() || berretsi.isEmpty()) {
            erakutsiErrorea(I18n.t("profile.err.empty"));
            return;
        }
        if (berria.length() < 4) {
            erakutsiErrorea(I18n.t("profile.err.short"));
            return;
        }
        if (!berria.equals(berretsi)) {
            erakutsiErrorea(I18n.t("profile.err.mismatch"));
            return;
        }
        if (berria.equals(unekoa)) {
            erakutsiErrorea(I18n.t("profile.err.same"));
            return;
        }

        btnAldatu.setEnabled(false);
        btnAldatu.setText(I18n.t("profile.pass.saving"));

        LanAsinkronoa.exekutatu(
                "profila",
                () -> dao.aldatuPasahitzaPropia(erabiltzailea.getId(), unekoa, berria),
                ondo -> {
                    if (!isDisplayable()) return;
                    btnAldatu.setEnabled(true);
                    btnAldatu.setText(I18n.t("profile.pass.submit"));
                    if (Boolean.TRUE.equals(ondo)) {
                        JOptionPane.showMessageDialog(this, I18n.t("profile.success"),
                                I18n.t("app.info.title"), JOptionPane.INFORMATION_MESSAGE);
                        if (onAldaketaOndo != null) {
                            onAldaketaOndo.run();
                        }
                        dispose();
                    } else {
                        String err = dao.getAzkenErrorea();
                        erakutsiErrorea(err != null && !err.isEmpty() ? err : I18n.t("app.error.title"));
                    }
                },
                ex -> {
                    if (!isDisplayable()) return;
                    btnAldatu.setEnabled(true);
                    btnAldatu.setText(I18n.t("profile.pass.submit"));
                    erakutsiErrorea(ex.getMessage() != null ? ex.getMessage() : I18n.t("app.error.title"));
                }
        );
    }

    public JPasswordField getTxtUnekoa() { return txtUnekoa; }
    public JPasswordField getTxtBerria() { return txtBerria; }
    public JPasswordField getTxtBerretsi() { return txtBerretsi; }
    public JButton getBtnAldatu() { return btnAldatu; }
    public JButton getBtnUtzi() { return btnUtzi; }
}
