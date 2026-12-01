package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.net.URL;

/**
 * Aplikazio osoko estilo bateratuak, logo karga eta taula/txartel laguntzaileak.
 */
public class UiTema {

    public static final Color NAVY = new Color(0, 51, 102);
    public static final Color SLATE_DARK = new Color(15, 23, 42);
    public static final Color SLATE_HOVER = new Color(30, 41, 59);
    public static final Color SKY = new Color(2, 132, 199);
    public static final Color SKY_BRIGHT = new Color(56, 189, 248);
    public static final Color BG_APP = new Color(241, 245, 249);
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);
    public static final Color TEXT_DARK = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color EMERALD = new Color(16, 185, 129);
    public static final Color EMERALD_DARK = new Color(22, 163, 74);
    public static final Color AMBER = new Color(245, 158, 11);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color ZEBRA_ROW = new Color(248, 250, 252);
    public static final Color SELECTION_BG = new Color(219, 234, 254);

    /**
     * Bermeoko Udalaren logoa kargatzen du classpath-etik (JAR barrutik) edo diskotik.
     */
    public static ImageIcon kargatuLogoa(int maxWidth, int maxHeight) {
        try {
            URL res = UiTema.class.getResource("/img/bermeo_logo.jpg");
            ImageIcon original = null;
            if (res != null) {
                original = new ImageIcon(res);
            } else {
                String[] fallbackPaths = {
                        "src/main/resources/img/bermeo_logo.jpg",
                        "src/img/bermeo_logo.jpg",
                        "img/bermeo_logo.jpg"
                };
                for (String p : fallbackPaths) {
                    File f = new File(p);
                    if (f.exists()) {
                        original = new ImageIcon(f.getAbsolutePath());
                        break;
                    }
                }
            }
            if (original != null && original.getIconWidth() > 0) {
                Image img = original.getImage().getScaledInstance(maxWidth, maxHeight, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * Taula bateratu eta moderno bat konfiguratzen du: goiburu urdin iluna testu zuriarekin,
     * zebra errenkadak, ordenazioa zutabeka eta stock edo motaren koloreztatze aukerakoa.
     */
    public static void estiloaEmanTaulari(JTable taula, int stockColIndex, int stockMinColIndex, int motaMugimenduColIndex) {
        taula.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        taula.setRowHeight(34);
        taula.setForeground(TEXT_DARK);
        taula.setBackground(Color.WHITE);
        taula.setSelectionBackground(SELECTION_BG);
        taula.setSelectionForeground(SLATE_DARK);
        taula.setGridColor(BORDER_LIGHT);
        taula.setShowHorizontalLines(true);
        taula.setShowVerticalLines(false);
        taula.setIntercellSpacing(new Dimension(8, 1));
        taula.setAutoCreateRowSorter(true);

        JTableHeader header = taula.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(NAVY);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 13));
        headerRenderer.setBorder(new EmptyBorder(0, 10, 0, 10));
        header.setDefaultRenderer(headerRenderer);

        taula.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));

                if (!isSelected) {
                    c.setBackground(row % 2 == 1 ? ZEBRA_ROW : Color.WHITE);
                    c.setForeground(TEXT_DARK);
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));

                    int modelRow = table.convertRowIndexToModel(row);
                    int modelCol = table.convertColumnIndexToModel(column);

                    if (stockColIndex >= 0 && modelCol == stockColIndex && value != null) {
                        try {
                            int st = Integer.parseInt(value.toString().trim());
                            int min = 0;
                            if (stockMinColIndex >= 0) {
                                Object minObj = table.getModel().getValueAt(modelRow, stockMinColIndex);
                                if (minObj != null) {
                                    min = Integer.parseInt(minObj.toString().trim());
                                }
                            }
                            setFont(new Font("Segoe UI", Font.BOLD, 13));
                            if (st <= 0) {
                                c.setForeground(DANGER);
                                c.setBackground(new Color(254, 226, 226));
                            } else if (stockMinColIndex >= 0 && st <= min) {
                                c.setForeground(new Color(180, 83, 9));
                                c.setBackground(new Color(254, 243, 199));
                            } else {
                                c.setForeground(EMERALD_DARK);
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }

                    if (motaMugimenduColIndex >= 0 && modelCol == motaMugimenduColIndex && value != null) {
                        String m = value.toString().trim().toLowerCase();
                        setFont(new Font("Segoe UI", Font.BOLD, 13));
                        if ("sartu".equals(m) || "sarrera".equals(m)) {
                            c.setForeground(EMERALD_DARK);
                        } else if ("irten".equals(m) || "irteera".equals(m)) {
                            c.setForeground(DANGER);
                        }
                    }
                }
                return c;
            }
        });
    }

    /**
     * Botoi nagusiei estilo garbia eta kontraste altua ematen die.
     */
    public static void estiloaEmanBotoiari(JButton b, Color bg, Color fg) {
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Dashboard-erako KPI txartel moderno bat sortzen du eta balioaren JLabel-a tag gisa gordetzen du eguneratu ahal izateko.
     */
    public static JPanel sortuKpiTxartela(String izenburua, String hasierakoBalioa, Color azentua, JLabel[] balioErreferentziaOut) {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(azentua);
        accentBar.setPreferredSize(new Dimension(0, 4));
        container.add(accentBar, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel lblTitle = new JLabel(izenburua);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(TEXT_MUTED);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblValue = new JLabel(hasierakoBalioa);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValue.setForeground(SLATE_DARK);
        lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (balioErreferentziaOut != null && balioErreferentziaOut.length > 0) {
            balioErreferentziaOut[0] = lblValue;
        }

        body.add(lblTitle);
        body.add(Box.createRigidArea(new Dimension(0, 6)));
        body.add(lblValue);

        container.add(body, BorderLayout.CENTER);
        return container;
    }
}
