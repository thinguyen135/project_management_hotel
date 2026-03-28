package org.example.hotel.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Dialog xác nhận xóa với 3 lựa chọn:
 *   SOFT  – xóa mềm (ẩn / vô hiệu hóa)
 *   HARD  – xóa hoàn toàn khỏi DB
 *   CANCEL – huỷ
 */
public class DeleteDialog extends JDialog {

    public enum Choice { SOFT, HARD, CANCEL }

    private Choice result = Choice.CANCEL;

    // Màu
    private static final Color BG        = Color.WHITE;
    private static final Color SOFT_CLR  = new Color(0xF59E0B);
    private static final Color HARD_CLR  = new Color(0xEF4444);
    private static final Color TEXT_PRI  = new Color(0x111827);
    private static final Color TEXT_SEC  = new Color(0x6B7280);

    /**
     * @param parent        cửa sổ cha
     * @param entityName    tên bản ghi (vd: "Khách hàng")
     * @param softLabel     nhãn nút xóa mềm (vd: "Vô hiệu hoá")
     * @param softDesc      mô tả xóa mềm (vd: "Ẩn khỏi hệ thống, có thể khôi phục sau")
     * @param hardDesc      mô tả xóa cứng
     * @param softAvailable có cho phép xóa mềm không
     * @param hardBlocked   có chặn xóa cứng không (vd: còn FK)
     * @param hardBlockMsg  lý do chặn xóa cứng
     */
    public DeleteDialog(Frame parent,
                        String entityName,
                        String softLabel,
                        String softDesc,
                        String hardDesc,
                        boolean softAvailable,
                        boolean hardBlocked,
                        String hardBlockMsg) {
        super(parent, "Xác nhận xóa – " + entityName, true);
        setResizable(false);
        buildUI(entityName, softLabel, softDesc, hardDesc,
                softAvailable, hardBlocked, hardBlockMsg);
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUI(String entityName, String softLabel,
                         String softDesc, String hardDesc,
                         boolean softAvailable, boolean hardBlocked, String hardBlockMsg) {

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);

        // ── Header ──
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(new Color(0xFFF7ED));
        header.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel icon = new JLabel("🗑");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

        JPanel hText = new JPanel(new GridLayout(2, 1, 0, 4));
        hText.setOpaque(false);
        JLabel hTitle = new JLabel("Xóa " + entityName);
        hTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        hTitle.setForeground(TEXT_PRI);
        JLabel hSub = new JLabel("Chọn cách xóa phù hợp bên dưới");
        hSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hSub.setForeground(TEXT_SEC);
        hText.add(hTitle);
        hText.add(hSub);

        header.add(icon,  BorderLayout.WEST);
        header.add(hText, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // ── Body: 2 option cards ──
        JPanel body = new JPanel(new GridLayout(1, 2, 12, 0));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Card xóa mềm
        JPanel softCard = buildOptionCard(
                "🔒", softLabel,
                softDesc,
                "✔ Có thể khôi phục lại sau",
                SOFT_CLR, softAvailable);

        // Card xóa cứng
        JPanel hardCard = buildOptionCard(
                "💥", "Xóa hoàn toàn",
                hardBlocked ? hardBlockMsg : hardDesc,
                hardBlocked ? "✖ Không thể thực hiện" : "⚠ Không thể hoàn tác",
                HARD_CLR, !hardBlocked);

        body.add(softCard);
        body.add(hardCard);
        root.add(body, BorderLayout.CENTER);

        // ── Footer: nút ──
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
        footer.setBackground(new Color(0xF9FAFB));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE5E7EB)));

        JButton cancelBtn = buildFooterBtn("Huỷ", new Color(0x6B7280), false);
        JButton softBtn   = buildFooterBtn(softLabel, SOFT_CLR, softAvailable);
        JButton hardBtn   = buildFooterBtn("Xóa hoàn toàn", HARD_CLR, !hardBlocked);

        cancelBtn.addActionListener(e -> { result = Choice.CANCEL; dispose(); });
        softBtn.addActionListener(e -> {
            result = Choice.SOFT;
            dispose();
        });
        hardBtn.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this,
                    "<html><b>Cảnh báo!</b><br>Thao tác này sẽ xóa dữ liệu vĩnh viễn và không thể hoàn tác.<br>Bạn có chắc chắn muốn tiếp tục?</html>",
                    "Xác nhận xóa hoàn toàn",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (c == JOptionPane.YES_OPTION) {
                result = Choice.HARD;
                dispose();
            }
        });

        footer.add(cancelBtn);
        if (softAvailable)  footer.add(softBtn);
        if (!hardBlocked)   footer.add(hardBtn);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildOptionCard(String emoji, String title,
                                   String desc, String note,
                                   Color color, boolean enabled) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(enabled
                        ? new Color(color.getRed(), color.getGreen(), color.getBlue(), 15)
                        : new Color(0xF3F4F6));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(enabled ? color : new Color(0xD1D5DB));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel emojiLbl = new JLabel(emoji + "  " + title);
        emojiLbl.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        emojiLbl.setForeground(enabled ? color : new Color(0x9CA3AF));

        JLabel descLbl = new JLabel("<html><body style='width:160px'>" + desc + "</body></html>");
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLbl.setForeground(enabled ? TEXT_SEC : new Color(0xD1D5DB));

        JLabel noteLbl = new JLabel(note);
        noteLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        noteLbl.setForeground(enabled ? color.darker() : new Color(0xD1D5DB));

        card.add(emojiLbl, BorderLayout.NORTH);
        card.add(descLbl,  BorderLayout.CENTER);
        card.add(noteLbl,  BorderLayout.SOUTH);
        return card;
    }

    private JButton buildFooterBtn(String text, Color color, boolean enabled) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!isEnabled()) g2.setColor(new Color(0xE5E7EB));
                else if (getModel().isPressed())  g2.setColor(color.darker());
                else if (getModel().isRollover()) g2.setColor(color.brighter());
                else g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(enabled ? Color.WHITE : new Color(0x9CA3AF));
        btn.setEnabled(enabled);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));
        btn.setCursor(enabled
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
        return btn;
    }

    public Choice getResult() { return result; }

    // ── Factory methods tiện dụng cho từng panel ──

    public static Choice showForCustomer(Frame parent, boolean hasBookings) {
        DeleteDialog d = new DeleteDialog(parent,
                "Khách hàng", "Vô hiệu hoá",
                "Ẩn khách hàng khỏi danh sách hoạt động",
                "Xóa vĩnh viễn toàn bộ thông tin khách hàng",
                true,
                hasBookings, "Không thể xóa — khách còn đặt phòng đang mở");
        d.setVisible(true);
        return d.getResult();
    }

    public static Choice showForEmployee(Frame parent, boolean hasBookings) {
        DeleteDialog d = new DeleteDialog(parent,
                "Nhân viên", "Cho nghỉ việc",
                "Đánh dấu nhân viên ngừng hoạt động (isActive = false)",
                "Xóa vĩnh viễn toàn bộ hồ sơ nhân viên",
                true,
                hasBookings, "Không thể xóa — nhân viên đang phụ trách đặt phòng");
        d.setVisible(true);
        return d.getResult();
    }

    public static Choice showForRoom(Frame parent, boolean isOccupied) {
        DeleteDialog d = new DeleteDialog(parent,
                "Phòng", "Đặt bảo trì",
                "Chuyển trạng thái phòng sang 'maintenance' (tạm ngừng)",
                "Xóa vĩnh viễn phòng khỏi hệ thống",
                true,
                isOccupied, "Không thể xóa — phòng đang có khách");
        d.setVisible(true);
        return d.getResult();
    }

    public static Choice showForBooking(Frame parent, boolean isCheckedIn) {
        DeleteDialog d = new DeleteDialog(parent,
                "Đặt phòng", "Huỷ đặt phòng",
                "Chuyển trạng thái sang 'cancelled' (vẫn lưu lịch sử)",
                "Xóa vĩnh viễn bản ghi đặt phòng",
                true,
                isCheckedIn, "Không thể xóa — khách đang check-in");
        d.setVisible(true);
        return d.getResult();
    }

    public static Choice showForService(Frame parent, boolean isInUse) {
        DeleteDialog d = new DeleteDialog(parent,
                "Dịch vụ", "Ngừng cung cấp",
                "Ẩn dịch vụ, không xuất hiện khi đặt mới",
                "Xóa vĩnh viễn dịch vụ và toàn bộ lịch sử",
                true,
                isInUse, "Không thể xóa — dịch vụ đang được sử dụng");
        d.setVisible(true);
        return d.getResult();
    }

    public static Choice showForReview(Frame parent) {
        DeleteDialog d = new DeleteDialog(parent,
                "Đánh giá", "Ẩn đánh giá",
                "Ẩn đánh giá khỏi giao diện (status = hidden)",
                "Xóa vĩnh viễn đánh giá khỏi hệ thống",
                true, false, "");
        d.setVisible(true);
        return d.getResult();
    }

    public static Choice showForRoomType(Frame parent, boolean hasRooms) {
        DeleteDialog d = new DeleteDialog(parent,
                "Loại phòng", "—",
                "—", "Xóa vĩnh viễn loại phòng",
                false,                        // không có soft delete
                hasRooms, "Không thể xóa — còn phòng đang dùng loại này");
        d.setVisible(true);
        return d.getResult();
    }
}