package org.example.hotel.view;


import org.example.hotel.model.entity.Booking;
import org.example.hotel.model.entity.Review;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ReviewDialog extends JDialog {
    private boolean confirmed = false;
    private int     selectedRating = 0;
    private String  comment;
    private Booking selectedBooking;

    private JComboBox<Booking> bookingCombo;
    private JTextArea commentArea;
    private final int[] ratingHolder = {0};

    public ReviewDialog(Frame parent, Review existing, List<Booking> eligibleBookings) {
        super(parent, "Thêm đánh giá mới", true);
        buildUI(eligibleBookings);
        pack();
        setMinimumSize(new Dimension(500, 0));
        setLocationRelativeTo(parent);
    }

    private void buildUI(List<Booking> bookings) {
        JPanel main = new JPanel(new BorderLayout(0, 20));
        main.setBorder(new EmptyBorder(28, 28, 20, 28));
        main.setBackground(AppTheme.BG_CARD);

        // Title
        JLabel title = new JLabel("⭐ Thêm đánh giá từ khách hàng");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY);
        main.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(AppTheme.BG_CARD);

        // Booking selector
        body.add(UIComponents.section("Chọn đặt phòng"));
        body.add(Box.createVerticalStrut(8));
        bookingCombo = UIComponents.styledComboBox();
        bookings.forEach(bookingCombo::addItem);
        bookingCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        bookingCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Booking b) {
                    setText(String.format("Booking #%d — %s — Phòng %s  (%s → %s)",
                            b.getBookingId(),
                            b.getCustomer().getFullName(),
                            b.getRoom().getRoomNumber(),
                            b.getCheckIn().toLocalDate(),
                            b.getCheckOut().toLocalDate()));
                }
                return this;
            }
        });
        body.add(bookingCombo);
        body.add(Box.createVerticalStrut(18));

        // Star rating
        body.add(UIComponents.section("Điểm đánh giá"));
        body.add(Box.createVerticalStrut(8));

        JPanel starSection = new JPanel(new BorderLayout(12, 0));
        starSection.setOpaque(false);
        starSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JPanel starsInput = UIComponents.starsInput(ratingHolder);
        starsInput.setBackground(AppTheme.BG_CARD);

        JLabel ratingText = new JLabel("Chưa chọn");
        ratingText.setFont(AppTheme.FONT_BODY);
        ratingText.setForeground(AppTheme.TEXT_SECONDARY);

        // Update label when rating changes
        Timer timer = new Timer(100, e -> {
            String[] labels = {"", "😞 Rất tệ", "😕 Tệ", "😐 Bình thường",
                    "😊 Tốt", "😍 Tuyệt vời"};
            int r = ratingHolder[0];
            ratingText.setText(r > 0 ? labels[r] : "Chưa chọn");
            ratingText.setForeground(r >= 4 ? AppTheme.SUCCESS
                    : r >= 3 ? AppTheme.WARNING
                    : r > 0  ? AppTheme.DANGER
                    : AppTheme.TEXT_SECONDARY);
        });
        timer.start();

        starSection.add(starsInput, BorderLayout.WEST);
        starSection.add(ratingText, BorderLayout.CENTER);
        body.add(starSection);
        body.add(Box.createVerticalStrut(18));

        // Comment
        body.add(UIComponents.section("Nội dung đánh giá"));
        body.add(Box.createVerticalStrut(8));

        commentArea = UIComponents.styledTextArea("Nhập nội dung đánh giá của khách...");
        commentArea.setRows(4);
        JScrollPane commentScroll = new JScrollPane(commentArea);
        commentScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        commentScroll.setBorder(new UIComponents.RoundedBorder(AppTheme.BORDER, 1, 8));
        commentArea.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                commentScroll.setBorder(new UIComponents.RoundedBorder(AppTheme.BORDER_FOCUS, 2, 8));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                commentScroll.setBorder(new UIComponents.RoundedBorder(AppTheme.BORDER, 1, 8));
            }
        });
        body.add(commentScroll);

        main.add(body, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(AppTheme.BG_CARD);
        JButton cancelBtn = UIComponents.ghostButton("Hủy");
        cancelBtn.addActionListener(e -> dispose());
        JButton saveBtn = UIComponents.successButton("✅ Lưu đánh giá");
        saveBtn.addActionListener(e -> onSave(timer));
        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        main.add(btnRow, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void onSave(Timer timer) {
        if (bookingCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đặt phòng!");
            return;
        }
        if (ratingHolder[0] == 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn số sao đánh giá!");
            return;
        }
        selectedBooking = (Booking) bookingCombo.getSelectedItem();
        selectedRating  = ratingHolder[0];
        comment         = commentArea.getText().trim();
        timer.stop();
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed()    { return confirmed; }
    public Booking getBooking()     { return selectedBooking; }
    public int getRating()          { return selectedRating; }
    public String getComment()      { return comment; }
}