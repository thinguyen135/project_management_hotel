package org.example.hotel.view;

import org.example.hotel.controller.BookingController;
import org.example.hotel.controller.ReviewController;
import org.example.hotel.model.entity.Booking;
import org.example.hotel.model.entity.Review;
import org.example.hotel.util.PdfExporter;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class ReviewPanel extends JPanel {
    private final ReviewController  reviewCtrl;
    private final BookingController bookingCtrl;

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;
    private JComboBox<String> searchTypeCombo;
    private JComboBox<String> ratingFilter;
    private JComboBox<String> statusFilter;

    private JLabel   avgLabel, totalLabel;
    private JLabel[] starCountLabels = new JLabel[5];

    private static final String S_ALL     = "Tat ca";
    private static final String S_CUST    = "Ten khach hang";
    private static final String S_CUST_ID = "Ma khach hang";
    private static final String S_ROOM    = "So phong";
    private static final String S_COMMENT = "Noi dung";
    private static final String S_BOOK_ID = "Ma dat phong";

    public ReviewPanel(ReviewController reviewCtrl, BookingController bookingCtrl) {
        this.reviewCtrl  = reviewCtrl;
        this.bookingCtrl = bookingCtrl;
        setLayout(new BorderLayout(0, 0));
        setBackground(AppTheme.BG_MAIN);
        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(24, 24, 24, 24));
        content.add(buildHeader(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildSummaryPanel(), buildTablePanel());
        splitPane.setDividerLocation(280);
        splitPane.setDividerSize(6);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setBackground(AppTheme.BG_MAIN);
        content.add(splitPane, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);
        northPanel.add(UIComponents.headerPanel("Danh gia", "Quan ly va phan tich danh gia tu khach hang"), BorderLayout.NORTH);
        northPanel.add(buildToolbar(), BorderLayout.SOUTH);
        return northPanel;
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(0, 6));
        toolbar.setOpaque(false);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchRow.setOpaque(false);

        searchTypeCombo = UIComponents.styledComboBox();
        searchTypeCombo.addItem(S_ALL); searchTypeCombo.addItem(S_CUST); searchTypeCombo.addItem(S_CUST_ID);
        searchTypeCombo.addItem(S_ROOM); searchTypeCombo.addItem(S_COMMENT); searchTypeCombo.addItem(S_BOOK_ID);
        searchTypeCombo.setPreferredSize(new Dimension(148, 34));
        searchTypeCombo.addActionListener(e -> updatePlaceholder());

        searchField = UIComponents.styledTextField("Tim tat ca...");
        searchField.setPreferredSize(new Dimension(210, 34));
        searchField.addActionListener(e -> loadData());

        ratingFilter = UIComponents.styledComboBox();
        ratingFilter.addItem("Tat ca sao"); ratingFilter.addItem("5 sao"); ratingFilter.addItem("4 sao");
        ratingFilter.addItem("3 sao"); ratingFilter.addItem("2 sao"); ratingFilter.addItem("1 sao");
        ratingFilter.setPreferredSize(new Dimension(110, 34));
        ratingFilter.addActionListener(e -> loadData());

        statusFilter = UIComponents.styledComboBox();
        statusFilter.addItem("Tat ca"); statusFilter.addItem("visible"); statusFilter.addItem("hidden");
        statusFilter.setPreferredSize(new Dimension(100, 34));
        statusFilter.addActionListener(e -> loadData());

        JButton searchBtn  = UIComponents.primaryButton("Tim");
        JButton refreshBtn = UIComponents.ghostButton("Lam moi");
        searchBtn.setPreferredSize(new Dimension(70, 34));
        refreshBtn.setPreferredSize(new Dimension(80, 34));
        searchBtn.addActionListener(e  -> loadData());
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadData(); refreshSummary(); });

        searchRow.add(searchTypeCombo); searchRow.add(searchField); searchRow.add(searchBtn);
        searchRow.add(new JLabel("  Sao:")); searchRow.add(ratingFilter);
        searchRow.add(new JLabel("  Hien thi:")); searchRow.add(statusFilter);
        searchRow.add(refreshBtn);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actionRow.setOpaque(false);

        JButton addBtn    = UIComponents.successButton("+ Them danh gia");
        JButton toggleBtn = UIComponents.warningButton("An / Hien");
        JButton deleteBtn = UIComponents.dangerButton("Xoa");
        JButton pdfBtn    = UIComponents.ghostButton("Xuat PDF");

        addBtn.addActionListener(e    -> showAddDialog());
        toggleBtn.addActionListener(e -> doToggle());
        deleteBtn.addActionListener(e -> doDelete());
        pdfBtn.addActionListener(e    -> PdfExporter.exportTableToPdf(table, "DANH SACH DANH GIA"));

        actionRow.add(addBtn); actionRow.add(toggleBtn); actionRow.add(deleteBtn);
        actionRow.add(Box.createHorizontalStrut(12)); actionRow.add(pdfBtn);

        toolbar.add(searchRow, BorderLayout.NORTH);
        toolbar.add(actionRow, BorderLayout.SOUTH);
        return toolbar;
    }

    private void updatePlaceholder() {
        String hint = switch ((String) searchTypeCombo.getSelectedItem()) {
            case "Ten khach hang" -> "Nhap ten khach hang...";
            case "Ma khach hang"  -> "Nhap ma khach hang...";
            case "So phong"       -> "Nhap so phong...";
            case "Noi dung"       -> "Nhap tu khoa noi dung...";
            case "Ma dat phong"   -> "Nhap ma dat phong...";
            default               -> "Tim tat ca...";
        };
        searchField.putClientProperty("JTextField.placeholderText", hint);
        searchField.repaint();
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(AppTheme.BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(new UIComponents.ShadowBorder(), new EmptyBorder(20, 20, 20, 20)));

        JPanel scorePanel = new JPanel(new BorderLayout(0, 6));
        scorePanel.setOpaque(false);
        avgLabel = new JLabel("—");
        avgLabel.setFont(new Font("Segoe UI", Font.BOLD, 52));
        avgLabel.setForeground(AppTheme.PRIMARY);
        avgLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel starsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));
        starsRow.setOpaque(false);
        for (int i = 0; i < 5; i++) {
            JLabel s = new JLabel("*"); s.setFont(new Font("Segoe UI", Font.BOLD, 22)); s.setForeground(AppTheme.STAR_FILLED); starsRow.add(s);
        }
        totalLabel = new JLabel("0 danh gia");
        totalLabel.setFont(AppTheme.FONT_SMALL);
        totalLabel.setForeground(AppTheme.TEXT_SECONDARY);
        totalLabel.setHorizontalAlignment(SwingConstants.CENTER);

        scorePanel.add(avgLabel, BorderLayout.NORTH);
        scorePanel.add(starsRow, BorderLayout.CENTER);
        scorePanel.add(totalLabel, BorderLayout.SOUTH);
        panel.add(scorePanel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(UIComponents.divider());
        panel.add(Box.createVerticalStrut(16));

        JLabel title = new JLabel("Phan bo danh gia");
        title.setFont(AppTheme.FONT_HEADER); title.setForeground(AppTheme.TEXT_SECONDARY);
        panel.add(title);
        panel.add(Box.createVerticalStrut(12));

        starCountLabels = new JLabel[5];
        for (int i = 5; i >= 1; i--) { panel.add(buildRatingBar(i)); panel.add(Box.createVerticalStrut(8)); }
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel buildRatingBar(int starCount) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false); row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel starLbl = new JLabel(starCount + " sao"); starLbl.setFont(AppTheme.FONT_SMALL); starLbl.setForeground(AppTheme.STAR_FILLED); starLbl.setPreferredSize(new Dimension(50, 20));
        JProgressBar bar = new JProgressBar(0, 100); bar.setBackground(AppTheme.STAR_EMPTY); bar.setForeground(AppTheme.STAR_FILLED); bar.setBorderPainted(false); bar.setPreferredSize(new Dimension(0, 10)); bar.setName("bar_" + starCount);
        starCountLabels[starCount - 1] = new JLabel("0"); starCountLabels[starCount - 1].setFont(AppTheme.FONT_SMALL); starCountLabels[starCount - 1].setForeground(AppTheme.TEXT_SECONDARY); starCountLabels[starCount - 1].setPreferredSize(new Dimension(30, 20)); starCountLabels[starCount - 1].setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(starLbl, BorderLayout.WEST); row.add(bar, BorderLayout.CENTER); row.add(starCountLabels[starCount - 1], BorderLayout.EAST);
        return row;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 10, 0, 0));

        String[] cols = {"ID", "Khach hang", "Phong", "Diem", "Danh gia sao", "Noi dung", "Ngay", "Trang thai"};
        table      = UIComponents.styledTable(cols);
        tableModel = (DefaultTableModel) table.getModel();
        table.setRowHeight(48);

        table.getColumnModel().getColumn(4).setCellRenderer((t, v, sel, foc, r, c) -> {
            int rating = v instanceof Integer ? (Integer) v : 0;
            JPanel p = UIComponents.starsDisplay(rating);
            p.setBackground(sel ? AppTheme.TABLE_SELECT_BG : r % 2 == 0 ? AppTheme.TABLE_ROW_ODD : AppTheme.TABLE_ROW_EVEN);
            p.setBorder(new EmptyBorder(0, 10, 0, 10));
            return p;
        });

        table.getColumnModel().getColumn(7).setCellRenderer((t, v, sel, foc, r, c) -> {
            String status = v != null ? v.toString() : "";
            boolean visible = "visible".equals(status);
            JLabel badge = UIComponents.badge(visible ? "Hien thi" : "An",
                    visible ? AppTheme.SUCCESS_LIGHT : new Color(0xF1F5F9),
                    visible ? AppTheme.SUCCESS : AppTheme.TEXT_SECONDARY);
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
            wrapper.setBackground(sel ? AppTheme.TABLE_SELECT_BG : r % 2 == 0 ? AppTheme.TABLE_ROW_ODD : AppTheme.TABLE_ROW_EVEN);
            wrapper.add(badge);
            return wrapper;
        });

        int[] widths = {50, 140, 70, 55, 110, 220, 120, 90};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getColumnModel().getColumn(3).setMaxWidth(55);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) showDetail(); }
        });

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(AppTheme.BG_CARD);
        tableCard.setBorder(new UIComponents.ShadowBorder());
        tableCard.add(UIComponents.styledScrollPane(table), BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);

        JLabel tip = new JLabel("  Double-click de xem noi dung day du");
        tip.setFont(AppTheme.FONT_SMALL); tip.setForeground(AppTheme.TEXT_HINT); tip.setBorder(new EmptyBorder(6, 0, 0, 0));
        panel.add(tip, BorderLayout.SOUTH);
        return panel;
    }

    public void loadData() {
        tableModel.setRowCount(0);
        String kw        = searchField != null ? searchField.getText().trim() : "";
        String type      = searchTypeCombo != null ? (String) searchTypeCombo.getSelectedItem() : S_ALL;
        String statusSel = (String) statusFilter.getSelectedItem();
        int ratingIdx    = ratingFilter.getSelectedIndex();

        List<Review> list;
        if (kw.isEmpty() || S_ALL.equals(type)) { list = reviewCtrl.getAll(); }
        else {
            list = switch (type) {
                case "Ten khach hang" -> reviewCtrl.searchByCustomerName(kw);
                case "Ma khach hang"  -> { try { yield reviewCtrl.searchByCustomerId(Integer.parseInt(kw)); } catch (NumberFormatException e) { warn("Ma khach hang phai la so!"); yield List.of(); } }
                case "So phong"       -> reviewCtrl.searchByRoomNumber(kw);
                case "Noi dung"       -> reviewCtrl.searchByComment(kw);
                case "Ma dat phong"   -> { try { yield reviewCtrl.searchByBookingId(Integer.parseInt(kw)); } catch (NumberFormatException e) { warn("Ma dat phong phai la so!"); yield List.of(); } }
                default               -> reviewCtrl.getAll();
            };
        }
        if (ratingIdx > 0) { int star = 6 - ratingIdx; list = list.stream().filter(r -> r.getRating() == star).collect(Collectors.toList()); }
        if (!"Tat ca".equals(statusSel)) { final String s = statusSel; list = list.stream().filter(r -> r.getStatus().name().equals(s)).collect(Collectors.toList()); }

        for (Review rev : list) {
            tableModel.addRow(new Object[]{
                    rev.getReviewId(), rev.getCustomer().getFullName(),
                    rev.getBooking().getRoom().getRoomNumber(),
                    rev.getRating(), rev.getRating(),
                    rev.getComment() != null ? rev.getComment() : "—",
                    rev.getReviewDate() != null ? rev.getReviewDate().toLocalDate().toString() : "—",
                    rev.getStatus().name()
            });
        }
        refreshSummary();
    }

    private void warn(String msg) { JOptionPane.showMessageDialog(this, msg, "Canh bao", JOptionPane.WARNING_MESSAGE); }

    private void refreshSummary() {
        Double avg = reviewCtrl.getAverageRating();
        long visible = reviewCtrl.getAll().stream().filter(r -> r.getStatus() == Review.ReviewStatus.visible).count();
        avgLabel.setText(avg != null ? String.format("%.1f", avg) : "—");
        totalLabel.setText(visible + " danh gia");
        for (int i = 1; i <= 5; i++) { long count = reviewCtrl.countByRating(i); if (starCountLabels[i-1] != null) starCountLabels[i-1].setText(String.valueOf(count)); }
    }

    private void showAddDialog() {
        List<Booking> eligible = bookingCtrl.getAllBookings().stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.checked_out)
                .filter(b -> reviewCtrl.findByBookingId(b.getBookingId()) == null).toList();
        if (eligible.isEmpty()) { JOptionPane.showMessageDialog(this, "Khong co dat phong nao du dieu kien danh gia!"); return; }
        ReviewDialog dialog = new ReviewDialog((Frame) SwingUtilities.getWindowAncestor(this), null, eligible);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try { reviewCtrl.addReview(dialog.getBooking(), dialog.getBooking().getCustomer(), dialog.getRating(), dialog.getComment()); loadData(); JOptionPane.showMessageDialog(this, "Them danh gia thanh cong!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void doToggle() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon danh gia!"); return; }
        reviewCtrl.toggleVisibility(reviewCtrl.findById((int) tableModel.getValueAt(row, 0)));
        loadData();
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui long chon danh gia can xoa!"); return; }
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        Review review = reviewCtrl.findById(id);
        DeleteDialog.Choice choice = DeleteDialog.showForReview((Frame) SwingUtilities.getWindowAncestor(this));
        switch (choice) {
            case SOFT -> { reviewCtrl.hideReview(review); loadData(); JOptionPane.showMessageDialog(this, "Danh gia da bi an."); }
            case HARD -> { try { reviewCtrl.hardDeleteReview(review); loadData(); JOptionPane.showMessageDialog(this, "Da xoa hoan toan danh gia."); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE); } }
            case CANCEL -> {}
        }
    }

    private void showDetail() {
        int row = table.getSelectedRow(); if (row < 0) return;
        Review review = reviewCtrl.findById((int) tableModel.getValueAt(row, 0)); if (review == null) return;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chi tiet danh gia", true);
        JPanel main = new JPanel(new BorderLayout(0, 16)); main.setBorder(new EmptyBorder(24, 28, 20, 28)); main.setBackground(AppTheme.BG_CARD);
        JLabel name = new JLabel(review.getCustomer().getFullName()); name.setFont(AppTheme.FONT_HEADER);
        JPanel starsRow = UIComponents.starsDisplay(review.getRating());
        JPanel hdr = new JPanel(new BorderLayout(0, 6)); hdr.setOpaque(false); hdr.add(name, BorderLayout.NORTH); hdr.add(starsRow, BorderLayout.CENTER);
        main.add(hdr, BorderLayout.NORTH);
        JTextArea area = new JTextArea(review.getComment() != null ? review.getComment() : "(Khong co noi dung)");
        area.setEditable(false); area.setLineWrap(true); area.setWrapStyleWord(true); area.setFont(AppTheme.FONT_BODY); area.setBorder(new EmptyBorder(12, 14, 12, 14));
        JScrollPane sp = new JScrollPane(area); sp.setPreferredSize(new Dimension(420, 120));
        main.add(sp, BorderLayout.CENTER);
        JButton close = UIComponents.primaryButton("Dong"); close.addActionListener(e -> dialog.dispose());
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT)); btnRow.setBackground(AppTheme.BG_CARD); btnRow.add(close);
        JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setBackground(AppTheme.BG_CARD); wrapper.add(main, BorderLayout.CENTER); wrapper.add(btnRow, BorderLayout.SOUTH);
        dialog.setContentPane(wrapper); dialog.pack(); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
    }
}