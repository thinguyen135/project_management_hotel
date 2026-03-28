package org.example.hotel.view;


import org.example.hotel.model.entity.Room;
import org.example.hotel.model.entity.RoomType;
import org.example.hotel.view.theme.AppTheme;
import org.example.hotel.view.theme.UIComponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class RoomDialog extends JDialog {
    private boolean confirmed = false;
    private Room room;

    private JTextField roomNumberField;
    private JComboBox<RoomType> roomTypeCombo;
    private JSpinner floorSpinner;
    private JComboBox<Room.RoomStatus> statusCombo;

    public RoomDialog(Frame parent, Room existing, List<RoomType> roomTypes) {
        super(parent, existing == null ? "Thêm phòng mới" : "Sửa thông tin phòng", true);
        this.room = existing == null ? new Room() : existing;
        buildUI(existing != null, roomTypes);
        pack();
        setMinimumSize(new Dimension(440, 0));
        setLocationRelativeTo(parent);
    }

    private void buildUI(boolean isEdit, List<RoomType> roomTypes) {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBorder(new EmptyBorder(24, 24, 16, 24));
        main.setBackground(AppTheme.BG_CARD);

        JLabel title = new JLabel(isEdit ? "✏ Sửa thông tin phòng" : "🛏 Thêm phòng mới");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY);
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppTheme.BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        roomNumberField = UIComponents.styledTextField("VD: 101, 202A");
        floorSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 50, 1));
        floorSpinner.setFont(AppTheme.FONT_BODY);

        roomTypeCombo = UIComponents.styledComboBox();
        roomTypes.forEach(roomTypeCombo::addItem);

        // Show price when room type selected
        JLabel priceHint = new JLabel("");
        priceHint.setFont(AppTheme.FONT_SMALL);
        priceHint.setForeground(AppTheme.INFO);
        roomTypeCombo.addActionListener(e -> {
            RoomType rt = (RoomType) roomTypeCombo.getSelectedItem();
            if (rt != null) priceHint.setText("💰 " + rt.getPricePerNight() +
                    " VND/đêm  |  👥 max " + rt.getMaxPeople() + " người");
        });
        if (!roomTypes.isEmpty()) roomTypeCombo.setSelectedIndex(0);

        statusCombo = UIComponents.styledComboBox();
        for (Room.RoomStatus s : Room.RoomStatus.values()) statusCombo.addItem(s);

        if (isEdit) {
            roomNumberField.setText(room.getRoomNumber());
            roomNumberField.setEditable(false);
            floorSpinner.setValue(room.getFloor() != null ? room.getFloor() : 1);
            roomTypeCombo.setSelectedItem(room.getRoomType());
            statusCombo.setSelectedItem(room.getStatus());
        }

        addRow(form, gbc, 0, "Số phòng *",   roomNumberField);
        addRow(form, gbc, 1, "Loại phòng *", roomTypeCombo);
        addRow(form, gbc, 2, "",              priceHint);
        addRow(form, gbc, 3, "Tầng",         (JComponent) floorSpinner);
        addRow(form, gbc, 4, "Trạng thái",   statusCombo);

        main.add(form, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(AppTheme.BG_CARD);
        JButton cancelBtn = new JButton("Hủy");
        cancelBtn.setFont(AppTheme.FONT_BUTTON);
        cancelBtn.addActionListener(e -> dispose());
        JButton saveBtn = UIComponents.primaryButton(isEdit ? "💾 Cập nhật" : "✅ Thêm phòng");
        saveBtn.addActionListener(e -> onSave());
        btnRow.add(cancelBtn); btnRow.add(saveBtn);
        main.add(btnRow, BorderLayout.SOUTH);
        setContentPane(main);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row,
                        String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_BODY);
        lbl.setForeground(AppTheme.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(130, 24));
        form.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(comp, gbc);
    }

    private void onSave() {
        if (roomNumberField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Số phòng không được trống!");
            return;
        }
        room.setRoomNumber(roomNumberField.getText().trim());
        room.setRoomType((RoomType) roomTypeCombo.getSelectedItem());
        room.setFloor((Integer) floorSpinner.getValue());
        room.setStatus((Room.RoomStatus) statusCombo.getSelectedItem());
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public Room getRoom()        { return room; }
}