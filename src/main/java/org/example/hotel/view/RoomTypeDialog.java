package org.example.hotel.view;


import org.example.hotel.model.entity.RoomType;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class RoomTypeDialog extends JDialog {
    private boolean  confirmed = false;
    private RoomType roomType;

    private JTextField nameField;
    private JTextField priceField;
    private JSpinner   maxPeopleSpinner;
    private JTextArea  descArea;

    public RoomTypeDialog(Frame parent, RoomType existing) {
        super(parent,
                existing == null ? "Thêm loại phòng mới" : "Chỉnh sửa loại phòng",
                true);
        this.roomType = existing == null ? new RoomType() : existing;
        buildUI(existing != null);
        pack();
        setMinimumSize(new Dimension(480, 0));
        setLocationRelativeTo(parent);
    }

    private void buildUI(boolean isEdit) {
        JPanel main = new JPanel(new BorderLayout(0, 20));
        main.setBorder(new EmptyBorder(28, 28, 20, 28));
        main.setBackground(AppTheme.BG_CARD);

        // ── Title ──
        JLabel title = new JLabel(isEdit
                ? "✏ Chỉnh sửa loại phòng"
                : "🛏 Thêm loại phòng mới");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY);
        main.add(title, BorderLayout.NORTH);

        // ── Form ──
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppTheme.BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(7, 8, 7, 8);
        gbc.anchor  = GridBagConstraints.WEST;

        nameField  = UIComponents.styledTextField("VD: Standard, Deluxe, Suite...");
        priceField = UIComponents.styledTextField("VD: 500000");

        maxPeopleSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));
        maxPeopleSpinner.setFont(AppTheme.FONT_BODY);
        maxPeopleSpinner.setPreferredSize(new Dimension(200, 38));
        ((JSpinner.DefaultEditor) maxPeopleSpinner.getEditor())
                .getTextField().setHorizontalAlignment(JTextField.LEFT);

        descArea = UIComponents.styledTextArea("Mô tả tiện nghi, đặc điểm của loại phòng...");
        descArea.setRows(4);
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setPreferredSize(new Dimension(200, 90));
        descScroll.setBorder(new UIComponents.RoundedBorder(AppTheme.BORDER, 1, 8));
        descArea.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                descScroll.setBorder(
                        new UIComponents.RoundedBorder(AppTheme.BORDER_FOCUS, 2, 8));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                descScroll.setBorder(
                        new UIComponents.RoundedBorder(AppTheme.BORDER, 1, 8));
            }
        });

        // Prefill nếu đang edit
        if (isEdit) {
            nameField.setText(roomType.getTypeName());
            priceField.setText(roomType.getPricePerNight().toPlainString());
            maxPeopleSpinner.setValue(
                    roomType.getMaxPeople() != null ? roomType.getMaxPeople() : 2);
            descArea.setText(
                    roomType.getDescription() != null ? roomType.getDescription() : "");
        }

        // Price hint label — cập nhật khi nhập giá
        JLabel priceHint = new JLabel(" ");
        priceHint.setFont(AppTheme.FONT_SMALL);
        priceHint.setForeground(AppTheme.TEXT_HINT);
        priceField.addCaretListener(e -> {
            try {
                BigDecimal val = new BigDecimal(priceField.getText().trim());
                priceHint.setText("≈ " + String.format("%,.0f", val) + " ₫ / đêm");
                priceHint.setForeground(AppTheme.SUCCESS);
            } catch (Exception ex) {
                priceHint.setText("Nhập số nguyên hoặc thập phân");
                priceHint.setForeground(AppTheme.TEXT_HINT);
            }
        });

        addRow(form, gbc, 0, "Tên loại phòng *", nameField);
        addRow(form, gbc, 1, "Giá mỗi đêm (VND) *", priceField);

        // Price hint span full
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill  = GridBagConstraints.HORIZONTAL;
        form.add(priceHint, gbc);

        addRow(form, gbc, 3, "Số người tối đa", maxPeopleSpinner);
        addRow(form, gbc, 4, "Mô tả", descScroll);

        main.add(form, BorderLayout.CENTER);

        // ── Buttons ──
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(AppTheme.BG_CARD);

        JButton cancelBtn = UIComponents.ghostButton("Hủy");
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = UIComponents.primaryButton(
                isEdit ? "💾 Cập nhật" : "✅ Thêm loại phòng");
        saveBtn.addActionListener(e -> onSave());

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        main.add(btnRow, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void addRow(JPanel form, GridBagConstraints gbc,
                        int row, String label, JComponent comp) {
        gbc.gridx   = 0; gbc.gridy  = row;
        gbc.weightx = 0; gbc.fill   = GridBagConstraints.NONE;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_BODY);
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(180, 24));
        form.add(lbl, gbc);

        gbc.gridx   = 1; gbc.weightx = 1;
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        form.add(comp, gbc);
    }

    private void onSave() {
        // Validate
        if (nameField.getText().isBlank()) {
            showError("Tên loại phòng không được để trống!");
            nameField.requestFocus();
            return;
        }
        if (priceField.getText().isBlank()) {
            showError("Vui lòng nhập giá mỗi đêm!");
            priceField.requestFocus();
            return;
        }
        BigDecimal price;
        try {
            price = new BigDecimal(priceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) <= 0)
                throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showError("Giá phòng phải là số dương!\nVD: 500000 hoặc 750000.50");
            priceField.requestFocus();
            return;
        }

        roomType.setTypeName(nameField.getText().trim());
        roomType.setPricePerNight(price);
        roomType.setMaxPeople((Integer) maxPeopleSpinner.getValue());
        roomType.setDescription(
                descArea.getText().isBlank() ? null : descArea.getText().trim());

        confirmed = true;
        dispose();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg,
                "Thông tin không hợp lệ", JOptionPane.WARNING_MESSAGE);
    }

    public boolean  isConfirmed() { return confirmed; }
    public RoomType getRoomType() { return roomType; }
}