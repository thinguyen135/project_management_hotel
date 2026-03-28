package org.example.hotel.view;

import com.formdev.flatlaf.FlatLightLaf;
import org.example.hotel.model.entity.Booking;
import org.example.hotel.model.entity.Review;
import org.example.hotel.model.entity.Room;
import org.example.hotel.service.Impl.*;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;
import org.example.hotel.controller.*;

import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JToggleButton activeNavBtn;

    private static final Color SIDEBAR_BG         = new Color(0x111827);
    private static final Color SIDEBAR_ITEM_HOVER  = new Color(0x1F2937);
    private static final Color SIDEBAR_ITEM_ACTIVE = new Color(0x1D4ED8);
    private static final Color SIDEBAR_TEXT_MAIN   = new Color(0xD1D5DB);
    private static final Color SIDEBAR_TEXT_SUB    = new Color(0x6B7280);
    private static final Color SIDEBAR_BORDER      = new Color(0x1F2937);

    public MainFrame() {
        initTheme();
        initFrame();
        buildUI();
    }

    // ════════════════════════════════════════════════════════
    // INIT
    // ════════════════════════════════════════════════════════
    private void initTheme() {
        try { UIManager.setLookAndFeel(new FlatLightLaf()); }
        catch (Exception e) { e.printStackTrace(); }
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("Table.showHorizontalLines", false);
        UIManager.put("Table.showVerticalLines", false);
    }

    private void initFrame() {
        setTitle("Hotel Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1280, 720));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    // ════════════════════════════════════════════════════════
    // MAIN UI
    // ════════════════════════════════════════════════════════
    private void buildUI() {
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(0xF3F4F6));

        BookingServiceImpl  bookingSvc  = new BookingServiceImpl();
        CustomerServiceImpl customerSvc = new CustomerServiceImpl();
        EmployeeServiceImpl employeeSvc = new EmployeeServiceImpl();
        RoomServiceImpl     roomSvc     = new RoomServiceImpl();
        InvoiceServiceImpl  invoiceSvc  = new InvoiceServiceImpl();
        ReviewServiceImpl   reviewSvc   = new ReviewServiceImpl();
        ServiceServiceImpl  serviceSvc  = new ServiceServiceImpl();
        RoomTypeServiceImpl roomTypeSvc = new RoomTypeServiceImpl();

        BookingController  bookingCtrl  = new BookingController(bookingSvc);
        CustomerController customerCtrl = new CustomerController(customerSvc);
        EmployeeController employeeCtrl = new EmployeeController(employeeSvc);
        RoomController     roomCtrl     = new RoomController(roomSvc);
        InvoiceController  invoiceCtrl  = new InvoiceController(invoiceSvc);
        ReviewController   reviewCtrl   = new ReviewController(reviewSvc);
        ServiceController  serviceCtrl  = new ServiceController(serviceSvc);

        contentPanel.add(buildDashboard(),                                                       "DASHBOARD");
        contentPanel.add(new CustomerPanel(customerCtrl),                                        "CUSTOMERS");
        contentPanel.add(new RoomPanel(roomCtrl),                                                "ROOMS");
        contentPanel.add(new BookingPanel(bookingCtrl, customerCtrl, roomCtrl, employeeCtrl),    "BOOKINGS");
        contentPanel.add(new EmployeePanel(employeeCtrl),                                        "EMPLOYEES");
        contentPanel.add(new ServicePanel(serviceCtrl, bookingCtrl, employeeCtrl),               "SERVICES");
        contentPanel.add(new InvoicePanel(invoiceCtrl, bookingCtrl, employeeCtrl, serviceCtrl),  "INVOICES");
        contentPanel.add(new ReviewPanel(reviewCtrl, bookingCtrl),                               "REVIEWS");
        contentPanel.add(new RoomTypePanel(roomTypeSvc, roomCtrl),                               "ROOM_TYPES");

        add(contentPanel, BorderLayout.CENTER);
        cardLayout.show(contentPanel, "DASHBOARD");
    }

    // ════════════════════════════════════════════════════════
    // SIDEBAR
    // ════════════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(SIDEBAR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(SIDEBAR_BORDER);
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
                g2.dispose();
            }
        };
        sidebar.setLayout(new BorderLayout());
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(256, 0));

        sidebar.add(buildLogoArea(), BorderLayout.NORTH);

        JPanel navWrapper = new JPanel();
        navWrapper.setLayout(new BoxLayout(navWrapper, BoxLayout.Y_AXIS));
        navWrapper.setBackground(SIDEBAR_BG);
        navWrapper.setBorder(new EmptyBorder(8, 12, 8, 12));

        String[][] navItems = {
                {"🏠", "Dashboard",    "DASHBOARD",  "Tổng quan"},
                {"👥", "Khách hàng",   "CUSTOMERS",  "Quản lý khách"},
                {"🏷", "Loại phòng",  "ROOM_TYPES", "Standard, Deluxe..."},
                {"🛏", "Phòng",        "ROOMS",      "Trạng thái phòng"},
                {"📋", "Đặt phòng",    "BOOKINGS",   "Check in / out"},
                {"👨‍💼", "Nhân viên",  "EMPLOYEES",  "Quản lý nhân viên"},
                {"🛎", "Dịch vụ",      "SERVICES",   "Danh mục dịch vụ"},
                {"💳", "Hóa đơn",      "INVOICES",   "Thanh toán"},
                {"⭐", "Đánh giá",     "REVIEWS",    "Phản hồi khách"},
        };

        ButtonGroup bg = new ButtonGroup();
        for (String[] item : navItems) {
            JToggleButton btn = createNavButton(item[0], item[1], item[2], item[3]);
            bg.add(btn);
            navWrapper.add(btn);
            navWrapper.add(Box.createVerticalStrut(4));
            if ("DASHBOARD".equals(item[2])) {
                btn.setSelected(true);
                activeNavBtn = btn;
                applyActiveStyle(btn, true);
            }
        }
        navWrapper.add(Box.createVerticalGlue());

        JScrollPane navScroll = new JScrollPane(navWrapper);
        navScroll.setBorder(null);
        navScroll.setBackground(SIDEBAR_BG);
        navScroll.getVerticalScrollBar().setUnitIncrement(10);
        navScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebar.add(navScroll, BorderLayout.CENTER);

        sidebar.add(buildUserArea(), BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildLogoArea() {
        JPanel logo = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(SIDEBAR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(SIDEBAR_BORDER);
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                g2.dispose();
            }
        };
        logo.setBackground(SIDEBAR_BG);
        logo.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        inner.setOpaque(false);

        JLabel logoIcon = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x3B82F6), 40, 40, new Color(0x1D4ED8));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, 40, 40, 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("H", (40 - fm.stringWidth("H")) / 2,
                        (40 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        logoIcon.setPreferredSize(new Dimension(40, 40));

        JPanel textBlock = new JPanel(new GridLayout(2, 1, 0, 2));
        textBlock.setOpaque(false);
        JLabel name = new JLabel("Hotel Pro");
        name.setFont(new Font("Segoe UI", Font.BOLD, 16));
        name.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Management System");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(SIDEBAR_TEXT_SUB);
        textBlock.add(name);
        textBlock.add(sub);

        inner.add(logoIcon);
        inner.add(textBlock);
        logo.add(inner, BorderLayout.CENTER);
        return logo;
    }

    private JPanel buildUserArea() {
        JPanel area = new JPanel(new BorderLayout(12, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0x1F2937));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(SIDEBAR_BORDER);
                g2.fillRect(0, 0, getWidth(), 1);
                g2.dispose();
            }
        };
        area.setBackground(new Color(0x1F2937));
        area.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel avatar = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0xF72585), 36, 36, new Color(0x7209B7));
                g2.setPaint(gp);
                g2.fillOval(0, 0, 36, 36);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("A", (36 - fm.stringWidth("A")) / 2,
                        (36 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(36, 36));

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 2));
        info.setOpaque(false);
        JLabel uName = new JLabel("Admin");
        uName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        uName.setForeground(Color.WHITE);
        JLabel uRole = new JLabel("Quản trị viên");
        uRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        uRole.setForeground(SIDEBAR_TEXT_SUB);
        info.add(uName);
        info.add(uRole);

        JLabel badge = new JLabel("● Online");
        badge.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        badge.setForeground(new Color(0x34D399));

        area.add(avatar, BorderLayout.WEST);
        area.add(info,   BorderLayout.CENTER);
        area.add(badge,  BorderLayout.EAST);
        return area;
    }

    private JToggleButton createNavButton(String icon, String label,
                                          String card, String sublabel) {
        JToggleButton btn = new JToggleButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(SIDEBAR_ITEM_ACTIVE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(new Color(0x60A5FA));
                    g2.fillRoundRect(0, 8, 3, getHeight() - 16, 3, 3);
                } else if (getModel().isRollover()) {
                    g2.setColor(SIDEBAR_ITEM_HOVER);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setLayout(new BorderLayout());
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        btn.setMinimumSize(new Dimension(0, 56));
        btn.setPreferredSize(new Dimension(232, 56));
        btn.setBorder(new EmptyBorder(0, 12, 0, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setRolloverEnabled(true);

        JPanel inner = new JPanel(new BorderLayout(12, 0));
        inner.setOpaque(false);

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 17));
        iconLbl.setPreferredSize(new Dimension(26, 26));
        iconLbl.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel textBlock = new JPanel(new GridLayout(2, 1, 0, 1));
        textBlock.setOpaque(false);
        JLabel mainLbl = new JLabel(label);
        mainLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mainLbl.setForeground(SIDEBAR_TEXT_MAIN);
        JLabel subLbl = new JLabel(sublabel);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        subLbl.setForeground(SIDEBAR_TEXT_SUB);
        textBlock.add(mainLbl);
        textBlock.add(subLbl);

        inner.add(iconLbl,   BorderLayout.WEST);
        inner.add(textBlock, BorderLayout.CENTER);
        btn.add(inner, BorderLayout.CENTER);

        btn.putClientProperty("mainLbl", mainLbl);
        btn.putClientProperty("subLbl",  subLbl);

        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, card);
            applyActiveStyle(btn, true);
            if (activeNavBtn != null && activeNavBtn != btn)
                applyActiveStyle(activeNavBtn, false);
            activeNavBtn = btn;
        });

        return btn;
    }

    private void applyActiveStyle(JToggleButton btn, boolean active) {
        Object mainObj = btn.getClientProperty("mainLbl");
        Object subObj  = btn.getClientProperty("subLbl");
        if (mainObj instanceof JLabel lbl) {
            lbl.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
            lbl.setForeground(active ? Color.WHITE : SIDEBAR_TEXT_MAIN);
        }
        if (subObj instanceof JLabel lbl) {
            lbl.setForeground(active ? new Color(0x93C5FD) : SIDEBAR_TEXT_SUB);
        }
    }

    // ════════════════════════════════════════════════════════
    // DASHBOARD
    // ════════════════════════════════════════════════════════
    private JPanel buildDashboard() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(0xF3F4F6));

        root.add(buildDashboardHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(new Color(0xF3F4F6));
        body.setBorder(new EmptyBorder(24, 28, 24, 28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill    = GridBagConstraints.BOTH;
        gbc.gridx   = 0;
        gbc.weightx = 1.0;

        // Row 0 — Stats grid (chiếm 45% chiều cao)
        gbc.gridy   = 0;
        gbc.weighty = 0.45;
        gbc.insets  = new Insets(0, 0, 20, 0);
        DashboardStats stats = loadDashboardStats();
        body.add(buildStatsGrid(stats), gbc);

        // Row 1 — Bottom section (chiếm 55%)
        gbc.gridy   = 1;
        gbc.weighty = 0.55;
        gbc.insets  = new Insets(0, 0, 0, 0);
        body.add(buildBottomSection(stats), gbc);

        root.add(body, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildDashboardHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(0xE5E7EB));
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                g2.dispose();
            }
        };
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(20, 28, 20, 28));

        // LEFT — tiêu đề
        JPanel left = new JPanel(new GridLayout(2, 1, 0, 4));
        left.setOpaque(false);
        JLabel title = new JLabel("Tổng quan hệ thống");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(0x111827));
        JLabel sub = new JLabel("Chào mừng trở lại, Admin! Đây là báo cáo hôm nay.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(0x6B7280));
        left.add(title);
        left.add(sub);

        // RIGHT — ngày + nút làm mới
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        JLabel dateLbl = new JLabel("📅  " + java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        dateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateLbl.setForeground(new Color(0x6B7280));

        JButton refreshBtn = new JButton("↻  Làm mới") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed())        g2.setColor(new Color(0x1D4ED8));
                else if (getModel().isRollover())  g2.setColor(new Color(0x2563EB));
                else                               g2.setColor(new Color(0x3B82F6));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setContentAreaFilled(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorder(new EmptyBorder(8, 16, 8, 16));
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        right.add(dateLbl);
        right.add(refreshBtn);

        header.add(left,  BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildStatsGrid(DashboardStats s) {
        JPanel grid = new JPanel(new GridLayout(2, 4, 14, 14));
        grid.setOpaque(false);

        grid.add(buildStatCard("Tổng phòng",        String.valueOf(s.totalRooms),
                s.totalRooms + " phòng",
                "🏨", new Color(0x3B82F6), new Color(0xDBEAFE)));

        grid.add(buildStatCard("Phòng trống",        String.valueOf(s.availableRooms),
                s.totalRooms > 0
                        ? String.format("%.0f%% sẵn sàng", s.availableRooms * 100.0 / s.totalRooms)
                        : "—",
                "✅", new Color(0x10B981), new Color(0xD1FAE5)));

        grid.add(buildStatCard("Đang có khách",      String.valueOf(s.occupiedRooms),
                s.totalRooms > 0
                        ? String.format("%.0f%% lấp đầy", s.occupiedRooms * 100.0 / s.totalRooms)
                        : "—",
                "🔴", new Color(0xEF4444), new Color(0xFEE2E2)));

        grid.add(buildStatCard("Bảo trì / Dọn dẹp", String.valueOf(s.otherRooms),
                s.otherRooms == 0 ? "Không có vấn đề" : "Cần kiểm tra",
                "🔧", new Color(0xF59E0B), new Color(0xFEF3C7)));

        grid.add(buildStatCard("Khách hàng",         String.valueOf(s.totalCustomers),
                "Đã đăng ký",
                "👥", new Color(0x8B5CF6), new Color(0xEDE9FE)));

        grid.add(buildStatCard("Đặt phòng đang mở",  String.valueOf(s.activeBookings),
                "Booked + Check-in",
                "📋", new Color(0x06B6D4), new Color(0xCFFAFE)));

        grid.add(buildStatCard("Đánh giá TB",
                s.avgRating == null ? "—" : String.format("%.1f★", s.avgRating),
                s.totalReviews + " đánh giá",
                "⭐", new Color(0xF59E0B), new Color(0xFEF3C7)));

        grid.add(buildStatCard("Nhân viên",          String.valueOf(s.activeEmployees),
                "Đang làm việc",
                "👨‍💼", new Color(0xEC4899), new Color(0xFCE7F3)));

        return grid;
    }

    private JPanel buildStatCard(String label, String value, String sub,
                                 String emoji, Color accent, Color bgLight) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                g2.setColor(new Color(0, 0, 0, 12));
                g2.fillRoundRect(3, 5, getWidth() - 3, getHeight() - 3, 14, 14);
                // Nền trắng
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 14, 14);
                // Accent strip trên cùng
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth() - 2, 5, 14, 14);
                g2.fillRect(0, 3, getWidth() - 2, 2);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 18, 14, 18));

        // Emoji badge (góc phải)
        JLabel emojiBadge = new JLabel(emoji) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgLight);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        emojiBadge.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        emojiBadge.setHorizontalAlignment(SwingConstants.CENTER);
        emojiBadge.setVerticalAlignment(SwingConstants.CENTER);
        emojiBadge.setPreferredSize(new Dimension(44, 44));
        emojiBadge.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        nameLbl.setForeground(new Color(0x6B7280));
        topRow.add(nameLbl,    BorderLayout.CENTER);
        topRow.add(emojiBadge, BorderLayout.EAST);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valLbl.setForeground(new Color(0x111827));
        valLbl.setBorder(new EmptyBorder(8, 0, 4, 0));

        JLabel subLbl = new JLabel(sub);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLbl.setForeground(accent.darker());

        JPanel bottomArea = new JPanel(new BorderLayout());
        bottomArea.setOpaque(false);
        bottomArea.add(subLbl, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(topRow,     BorderLayout.NORTH);
        center.add(valLbl,     BorderLayout.CENTER);
        center.add(bottomArea, BorderLayout.SOUTH);

        card.add(center, BorderLayout.CENTER);

        // Hover — viền màu accent
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                card.setBorder(new CompoundBorder(
                        BorderFactory.createLineBorder(accent, 1, true),
                        new EmptyBorder(17, 17, 13, 17)));
                card.repaint();
            }
            @Override public void mouseExited(MouseEvent e) {
                card.setBorder(new EmptyBorder(18, 18, 14, 18));
                card.repaint();
            }
        });

        return card;
    }

    private JPanel buildBottomSection(DashboardStats stats) {
        JPanel bottom = new JPanel(new GridLayout(1, 2, 14, 0));
        bottom.setOpaque(false);
        bottom.add(buildQuickActionsCard());
        bottom.add(buildStatusSummaryCard(stats));
        return bottom;
    }

    private JPanel buildQuickActionsCard() {
        JPanel card = buildWhiteCard("⚡  Thao tác nhanh");

        Color[] colors = {
                new Color(0x3B82F6), new Color(0x8B5CF6), new Color(0x10B981),
                new Color(0xF59E0B), new Color(0xEF4444), new Color(0xEC4899)
        };
        String[][] actions = {
                {"📋", "Đặt phòng mới",   "BOOKINGS"},
                {"👥", "Thêm khách hàng", "CUSTOMERS"},
                {"💳", "Xem hóa đơn",     "INVOICES"},
                {"⭐", "Xem đánh giá",    "REVIEWS"},
                {"🛏", "Quản lý phòng",   "ROOMS"},
                {"👨‍💼", "Nhân viên",     "EMPLOYEES"},
        };

        JPanel grid = new JPanel(new GridLayout(2, 3, 10, 10));
        grid.setOpaque(false);
        for (int i = 0; i < actions.length; i++)
            grid.add(buildQuickActionBtn(actions[i][0], actions[i][1], actions[i][2], colors[i]));

        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JButton buildQuickActionBtn(String icon, String label, String dest, Color color) {
        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        iconLbl.setForeground(color);

        JLabel textLbl = new JLabel(label, SwingConstants.CENTER);
        textLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        textLbl.setForeground(color);

        JButton btn = new JButton() {
            private boolean hovered = false;
            {
                setLayout(new GridLayout(2, 1, 0, 4));
                add(iconLbl);
                add(textLbl);
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        iconLbl.setForeground(Color.WHITE);
                        textLbl.setForeground(Color.WHITE);
                        repaint();
                    }
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        iconLbl.setForeground(color);
                        textLbl.setForeground(color);
                        repaint();
                    }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hovered || getModel().isPressed()) {
                    g2.setColor(color);
                } else {
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 18));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 80));
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                    g2.dispose();
                    super.paintComponent(g);
                    return;
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 8, 10, 8));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> cardLayout.show(contentPanel, dest));
        return btn;
    }

    private JPanel buildStatusSummaryCard(DashboardStats stats) {
        JPanel card = buildWhiteCard("📊  Tình trạng hệ thống");

        JPanel rows = new JPanel();
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setOpaque(false);

        if (stats.totalRooms > 0) {
            rows.add(buildStatusRow("Phòng trống",   stats.availableRooms,
                    stats.availableRooms * 100.0 / stats.totalRooms, new Color(0x10B981)));
            rows.add(Box.createVerticalStrut(12));
            rows.add(buildStatusRow("Đang có khách", stats.occupiedRooms,
                    stats.occupiedRooms  * 100.0 / stats.totalRooms, new Color(0xEF4444)));
            rows.add(Box.createVerticalStrut(12));
            rows.add(buildStatusRow("Bảo trì / Dọn", stats.otherRooms,
                    stats.otherRooms     * 100.0 / stats.totalRooms, new Color(0xF59E0B)));
        } else {
            JLabel noData = new JLabel("Chưa có dữ liệu phòng", SwingConstants.CENTER);
            noData.setForeground(new Color(0x9CA3AF));
            noData.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            rows.add(noData);
        }

        rows.add(Box.createVerticalStrut(20));

        rows.add(buildSummaryLine("Đặt phòng đang mở",
                stats.activeBookings + " đặt phòng đang hoạt động",
                new Color(0x3B82F6)));
        rows.add(Box.createVerticalStrut(12));
        rows.add(buildSummaryLine("Đánh giá trung bình",
                stats.avgRating == null
                        ? "Chưa có đánh giá"
                        : String.format("%.1f ★  (%d đánh giá)", stats.avgRating, stats.totalReviews),
                new Color(0xF59E0B)));

        rows.add(Box.createVerticalGlue());
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatusRow(String label, int count, double pct, Color color) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel labelRow = new JPanel(new BorderLayout());
        labelRow.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(0x374151));
        JLabel val = new JLabel(count + "  (" + String.format("%.0f%%", pct) + ")");
        val.setFont(new Font("Segoe UI", Font.BOLD, 12));
        val.setForeground(color);
        labelRow.add(lbl, BorderLayout.WEST);
        labelRow.add(val, BorderLayout.EAST);

        JPanel bar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xF3F4F6));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                int fill = (int)(getWidth() * Math.min(pct / 100.0, 1.0));
                if (fill > 0) {
                    g2.setColor(color);
                    g2.fillRoundRect(0, 0, fill, getHeight(), getHeight(), getHeight());
                }
                g2.dispose();
            }
        };
        bar.setPreferredSize(new Dimension(0, 8));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        bar.setOpaque(false);

        row.add(labelRow, BorderLayout.NORTH);
        row.add(bar,      BorderLayout.SOUTH);
        return row;
    }

    private JPanel buildSummaryLine(String title, String value, Color valueColor) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setForeground(new Color(0x374151));

        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        v.setForeground(valueColor);

        p.add(t, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildWhiteCard(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 16)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(3, 5, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(new Color(0x111827));
        titleLbl.setBorder(new EmptyBorder(0, 0, 12, 0));

        card.add(titleLbl, BorderLayout.NORTH);
        return card;
    }

    // ════════════════════════════════════════════════════════
    // DASHBOARD DATA
    // ════════════════════════════════════════════════════════
    private static class DashboardStats {
        int totalRooms = 0, availableRooms = 0, occupiedRooms = 0, otherRooms = 0;
        int totalCustomers = 0, activeBookings = 0, activeEmployees = 0, totalReviews = 0;
        Double avgRating = null;
    }

    private DashboardStats loadDashboardStats() {
        DashboardStats s = new DashboardStats();
        try {
            RoomController     roomCtrl     = new RoomController();
            CustomerController customerCtrl = new CustomerController();
            BookingController  bookingCtrl  = new BookingController();
            EmployeeController employeeCtrl = new EmployeeController();
            ReviewController   reviewCtrl   = new ReviewController();

            List<Room> allRooms = roomCtrl.getAllRooms();
            s.totalRooms = allRooms.size();
            for (Room r : allRooms) {
                switch (r.getStatus()) {
                    case available -> s.availableRooms++;
                    case occupied  -> s.occupiedRooms++;
                    default        -> s.otherRooms++;
                }
            }
            s.totalCustomers  = customerCtrl.getAllCustomers().size();
            s.activeBookings  = (int) bookingCtrl.getAllBookings().stream()
                    .filter(b -> b.getStatus() == Booking.BookingStatus.booked
                            || b.getStatus() == Booking.BookingStatus.checked_in)
                    .count();
            s.activeEmployees = employeeCtrl.getActive().size();
            List<Review> reviews = reviewCtrl.getAll();
            s.totalReviews = reviews.size();
            s.avgRating    = reviewCtrl.getAverageRating();
        } catch (Exception e) {
            System.err.println("Dashboard load warning: " + e.getMessage());
        }
        return s;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}