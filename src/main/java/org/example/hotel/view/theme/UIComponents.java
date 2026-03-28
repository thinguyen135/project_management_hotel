package org.example.hotel.view.theme;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class UIComponents {

    // ===================== BUTTONS =====================

    public static JButton primaryButton(String text) {
        return styledButton(text, AppTheme.PRIMARY, new Color(0x3A56D4), Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, AppTheme.DANGER, new Color(0xC7303B), Color.WHITE);
    }

    public static JButton successButton(String text) {
        return styledButton(text, AppTheme.SUCCESS, new Color(0x25845A), Color.WHITE);
    }

    public static JButton warningButton(String text) {
        return styledButton(text, AppTheme.WARNING, new Color(0xD4894E), Color.WHITE);
    }

    public static JButton ghostButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(AppTheme.FONT_BUTTON);
        btn.setBackground(Color.WHITE);
        btn.setForeground(AppTheme.PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(AppTheme.PRIMARY, 1, true),
                new EmptyBorder(7, 18, 7, 18)));
        btn.setOpaque(true);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(AppTheme.PRIMARY_LIGHT);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(Color.WHITE);
            }
        });
        return btn;
    }

    private static JButton styledButton(String text, Color bg, Color hover, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(AppTheme.FONT_BUTTON);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
            public void mousePressed(MouseEvent e) {
                btn.setBackground(hover.darker());
            }
        });
        return btn;
    }

    // ===================== INPUTS =====================

    public static JTextField styledTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(AppTheme.TEXT_HINT);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(placeholder, 10,
                            (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            }
        };
        field.setFont(AppTheme.FONT_BODY);
        field.setForeground(AppTheme.TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(200, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(AppTheme.BORDER, 1, 8),
                new EmptyBorder(5, 10, 5, 10)));
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(AppTheme.BORDER_FOCUS, 2, 8),
                        new EmptyBorder(4, 10, 4, 10)));
            }
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(AppTheme.BORDER, 1, 8),
                        new EmptyBorder(5, 10, 5, 10)));
            }
        });
        return field;
    }

    public static JTextArea styledTextArea(String placeholder) {
        JTextArea area = new JTextArea() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(AppTheme.TEXT_HINT);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 10, 20);
                    g2.dispose();
                }
            }
        };
        area.setFont(AppTheme.FONT_BODY);
        area.setForeground(AppTheme.TEXT_PRIMARY);
        area.setBackground(Color.WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        return area;
    }

    public static <T> JComboBox<T> styledComboBox() {
        JComboBox<T> combo = new JComboBox<>();
        combo.setFont(AppTheme.FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(AppTheme.TEXT_PRIMARY);
        combo.setPreferredSize(new Dimension(200, 38));
        combo.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(AppTheme.BORDER, 1, 8),
                new EmptyBorder(2, 6, 2, 6)));
        return combo;
    }

    // ===================== CARDS =====================

    public static JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(AppTheme.BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new ShadowBorder(),
                new EmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    public static JPanel accentCard(String title, String value, String subtitle, Color accent) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                // Top accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
                g2.dispose();
            }
        };
        card.setLayout(new BorderLayout(0, 4));
        card.setBackground(AppTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new ShadowBorder(),
                new EmptyBorder(16, 18, 16, 18)));

        JLabel iconPanel = new JLabel();
        iconPanel.setPreferredSize(new Dimension(48, 48));
        iconPanel.setOpaque(true);
        iconPanel.setBackground(blend(accent, Color.WHITE, 0.15f));
        iconPanel.setBorder(new RoundedBorder(blend(accent, Color.WHITE, 0.3f), 1, 12));
        iconPanel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLbl.setForeground(AppTheme.TEXT_PRIMARY);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(AppTheme.FONT_SMALL);
        titleLbl.setForeground(AppTheme.TEXT_SECONDARY);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(AppTheme.FONT_SMALL);
        subLbl.setForeground(accent.darker());

        JPanel textPanel = new JPanel(new GridLayout(3, 1, 0, 2));
        textPanel.setOpaque(false);
        textPanel.add(titleLbl);
        textPanel.add(valueLbl);
        textPanel.add(subLbl);

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private static Color blend(Color c1, Color c2, float ratio) {
        int r = (int)(c1.getRed() * ratio + c2.getRed() * (1 - ratio));
        int g = (int)(c1.getGreen() * ratio + c2.getGreen() * (1 - ratio));
        int b = (int)(c1.getBlue() * ratio + c2.getBlue() * (1 - ratio));
        return new Color(r, g, b);
    }

    // ===================== TABLE =====================

    public static JTable styledTable(String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(AppTheme.FONT_BODY);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(AppTheme.TABLE_SELECT_BG);
        table.setSelectionForeground(AppTheme.TABLE_SELECT_FG);
        table.setBackground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setFont(AppTheme.FONT_HEADER);
        header.setBackground(AppTheme.TABLE_HEADER_BG);
        header.setForeground(AppTheme.TABLE_HEADER_FG);
        header.setPreferredSize(new Dimension(header.getWidth(), 44));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createEmptyBorder());
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                                                           boolean sel, boolean foc, int r, int c) {
                JLabel lbl = new JLabel(v != null ? v.toString() : "");
                lbl.setFont(AppTheme.FONT_HEADER);
                lbl.setForeground(Color.WHITE);
                lbl.setBackground(AppTheme.TABLE_HEADER_BG);
                lbl.setOpaque(true);
                lbl.setBorder(new EmptyBorder(0, 14, 0, 14));
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                                                           boolean selected, boolean focused, int row, int col) {
                super.getTableCellRendererComponent(t, val, selected, focused, row, col);
                if (!selected) {
                    setBackground(row % 2 == 0
                            ? AppTheme.TABLE_ROW_ODD
                            : AppTheme.TABLE_ROW_EVEN);
                    setForeground(AppTheme.TEXT_PRIMARY);
                }
                setBorder(new EmptyBorder(0, 14, 0, 14));
                return this;
            }
        });
        return table;
    }

    // ===================== SCROLL PANE =====================

    public static JScrollPane styledScrollPane(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());
        return scroll;
    }

    private static void styleScrollBar(JScrollBar bar) {
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(0xCBD5E1);
                trackColor = new Color(0xF8FAFC);
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
            JButton zeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
                g2.dispose();
            }
            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(trackColor);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
        bar.setPreferredSize(new Dimension(8, 8));
    }

    // ===================== LABELS =====================

    public static JLabel titleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppTheme.FONT_TITLE);
        lbl.setForeground(AppTheme.TEXT_PRIMARY);
        return lbl;
    }

    public static JPanel headerPanel(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(AppTheme.FONT_TITLE);
        t.setForeground(AppTheme.TEXT_PRIMARY);
        JLabel s = new JLabel(subtitle);
        s.setFont(AppTheme.FONT_SUBTITLE);
        s.setForeground(AppTheme.TEXT_SECONDARY);
        panel.add(t, BorderLayout.NORTH);
        panel.add(s, BorderLayout.CENTER);
        return panel;
    }

    /** Badge có bo tròn */
    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(AppTheme.FONT_SMALL);
        lbl.setForeground(fg);
        lbl.setBackground(bg);
        lbl.setOpaque(false);
        lbl.setBorder(new EmptyBorder(3, 10, 3, 10));
        return lbl;
    }

    /** Stars widget — chỉ hiển thị */
    public static JPanel starsDisplay(int rating) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        panel.setOpaque(false);
        for (int i = 1; i <= 5; i++) {
            JLabel star = new JLabel("★");
            star.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
            star.setForeground(i <= rating ? AppTheme.STAR_FILLED : AppTheme.STAR_EMPTY);
            panel.add(star);
        }
        return panel;
    }

    /** Stars widget — có thể click để chọn */
    public static JPanel starsInput(int[] ratingHolder) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        panel.setOpaque(false);
        JLabel[] stars = new JLabel[5];
        ratingHolder[0] = 0;

        for (int i = 0; i < 5; i++) {
            final int val = i + 1;
            stars[i] = new JLabel("★");
            stars[i].setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
            stars[i].setForeground(AppTheme.STAR_EMPTY);
            stars[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            stars[i].addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    ratingHolder[0] = val;
                    for (int j = 0; j < 5; j++)
                        stars[j].setForeground(j < val
                                ? AppTheme.STAR_FILLED
                                : AppTheme.STAR_EMPTY);
                }
                public void mouseEntered(MouseEvent e) {
                    for (int j = 0; j < 5; j++)
                        stars[j].setForeground(j < val
                                ? AppTheme.STAR_FILLED.brighter()
                                : AppTheme.STAR_EMPTY);
                }
                public void mouseExited(MouseEvent e) {
                    int cur = ratingHolder[0];
                    for (int j = 0; j < 5; j++)
                        stars[j].setForeground(j < cur
                                ? AppTheme.STAR_FILLED
                                : AppTheme.STAR_EMPTY);
                }
            });
            panel.add(stars[i]);
        }
        return panel;
    }

    // ===================== DIVIDERS =====================

    public static JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.BORDER);
        return sep;
    }

    public static JPanel section(String title) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        JLabel lbl = new JLabel(title);
        lbl.setFont(AppTheme.FONT_HEADER);
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        panel.add(lbl, BorderLayout.WEST);
        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.BORDER);
        panel.add(sep, BorderLayout.CENTER);
        return panel;
    }

    // ===================== SEARCH BAR =====================

    public static JPanel searchBar(JTextField field, ActionListener onSearch) {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(AppTheme.BORDER, 1, 10),
                new EmptyBorder(0, 4, 0, 4)));

        JLabel icon = new JLabel("  🔍");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        icon.setForeground(AppTheme.TEXT_HINT);
        panel.add(icon, BorderLayout.WEST);

        field.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        field.setBackground(Color.WHITE);
        field.addActionListener(onSearch);
        panel.add(field, BorderLayout.CENTER);

        JButton btn = new JButton("Tìm");
        btn.setFont(AppTheme.FONT_SMALL);
        btn.setBackground(AppTheme.PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(onSearch);
        panel.add(btn, BorderLayout.EAST);
        return panel;
    }

    // ===================== CUSTOM BORDERS =====================

    public static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int thickness, radius;
        public RoundedBorder(Color color, int thickness, int radius) {
            this.color = color; this.thickness = thickness; this.radius = radius;
        }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + 1, y + 1, w - 2, h - 2, radius, radius);
            g2.dispose();
        }
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness + 2, thickness + 2, thickness + 2, thickness + 2);
        }
    }

    public static class ShadowBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            // Light shadow
            g2.setColor(new Color(0, 0, 0, 12));
            g2.fillRoundRect(x + 2, y + 3, w - 3, h - 3, 12, 12);
            // Border
            g2.setColor(AppTheme.CARD_BORDER);
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(x, y, w - 2, h - 2, 10, 10);
            g2.dispose();
        }
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 5, 4);
        }
    }

    public static class TopAccentBorder extends AbstractBorder {
        private final Color accent;
        public TopAccentBorder(Color accent) { this.accent = accent; }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(AppTheme.CARD_BORDER);
            g2.drawRoundRect(x, y, w - 1, h - 1, 10, 10);
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 10, y + 1, w - 10, y + 1);
            g2.dispose();
        }
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 6, 6, 6);
        }
    }
}