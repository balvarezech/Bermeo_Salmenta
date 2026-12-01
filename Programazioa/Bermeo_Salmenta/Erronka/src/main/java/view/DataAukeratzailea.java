package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class DataAukeratzailea extends JDialog {

    private static final String[] HILABETEAK_EU = {
            "Urtarrila", "Otsaila", "Martxoa", "Apirila", "Maiatza", "Ekaina",
            "Uztaila", "Abuztua", "Iraila", "Urria", "Azaroa", "Abendua"
    };

    private LocalDate selectedDate;
    private YearMonth currentMonth;
    private final JTextField targetField;

    private JLabel lblMonthYear;
    private JPanel daysPanel;

    private final Color KOLORE_NAGUSIA = UiTema.NAVY;
    private final Color KOLORE_HOVER = new Color(226, 232, 240);
    private final Color KOLORE_ZURIA = Color.WHITE;

    public DataAukeratzailea(JFrame parent, JTextField targetField) {
        super(parent, "Data Aukeratu", true);
        this.targetField = targetField;
        this.selectedDate = LocalDate.now();
        this.currentMonth = YearMonth.now();

        initUI();
        updateCalendar();

        setSize(320, 310);
        setLocationRelativeTo(targetField);
        setResizable(false);
    }

    private void initUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(KOLORE_ZURIA);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(KOLORE_NAGUSIA);
        headerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnPrev = new JButton("<");
        styleNavButton(btnPrev);
        btnPrev.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            updateCalendar();
        });

        lblMonthYear = new JLabel("", SwingConstants.CENTER);
        lblMonthYear.setForeground(KOLORE_ZURIA);
        lblMonthYear.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JButton btnNext = new JButton(">");
        styleNavButton(btnNext);
        btnNext.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            updateCalendar();
        });

        headerPanel.add(btnPrev, BorderLayout.WEST);
        headerPanel.add(lblMonthYear, BorderLayout.CENTER);
        headerPanel.add(btnNext, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(KOLORE_ZURIA);
        centerPanel.setBorder(new EmptyBorder(6, 6, 6, 6));

        JPanel weekdaysPanel = new JPanel(new GridLayout(1, 7));
        weekdaysPanel.setBackground(KOLORE_ZURIA);
        String[] weekdays = {"Al", "As", "Az", "Og", "Or", "Lr", "Ig"};
        for (String w : weekdays) {
            JLabel lbl = new JLabel(w, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(UiTema.TEXT_MUTED);
            weekdaysPanel.add(lbl);
        }
        centerPanel.add(weekdaysPanel, BorderLayout.NORTH);

        daysPanel = new JPanel(new GridLayout(0, 7, 2, 2));
        daysPanel.setBackground(KOLORE_ZURIA);
        centerPanel.add(daysPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private void styleNavButton(JButton btn) {
        btn.setForeground(KOLORE_ZURIA);
        btn.setBackground(KOLORE_NAGUSIA);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private void updateCalendar() {
        daysPanel.removeAll();
        String hilabeteIzena = HILABETEAK_EU[currentMonth.getMonthValue() - 1];
        lblMonthYear.setText(hilabeteIzena + " " + currentMonth.getYear());

        LocalDate firstOfMonth = currentMonth.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue();
        int daysInMonth = currentMonth.lengthOfMonth();

        for (int i = 1; i < dayOfWeek; i++) {
            daysPanel.add(new JLabel(""));
        }

        for (int i = 1; i <= daysInMonth; i++) {
            int day = i;
            JButton btnDay = new JButton(String.valueOf(day));
            btnDay.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            btnDay.setBackground(KOLORE_ZURIA);
            btnDay.setForeground(Color.BLACK);
            btnDay.setBorder(BorderFactory.createEmptyBorder());
            btnDay.setFocusPainted(false);
            btnDay.setCursor(new Cursor(Cursor.HAND_CURSOR));

            if (LocalDate.now().equals(currentMonth.atDay(day))) {
                btnDay.setForeground(UiTema.DANGER);
                btnDay.setFont(new Font("Segoe UI", Font.BOLD, 13));
            }

            btnDay.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    btnDay.setBackground(KOLORE_HOVER);
                }

                public void mouseExited(java.awt.event.MouseEvent evt) {
                    btnDay.setBackground(KOLORE_ZURIA);
                }
            });

            btnDay.addActionListener(e -> {
                selectedDate = currentMonth.atDay(day);
                targetField.setText(selectedDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                dispose();
            });

            daysPanel.add(btnDay);
        }

        daysPanel.revalidate();
        daysPanel.repaint();
    }
}
